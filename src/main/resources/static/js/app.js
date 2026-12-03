// Sistema de Farmacia HNAL — comportamiento de la interfaz
(function () {
  'use strict';

  // Resalta la opción del menú correspondiente a la página actual
  const ruta = location.pathname;
  let mejor = null;
  document.querySelectorAll('.menu a').forEach(a => {
    const href = a.getAttribute('href');
    const coincide = a.hasAttribute('data-exacto') ? ruta === href : (ruta === href || ruta.startsWith(href + '/'));
    if (coincide && (!mejor || href.length > mejor.getAttribute('href').length)) mejor = a;
  });
  if (mejor) {
    mejor.classList.add('activo');
    mejor.setAttribute('aria-current', 'page');
  }

  // Zócalo: enciende las losetas de los CUS que indica la pantalla (insignias .cus del contenido)
  // y escribe su trazabilidad: especificación, actividades, secuencia y componentes.
  const zocalo = document.querySelector('.zocalo');
  const contenido = document.getElementById('principal');
  if (zocalo && contenido) {
    const codigos = [...new Set([...contenido.querySelectorAll('.cus')]
      .map(el => (el.textContent.match(/CUS-(\d{2})/) || [])[1]).filter(Boolean))];
    const losetas = codigos.map(c => zocalo.querySelector('[data-cus="' + c + '"]')).filter(Boolean);
    const encender = () => losetas.forEach(l => {
      l.classList.add('actual');
      if (l.tagName === 'A') l.setAttribute('aria-current', 'page');
    });
    // Se enciende después de la primera pintura para que la transición marque la loseta
    requestAnimationFrame(() => requestAnimationFrame(encender));
    const traza = document.getElementById('traza');
    if (traza && losetas.length) {
      const l = losetas[0].dataset;
      const otros = codigos.length > 1 ? ' y CUS-' + codigos.slice(1).join(', CUS-') : '';
      traza.innerHTML = '<b>CUS-' + l.cus + '</b>' + otros + ' · Especificación ' + l.esp + ' · Actividades ' + l.act
        + ' · Secuencia ' + l.sec + ' · Componentes ' + l.comp;
    }
  }

  // Filas vivas: al volver a una lista, queda marcada la fila del último registro abierto
  try {
    if (/\/\d+(\/[a-z]+)?$/.test(ruta)) sessionStorage.setItem('ultimaFila', ruta.replace(/\/[a-z]+$/, ''));
    const ultima = sessionStorage.getItem('ultimaFila');
    if (ultima) {
      const enlace = document.querySelector('tbody a[href="' + ultima + '"]');
      if (enlace) enlace.closest('tr').classList.add('sel');
    }
  } catch (e) { /* sin sessionStorage: la lista funciona igual */ }

  // Confirmación antes de acciones que modifican estado (data-confirmar="mensaje")
  document.addEventListener('submit', e => {
    const msg = e.target.getAttribute('data-confirmar');
    if (msg && !confirm(msg)) e.preventDefault();
  });

  const soles = n => 'S/ ' + (isNaN(n) ? 0 : n).toLocaleString('es-PE', { minimumFractionDigits: 2, maximumFractionDigits: 2 });

  // Tablas de detalle con filas dinámicas (documento de costo y presupuesto, receta)
  document.querySelectorAll('[data-lineas]').forEach(tabla => {
    const cuerpo = tabla.querySelector('tbody');
    const plantilla = document.getElementById(tabla.dataset.lineas);
    const totalEl = document.querySelector(tabla.dataset.total || '#total');

    const renumerar = () => {
      cuerpo.querySelectorAll('tr').forEach((tr, i) => {
        tr.querySelectorAll('[data-campo]').forEach(el => { el.name = 'lineas[' + i + '].' + el.dataset.campo; });
      });
    };
    const recalcular = () => {
      let total = 0;
      cuerpo.querySelectorAll('tr').forEach(tr => {
        const cant = parseFloat(tr.querySelector('[data-campo=cantidad]')?.value) || 0;
        const costoEl = tr.querySelector('[data-campo=costoUnitario]');
        const sub = tr.querySelector('.subtotal');
        if (costoEl && sub) {
          const s = cant * (parseFloat(costoEl.value) || 0);
          sub.textContent = soles(s);
          total += s;
        }
      });
      if (totalEl) totalEl.textContent = soles(total);
    };

    document.querySelector('[data-agregar="' + tabla.id + '"]')?.addEventListener('click', () => {
      cuerpo.appendChild(plantilla.content.firstElementChild.cloneNode(true));
      renumerar();
      recalcular();
    });
    cuerpo.addEventListener('click', e => {
      if (e.target.closest('.quitar')) {
        if (cuerpo.querySelectorAll('tr').length > 1) e.target.closest('tr').remove();
        else e.target.closest('tr').querySelectorAll('input, select').forEach(el => { el.value = ''; });
        renumerar();
        recalcular();
      }
    });
    cuerpo.addEventListener('input', recalcular);
    cuerpo.addEventListener('change', e => {
      // Sugiere el precio unitario registrado del producto como costo de referencia
      const sel = e.target.closest('select[data-campo=productoId]');
      if (sel) {
        const costo = sel.closest('tr').querySelector('[data-campo=costoUnitario]');
        const precio = sel.selectedOptions[0]?.dataset.precio;
        if (costo && !costo.value && precio) costo.value = precio;
      }
      recalcular();
    });
    renumerar();
    recalcular();
  });

  // Registrar Comprobante de Pago: la referencia es obligatoria salvo en efectivo
  const metodo = document.getElementById('metodo');
  const ref = document.getElementById('referencia');
  if (metodo && ref) {
    const ajustar = () => {
      const efectivo = metodo.value === 'EFECTIVO';
      ref.required = !efectivo;
      ref.placeholder = efectivo ? 'No requerida en efectivo' : 'N.º de operación';
    };
    metodo.addEventListener('change', ajustar);
    ajustar();
  }

  // Autocompletar credenciales de demostración en el inicio de sesión
  document.querySelectorAll('[data-demo]').forEach(b => b.addEventListener('click', () => {
    document.getElementById('correo').value = b.dataset.demo;
    document.getElementById('contrasena').value = b.dataset.clave;
    document.getElementById('contrasena').focus();
  }));
})();
