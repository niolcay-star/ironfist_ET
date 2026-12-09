package cl.duocuc.prueba_ET.dao;

import cl.duocuc.prueba_ET.model.PlanEntrenamiento;

import java.util.List;

public interface PlanEntrenamientoDAO {

    List<PlanEntrenamiento> obtenerTodos() throws PersistenciaException;

    boolean existeCodigo(String codigo) throws PersistenciaException;
    int contarVigentesPorSocio(String rut, String codigoExcluido) throws PersistenciaException;
    int contarVigentesPorTipo(String tipo, String codigoExcluido) throws PersistenciaException;
    void insertar(PlanEntrenamiento plan) throws PersistenciaException;
    void actualizar(PlanEntrenamiento plan) throws PersistenciaException;
    void eliminar(String codigo) throws PersistenciaException;
}
