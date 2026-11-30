package com.carwash.mobile.asignacion

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.carwash.mobile.auth.Session
import kotlinx.coroutines.launch
import java.io.IOException

enum class AsignacionMessage {
    ASSIGNED,
    RELEASED,
    SESSION_REQUIRED,
    FORBIDDEN,
    NOT_FOUND,
    NO_OPEN_CASH,
    COMMISSION_REQUIRED,
    API_UPDATE_REQUIRED,
    CONFLICT,
    OPERATION_UNKNOWN,
    ERROR,
}

data class RetryableOperatorChange(val turnId: Int, val operatorId: Int, val release: Boolean)

data class AsignacionState(
    val loading: Boolean = true,
    val loadFailed: Boolean = false,
    val vehicles: List<VehicleInProcess> = emptyList(),
    val selected: VehicleInProcess? = null,
    val operators: List<Operator> = emptyList(),
    val operatorsLoading: Boolean = false,
    val saving: Boolean = false,
    val message: AsignacionMessage? = null,
    val retryableChange: RetryableOperatorChange? = null,
)

class AsignacionViewModel(
    private val repository: AsignacionRepository,
    private val session: Session,
) : ViewModel() {
    var state by mutableStateOf(AsignacionState())
        private set

    val canAssign: Boolean get() = session.isAdmin

    // La pantalla lo invoca cada vez que se abre, porque este ViewModel sobrevive a la navegación.
    fun refresh() {
        if (state.saving || state.retryableChange != null) return
        state = state.copy(selected = null, operators = emptyList(), message = null)
        loadVehicles()
    }

    private fun loadVehicles() {
        state = state.copy(loading = true, loadFailed = false)
        viewModelScope.launch {
            state = try {
                state.copy(loading = false, vehicles = repository.vehicles())
            } catch (_: IOException) {
                state.copy(loading = false, loadFailed = true)
            } catch (_: retrofit2.HttpException) {
                state.copy(loading = false, loadFailed = true)
            }
        }
    }

    fun select(vehicle: VehicleInProcess) {
        if (!canAssign || state.saving || state.retryableChange != null) return
        state = state.copy(selected = vehicle, operators = emptyList(), operatorsLoading = true, message = null)
        loadOperators()
    }

    fun dismiss() {
        if (!state.saving && state.retryableChange == null)
            state = state.copy(selected = null, operators = emptyList())
    }
    fun clearMessage() { state = state.copy(message = null) }

    private fun loadOperators() {
        viewModelScope.launch {
            state = try {
                state.copy(operators = repository.availableOperators().sortedBy { it.fullName.lowercase() }, operatorsLoading = false)
            } catch (_: IOException) {
                state.copy(operatorsLoading = false, message = AsignacionMessage.ERROR)
            } catch (_: retrofit2.HttpException) {
                state.copy(operatorsLoading = false, message = AsignacionMessage.ERROR)
            }
        }
    }

    fun assign(operator: Operator) {
        val vehicle = state.selected ?: return
        if (state.saving || !canAssign) return
        val retry = state.retryableChange
        if (retry != null && (retry.turnId != vehicle.idTurno || retry.operatorId != operator.idOperario || retry.release)) return
        submitChange(vehicle, operator.idOperario, release = false)
    }

    fun release() {
        val vehicle = state.selected ?: return
        val operatorId = vehicle.idOperario ?: return
        if (!canAssign || state.saving || !vehicle.canReleaseOperator) return
        val retry = state.retryableChange
        if (retry != null && (retry.turnId != vehicle.idTurno || retry.operatorId != operatorId || !retry.release)) return
        submitChange(vehicle, operatorId, release = true)
    }

    private fun submitChange(vehicle: VehicleInProcess, operatorId: Int, release: Boolean) {
        state = state.copy(saving = true, message = null)
        viewModelScope.launch {
            val result = try {
                if (release) repository.release(vehicle.idTurno, operatorId)
                else repository.assign(vehicle.idTurno, operatorId)
            } catch (_: retrofit2.HttpException) {
                AssignResult.ERROR
            }
            val message = when (result) {
                AssignResult.OK -> if (release) AsignacionMessage.RELEASED else AsignacionMessage.ASSIGNED
                AssignResult.SESSION_REQUIRED -> AsignacionMessage.SESSION_REQUIRED
                AssignResult.FORBIDDEN -> AsignacionMessage.FORBIDDEN
                AssignResult.NOT_FOUND -> AsignacionMessage.NOT_FOUND
                AssignResult.NO_OPEN_CASH -> AsignacionMessage.NO_OPEN_CASH
                AssignResult.COMMISSION_REQUIRED -> AsignacionMessage.COMMISSION_REQUIRED
                AssignResult.API_UPDATE_REQUIRED -> AsignacionMessage.API_UPDATE_REQUIRED
                AssignResult.CONFLICT -> AsignacionMessage.CONFLICT
                AssignResult.OPERATION_UNKNOWN -> AsignacionMessage.OPERATION_UNKNOWN
                AssignResult.ERROR -> AsignacionMessage.ERROR
            }
            state = state.copy(
                saving = false,
                message = message,
                selected = if (result == AssignResult.OK) null else state.selected,
                retryableChange = if (result == AssignResult.OPERATION_UNKNOWN) {
                    RetryableOperatorChange(vehicle.idTurno, operatorId, release)
                } else null,
            )
            if (result == AssignResult.OK) loadVehicles()
            else if (result == AssignResult.CONFLICT) {
                loadVehicles()
                loadOperators()
            }
        }
    }
}
