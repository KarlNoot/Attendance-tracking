CAMBIOS DEL MODULO DE JUSTIFICACIONES

Punto de entrada:
- El boton "Justificar Falta" de Main.java abre TipoUsuarioJustificacionJD.

Flujo:
- "Soy alumno" abre EnviarJustificacionJD: selecciona alumno, clase, fecha y motivo; registra una solicitud pendiente.
- "Soy profesor" abre GestionJustificacionesJD: consulta solicitudes y permite aprobar o rechazar las que sigan pendientes.

Se conservan JustificacionModel.java, JustificacionController.java y la tabla justificaciones existente.
La ventana anterior JustificarFaltaJD.java se conserva como respaldo, pero ya no es invocada desde Main.

Nota:
La seleccion de alumno es manual porque este cambio no implementa autenticacion ni recupera la identidad de una sesion.
La accion "Soy profesor" abre la pantalla de gestion, pero no verifica permisos. La validacion de roles debe agregarse cuando se integre el inicio de sesion.
