package cl.duocuc.prueba_ET.repository;

import cl.duocuc.prueba_ET.dao.PersistenciaException;
import cl.duocuc.prueba_ET.dao.PlanEntrenamientoDAO;
import cl.duocuc.prueba_ET.model.EstadoPlan;
import cl.duocuc.prueba_ET.model.PlanClasesGrupales;
import cl.duocuc.prueba_ET.model.PlanEntrenamiento;
import cl.duocuc.prueba_ET.model.PlanSalaMaquinas;

import java.util.List;

public class PlanRepository {

    private static final int MAX_PLANES_POR_SOCIO = 3;
    private static final int CAP_SALA_MAQUINAS = 50;
    private static final int CAP_CLASES_GRUPALES = 30;
    private static final int CAP_PERSONALIZADO = 15;

    private final PlanEntrenamientoDAO dao;

    public PlanRepository(PlanEntrenamientoDAO dao) {
        this.dao = dao;
    }

    public List<PlanEntrenamiento> listar() throws PersistenciaException {
        return dao.obtenerTodos();
    }

    public void registrar(PlanEntrenamiento plan) throws PersistenciaException {
        if (dao.existeCodigo(plan.getCodigo())) {
            throw new PersistenciaException("El código " + plan.getCodigo() + " ya se encuentra registrado.");
        }
        validarReglas(plan, null);
        dao.insertar(plan);
    }

    public void actualizar(PlanEntrenamiento plan) throws PersistenciaException {
        validarReglas(plan, plan.getCodigo());
        dao.actualizar(plan);
    }

    public void eliminar(String codigo) throws PersistenciaException {
        dao.eliminar(codigo);
    }

    private void validarReglas(PlanEntrenamiento plan, String codigoExcluido) throws PersistenciaException {
        if (plan.getEstado() == EstadoPlan.FINALIZADO) {
            return;
        }
        if (dao.contarVigentesPorSocio(plan.getSocio().getRut(), codigoExcluido) >= MAX_PLANES_POR_SOCIO) {
            throw new PersistenciaException("El socio ya alcanzó el máximo de " + MAX_PLANES_POR_SOCIO + " planes vigentes.");
        }
        int capacidad = obtenerCapacidad(plan);
        if (dao.contarVigentesPorTipo(plan.getTipo(), codigoExcluido) >= capacidad) {
            throw new PersistenciaException("Se alcanzó la capacidad máxima (" + capacidad + " cupos) para " + plan.getTipo() + ".");
        }
    }

    private int obtenerCapacidad(PlanEntrenamiento plan) {
        if (plan instanceof PlanSalaMaquinas) return CAP_SALA_MAQUINAS;
        if (plan instanceof PlanClasesGrupales) return CAP_CLASES_GRUPALES;
        return CAP_PERSONALIZADO;
    }
}
