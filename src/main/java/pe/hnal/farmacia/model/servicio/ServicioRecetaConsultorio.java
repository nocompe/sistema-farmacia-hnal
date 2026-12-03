package pe.hnal.farmacia.model.servicio;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.hnal.farmacia.dto.LineaForm;
import pe.hnal.farmacia.dto.RecetaForm;
import pe.hnal.farmacia.model.MedicoEspecialista;
import pe.hnal.farmacia.model.Paciente;
import pe.hnal.farmacia.model.RegistroProducto;
import pe.hnal.farmacia.model.RecetaMedica;
import pe.hnal.farmacia.repository.MedicoRepository;
import pe.hnal.farmacia.repository.PacienteRepository;
import pe.hnal.farmacia.repository.RegistroProductoRepository;
import pe.hnal.farmacia.repository.RecetaMedicaRepository;

import java.time.LocalDate;
import java.util.List;

/**
 * Emisión de recetas. En el hospital las recetas provienen de los consultorios (actor externo al sistema);
 * este servicio permite al Administrador registrarlas para alimentar el módulo de dispensación.
 */
@Service
public class ServicioRecetaConsultorio {

    private final RecetaMedicaRepository recetas;
    private final PacienteRepository pacientes;
    private final MedicoRepository medicos;
    private final RegistroProductoRepository productos;

    public ServicioRecetaConsultorio(RecetaMedicaRepository recetas, PacienteRepository pacientes,
                              MedicoRepository medicos, RegistroProductoRepository productos) {
        this.recetas = recetas;
        this.pacientes = pacientes;
        this.medicos = medicos;
        this.productos = productos;
    }

    @Transactional(readOnly = true)
    public List<Paciente> pacientes() {
        return pacientes.findAll();
    }

    @Transactional(readOnly = true)
    public List<MedicoEspecialista> medicos() {
        return medicos.findAll();
    }

    @Transactional
    public RecetaMedica emitir(RecetaForm f) {
        List<LineaForm> lineas = f.getLineas().stream().filter(l -> l != null && !l.isVacia()).toList();
        if (lineas.isEmpty()) {
            throw new NegocioException("Agregue al menos un medicamento a la receta");
        }
        RecetaMedica r = new RecetaMedica();
        r.setCodigoReceta(Correlativo.siguiente("RM", recetas.count(), recetas::existsByCodigoRecetaIgnoreCase)
                .replace("RM-", "R"));
        r.setPaciente(pacientes.findById(f.getPacienteId()).orElseThrow(() -> new NegocioException("Paciente no válido")));
        r.setMedico(medicos.findById(f.getMedicoId()).orElseThrow(() -> new NegocioException("Médico no válido")));
        r.setFechaEmision(LocalDate.now());
        r.setDiagnostico(f.getDiagnostico().trim());
        r.setIndicaciones(f.getIndicaciones());
        for (LineaForm l : lineas) {
            if (l.getCantidad() == null || l.getCantidad() <= 0) {
                throw new NegocioException("Las cantidades deben ser mayores que cero");
            }
            RegistroProducto p = productos.findById(l.getProductoId()).orElseThrow(() -> new NegocioException("Producto no válido"));
            r.agregarDetalle(p, l.getCantidad(), l.getDosis());
        }
        return recetas.save(r);
    }
}
