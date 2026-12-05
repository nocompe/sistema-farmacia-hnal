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
| **CUS-17** Consultar Estado de Medicamentos Faltantes | Farmacéutico (también lo ven los jefes) | 3.5.17 | 4.3.1.9 | `consulEstadoMedicamentoView` | `consultarEstadoMedicamento(criterios)` | `ServicioConsultaMedicamentoFaltante.validarYRecuperarExistencias()` | ConsultarEstadoMedicamentos.java / Filtros.java / ConsultarEstado.java / Validacion.view / InformacionMedicamento.view | `dispensacion/consultar-faltantes` · `GET /dispensacion/faltantes` | tblRegistroProducto, tblDetalleReceta |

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

## Correspondencia con el modelo de IBM RSA

Los nombres del código son los del modelo de IBM Rational Software Architect corregido (proyecto `HNAL`). Las inconsistencias que había entre el modelo, el informe y el código se corrigieron en el modelo y en el informe:

1. **Diagramas de componentes.** Las figuras 4.6.1 a 4.6.23 del informe salen ahora del modelo: antes 4.6.4 mostraba el diagrama de CUS-08 y 4.6.13 el de CUS-09. Los servicios del código llevan el nombre de su componente Model: `ServicioConsultarDocumentoCyP` (4.6.4), `ServicioConsultaComprobante` (4.6.13) y `ServicioActualizarComprobante` (4.6.11). La columna «Componentes 4.6» de las tablas anteriores lista los componentes del paquete View de cada diagrama.
2. **Errores de escritura** corregidos en el modelo y en las capturas de secuencia del informe: `ServicioGuardarDocumentoCyP`, `ServicioEnviarDocumentoCyP`, `validarComprobanteYPermisos()`, `estadoGuardado()`, `almacenarComprobante()`, `consultarExistenciasYActualizacion()`, `solicitarCambioYDatos()` y `mostrarResultadoCambio()`.
3. **Mayúsculas en algunos mensajes de la View** (por ejemplo `SolicitarCodigo(correo)` o `IngresarCriteriosBusqueda()`). Se dejaron como están en el modelo; en Java se usa camelCase: `solicitarCodigo`.
4. **Despliegue.** El Modelo de Diseño incluye el diagrama de despliegue (5.3). El sistema se empaqueta como `SistemaFarmaciaHNAL.war` para Apache Tomcat 10 con JDK 17. El mismo `.war` también se puede ejecutar solo con `java -jar`.
