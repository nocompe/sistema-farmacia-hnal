# Product

<!-- impeccable:product-schema 1 -->

## Platform

web

## Users

Seis roles internos de la farmacia del Hospital Nacional Arzobispo Loayza (HNAL):
- Jefe de Departamento de Compras
- Jefe de Departamento de Farmacia
- Farmacéutico
- Caja
- Paciente (consulta sus comprobantes)
- Administrador de Sistema

Además, el sistema es un trabajo universitario (UTP, Diseño y Arquitectura de Software). Su audiencia principal hoy es el **profesor y la clase en la sustentación**. Se mostrará tanto en proyector como en laptop.

## Product Purpose

Sistema web de gestión y dispensación de productos farmacéuticos. Cubre tres procesos:
- Compras: documentos de costo y presupuesto, e informes de compra.
- Dispensación y caja: recetas, comprobantes de dispensación, pagos, reporte y faltantes.
- Seguridad.

La exposición sale bien si cada pantalla se ve profesional y se nota a qué caso de uso del Word corresponde.

## Positioning

Cada pantalla es la implementación directa de un CUS del documento de arquitectura (CUS → especificación 3.5.x y su prototipo → diagramas de actividades, secuencia y componentes). Ver docs/TRAZABILIDAD.md.

## Operating Context

- Demo en vivo en clase, recorriendo el flujo por rol: receta, comprobante, pago y entrega; documento, aprobación, informe y stock.
- Los prototipos del Word (`proto/` del informe) son wireframes: fijan los campos y los botones de cada pantalla (`<Acción>` y `Cancelar`), no el estilo.

## Capabilities and Constraints

- Stack fijo: Spring Boot 3.5, Thymeleaf, Spring Security y PostgreSQL/H2. Las vistas se renderizan en el servidor, con CSS y JS propios y sin framework de frontend.
- 23 CUS. Los campos y botones de cada pantalla deben coincidir con su prototipo.
- La emisión de recetas no es un CUS. Las recetas llegan desde el consultorio, y el Administrador tiene una pantalla de apoyo solo para cargar recetas de prueba (decisión confirmada: se mantiene así).
- Datos de demostración en español; moneda en soles (S/).

## Brand Commitments

- Nombre: «Farmacia HNAL — Hospital Nacional Arzobispo Loayza».
- Idioma: español (Perú).
- Ninguna otra identidad visual es obligatoria.

## Evidence on Hand

Solo existen los datos de demostración que carga DatosIniciales. No hay logos oficiales del HNAL ni del MINSA, y no deben imitarse.

## Product Principles

1. Cada pantalla corresponde a un CUS y lo indica.
2. Primero la tarea: el usuario de cada rol ve lo suyo y cómo actuar.
3. Fidelidad al documento antes que funciones nuevas.
4. Legible tanto en proyector como en laptop.
