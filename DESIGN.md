---
name: Farmacia HNAL
description: Sistema de gestión y dispensación de productos farmacéuticos del Hospital Nacional Arzobispo Loayza, leído como su zócalo de azulejos.
colors:
  cal: "#F2F3EF"
  cal-2: "#F7F7F4"
  blanco: "#FFFFFF"
  campo-fondo: "#FCFCFA"
  caoba: "#2A1C14"
  caoba-2: "#3A2A20"
  caoba-filete: "#4A3528"
  caoba-texto: "#E9DFD3"
  caoba-tenue: "#C9B8A6"
  texto: "#2A1C14"
  texto-2: "#5E4E42"
  filete: "#D9D6CC"
  filete-suave: "#E8E5DD"
  campo: "#BDB6A8"
  cobalto: "#1E3A8A"
  cobalto-700: "#172E6E"
  cobalto-100: "#E6ECF8"
  cobalto-50: "#F3F6FC"
  azulejo: "#DCE4F5"
  azulejo-borde: "#9DB0DA"
  ocre: "#C98A1B"
  ocre-texto: "#7F550B"
  ocre-100: "#FBF3E2"
  rojo: "#B42318"
  rojo-100: "#FBEAE8"
typography:
  titulo:
    fontFamily: "Public Sans, Segoe UI, system-ui, sans-serif"
    fontSize: "1.625rem"
    fontWeight: 800
    lineHeight: 1.2
    letterSpacing: "-0.01em"
  seccion:
    fontFamily: "Public Sans, Segoe UI, system-ui, sans-serif"
    fontSize: "1.1875rem"
    fontWeight: 700
    lineHeight: 1.2
  cuerpo:
    fontFamily: "Public Sans, Segoe UI, system-ui, sans-serif"
    fontSize: "0.9375rem"
    fontWeight: 400
    lineHeight: 1.5
  rotulo:
    fontFamily: "Public Sans, Segoe UI, system-ui, sans-serif"
    fontSize: "0.75rem"
    fontWeight: 700
    lineHeight: 1.3
    letterSpacing: "0.06em"
  codigo:
    fontFamily: "JetBrains Mono, ui-monospace, Consolas, monospace"
    fontSize: "0.75rem"
    fontWeight: 600
    lineHeight: 1
    letterSpacing: "0.02em"
rounded:
  ninguno: "0px"
spacing:
  junta: "3px"
  xs: "0.35rem"
  sm: "0.6rem"
  md: "1rem"
  lg: "1.25rem"
  panel-x: "1.625rem"
  xl: "1.75rem"
  contenido-x: "2rem"
components:
  button-primary:
    backgroundColor: "{colors.cobalto}"
    textColor: "{colors.blanco}"
    typography: "{typography.cuerpo}"
    rounded: "{rounded.ninguno}"
    padding: "0.5rem 1.15rem"
    height: "2.5rem"
  button-primary-hover:
    backgroundColor: "{colors.cobalto-700}"
    textColor: "{colors.blanco}"
  button-secondary:
    backgroundColor: "{colors.blanco}"
    textColor: "{colors.cobalto}"
    rounded: "{rounded.ninguno}"
    padding: "0.5rem 1.15rem"
    height: "2.5rem"
  button-secondary-hover:
    backgroundColor: "{colors.cobalto-100}"
    textColor: "{colors.cobalto-700}"
  button-danger:
    backgroundColor: "{colors.blanco}"
    textColor: "{colors.rojo}"
    rounded: "{rounded.ninguno}"
    padding: "0.5rem 1.15rem"
  button-danger-hover:
    backgroundColor: "{colors.rojo-100}"
  button-small:
    typography: "{typography.rotulo}"
    padding: "0.3rem 0.7rem"
    height: "2rem"
  input:
    backgroundColor: "{colors.campo-fondo}"
    textColor: "{colors.texto}"
    rounded: "{rounded.ninguno}"
    padding: "0.55rem 0.75rem"
    height: "2.5rem"
  input-readonly:
    backgroundColor: "{colors.cal}"
    textColor: "{colors.texto-2}"
  panel:
    backgroundColor: "{colors.blanco}"
    rounded: "{rounded.ninguno}"
    padding: "1.25rem 1.625rem"
  riel:
    backgroundColor: "{colors.caoba}"
    textColor: "{colors.caoba-texto}"
    width: "248px"
  riel-item-activo:
    backgroundColor: "{colors.cobalto}"
    textColor: "{colors.blanco}"
  loseta:
    backgroundColor: "{colors.blanco}"
    textColor: "{colors.cobalto}"
    typography: "{typography.codigo}"
    rounded: "{rounded.ninguno}"
    size: "28px"
  loseta-ajena:
    backgroundColor: "{colors.cal-2}"
    textColor: "{colors.texto-2}"
  loseta-actual:
    backgroundColor: "{colors.cobalto}"
    textColor: "{colors.blanco}"
  insignia-cus:
    backgroundColor: "{colors.blanco}"
    textColor: "{colors.cobalto}"
    typography: "{typography.codigo}"
    padding: "0.15rem 0.45rem"
  fila-seleccionada:
    backgroundColor: "{colors.cobalto-100}"
---

# Design System: Farmacia HNAL

## Overview

**Creative North Star: "El Zócalo del Loayza"**

El sistema se lee como el zócalo de azulejos del edificio del Hospital Loayza: veintitrés losetas, una por caso de uso (CUS) del documento de arquitectura, y la pantalla en curso es la loseta encendida. Todo lo demás es arquitectura de ese mismo edificio: el muro de cal como fondo, el riel de caoba de balcón como navegación, el cobalto vidriado del azulejo como color de acción y de selección, y el ocre como filete de foco. La interfaz no decora; señala dónde está el usuario dentro del documento (CUS, especificación 3.5.x, secuencia 4.5.x, componentes 4.6.x) y qué puede hacer.

La densidad es de herramienta de trabajo: paneles planos con filetes de 1px, tablas con cabeceras en versalitas espaciadas, formularios en grilla de dos columnas y un pie de acciones. La jerarquía se construye con peso y caja, no con tamaño: solo cuatro tamaños de texto. Las esquinas son siempre rectas, como el borde de una loseta.

Se rechaza explícitamente el panel clínico genérico blanco y azul con tarjetas redondeadas, sombras suaves y pastillas de colores pastel.

**Key Characteristics:**
- Zócalo de 23 losetas como mapa de trazabilidad navegable, presente en todas las pantallas y en el inicio de sesión.
- Riel lateral de caoba (248px) con grupos en ocre e ítems numerados por su CUS.
- Esquinas rectas en todo; un solo grosor de filete (1px).
- Cuatro tamaños de texto (12, 15, 19 y 26px); jerarquía por peso (400 a 800) y por versalitas.
- Estados con un vocabulario de marcador: lleno = hecho, medio = en curso, hueco = pendiente, tachado = anulado.
- Filas vivas: al volver a una lista, la fila del último registro abierto queda marcada.

## Colors

Una paleta de materiales del edificio: cal, caoba y azulejo cobalto, con ocre y rojo como acentos escasos y semánticos.

### Primary
- **Cobalto vidriado** (cobalto): la única voz de acción. Botón principal, ítem activo del riel, loseta actual, enlaces, códigos en tablas, cifras de la bandeja y el estado "hecho". Su variante profunda (cobalto-700) es el hover; cobalto-100 y cobalto-50 son el fondo de hover y de fila seleccionada.
- **Azulejo** (azulejo) y **Junta de azulejo** (azulejo-borde): el dibujo de aspa diagonal dentro de cada loseta, el fondo de selección de texto y el borde de las losetas del rol.

### Secondary
- **Ocre de filete** (ocre): anillo de foco de 2px en todo elemento enfocado, filete de la loseta actual, rótulos de grupo del riel y nombres de módulo del zócalo en el inicio de sesión, marcador de stock bajo o por vencer. Ocre-texto es su versión legible para texto de aviso; ocre-100 es el fondo del mensaje de aviso.

### Tertiary
- **Rojo de observación** (rojo): solo para observado, rechazado, anulado, agotado, vencido y acciones destructivas. Rojo-100 es su fondo de mensaje y hover.

### Neutral
- **Muro de cal** (cal): fondo de la aplicación y de campos de solo lectura.
- **Cal clara** (cal-2): cabeceras de tabla, pie del panel del prototipo, totales y losetas ajenas.
- **Blanco** (blanco): paneles, franja del zócalo, botones secundarios.
- **Caoba de balcón** (caoba): riel lateral y lado izquierdo del inicio de sesión; caoba-2 es el hover del riel, caoba-filete sus divisiones, caoba-texto y caoba-tenue su texto principal y secundario.
- **Tinta caoba** (texto) y **Tinta tenue** (texto-2): texto principal y secundario sobre cal o blanco.
- **Filete** (filete), **Filete suave** (filete-suave) y **Borde de campo** (campo): bordes de paneles, divisiones entre filas y contorno de campos de formulario.

### Named Rules
**The Un Solo Esmalte Rule.** El cobalto es el único color de acción y de selección. Ningún otro color se usa para botones primarios, ítems activos o enlaces.

**The Ocre Es Filete Rule.** El ocre marca foco, la loseta actual, rótulos de grupo del riel y el aviso de stock; nunca rellena superficies grandes ni botones.

**The Rojo Solo Observa Rule.** El rojo aparece solo en estados negativos (observado, rechazado, anulado, agotado, vencido), errores y acciones destructivas.

## Typography

**Display Font:** Public Sans (con Segoe UI, system-ui), autoalojada, pesos 400 a 800
**Body Font:** Public Sans
**Label/Mono Font:** JetBrains Mono (con ui-monospace, Consolas), autoalojada, pesos 500 a 700

**Character:** Una sans institucional y sobria para toda la interfaz, y una monoespaciada para lo que es código del documento: números de CUS, losetas, códigos de receta y números de comprobante.

### Hierarchy
- **Título** (800, 26px, 1.2, -0.01em): título del CUS en la cabecera del panel del prototipo, títulos de página y cifras de la bandeja de inicio (estas en 700, tabulares).
- **Sección** (700, 19px, 1.2): títulos de panel (h2) y total de documento.
- **Cuerpo** (400, 15px, 1.5): texto, celdas de tabla, ítems del riel, botones (en 700).
- **Rótulo** (700, 12px, 0.06em, versalitas): etiquetas de campo, cabeceras de tabla, términos de lista de datos. Los grupos del riel y los nombres de módulo del zócalo usan el mismo tamaño con 0.1 a 0.12em.
- **Código** (JetBrains Mono 600, 12px): losetas, insignias CUS, números del riel, códigos de bandeja; en tablas los códigos van en mono 600 a 15px y cobalto.

### Named Rules
**The Cuatro Tamaños Rule.** Solo existen 12, 15, 19 y 26px. La jerarquía se gana con peso, versalitas y color, no con un quinto tamaño.

**The Código Es Mono Rule.** Todo identificador que proviene del documento o de la base (CUS-xx, R2026-00001, número de comprobante) se escribe en JetBrains Mono; el texto corrido nunca.

## Layout

Estructura de dos columnas: riel de caoba fijo de 248px a la izquierda (pegajoso, alto de ventana) y columna de contenido. Arriba de la columna, la franja blanca del zócalo, pegajosa, con los tres módulos (Compras 01–08, Dispensación 09–17, Seguridad 18–23) y, a la derecha, la traza del CUS actual. El contenido tiene relleno de 1.75rem 2rem y un ancho máximo de 1280px.

Cada pantalla de CUS sigue el mismo orden: panel del prototipo (cabecera con título y código, campos en grilla de dos columnas, pie gris claro con la acción a la derecha) y debajo el panel de resultados con su tabla. El inicio no usa tarjetas: es una bandeja de filas (cifra, descripción, código CUS, acción).

Ritmo de espaciado: separación entre paneles de 1.25rem, relleno de panel 1.25rem por 1.625rem, gap de campos 1rem por 1.25rem, gap de acciones 0.6rem, junta entre losetas de 3px.

Responsivo: a 960px o menos el riel pasa arriba y su menú se vuelve una fila desplazable de ítems con borde; se ocultan los grupos y el perfil; el zócalo deja de ser pegajoso y cada módulo se envuelve; las grillas pasan a una columna; el inicio de sesión apila los dos lados. A 700px o menos los campos del prototipo van en una columna. Las tablas anchas se desplazan horizontalmente con un mínimo de 760px.

## Elevation & Depth

El sistema es plano. No hay sombras en ningún componente. La profundidad se expresa con tono (cal, cal clara, blanco) y con filetes de 1px; el único plano oscuro es la caoba del riel. El estado se señala con relleno de cobalto, fondo cobalto-50/100 y el anillo de foco ocre, nunca con elevación.

### Named Rules
**The Muro Plano Rule.** Ninguna superficie se levanta del muro. Si algo necesita destacar, cambia de tono o de borde, no gana sombra.

## Shapes

Esquinas rectas en todo (radio 0): paneles, botones, campos, losetas, insignias y marcadores de estado. Un solo grosor de filete, 1px, para bordes y divisiones; los marcadores de estado usan 1.5px. La forma recurrente es el cuadrado: la loseta de 28px con su aspa diagonal en azulejo, el número del riel en un cuadro de 26px, el marcador de estado de 10px y el logo, un cuadrado cobalto con cruz de cal y centro ocre.

**The Esquina De Loseta Rule.** Ningún elemento lleva border-radius. Un borde redondeado rompe el azulejo.

## Components

### Buttons
Sobrios y rectos; la acción del prototipo del Word siempre a la derecha del pie.
- **Shape:** esquina recta (0), alto mínimo de 2.5rem.
- **Primary:** fondo cobalto, texto blanco, Public Sans 700 a 15px, relleno 0.5rem 1.15rem. Es el botón `<Acción>` del prototipo.
- **Hover / Focus:** pasa a cobalto-700 en 0.15s; al presionar baja 1px; el foco es el anillo ocre de 2px.
- **Secundario:** blanco con contorno y texto cobalto; es siempre "Cancelar". Hover en cobalto-100.
- **Destructivo:** blanco con contorno y texto rojo; hover en rojo-100.
- **Pequeño:** alto de 2rem y texto de 12px para acciones dentro de tablas.
- **Deshabilitado:** fondo cal, texto gris, borde filete.

### Chips
- **Insignia CUS:** código en mono 600 a 12px, cobalto, con contorno cobalto de 1px sobre blanco, junto al título del CUS. El script la lee para encender la loseta correspondiente.
- **Estado:** texto de 12px con un marcador cuadrado de 10px a la izquierda. Lleno = hecho (cobalto), medio relleno = en curso (cobalto), hueco = pendiente (ocre-texto), relleno ocre = stock bajo o por vencer, lleno rojo = agotado o vencido, diagonal y texto tachado = anulado (rojo).
- **SIS:** contorno cobalto, sin marcador. Los rótulos neutros (tipo de seguro, precio) no llevan marcador.

### Cards / Containers
- **Corner Style:** recta (0).
- **Background:** blanco sobre el muro de cal.
- **Shadow Strategy:** ninguna (ver Elevation & Depth).
- **Border:** 1px filete.
- **Internal Padding:** 1.25rem por 1.625rem. El panel del prototipo lleva cabecera con filete inferior y un pie a sangre en cal clara.

### Inputs / Fields
- **Style:** fondo casi blanco, borde de 1px en tono campo, esquina recta, alto mínimo de 2.5rem; etiqueta encima en rótulo de versalitas.
- **Focus:** anillo ocre de 2px separado 1px, borde cobalto y fondo blanco.
- **Error / Disabled:** mensaje de error en rojo a 12px bajo el campo; solo lectura en fondo cal y texto tenue. El select usa un chevrón cobalto propio.

### Navigation
- **Riel:** caoba de 248px, marca arriba con logo, grupos en versalitas ocre, ítems a 15px en caoba-texto con su número de CUS en un cuadro mono de 26px. Hover en caoba-2; activo con fondo cobalto y el cuadro del número invertido a blanco. Perfil del usuario al pie.
- **Móvil:** el riel sube y el menú es una fila desplazable de ítems con borde caoba-filete.

### Zócalo de CUS (componente característico)
La franja del zócalo es el gesto que define el sistema. Cada loseta es un cuadrado de 28px con el número del CUS en mono y un aspa diagonal en azulejo. Las losetas del rol enlazan a su pantalla (hover en cobalto-100); las de otros roles quedan atenuadas en cal clara y gris; la actual se enciende en cobalto con filete ocre, con una transición de 0.35s tras la primera pintura. A la derecha, la traza escribe "CUS-xx · Especificación 3.5.x · Actividades · Secuencia 4.5.x · Componentes 4.6.x". En el inicio de sesión el mismo zócalo se apoya sobre la caoba, con la loseta 18 (Iniciar Sesión) encendida.

### Bandeja de trabajo
Lista de filas sobre blanco, divididas por filete suave: cifra tabular de 26px en cobalto (rojo si es alerta, ocre-texto si es aviso, gris si es cero), descripción, código CUS en mono con contorno y la acción. Hover en cobalto-50.

### Tablas y filas vivas
Cabeceras en versalitas sobre cal clara, filas divididas por filete suave, códigos en mono cobalto, números alineados a la derecha y tabulares. Hover en cobalto-50; la fila del último registro abierto queda en cobalto-100 con su código subrayado.

### Mensajes
Bloque recto con borde de 1px y un cuadrado de 10px como marcador: ok en cobalto-50, error en rojo-100, aviso en ocre-100, info en blanco con marcador cobalto.

## Do's and Don'ts

### Do:
- **Do** marcar cada pantalla con su insignia CUS junto al título, para que el zócalo encienda la loseta y escriba la traza.
- **Do** usar cobalto para la única acción principal y el contorno cobalto para "Cancelar", con la acción a la derecha del pie.
- **Do** mantener toda esquina en 0 y todo borde en 1px de filete.
- **Do** expresar los estados con el marcador cuadrado (lleno, medio, hueco, tachado) además del color.
- **Do** escribir los códigos (CUS, recetas, comprobantes) en JetBrains Mono y las cifras con números tabulares.
- **Do** usar el anillo de foco ocre de 2px en todo elemento interactivo.

### Don't:
- **Don't** usar tarjetas redondeadas, sombras suaves ni pastillas pastel: es el panel clínico genérico que este sistema rechaza.
- **Don't** agregar un quinto tamaño de texto; la jerarquía va por peso y versalitas.
- **Don't** usar el ocre como relleno de botones o superficies, ni el rojo fuera de estados negativos, errores y acciones destructivas.
- **Don't** convertir el inicio en una grilla de tarjetas KPI; es una bandeja de filas.
- **Don't** imitar logos oficiales del HNAL ni del MINSA.
