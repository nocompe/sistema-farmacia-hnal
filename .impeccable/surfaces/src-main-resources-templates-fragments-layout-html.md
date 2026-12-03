---
version: 1
slug: "src-main-resources-templates-fragments-layout-html"
primary_target: "src/main/resources/templates/fragments/layout.html"
related_targets: ["src/main/resources/static/css/app.css"]
---

# Superficie: aplicación completa del Sistema de Farmacia HNAL (todas las pantallas Thymeleaf)

Modo: Operate. Audiencia: los seis roles internos y, en la exposición, el profesor (proyector y laptop). Tarea: completar cada CUS con los campos y botones de su prototipo del Word.

**Decisión del usuario (2026-12-03):** se retiró el zócalo de 23 losetas, las insignias «CUS-NN», los números del menú y los códigos del inicio: "no sirven y estorban". No volver a mostrar números de CUS en pantalla. La trazabilidad queda en docs/TRAZABILIDAD.md y en la descripción de la especificación bajo cada título. Lo que sigue sobre el zócalo es histórico.
Restricciones: los campos, los botones `<Acción>`/`Cancelar`, las URLs y los nombres de controlador y servicio no cambian. Thymeleaf con CSS y JS propios.

## Direction contract

THESIS: El sistema se lee como el zócalo de azulejos del edificio del Loayza: 23 losetas, una por CUS, y la pantalla actual es la loseta encendida. Rechaza el panel clínico blanco y azul con tarjetas redondeadas y pills pastel.

OWN-WORLD: Muro de cal (#F2F3EF) como fondo. Riel lateral de caoba de balcón (#2A1C14) con texto cálido. Cobalto vidriado (#1E3A8A) para la acción, la selección y la loseta activa. Ocre (#C98A1B) solo como filete de foco y para los rótulos del riel. Rojo (#B42318) solo para observado o anulado. Esquinas rectas, filetes de 1px (#D9D6CC). Public Sans para la interfaz y JetBrains Mono para los códigos.

STORY: El usuario reconoce su rol y su módulo, ve en el zócalo qué CUS está ejecutando y dónde queda en el documento (esp./sec./comp.), completa el formulario del prototipo y lee los resultados en una tabla de estados inequívocos.

FIRST VIEWPORT: Riel de caoba de 248px a la izquierda: marca, grupos ocre y elementos con loseta numerada del CUS. Arriba del contenido, una franja blanca con el zócalo: tres grupos (Compras 01–08, Dispensación 09–17, Seguridad 18–23); las losetas del rol se ven, las ajenas quedan atenuadas, y la actual va en cobalto con filete ocre. A la derecha de la franja, la referencia «Especificación 3.5.x · Secuencia 4.5.x · Componentes 4.6.x». Debajo, el título del CUS (26px, 800) con su código y, más abajo, el panel del prototipo (campos en grilla y pie con «<Acción>» cobalto y «Cancelar» con contorno) y la tabla.

FORM: Zócalo del Loayza, candidata 7 de 7 en mi lista ordenada. seed:eecaaeaa07d39bd8. Aumentos: filas vivas (de split-flap); jerarquía por peso y caja, con cuatro tamaños (de rack); un solo grosor de filete (de plate); vocabulario de estados lleno, hueco y tachado (de rail). Gesto característico: el zócalo de CUS como mapa de trazabilidad navegable; cada loseta del rol enlaza a su pantalla.

FINISH: unreviewed and undocumented is unfinished; this build ends with the finish review, the verdict, DESIGN.md, and every shipping raster carrying its provenance
