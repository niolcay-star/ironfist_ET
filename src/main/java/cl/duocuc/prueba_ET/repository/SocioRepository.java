package cl.duocuc.prueba_ET.repository;

import cl.duocuc.prueba_ET.dao.PersistenciaException;
import cl.duocuc.prueba_ET.dao.SocioDAO;
import cl.duocuc.prueba_ET.model.Socio;

import java.util.List;

public class SocioRepository {

    private final SocioDAO dao;

    public SocioRepository(SocioDAO dao) {
        this.dao = dao;
    }

    public List<Socio> listar() throws PersistenciaException {
        return dao.obtenerTodos();
    }

    public void registrar(Socio socio) throws PersistenciaException {
        dao.insertar(socio);
    }

    public void actualizar(Socio socio) throws PersistenciaException {
        dao.actualizar(socio);
    }

    public void eliminar(String rut) throws PersistenciaException {
        dao.eliminar(rut);
    }
}
