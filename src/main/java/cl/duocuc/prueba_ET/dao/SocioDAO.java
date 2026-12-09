package cl.duocuc.prueba_ET.dao;

import cl.duocuc.prueba_ET.model.Socio;

import java.util.List;

public interface SocioDAO {
    List<Socio> obtenerTodos() throws PersistenciaException;
    void insertar(Socio socio) throws PersistenciaException;
    void actualizar(Socio socio) throws PersistenciaException;
    void eliminar(String rut) throws PersistenciaException;
}

