# Feature Specification: Impresión local con API en la nube

**Feature Branch**: `023-impresion-local` (directorio; sin crear rama)
**Created**: 2026-12-09
**Status**: Draft
**Input**: Implementar impresión de comprobantes en la impresora instalada en el
local, aunque la API y la cola de trabajos estén alojadas en la nube.

## Clarifications

### Session 2026-12-09

- Q: ¿Cómo quiere que el agente de impresión se integre con los instaladores actuales? → A: Generar un instalador independiente para el agente y producirlo junto con el instalador API actual.
- Q: ¿Cómo quiere que el agente se ejecute después de instalarlo? → A: Iniciarlo automáticamente al iniciar sesión con la misma cuenta Windows configurada, sin solicitar la contraseña de Windows.
- Q: ¿Cómo quiere que el instalador obtenga la credencial única del agente? → A: El administrador crea el agente en Swagger y pega el token único en el instalador, que lo oculta y protege para la cuenta Windows actual.

## User Scenarios & Testing

### User Story 1 - Imprimir desde el local (Priority: P1)

Al registrar un vehículo desde el móvil, el personal recibe el comprobante en la
impresora del establecimiento sin depender de que la API pueda iniciar una
conexión hacia la red local.

**Why this priority**: La API está alojada en la nube y no comparte la red privada
ni el sistema de impresión del establecimiento.

**Independent Test**: Encolar un comprobante de prueba aislado, mantener conectado
el equipo local autorizado y comprobar que la impresora recibe una sola copia.

**Acceptance Scenarios**:

1. **Given** un trabajo pendiente y el agente local conectado, **When** el agente
   recoge el trabajo, **Then** lo envía a la impresora configurada en ese local.
2. **Given** que el agente local está desconectado, **When** se solicita imprimir,
   **Then** el comprobante permanece pendiente en la nube hasta que el agente
   vuelva a conectarse.
3. **Given** un trabajo de ingreso confirmado, **When** se solicita el comprobante,
   **Then** se conserva el diseño, ancho y snapshot de empresa del flujo actual.

### User Story 2 - Autorizar el equipo de impresión (Priority: P1)

El administrador habilita un equipo local para retirar únicamente trabajos de
impresión, sin guardar credenciales de una persona ni permitir acceso a otras
funciones de la API.

**Why this priority**: Los trabajos contienen información del negocio y el agente
necesita identificarse ante una API pública.

**Independent Test**: Un equipo autorizado puede recoger y reportar un trabajo;
un agente no autorizado no puede leer, reclamar ni cambiar su estado.

**Acceptance Scenarios**:

1. **Given** un agente autorizado, **When** se conecta a la API, **Then** accede
   solo a las operaciones necesarias para la cola de impresión.
2. **Given** un agente no autorizado o revocado, **When** intenta operar sobre
   la cola, **Then** la API rechaza la solicitud sin revelar contenido del recibo.
3. **Given** el agente en funcionamiento, **When** se inspeccionan sus registros,
   **Then** no aparecen credenciales ni el contenido personal del comprobante.
4. **Given** que la API puede instalarse en otro equipo, **When** se instala el agente,
   **Then** su instalador es independiente del instalador de la API.
5. **Given** que la cuenta Windows configurada inicia sesión, **When** termina el inicio,
   **Then** el agente se ejecuta con esa misma identidad para acceder a la impresora y al token protegido.

### User Story 3 - Resolver fallos sin duplicar papel (Priority: P1)

El personal puede distinguir un trabajo pendiente, enviado al spooler, fallido o
de resultado incierto antes de solicitar otra copia.

**Why this priority**: Una respuesta perdida después de imprimir no debe causar
duplicados ni una confirmación falsa de salida física.

**Independent Test**: Simular desconexión de impresora y pérdida de respuesta;
comprobar estados y que la recuperación no reimprima automáticamente un trabajo
de resultado incierto.

**Acceptance Scenarios**:

1. **Given** que el spooler acepta el trabajo, **When** el agente informa el
   resultado, **Then** el estado indica envío al spooler, no confirmación de papel.
2. **Given** que se pierde la comunicación durante la impresión, **When** el
   agente se reinicia, **Then** el estado queda sujeto a revisión y no se reenvía
   automáticamente.
3. **Given** un fallo confirmado antes de enviar a la impresora, **When** se
   reporta, **Then** se conserva el error y una nueva impresión requiere una
   solicitud explícita.

### User Story 4 - Instalar el agente local (Priority: P1)

El personal instala el agente en el PC del local con un instalador separado del
instalador de la API. El instalador solicita la URL de la API, el token de agente
y la impresora, y ayuda a descubrir los nombres disponibles sin editar archivos
manualmente.

**Why this priority**: La API puede estar alojada en la nube y el agente debe
configurarse en el equipo que tiene acceso físico o de red a la impresora.

**Independent Test**: En una máquina Windows de prueba con impresora instalada,
completar el instalador sin editar archivos, copiar el comando de enumeración de
impresoras, guardar el token protegido y comprobar que el agente se inicia al
iniciar sesión con la misma cuenta Windows.

**Acceptance Scenarios**:

1. **Given** que finaliza la instalación del agente, **When** se abre el
   configurador incluido, **Then** solicita la URL de la API (prellenada con la
   URL cloud configurada), el token de agente en un campo oculto y una impresora
   local disponible.
2. **Given** que Windows devuelve impresoras instaladas, **When** el usuario
   configura el agente, **Then** puede elegir de la lista o ingresar el nombre
   manualmente, y ver/copiar el comando para enumerar impresoras.
3. **Given** que el usuario confirma la instalación, **When** se guarda la
   configuración, **Then** el token queda protegido para la cuenta Windows actual,
   no se guardan credenciales personales ni la contraseña de Windows, y el
   agente inicia al iniciar sesión con esa cuenta.
4. **Given** el proceso de build existente, **When** genera los instaladores,
   **Then** produce un instalador independiente del agente junto al instalador
   actual de la API.
5. **Given** que se instala el componente de escritorio, **When** termina el
   asistente, **Then** CarWash aparece en el escritorio y el menu Inicio, puede
   iniciarse desde la pantalla final y se indican los pasos para anclarlo a la
   barra de tareas manualmente.
6. **Given** una instalación existente, **When** se desinstala desde Windows,
   **Then** el desinstalador limpia los componentes propios y, si no puede
   completar la limpieza, informa el error sin declarar que terminó.

### Edge Cases

- API o conexión a Internet no disponible temporalmente.
- Equipo local reiniciado mientras tiene un trabajo reclamado.
- Impresora apagada, sin papel, desconectada o no disponible para el usuario del
  equipo que ejecuta el agente.
- La respuesta al envío se pierde después de que el spooler haya aceptado el trabajo.
- Dos agentes autorizados intentan recoger el mismo trabajo.
- El agente es revocado mientras tiene un trabajo reclamado.
- El trabajo o la empresa cambian después de encolar; el comprobante debe conservar
  el snapshot original.

## Requirements

### Functional Requirements

- **FR-001**: La solicitud móvil de impresión debe seguir enviándose a la API cloud
  y no debe cambiar la confirmación ni los datos del ingreso.
- **FR-002**: Un equipo autorizado dentro del establecimiento debe poder recibir
  trabajos pendientes a través de conexiones iniciadas desde el local hacia la API.
- **FR-003**: El agente local debe enviar el trabajo a una impresora ya instalada
  y disponible en ese equipo.
- **FR-004**: La autorización del agente debe ser independiente de las credenciales
  personales y limitarse a recoger trabajos y reportar sus resultados.
- **FR-005**: Cada trabajo solo puede ser reclamado por un agente a la vez; una
  repetición de solicitud o recepción no puede causar una segunda impresión.
- **FR-006**: Si la API o el agente no están disponibles, los trabajos pendientes
  deben conservarse y procesarse cuando la conexión se recupere.
- **FR-007**: El estado debe distinguir pendiente, en procesamiento, enviado al
  spooler, fallo confirmado y resultado incierto. Enviado al spooler no significa
  que el papel salió físicamente.
- **FR-008**: Un resultado incierto no se reimprime automáticamente; requiere
  consultar/revisar el trabajo antes de solicitar otra copia.
- **FR-009**: El agente no debe exigir puertos entrantes públicos ni exponer la
  impresora a Internet.
- **FR-010**: Los comprobantes conservan ancho, formato, identidad empresarial y
  snapshot congelado al crear el trabajo.
- **FR-011**: El acceso del agente debe poder revocarse sin cambiar credenciales
  de los usuarios ni modificar trabajos ya encolados.
- **FR-012**: El sistema no registra tokens, credenciales ni contenido del recibo
  en logs de diagnóstico.
- **FR-013**: El agente local debe distribuirse en un instalador independiente
  del instalador de la API, y ambos instaladores deben poder generarse desde el
  proceso de build existente.
- **FR-014**: El instalador debe configurar el inicio automático del agente al
  iniciar sesión en Windows con la misma cuenta que configura el token y usa la
  impresora; no debe solicitar ni almacenar la contraseña de Windows.
- **FR-015**: El instalador del agente debe solicitar la URL HTTPS de la API, el
  token de agente de forma oculta y una impresora local; no debe solicitar
  credenciales personales, la URL debe iniciar con la dirección cloud configurada,
  pero poder editarse.
- **FR-016**: El instalador debe listar las impresoras Windows disponibles,
  permitir elegir una o escribir su nombre, y mostrar comandos de diagnóstico
  con una acción para copiarlos al portapapeles.
- **FR-017**: El proceso de build existente debe producir el instalador
  independiente del agente junto al instalador actual de la API.
- **FR-018**: El instalador combinado debe crear accesos funcionales en el
  escritorio y el menu Inicio cuando se selecciona el componente de escritorio;
  al finalizar debe ofrecer iniciar CarWash y explicar como anclarlo a la barra
  de tareas.
- **FR-019**: El instalador no debe modificar politicas ni archivos internos de
  Windows para forzar el anclaje a la barra de tareas; el usuario debe confirmar
  esa accion desde Windows.
- **FR-020**: El desinstalador debe completar la limpieza de los componentes
  propios; si ocurre un error, debe detenerse y reportarlo sin afirmar que la
  desinstalacion termino correctamente.

### Key Entities

- **Trabajo de impresión**: Solicitud idempotente, comprobante congelado, estado,
  fechas y resultado conocido del envío.
- **Agente local autorizado**: Equipo del establecimiento con permiso limitado
  para reclamar trabajos y comunicar su resultado.
- **Impresora local**: Dispositivo ya configurado en el equipo del establecimiento.

## Success Criteria

### Measurable Outcomes

- **SC-001**: Con API y agente conectados, al menos el 95 % de los trabajos se
  entrega al spooler local dentro de 30 segundos.
- **SC-002**: Cero trabajos pendientes se pierden por una interrupción temporal
  de Internet o por reiniciar el agente.
- **SC-003**: Cero trabajos se reclaman o imprimen más de una vez por reintentos
  automáticos o por concurrencia de agentes.
- **SC-004**: Cero conexiones entrantes desde Internet hacia el local o la impresora
  son necesarias para el flujo.
- **SC-005**: El estado visible distingue correctamente envío al spooler de salida
  física confirmada en todos los casos probados.
- **SC-006**: Una instalación limpia del agente se completa sin editar archivos
  manualmente y deja configurados la API, token e impresora para la misma cuenta
  Windows; el instalador presenta y permite copiar el comando de descubrimiento.
- **SC-007**: Una instalacion del componente de escritorio deja accesos en el
  escritorio y el menu Inicio, ofrece iniciar la aplicacion y presenta la guia
  para anclarla manualmente a la barra de tareas.
- **SC-008**: Las pruebas de desinstalacion completan la limpieza prevista y
  detectan errores de sintaxis del script antes de entregar el instalador.

## Assumptions

- El equipo local usa Windows y la impresora ya está instalada en Windows; puede
  estar conectada por USB o ser una impresora de red disponible desde ese equipo.
- El local permite conexiones HTTPS salientes al dominio de la API.
- Se mantiene el flujo actual de impresión y la API cloud como fuente de los
  trabajos; el agente no crea ni modifica ingresos, pagos o comprobantes.
- El MVP usa un agente autorizado por establecimiento; no se habilita acceso
  directo desde Internet a puertos de impresora.
- El anclaje a la barra de tareas requiere confirmacion del usuario; el
  instalador proporciona accesos e instrucciones sin imponer una politica de
  diseño de Windows.
- La aceptación del spooler es el límite de confirmación automática; el papel
  requiere comprobación física por el personal.
