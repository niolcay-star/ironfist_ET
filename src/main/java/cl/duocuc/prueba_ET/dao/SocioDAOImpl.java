package cl.duocuc.prueba_ET.dao;

import cl.duocuc.prueba_ET.conexion.ConexionBD;
import cl.duocuc.prueba_ET.model.Socio;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SocioDAOImpl implements SocioDAO {

    @Override
    public List<Socio> obtenerTodos() throws PersistenciaException {
        String sql = "SELECT rut, nombre_completo, telefono FROM socio ORDER BY nombre_completo";
        List<Socio> lista = new ArrayList<>();
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(new Socio(
                        rs.getString("rut"),
                        rs.getString("nombre_completo"),
                        rs.getString("telefono")
                ));
            }
            return lista;
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible obtener la lista de socios.", e);
        }
    }

    @Override
    public void insertar(Socio socio) throws PersistenciaException {
        String sql = "INSERT INTO socio (rut, nombre_completo, telefono) VALUES (?, ?, ?)";
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, socio.getRut());
            ps.setString(2, socio.getNombreCompleto());
            ps.setString(3, socio.getTelefono());
            verificarFilas(ps.executeUpdate(), "registrar el socio");
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new PersistenciaException("Ya existe un socio registrado con el RUT " + socio.getRut() + ".");
        } catch (SQLException e) {
            throw new PersistenciaException("Error al registrar el socio.", e);
        }
    }

    @Override
    public void actualizar(Socio socio) throws PersistenciaException {
        String sql = "UPDATE socio SET nombre_completo = ?, telefono = ? WHERE rut = ?";
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, socio.getNombreCompleto());
            ps.setString(2, socio.getTelefono());
            ps.setString(3, socio.getRut());
            verificarFilas(ps.executeUpdate(), "actualizar el socio");
        } catch (SQLException e) {
            throw new PersistenciaException("Error al actualizar el socio.", e);
        }
    }

    @Override
    public void eliminar(String rut) throws PersistenciaException {
        String sql = "DELETE FROM socio WHERE rut = ?";
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, rut);
            verificarFilas(ps.executeUpdate(), "eliminar el socio");
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new PersistenciaException("No se puede eliminar el socio porque tiene planes asociados.");
        } catch (SQLException e) {
            throw new PersistenciaException("Error al eliminar el socio.", e);
        }
    }

    private void verificarFilas(int filas, String operacion) throws PersistenciaException {
        if (filas == 0) {
            throw new PersistenciaException("No se pudo " + operacion + ": ninguna fila fue afectada.");
        }
    }
}
