package cl.duocuc.prueba_ET.dao;

import cl.duoc.ironfit.model.*;
import cl.duocuc.prueba_ET.conexion.ConexionBD;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class PlanEntrenamientoDAOImpl implements PlanEntrenamientoDAO {

    private static final int TIPO_SALA_MAQUINAS = 1;
    private static final int TIPO_CLASES_GRUPALES = 2;
    private static final int TIPO_PERSONALIZADO = 3;
    private static final int ESTADO_FINALIZADO = 4;

    @Override
    public List<PlanEntrenamiento> obtenerTodos() throws PersistenciaException {
        String sql = """
                SELECT p.codigo, p.id_tipo, p.id_estado, p.duracion_meses, p.objetivo_principal,
                       s.rut, s.nombre_completo, s.telefono,
                       sm.zonas_habilitadas, sm.evaluaciones_fisicas,
                       cg.clases_semanales, cg.disciplina,
                       pp.sesiones_mensuales, pp.especialidad
                FROM plan_entrenamiento p
                INNER JOIN socio s ON p.rut_socio = s.rut
                LEFT JOIN plan_sala_maquinas sm ON sm.codigo = p.codigo
                LEFT JOIN plan_clases_grupales cg ON cg.codigo = p.codigo
                LEFT JOIN plan_personalizado pp ON pp.codigo = p.codigo
                ORDER BY p.codigo
                """;
        List<PlanEntrenamiento> lista = new ArrayList<>();
        // Mapa para reutilizar la MISMA instancia de Socio entre sus planes
        Map<String, Socio> socios = new LinkedHashMap<>();

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                String rut = rs.getString("rut");
                Socio socio = socios.get(rut);
                if (socio == null) {
                    socio = new Socio(rut, rs.getString("nombre_completo"), rs.getString("telefono"));
                    socios.put(rut, socio);
                }
                String codigo = rs.getString("codigo");
                int idTipo = rs.getInt("id_tipo");
                EstadoPlan estado = EstadoPlan.fromId(rs.getInt("id_estado"));
                int duracion = rs.getInt("duracion_meses");
                String objetivo = rs.getString("objetivo_principal");

                PlanEntrenamiento plan;
                if (idTipo == TIPO_SALA_MAQUINAS) {
                    plan = new PlanSalaMaquinas(codigo, socio, duracion, objetivo, estado,
                            rs.getInt("zonas_habilitadas"), rs.getInt("evaluaciones_fisicas"));
                } else if (idTipo == TIPO_CLASES_GRUPALES) {
                    plan = new PlanClasesGrupales(codigo, socio, duracion, objetivo, estado,
                            rs.getInt("clases_semanales"), rs.getString("disciplina"));
                } else {
                    plan = new PlanEntrenamientoPersonalizado(codigo, socio, duracion, objetivo, estado,
                            rs.getInt("sesiones_mensuales"), rs.getString("especialidad"));
                }
                socio.agregarPlan(plan);
                lista.add(plan);
            }
            return lista;
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible obtener los planes desde la base de datos.", e);
        }
    }

    @Override
    public boolean existeCodigo(String codigo) throws PersistenciaException {
        String sql = "SELECT 1 FROM plan_entrenamiento WHERE codigo = ?";
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible verificar el código del plan.", e);
        }
    }

    @Override
    public int contarVigentesPorSocio(String rut, String codigoExcluido) throws PersistenciaException {
        String sql = "SELECT COUNT(*) FROM plan_entrenamiento WHERE rut_socio = ? AND id_estado <> ? AND codigo <> ?";
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, rut);
            ps.setInt(2, ESTADO_FINALIZADO);
            ps.setString(3, codigoExcluido == null ? "" : codigoExcluido);
            return leerConteo(ps);
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible contar los planes del socio.", e);
        }
    }

    @Override
    public int contarVigentesPorTipo(String tipo, String codigoExcluido) throws PersistenciaException {
        String sql = """
                SELECT COUNT(*) FROM plan_entrenamiento p
                INNER JOIN tipo_plan t ON t.id_tipo = p.id_tipo
                WHERE t.descripcion = ? AND p.id_estado <> ? AND p.codigo <> ?
                """;
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, tipo);
            ps.setInt(2, ESTADO_FINALIZADO);
            ps.setString(3, codigoExcluido == null ? "" : codigoExcluido);
            return leerConteo(ps);
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible contar los planes del tipo.", e);
        }
    }

    @Override
    public void insertar(PlanEntrenamiento plan) throws PersistenciaException {
        String sqlBase = """
                INSERT INTO plan_entrenamiento
                (codigo, rut_socio, id_tipo, id_estado, duracion_meses, objetivo_principal)
                VALUES (?, ?, ?, ?, ?, ?)
                """;
        try (Connection conn = ConexionBD.getConnection()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement ps = conn.prepareStatement(sqlBase)) {
                    ps.setString(1, plan.getCodigo());
                    ps.setString(2, plan.getSocio().getRut());
                    ps.setInt(3, obtenerIdTipo(plan));
                    ps.setInt(4, plan.getEstado().getId());
                    ps.setInt(5, plan.getDuracionMeses());
                    ps.setString(6, plan.getObjetivoPrincipal());
                    verificarFilas(ps.executeUpdate(), "registrar el plan");
                }
                insertarSubtipo(conn, plan);
                conn.commit();
            } catch (SQLException | PersistenciaException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al registrar el plan en la base de datos.", e);
        }
    }

    @Override
    public void actualizar(PlanEntrenamiento plan) throws PersistenciaException {
        String sqlBase = """
                UPDATE plan_entrenamiento
                SET rut_socio = ?, id_estado = ?, duracion_meses = ?, objetivo_principal = ?
                WHERE codigo = ?
                """;
        try (Connection conn = ConexionBD.getConnection()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement ps = conn.prepareStatement(sqlBase)) {
                    ps.setString(1, plan.getSocio().getRut());
                    ps.setInt(2, plan.getEstado().getId());
                    ps.setInt(3, plan.getDuracionMeses());
                    ps.setString(4, plan.getObjetivoPrincipal());
                    ps.setString(5, plan.getCodigo());
                    verificarFilas(ps.executeUpdate(), "actualizar el plan");
                }
                actualizarSubtipo(conn, plan);
                conn.commit();
            } catch (SQLException | PersistenciaException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al actualizar el plan en la base de datos.", e);
        }
    }

    @Override
    public void eliminar(String codigo) throws PersistenciaException {
        // Las tablas de subtipo se borran solas por ON DELETE CASCADE
        String sql = "DELETE FROM plan_entrenamiento WHERE codigo = ?";
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, codigo);
            verificarFilas(ps.executeUpdate(), "eliminar el plan");
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible eliminar el plan.", e);
        }
    }

    // ---------- métodos auxiliares ----------

    private void insertarSubtipo(Connection conn, PlanEntrenamiento plan) throws SQLException, PersistenciaException {
        if (plan instanceof PlanSalaMaquinas sala) {
            ejecutar(conn, "INSERT INTO plan_sala_maquinas (codigo, zonas_habilitadas, evaluaciones_fisicas) VALUES (?, ?, ?)",
                    plan.getCodigo(), sala.getZonasHabilitadas(), sala.getEvaluacionesFisicas());
        } else if (plan instanceof PlanClasesGrupales grup) {
            ejecutar(conn, "INSERT INTO plan_clases_grupales (codigo, clases_semanales, disciplina) VALUES (?, ?, ?)",
                    plan.getCodigo(), grup.getClasesSemanales(), grup.getDisciplina());
        } else if (plan instanceof PlanEntrenamientoPersonalizado pers) {
            ejecutar(conn, "INSERT INTO plan_personalizado (codigo, sesiones_mensuales, especialidad) VALUES (?, ?, ?)",
                    plan.getCodigo(), pers.getSesionesMensuales(), pers.getEspecialidad());
        }
    }

    private void actualizarSubtipo(Connection conn, PlanEntrenamiento plan) throws SQLException, PersistenciaException {
        if (plan instanceof PlanSalaMaquinas sala) {
            ejecutar(conn, "UPDATE plan_sala_maquinas SET zonas_habilitadas = ?, evaluaciones_fisicas = ? WHERE codigo = ?",
                    sala.getZonasHabilitadas(), sala.getEvaluacionesFisicas(), plan.getCodigo());
        } else if (plan instanceof PlanClasesGrupales grup) {
            ejecutar(conn, "UPDATE plan_clases_grupales SET clases_semanales = ?, disciplina = ? WHERE codigo = ?",
                    grup.getClasesSemanales(), grup.getDisciplina(), plan.getCodigo());
        } else if (plan instanceof PlanEntrenamientoPersonalizado pers) {
            ejecutar(conn, "UPDATE plan_personalizado SET sesiones_mensuales = ?, especialidad = ? WHERE codigo = ?",
                    pers.getSesionesMensuales(), pers.getEspecialidad(), plan.getCodigo());
        }
    }

    /** Ejecuta una sentencia parametrizada (3 parámetros) y verifica las filas afectadas. */
    private void ejecutar(Connection conn, String sql, Object p1, Object p2, Object p3)
            throws SQLException, PersistenciaException {
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setObject(1, p1);
            ps.setObject(2, p2);
            ps.setObject(3, p3);
            verificarFilas(ps.executeUpdate(), "guardar los datos específicos del plan");
        }
    }

    private int leerConteo(PreparedStatement ps) throws SQLException {
        try (ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    private void verificarFilas(int filas, String operacion) throws PersistenciaException {
        if (filas == 0) {
            throw new PersistenciaException("No se pudo " + operacion + ": ninguna fila fue afectada.");
        }
    }

    private int obtenerIdTipo(PlanEntrenamiento plan) {
        if (plan instanceof PlanSalaMaquinas) return TIPO_SALA_MAQUINAS;
        if (plan instanceof PlanClasesGrupales) return TIPO_CLASES_GRUPALES;
        return TIPO_PERSONALIZADO;
    }
}
