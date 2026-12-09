# Feature Specification: API Installer Build Project

**Feature Branch**: `018-api-installer-build`

**Created**: 2026-12-06

**Status**: Implemented

**Input**: User description: generar un instalador independiente que incluya solo la API para instalarla en un servidor, mientras el escritorio se instala en otra maquina.

## User Scenarios & Testing

### User Story 1 - Generar el instalador API (Priority: P1)

Un desarrollador necesita generar el instalador de CarWash API usando un
proyecto de compilacion integrado, sin tener que descubrir ni ejecutar una
secuencia manual de pasos.

**Why this priority**: Permite producir entregables repetibles desde el repositorio.

**Independent Test**: Ejecutar la accion de compilacion documentada en un equipo
Windows preparado y comprobar que se produce el instalador en la ubicacion
publicada, sin iniciar su instalacion.

**Acceptance Scenarios**:

1. **Given** los requisitos de compilacion disponibles, **When** se ejecuta la
   compilacion Release del proyecto de instalador, **Then** se genera un
   instalador listo para distribuir en la ubicacion documentada.
2. **Given** una compilacion Debug, **When** se construye la solucion, **Then**
   no se genera ni se instala el paquete completo del instalador.

### User Story 2 - Instalar API sin IIS (Priority: P1)

Un administrador puede instalar solamente la API local, sin que la instalacion
requiera IIS ni instale o configure IIS.

**Why this priority**: El despliegue local existente usa el alojamiento Kestrel
y no debe introducir un servidor web adicional.

**Independent Test**: Verificar el paquete y la opcion API local, y comprobar que
el servicio de API se configura sin instalar ni modificar IIS.

**Acceptance Scenarios**:

1. **Given** el instalador generado, **When** se selecciona solo la API local,
   **Then** el instalador conserva el alojamiento local existente y no requiere IIS.
2. **Given** una compilacion del instalador, **When** esta termina, **Then** no
   se ejecuta el instalador ni se modifica una base operativa.

### User Story 3 - Generar instalador solo para API (Priority: P1)

Un desarrollador puede generar un ejecutable de instalacion separado que
despliega unicamente la API en un equipo Windows 10/11 x64. El escritorio se
instala por separado en otro equipo.

**Why this priority**: El servidor no debe recibir el cliente de escritorio ni
sus prerrequisitos.

**Independent Test**: Generar el paquete API-only y comprobar que su payload y
asistente no incluyen ni ofrecen instalar componentes del escritorio.

**Acceptance Scenarios**:

1. **Given** el proyecto de instalador, **When** se compila Release indicando
   `InstallerKind=ApiOnly`, **Then** se genera `CarWash-API-Setup-x64.exe`
   separado del paquete combinado existente.
2. **Given** el instalador API-only, **When** se revisa su payload y asistente,
   **Then** incluye API, sembrador, esquema y configuracion necesarios, pero no
   incluye archivos, accesos directos ni prerrequisitos exclusivos del escritorio.
3. **Given** el instalador API-only en Windows 10/11 x64, **When** se instala la
   API, **Then** conserva la configuracion local con Kestrel, tareas y firewall
   existentes, sin solicitar ni instalar IIS.

### User Story 4 - Configurar puerto y acceso por Wi-Fi local (Priority: P1)

Al instalar la API, el administrador puede elegir el puerto TCP y dejarla
accesible a otros equipos de la subred local conectados por Wi-Fi.

**Why this priority**: El puerto predeterminado puede estar ocupado, y el
escritorio separado necesita conectarse a la API del servidor por la red local.

**Independent Test**: Instalar/configurar una API temporal con un puerto distinto
de 5197 y comprobar el puerto de Kestrel, tarea, URL local, perfil Wi-Fi y regla
de firewall restringida a la subred local.

**Acceptance Scenarios**:

1. **Given** que se selecciona la API, **When** se muestra el asistente,
   **Then** solicita un puerto TCP valido entre 1 y 65535 y sugiere 5197.
2. **Given** un puerto valido elegido, **When** termina la configuracion,
   **Then** Kestrel, la tarea programada, la deteccion de puerto ocupado, la
   regla de firewall y la URL localhost del escritorio combinado usan ese puerto.
3. **Given** una instalacion de API, **When** finaliza la configuracion,
   **Then** ejecuta `Set-NetConnectionProfile -InterfaceAlias "Wi-Fi"
   -NetworkCategory Private` y crea/actualiza la regla TCP para ese puerto,
   perfil Privado y `LocalSubnet`.
4. **Given** que no se selecciona API, **When** se instala solo el escritorio,
   **Then** no cambia el perfil Wi-Fi ni crea/modifica la regla de firewall de la API.

### Edge Cases

- Si falta un prerrequisito del equipo generador, la compilacion informa el
  requisito faltante y termina con error, sin reportar exito.
- Si falla un paso de publicacion o empaquetado, no se presenta un instalador
  nuevo como si fuera valido.
- Una salida previa no debe ser confundida con el resultado de la compilacion
  actual.
- Si el puerto no es numerico, esta fuera del rango valido o esta ocupado, la
  instalacion debe detenerse y mostrar el motivo.
- Si no existe un perfil conectado para la interfaz `Wi-Fi` o Windows rechaza
  cambiarlo a Privado, el asistente debe informar el error y no declarar exito.
- Si las tareas propias de API o respaldo no estan ejecutandose, la
  desinstalacion debe omitir el intento de detenerlas y aun asi retirarlas.
- Si falla la limpieza, se conserva un registro `uninstall.log` en la carpeta
  de instalacion y el mensaje de error muestra su ubicacion; no se declara
  desinstalacion completa.
- Si los metadatos no contienen la ruta de base de datos, el limpiador debe
  resolverla desde la configuracion de respaldo que pertenezca a la misma
  instalacion antes de considerar la configuracion de la API.

## Requirements

### Functional Requirements

- **FR-001**: El repositorio MUST proporcionar un proyecto de compilacion
  reconocible desde la solucion existente para generar el instalador de la API.
- **FR-002**: Una compilacion Release del proyecto MUST generar el paquete de
  instalacion en una ubicacion documentada; una compilacion Debug MUST evitar
  generar el paquete completo.
- **FR-003**: El paquete MUST conservar la opcion de instalar la API local sin
  requerir, instalar ni configurar IIS.
- **FR-004**: Generar el paquete MUST NOT iniciar la instalacion, modificar
  bases operativas ni reemplazar configuraciones del equipo generador.
- **FR-005**: Los fallos por herramientas o prerrequisitos ausentes MUST
  notificarse claramente y terminar la compilacion con un resultado no exitoso.
- **FR-006**: La documentacion MUST indicar el proyecto, la configuracion para
  generar el paquete, la ubicacion de salida y los requisitos del equipo generador.
- **FR-007**: El proyecto MUST permitir generar, mediante `InstallerKind=ApiOnly`,
  un ejecutable separado llamado `CarWash-API-Setup-x64.exe`, sin alterar la
  salida predeterminada del instalador combinado.
- **FR-008**: El paquete API-only MUST incluir solo los archivos necesarios para
  instalar y configurar la API local, omitiendo cliente de escritorio,
  accesos directos y prerrequisitos exclusivos del escritorio.
- **FR-009**: Cuando se selecciona la API, el asistente MUST solicitar un puerto
  TCP de 1 a 65535, sugerir 5197 y rechazar entradas no numericas o fuera de rango.
- **FR-010**: La API, su tarea programada, la comprobacion de puerto ocupado, la
  regla de firewall y la URL localhost del escritorio combinado MUST usar el
  puerto seleccionado.
- **FR-011**: Al configurar la API, el instalador MUST ejecutar
  `Set-NetConnectionProfile -InterfaceAlias "Wi-Fi" -NetworkCategory Private`
  y crear o actualizar una regla TCP para el puerto elegido, el perfil
  `Private` y `RemoteAddress LocalSubnet`. Si no se selecciona API, no debe
  modificar el perfil de red ni la regla de firewall.
- **FR-012**: Durante la desinstalacion, el limpiador MUST detener las tareas
  propias solo cuando su estado sea `Running`, y debe poder retirar tareas
  propias en estado `Ready` sin abortar la limpieza.
- **FR-013**: Si falla la limpieza, el desinstalador MUST conservar
  `uninstall.log` en la carpeta de instalacion y mostrar esa ruta en el error.
- **FR-014**: Si `installation.json` no contiene una ruta de base valida, el
  limpiador MUST obtener `DatabasePath` desde `backup-settings.json` solo si su
  `InstallDir` coincide con la instalacion actual. Si la ruta sigue ausente o
  no es un archivo `.db` absoluto, debe abortar antes de borrar datos.

## Success Criteria

### Measurable Outcomes

- **SC-001**: Un desarrollador puede producir el instalador usando una unica
  accion Release documentada, sin ejecutar manualmente pasos intermedios.
- **SC-002**: Cada compilacion Release exitosa produce un instalador verificable
  en la ubicacion documentada; una compilacion Debug no produce ese paquete.
- **SC-003**: La opcion API local del instalador funciona sin IIS instalado ni
  cambios a IIS.
- **SC-004**: Un prerrequisito faltante o error de empaquetado produce un fallo
  visible y nunca un resultado exitoso sin artefacto.
- **SC-005**: Una compilacion Release con `InstallerKind=ApiOnly` produce
  `CarWash-API-Setup-x64.exe` en la carpeta solicitada y conserva el paquete
  combinado existente.
- **SC-006**: El manifiesto y el instalador API-only no contienen archivos de
  escritorio, .NET Framework 4.8.1 ni el redistribuible Visual C++ x64.
- **SC-007**: Una instalacion con un puerto no predeterminado usa ese mismo valor
  en Kestrel, la tarea, la URL localhost y la regla de firewall; la regla queda
  limitada a TCP, `Private` y `LocalSubnet`.
- **SC-008**: Las pruebas de desinstalacion confirman que tareas propias
  `Running` se detienen, las tareas `Ready` se eliminan sin intentar detenerlas,
  y los fallos dejan un registro con el detalle sin declarar exito.
- **SC-009**: Una instalacion con `DatabasePath` vacio en sus metadatos limpia
  usando la ruta valida de `backup-settings.json`; rutas ajenas o invalidas
  detienen la limpieza sin borrar datos.

## Assumptions

- El equipo generador ejecuta Windows y dispone de las herramientas requeridas
  para compilar los componentes solicitados y empaquetar el instalador.
- El destino API-only es Windows 10 22H2/Windows 11 x64, igual que el destino
  soportado actualmente; no se amplia la matriz de sistemas operativos.
- Para habilitar acceso Wi-Fi, el servidor tiene un perfil conectado cuyo alias
  es `Wi-Fi`; se lo cambia a `Private` y el cambio permanece despues de desinstalar,
  mientras la regla de firewall CarWash se elimina con la API.
- El alcance es facilitar la compilacion del instalador existente; no rediseñar
  el asistente, el alojamiento de la API, su tarea programada ni su ciclo de
  instalacion/desinstalacion.
- Generar el paquete no implica instalarlo en el equipo generador.
