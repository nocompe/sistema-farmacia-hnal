# Matriz de trazabilidad: del Caso de Uso al código

Todo el sistema parte del **Caso de Uso del Sistema (CUS)**. Cada CUS se conecta así:

```
CUS-NN  →  Especificación 3.5.NN (incluye el prototipo)
        →  Diagrama de Actividades (4.2.1.x Compras · 4.3.1.x Dispensación · 4.4.1.x Seguridad)
        →  Diagrama de Secuencia 4.5.NN   (View → Controller → Servicio → BD)
        →  Diagrama de Componentes 4.6.NN (View / Controller / Model / postgresqlBD)
        →  Código: plantilla Thymeleaf (View) → método del Controller (mensaje 1.1)
                   → clase Servicio* y su método (mensaje 1.1.1) → tabla tblX
```

## Cómo leer el código con los diagramas

| Capa del diagrama de componentes | Dónde está en el proyecto |
|---|---|
| **View** (la `…View` de la secuencia) | `src/main/resources/templates/**.html`. Cada plantilla de CUS lleva una cabecera con su CUS, la especificación, la sección de actividades, la View, los componentes y la cadena de mensajes. |
| **Controller** | `controller/AdministradorController.java` (CUS-01 a CUS-17) y `controller/UsuarioController.java` (CUS-18 a CUS-23, además de la vista del Paciente de CUS-13 y CUS-15). El nombre de cada método es el del mensaje **1.1**. |
| **Model** (servicios) | `model/servicio/Servicio*.java`: una clase por CUS, con el nombre del diagrama de secuencia. El nombre de cada método es el del mensaje **1.1.1**. |
| **Model** (entidades) | `model/*.java` |
| **postgresqlBD** | Tablas del modelo físico con su nombre exacto (`tblUsuario`, `tblRecetaMedica`…). La estrategia `config/NombresModeloFisico` las conserva así y pasa las columnas a snake_case. |

En cada método de Controller y de Servicio, el Javadoc indica el CUS y el mensaje de la secuencia que implementa.

## Módulo de Compras

| CUS | Actor | Esp. | Actividades | Secuencia: View | Mensaje 1.1 (Controller) | Mensaje 1.1.1 (Servicio) | Componentes 4.6 | Plantilla · URL | Tablas |
|---|---|---|---|---|---|---|---|---|---|
| **CUS-01** Consultar Informe de Compra | Jefe de Farmacia | 3.5.1 | 4.2.1.1 | `ConsulInformeCompraView` | `AdministradorController.consultarInformeCompra(criterios)` | `ServicioConsultaInformeCompra.buscarInformeCompra()` | ConsultarInforme.java / Filtrar.java / Buscar.java / Validacion.view / InformeCompra.view | `compras/consultar-informe` · `GET /compras/informes` | tblInformeCompra, tblDocumentoCyP |
| **CUS-02** Editar Informe de Compra | Jefe de Farmacia | 3.5.2 | 4.2.1.2 | `EditarInformeCompraView` | `editarInformeCompra(datos)` | `ServicioEditarInformeCompra.validarYActualizarInforme()` | Editar.java / Filtrar.java / Guardar.java / Validacion.view / InformeCompra.view | `compras/editar-informe` · `/compras/informes/{id}/editar` | tblInformeCompra |
| **CUS-03** Guardar Informe de Compra | Jefe de Farmacia | 3.5.3 | 4.2.1.3 | `guardarInformeCompraView` | `guardarInformeCompra(datos)` | `ServicioGuardarInformeCompra.verificarYAlmacenar()` | GuardarInforme.java / CompletarDatos.java / Guardar.java / VerificarDatos.java / Validacion.view / InformeCompra.view | `compras/guardar-informe` · `/compras/informes/nuevo` | tblInformeCompra, tblDocumentoCyP, tblRegistroProducto (al aprobar, RN-02) |
| **CUS-04** Consultar Documento de Costo y Presupuesto | Jefe de Compras / Jefe de Farmacia | 3.5.4 | 4.2.1.4 | `consulDocCostoPresupuestoView` | `consultarDocumento(criterios)` | `ServicioConsultarDocumentoCyP.validarYBuscarDocumento()` | ConsultarDocumento.java / Filtrar.java / Consultar.java / Validacion.view / DocumentoCyP | `compras/consultar-documento` · `GET /compras/documentos` | tblDocumentoCyP, tblDetalleDocumentoCyP |
| **CUS-05** Guardar Documento | Jefe de Compras | 3.5.5 | 4.2.1.5 | `GuardarDocumentoView` | `guardarDocumento(datos)` | `ServicioGuardarDocumentoCyP.validarYCalcularTotal()` | GuardarDocumento.java / CompletarDatos.java / Guardar.java / Validacion.view / DocumentoRegistrado.view | `compras/guardar-documento` · `/compras/documentos/nuevo` | tblDocumentoCyP, tblDetalleDocumentoCyP |
| **CUS-06** Editar Documento | Jefe de Compras | 3.5.6 | 4.2.1.6 | `EditarDocView` | `editarDocumento(datos)` | `ServicioEditarDocumentoCyP.validarYActualizarDocumento()` | Editar.java / Filtrar.java / Actualizar.java / Validacion.view / DocumentoActualizado | `compras/editar-documento` · `/compras/documentos/{id}/editar` | tblDocumentoCyP, tblDetalleDocumentoCyP |
| **CUS-07** Eliminar Documento | Jefe de Compras | 3.5.7 | 4.2.1.7 | `EliminarDocView` | `eliminarDocumento(datosElim)` | `ServicioEliminarDocumentoCyP.verificarYAnularDocumento()` | EliminarDocumento.java / Filtrar.java / SeleccionarDocumento.java / Eliminar.java / Advertencia.view / DocumentoEliminado.view | `compras/eliminar-documento` · `/compras/documentos/{id}/eliminar` | tblDocumentoCyP (eliminación lógica) |
| **CUS-08** Enviar Documento de Costo y Presupuesto | Jefe de Compras | 3.5.8 | 4.2.1.8 | `enviarDocCostosyPresView` | `enviarDocumento(datosEnvio)` | `ServicioEnviarDocumentoCyP.verificarYRegistrarEnvio()` | ExportarDocumento.java / Destinatario.java / Enviar.java / Validacion.view / DocumentoEnviado.view | `compras/enviar-documento` · `/compras/documentos/{id}/enviar` | tblDocumentoCyP |

El Jefe de Farmacia revisa el documento enviado (aprobar u observar, RN-03) en `POST /compras/documentos/{id}/revisar` con `ServicioEnviarDocumentoCyP.registrarRevision()`. La aprobación del informe (`POST /compras/informes/{id}/aprobar`, `ServicioEditarInformeCompra.aprobarInforme()`) ingresa los productos al stock (RN-02).

## Módulo de Dispensación y Caja

| CUS | Actor | Esp. | Actividades | Secuencia: View | Mensaje 1.1 (Controller) | Mensaje 1.1.1 (Servicio) | Componentes 4.6 | Plantilla · URL | Tablas |
|---|---|---|---|---|---|---|---|---|---|
| **CUS-09** Generar Comprobante de Dispensación | Farmacéutico | 3.5.9 | 4.3.1.1 | `generarComprobanteDispView` | `generarComprobante(datosEntrega)` | `ServicioGenerarComprobante.validarRecetaYStock()` | GenerarComprobante.java / Filtros.java / SeleccionarReceta.java / Generar.java / Validacion.view / ComprobanteGenerado.view | `dispensacion/generar-comprobante` · `/dispensacion/recetas/{id}/generar` | tblRecetaMedica, tblDetalleReceta, tblDispensacion, tblDetalleDispensacion, tblComprobanteDispensacion, tblRegistroProducto |
| **CUS-10** Registrar Comprobante de Dispensación | Farmacéutico | 3.5.10 | 4.3.1.3 | `RegistrarCompView` | `registrarComprobante(datosEntrega)` | `ServicioComprobanteDispensacion.validarComprobante()` | RegistrarComprobanteD.java / VerificarDatos.view / Registrar.java / Validacion.view / RegistroCompleto.view | `dispensacion/registrar-comprobante` · `/dispensacion/comprobantes/{id}/registrar` | tblComprobanteDispensacion, tblDispensacion, tblRegistroProducto (descuenta el stock, RN-07) |
| **CUS-11** Actualizar Comprobante de Dispensación | Farmacéutico | 3.5.11 | 4.3.1.5 | `actualizarCompView` | `actualizarComprobante(datos, motivo)` | `ServicioActualizarComprobante.validarComprobanteYPermisos()` | ActualizarComprobante.java / Filtros.java / Editar.java / Guardar.java / Validacion.view / DatosActualizados.view | `dispensacion/actualizar-comprobante` · `/dispensacion/comprobantes/{id}/actualizar` | tblComprobanteDispensacion, tblDetalleDispensacion |
| **CUS-12** Reporte Comprobante de Pago | Caja | 3.5.12 | 4.3.1.7 | `ReporteCompPagoView` | `generarReporte(filtros)` | `ServicioReporteComprobantePago.validarYConsolidarReporte()` | ReporteComprobanteP.java / DefinirDatos.java / Generar.java / Validacion.view / ReportePresentado.view | `caja/reporte` · `GET /caja/reporte` (y `.csv`) | tblComprobantePago |
| **CUS-13** Consultar Comprobante de Dispensación | Farmacéutico · Paciente | 3.5.13 | 4.3.1.2 | `ConsultarCompDispensacionView` | `AdministradorController.consultarComprobante(criterios)` · `UsuarioController.consultarComprobante()` | `ServicioConsultaComprobante.validarExistenciaYPermisos()` | ConsultarComprobanteD.java / Filtros.java / Buscar.java / Validacion.view / ComprobanteDispensacion.view | `dispensacion/consultar-comprobante` · `/dispensacion/comprobantes`; `paciente/comprobantes` · `/paciente/dispensacion/{id}` | tblComprobanteDispensacion, tblPacientes |
| **CUS-14** Consultar Receta Médica | Farmacéutico | 3.5.14 | 4.3.1.4 | `ConsultarRecetaView` | `consultarReceta(codigo)` | `ServicioConsultaReceta.validarYBuscarReceta()` | ConsultarReceta.java / Filtros.java / Consultar.java / Validacion.view / Receta.view | `dispensacion/consultar-receta` · `GET /dispensacion/recetas` | tblRecetaMedica, tblDetalleReceta, tblMedicoEspecialista, tblPacientes |
| **CUS-15** Consultar Comprobante de Pago | Caja · Paciente | 3.5.15 | 4.3.1.6 | `ConsultarCompPagoView` | `AdministradorController.consultarComprobantePago()` · `UsuarioController.consultarComprobantePago()` | `ServicioConsultaComprobantePago.verificarReferenciaYPermiso()` | ConsultarComprobanteP.java / Filtros.java / Buscar.java / Validacion.view / ComprobanteP.view | `caja/consultar-pago` · `/caja/comprobantes`; `/paciente/pago/{id}` | tblComprobantePago |
| **CUS-16** Registrar Comprobante de Pago | Caja | 3.5.16 | 4.3.1.8 | `registrarCompPagoView` | `registrarComprobantePago(datos)` | `ServicioRegistrarComprobantePago.validarYRegistrarPago()` | RegistrarComprobanteP.java / RegistrarPago.java / Validacion.view / RegistroCompleto.view | `caja/registrar-pago` · `/caja/pagar/{atencion}` | tblComprobantePago, tblDispensacion |
| **CUS-17** Consultar Estado de Medicamentos Faltantes | Farmacéutico (también lo ven los jefes) | 3.5.17 | 4.3.1.9 | `consulEstadoMedicView` | `consultarEstadoMedicamento(criterios)` | `ServicioConsultaMedicamentoFaltante.validarYRecuperarExistencias()` | ConsultarEstadoMedicamentos.java / Filtros.java / ConsultarEstado.java / Validacion.view / InformacionMedicamento.view | `dispensacion/consultar-faltantes` · `GET /dispensacion/faltantes` | tblRegistroProducto, tblDetalleReceta |

## Módulo de Seguridad

| CUS | Actor | Esp. | Actividades | Secuencia: View | Mensaje 1.1 (Controller) | Mensaje 1.1.1 (Servicio) | Componentes 4.6 | Plantilla · URL | Tablas |
|---|---|---|---|---|---|---|---|---|---|
| **CUS-18** Iniciar Sesión | Todos | 3.5.18 | 4.4.1.1 | `IniciarSesionView` | `UsuarioController.iniciarSesion()` | `ServicioUsuario.validarCredencialesYRol()` | LoginView.html / Login.java | `login` · `/login` | tblUsuario, tblRol |
| **CUS-19** Registrar Usuario | Administrador | 3.5.19 | 4.4.1.2 | `regUsuarioView` | `registrarUsuario(Usuario usu)` | `ServicioUsuario.validarRegistro()` | LoginView.html / RegistrarUsuario.java / ConfirmacionDatos.java / UsuarioCreadoView.html | `admin/registrar-usuario` · `/admin/usuarios/nuevo` | tblUsuario, tblRol |
| **CUS-20** Actualizar Usuario | Administrador | 3.5.20 | 4.4.1.3 | `actualizarUsuarioView` | `actualizarUsuario(Usuario usu)` | `ServicioUsuario.validarDatosYDuplicidad()` | Login.java / ModuloDatos.java / ActualizarDatos.java / ConfirmacionDatos.java / ConfirmacionView.html | `admin/actualizar-usuario` · `/admin/usuarios/{id}/editar` | tblUsuario, tblRol |
| **CUS-21** Recuperar Contraseña | Todos | 3.5.21 | 4.4.1.4 | `recuperarPassView` | `solicitarCodigo(correo)` (1.1) y `validarYRestablecer(codigo, nuevoPass)` (3.1) | `ServicioUsuario.validarCorreoYProcesar()` (1.1.1) y `validarCodigoRestablecer()` (3.1.1) | LoginView.html / RecuperarContraseña.java / ConfirmacionIdentidad.java / InformacioninsuficienteView.html / RecuperadoexitosoView.html | `cuenta/recuperar` y `cuenta/restablecer` · `/recuperar` | tblUsuario, tblRecuperacionClave |
| **CUS-22** Cambiar Contraseña | Todos | 3.5.22 | 4.4.1.5 | `cambiarPasswView` | `solicitarCambioPass(actual, nueva)` | `ServicioUsuario.validarRequisitosPass()` | Login.java / ModuloDatos.java / CambiarContraseña.java / Confirmacion.java / ConfirmacionView.html | `cuenta/clave` · `/cuenta/clave` | tblUsuario |
| **CUS-23** Cerrar Sesión | Todos | 3.5.23 | 4.4.1.6 | `CerrarSesionView` | `cerrarSesion()` | `ServicioUsuario.validarYTerminarSesion()` | ModuloDatos.java / CerrarSesion.java / Confirmacion.java / ConfirmacionView.html | `salir` · `GET/POST /salir` | tblUsuario |

Después de CUS-18, `UsuarioController.resultadoAccesoSegunRol()` (`GET /`) muestra el menú y el panel de cada rol, como indica el flujo básico de la especificación 3.5.18.

## Reglas de negocio y dónde se validan

| Regla | Validación |
|---|---|
| RN-01: no hay informe de compra sin documento de costo y presupuesto aprobado | `ServicioGuardarInformeCompra.verificarYAlmacenar()` |
| RN-02: al aprobar el informe, los productos ingresan al stock | `ServicioEditarInformeCompra.aprobarInforme()` |
| RN-03: un documento observado exige el motivo de la observación | `ServicioEnviarDocumentoCyP.registrarRevision()` |
| RN-04: no se dispensa sin receta validada | `ServicioGenerarComprobante.validarRecetaYStock()` |
| RN-05: no se emite el comprobante si el stock es insuficiente | `ServicioGenerarComprobante.validarRecetaYStock()` |
| RN-06: el paciente no asegurado paga en Caja antes de la entrega | `ServicioComprobanteDispensacion.validarComprobante()` |
| RN-07: la entrega registrada descuenta el stock | `ServicioComprobanteDispensacion.validarComprobante()` |

Las pruebas automáticas (`src/test`) recorren estos flujos por CUS: `FlujoCompraTest` (CUS-01 a CUS-08), `FlujoDispensacionTest` (CUS-09 a CUS-17) y `SeguridadYVistasTest` (CUS-18 a CUS-23, acceso por rol y renderizado de todas las vistas).

## Componentes View en las pantallas

Cada componente del paquete View de los diagramas 4.6 está marcado en el HTML (`src/main/resources/templates/`) con el atributo `data-componente="<nombre>"`, así que se encuentra en el código buscando su nombre. Cuando el elemento está en una plantilla que comparten varios CUS, lleva además `data-cus` con los casos de uso a los que corresponde. Los dos atributos no se ven en pantalla.

| CUS | Componente (4.6) | Archivo | Elemento en pantalla |
|---|---|---|---|
| CUS-01 | ConsultarInforme.java | `compras/consultar-informe.html` | contenedor principal de la pantalla |
| CUS-01 | Filtrar.java | `compras/consultar-informe.html` | formulario de filtros (n.º de informe o proveedor, estado, fechas) |
| CUS-01 | Buscar.java | `compras/consultar-informe.html` | botón Buscar |
| CUS-01 | Validacion.view | `compras/consultar-informe.html` y `fragments/layout.html` | fila «No se encontraron informes…» y mensaje de error |
| CUS-01 | InformeCompra.view | `compras/consultar-informe.html` y `compras/informe.html` | tabla de resultados y detalle del informe |
| CUS-02 | Editar.java | `compras/editar-informe.html` | contenedor principal de la pantalla de edición |
| CUS-02 | Filtrar.java | `compras/consultar-informe.html` | formulario de filtros con el que se ubica el informe (`data-cus`) |
| CUS-02 | Guardar.java | `compras/editar-informe.html` | botón Guardar cambios |
| CUS-02 | Validacion.view | `compras/editar-informe.html` y `fragments/layout.html` | mensajes de error de los campos y mensaje de error |
| CUS-02 | InformeCompra.view | `compras/informe.html` | detalle del informe actualizado (`data-cus`) |
| CUS-03 | GuardarInforme.java | `compras/guardar-informe.html` | contenedor principal de la pantalla |
| CUS-03 | CompletarDatos.java | `compras/guardar-informe.html` | campos del informe (n.º, proveedor, fecha, documento, orden, observaciones) |
| CUS-03 | Guardar.java | `compras/guardar-informe.html` | botón Guardar informe |
| CUS-03 | VerificarDatos.java | `compras/guardar-informe.html` | botón Guardar informe (envía los datos a verificar) |
| CUS-03 | Validacion.view | `compras/guardar-informe.html` y `fragments/layout.html` | aviso RN-01, mensajes de error de los campos y mensaje de error |
| CUS-03 | InformeCompra.view | `compras/informe.html` | detalle del informe guardado (`data-cus`) |
| CUS-04 | ConsultarDocumento.java | `compras/consultar-documento.html` | contenedor principal de la pantalla |
| CUS-04 | Filtrar.java | `compras/consultar-documento.html` | formulario de filtros (n.º o área, estado, fechas) |
| CUS-04 | Consultar.java | `compras/consultar-documento.html` | botón Consultar |
| CUS-04 | Validacion.view | `compras/consultar-documento.html` y `fragments/layout.html` | fila «No hay coincidencias…» y mensaje de error |
| CUS-04 | DocumentoCyP | `compras/consultar-documento.html` y `compras/documento.html` | tabla de resultados y detalle del documento |
| CUS-05 | GuardarDocumento.java | `compras/guardar-documento.html` | contenedor principal de la pantalla |
| CUS-05 | CompletarDatos.java | `compras/guardar-documento.html` | campos del documento (área, fecha, observaciones) |
| CUS-05 | Guardar.java | `compras/guardar-documento.html` | botón Guardar |
| CUS-05 | Validacion.view | `compras/guardar-documento.html` y `fragments/layout.html` | mensajes de error de los campos y mensaje de error |
| CUS-05 | DocumentoRegistrado.view | `compras/documento.html` | ficha con los datos del documento registrado (`data-cus`) |
| CUS-06 | Editar.java | `compras/editar-documento.html` | contenedor principal de la pantalla de edición |
| CUS-06 | Filtrar.java | `compras/consultar-documento.html` | formulario de filtros con el que se ubica el documento (`data-cus`) |
| CUS-06 | Actualizar.java | `compras/editar-documento.html` | botón Actualizar |
| CUS-06 | Validacion.view | `compras/editar-documento.html` y `fragments/layout.html` | mensaje de error del campo y mensaje de error |
| CUS-06 | DocumentoActualizado | `compras/documento.html` | dato «Última modificación» del documento (`data-cus`) |
| CUS-07 | EliminarDocumento.java | `compras/eliminar-documento.html` | contenedor principal de la pantalla |
| CUS-07 | Filtrar.java | `compras/consultar-documento.html` | formulario de filtros con el que se ubica el documento (`data-cus`) |
| CUS-07 | SeleccionarDocumento.java | `compras/eliminar-documento.html` | campo del documento seleccionado (código, área e importe) |
| CUS-07 | Eliminar.java | `compras/eliminar-documento.html` | botón Eliminar |
| CUS-07 | Advertencia.view | `compras/eliminar-documento.html` | aviso de eliminación lógica |
| CUS-07 | DocumentoEliminado.view | `compras/documento.html` | mensaje «Documento anulado» con el motivo (`data-cus`) |
| CUS-08 | ExportarDocumento.java | `compras/enviar-documento.html` | contenedor principal de la pantalla |
| CUS-08 | Destinatario.java | `compras/enviar-documento.html` | campo Destinatario |
| CUS-08 | Enviar.java | `compras/enviar-documento.html` | botón Enviar |
| CUS-08 | Validacion.view | `compras/enviar-documento.html` y `fragments/layout.html` | mensajes de error de los campos y mensaje de error |
| CUS-08 | DocumentoEnviado.view | `compras/documento.html` | dato «Enviado a» (destinatario y fecha de envío) (`data-cus`) |
| CUS-09 | GenerarComprobante.java | `dispensacion/generar-comprobante.html` | contenedor principal de la pantalla |
| CUS-09 | Filtros.java | `dispensacion/consultar-receta.html` | formulario de filtros con el que se ubica la receta (`data-cus`) |
| CUS-09 | SeleccionarReceta.java | `dispensacion/generar-comprobante.html` | campos de la receta seleccionada (n.º y paciente) |
| CUS-09 | Generar.java | `dispensacion/generar-comprobante.html` | botón Generar |
| CUS-09 | Validacion.view | `dispensacion/generar-comprobante.html` y `fragments/layout.html` | indicador de stock insuficiente o vencido y mensaje de error |
| CUS-09 | ComprobanteGenerado.view | `dispensacion/comprobante.html` | comprobante de dispensación generado (`data-cus`) |
| CUS-10 | RegistrarComprobanteD.java | `dispensacion/registrar-comprobante.html` | contenedor principal de la pantalla |
| CUS-10 | VerificarDatos.view | `dispensacion/registrar-comprobante.html` | datos del comprobante por verificar (n.º, receta, paciente, estado) |
| CUS-10 | Registrar.java | `dispensacion/registrar-comprobante.html` | botón Registrar |
| CUS-10 | Validacion.view | `dispensacion/registrar-comprobante.html` y `fragments/layout.html` | aviso de pago pendiente y mensaje de error |
| CUS-10 | RegistroCompleto.view | `dispensacion/comprobante.html` | estado del comprobante registrado (`data-cus`) |
| CUS-11 | ActualizarComprobante.java | `dispensacion/actualizar-comprobante.html` | contenedor principal de la pantalla |
| CUS-11 | Filtros.java | `dispensacion/consultar-comprobante.html` | formulario de filtros con el que se ubica el comprobante (`data-cus`) |
| CUS-11 | Editar.java | `dispensacion/comprobante.html` | botón Actualizar Comprobante del detalle (`data-cus`) |
| CUS-11 | Guardar.java | `dispensacion/actualizar-comprobante.html` | botón Guardar cambios |
| CUS-11 | Validacion.view | `dispensacion/actualizar-comprobante.html` y `fragments/layout.html` | aviso de pago ya registrado y mensaje de error |
| CUS-11 | DatosActualizados.view | `dispensacion/comprobante.html` | dato «Última corrección» del comprobante (`data-cus`) |
| CUS-12 | ReporteComprobanteP.java | `caja/reporte.html` | contenedor principal de la pantalla |
| CUS-12 | DefinirDatos.java | `caja/reporte.html` | campos de criterios (fechas, medio de pago, estado) |
| CUS-12 | Generar.java | `caja/reporte.html` | botón Generar reporte |
| CUS-12 | Validacion.view | `caja/reporte.html` y `fragments/layout.html` | mensaje «No se registraron pagos…» y mensaje de error |
| CUS-12 | ReportePresentado.view | `caja/reporte.html` | tabla del reporte |
| CUS-13 | ConsultarComprobanteD.java | `dispensacion/consultar-comprobante.html` y `paciente/comprobantes.html` | contenedor principal de la pantalla (farmacéutico y paciente) |
| CUS-13 | Filtros.java | `dispensacion/consultar-comprobante.html` y `paciente/comprobantes.html` | formulario de filtros |
| CUS-13 | Buscar.java | `dispensacion/consultar-comprobante.html` y `paciente/comprobantes.html` | botón Buscar |
| CUS-13 | Validacion.view | `dispensacion/consultar-comprobante.html`, `paciente/comprobantes.html` y `fragments/layout.html` | fila «No se encontraron comprobantes…» y mensaje de error |
| CUS-13 | ComprobanteDispensacion.view | `dispensacion/consultar-comprobante.html`, `paciente/comprobantes.html` y `dispensacion/comprobante.html` | tabla de resultados y detalle del comprobante |
| CUS-14 | ConsultarReceta.java | `dispensacion/consultar-receta.html` | contenedor principal de la pantalla |
| CUS-14 | Filtros.java | `dispensacion/consultar-receta.html` | formulario de filtros (código, paciente o DNI, estado) |
| CUS-14 | Consultar.java | `dispensacion/consultar-receta.html` | botón Consultar |
| CUS-14 | Validacion.view | `dispensacion/consultar-receta.html` y `fragments/layout.html` | fila «La receta no existe…» y mensaje de error |
| CUS-14 | Receta.view | `dispensacion/consultar-receta.html` y `dispensacion/receta.html` | tabla de resultados y detalle de la receta |
| CUS-15 | ConsultarComprobanteP.java | `caja/consultar-pago.html` y `paciente/comprobantes.html` | contenedor principal de la pantalla (Caja y paciente) |
| CUS-15 | Filtros.java | `caja/consultar-pago.html` y `paciente/comprobantes.html` | formulario de filtros |
| CUS-15 | Buscar.java | `caja/consultar-pago.html` y `paciente/comprobantes.html` | botón Buscar |
| CUS-15 | Validacion.view | `caja/consultar-pago.html`, `paciente/comprobantes.html` y `fragments/layout.html` | fila «No existe el comprobante buscado» y mensaje de error |
| CUS-15 | ComprobanteP.view | `caja/consultar-pago.html`, `paciente/comprobantes.html` y `caja/comprobante.html` | tabla de resultados y detalle del comprobante de pago |
| CUS-16 | RegistrarComprobanteP.java | `caja/registrar-pago.html` | contenedor principal de la pantalla |
| CUS-16 | RegistrarPago.java | `caja/registrar-pago.html` | formulario de pago (importe, medio de pago, referencia y botón Registrar pago) |
| CUS-16 | Validacion.view | `fragments/layout.html` | mensaje de error (la pantalla no tiene otro bloque de validación) |
| CUS-16 | RegistroCompleto.view | `caja/comprobante.html` | comprobante de pago emitido (`data-cus`) |
| CUS-17 | ConsultarEstadoMedicamentos.java | `dispensacion/consultar-faltantes.html` | contenedor principal de la pantalla |
| CUS-17 | Filtros.java | `dispensacion/consultar-faltantes.html` | formulario de filtros (medicamento, estado) |
| CUS-17 | ConsultarEstado.java | `dispensacion/consultar-faltantes.html` | botón Consultar estado |
| CUS-17 | Validacion.view | `dispensacion/consultar-faltantes.html` y `fragments/layout.html` | fila «No se identificó el producto…» y mensaje de error |
| CUS-17 | InformacionMedicamento.view | `dispensacion/consultar-faltantes.html` | tabla de existencias y situación |
| CUS-18 | LoginView.html | `login.html` | panel de inicio de sesión |
| CUS-18 | Login.java | `login.html` | botón Iniciar sesión |
| CUS-19 | LoginView.html | `login.html` | panel de inicio de sesión del Administrador (`data-cus`) |
| CUS-19 | RegistrarUsuario.java | `admin/registrar-usuario.html` | contenedor principal de la pantalla |
| CUS-19 | ConfirmacionDatos.java | `admin/registrar-usuario.html` | formulario de datos del usuario con el botón Registrar |
| CUS-19 | UsuarioCreadoView.html | `fragments/layout.html` | mensaje de éxito «Usuario … registrado» (`data-cus`) |
| CUS-20 | Login.java | `login.html` | botón Iniciar sesión (`data-cus`) |
| CUS-20 | ModuloDatos.java | `fragments/layout.html` | menú lateral (Administración › Usuarios) (`data-cus`) |
| CUS-20 | ActualizarDatos.java | `admin/actualizar-usuario.html` | campos de la cuenta (correo, rol, estado, nombres, teléfono) |
| CUS-20 | ConfirmacionDatos.java | `admin/actualizar-usuario.html` | botón Guardar cambios |
| CUS-20 | ConfirmacionView.html | `fragments/layout.html` | mensaje de éxito «La cuenta quedó actualizada…» (`data-cus`) |
| CUS-21 | LoginView.html | `login.html` | panel de inicio de sesión con el enlace «¿Olvidó su contraseña?» (`data-cus`) |
| CUS-21 | RecuperarContraseña.java | `cuenta/recuperar.html` y `cuenta/restablecer.html` | panel de recuperación (pasos 1 y 3) |
| CUS-21 | ConfirmacionIdentidad.java | `cuenta/restablecer.html` | campos de código de verificación y nueva contraseña |
| CUS-21 | InformacioninsuficienteView.html | `cuenta/recuperar.html` y `cuenta/restablecer.html` | mensaje de error (correo inválido, código incorrecto o vencido) |
| CUS-21 | RecuperadoexitosoView.html | `login.html` | mensaje de éxito «Contraseña restablecida…» (`data-cus`) |
| CUS-22 | Login.java | `login.html` | botón Iniciar sesión (`data-cus`) |
| CUS-22 | ModuloDatos.java | `fragments/layout.html` | menú lateral (Mi cuenta › Cambiar Contraseña) (`data-cus`) |
| CUS-22 | CambiarContraseña.java | `cuenta/clave.html` | contenedor principal de la pantalla |
| CUS-22 | Confirmacion.java | `cuenta/clave.html` | botón Guardar contraseña |
| CUS-22 | ConfirmacionView.html | `fragments/layout.html` | mensaje de éxito «La nueva contraseña quedó activa» (`data-cus`) |
| CUS-23 | ModuloDatos.java | `fragments/layout.html` | menú lateral (Mi cuenta › Cerrar Sesión) (`data-cus`) |
| CUS-23 | CerrarSesion.java | `salir.html` | contenedor principal de la pantalla Cerrar Sesión |
| CUS-23 | Confirmacion.java | `salir.html` | botón Cerrar sesión |
| CUS-23 | ConfirmacionView.html | `login.html` | mensaje «La sesión se cerró correctamente» (`data-cus`) |

## Correspondencia con el modelo de IBM RSA

Los nombres del código son los del modelo de IBM Rational Software Architect corregido (proyecto `HNAL`). Las inconsistencias que había entre el modelo, el informe y el código se corrigieron en el modelo y en el informe:

1. **Diagramas de componentes.** Las figuras 4.6.1 a 4.6.23 del informe salen ahora del modelo: antes 4.6.4 mostraba el diagrama de CUS-08 y 4.6.13 el de CUS-09. Los servicios del código llevan el nombre de su componente Model: `ServicioConsultarDocumentoCyP` (4.6.4), `ServicioConsultaComprobante` (4.6.13) y `ServicioActualizarComprobante` (4.6.11). La columna «Componentes 4.6» de las tablas anteriores lista los componentes del paquete View de cada diagrama.
2. **Errores de escritura** corregidos en el modelo y en las capturas de secuencia del informe: `ServicioGuardarDocumentoCyP`, `ServicioEnviarDocumentoCyP`, `validarComprobanteYPermisos()`, `estadoGuardado()`, `almacenarComprobante()`, `consultarExistenciasYActualizacion()`, `solicitarCambioYDatos()` y `mostrarResultadoCambio()`.
3. **Mayúsculas en algunos mensajes de la View** (por ejemplo `SolicitarCodigo(correo)` o `IngresarCriteriosBusqueda()`). Se dejaron como están en el modelo; en Java se usa camelCase: `solicitarCodigo`.
4. **Despliegue.** El Modelo de Diseño incluye el diagrama de despliegue (5.3). El sistema se empaqueta como `SistemaFarmaciaHNAL.war` para Apache Tomcat 10 con JDK 17. El mismo `.war` también se puede ejecutar solo con `java -jar`.
