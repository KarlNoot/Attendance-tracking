MODULO DE JUSTIFICACIONES
=========================

PUNTO DE ENTRADA
----------------
Main.java determina el flujo segun la sesion autenticada:
- ALUMNO: abre EnviarJustificacionJD.
- MAESTRO: abre GestionJustificacionesJD.

FLUJO DEL ALUMNO
----------------
- La identidad se toma de SesionUsuario y se consulta de nuevo en el modelo
  para mostrar matricula y nombre de la cuenta activa; no puede seleccionar otra.
- Solo consulta sus propias clases con alumnos_clases.estado = 'activo'.
- Selecciona fecha y motivo, y envia una solicitud Pendiente.
- La tabla/consulta de solicitudes devuelve exclusivamente sus solicitudes.

FLUJO DEL MAESTRO
-----------------
- GestionJustificacionesJD muestra solicitudes solo de clases cuyo maestro_id
  coincide con la sesion autenticada.
- Puede aprobar o rechazar solicitudes Pendientes.
- El boton "Registrar para alumno" abre EnviarJustificacionJD en modo maestro.
- Primero selecciona una clase propia y despues uno de los alumnos con
  inscripcion activa en esa clase.
- El modelo vuelve a comprobar la propiedad de la clase y la inscripcion antes
  de insertar; no confia en los IDs recibidos desde la interfaz.

INTEGRACION CON ASISTENCIAS
---------------------------
- Rechazar una solicitud solo cambia justificaciones.estado.
- Aprobar una solicitud cambia justificaciones.estado dentro de una transaccion.
- Si existe exactamente una fila de asistencias con el mismo alumno_id,
  clase_id y fecha, y el esquema acepta el estado "Justificada", se actualiza
  esa fila exacta. Si existe motivo_justificacion, tambien se guarda el motivo.
- Si no hay fila de asistencia, no se crea ninguna.
- Si hay varias filas de asistencia para la combinacion, la aprobacion se
  revierte para no modificar historicos ambiguos.
- Si el ENUM/CHECK/tipo no permite "Justificada", la solicitud puede quedar
  aprobada, pero no se altera asistencias. Verifique el esquema antes de
  decidir una migracion.

DUPLICADOS
----------
Una solicitud duplicada para la misma combinacion alumno-clase-fecha se
rechaza. Para instalaciones nuevas, crear_justificaciones.sql crea una clave
UNIQUE. Para instalaciones existentes, revise y aplique manualmente
 database/migracion_justificaciones_unique.sql despues de respaldar y resolver
cualquier duplicado preexistente.

SEGURIDAD
---------
Las consultas y escrituras del JustificacionModel tambien exigen sesion/rol.
No hay metodos activos sin filtro de identidad para listar todas las solicitudes
ni un metodo de cambio de estado que omita el maestro autenticado.
JustificarFaltaJD se conserva como vista heredada; sus operaciones usan el
controlador/modelo protegidos y ya no deben considerarse una ruta de seguridad
alternativa.
