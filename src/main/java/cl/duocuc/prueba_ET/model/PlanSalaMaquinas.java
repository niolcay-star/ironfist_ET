package cl.duocuc.prueba_ET.model;

public class PlanSalaMaquinas extends PlanEntrenamiento {

    public static final String TIPO = "Plan Sala de Máquinas";
    private static final double VALOR_BASE = 25000;
    private static final double VALOR_POR_EVALUACION = 3500;

    private int zonasHabilitadas;
    private int evaluacionesFisicas;

    public PlanSalaMaquinas(String codigo, Socio socio, int duracionMeses, String objetivoPrincipal,
                            EstadoPlan estado, int zonasHabilitadas, int evaluacionesFisicas) {
        super(codigo, socio, duracionMeses, objetivoPrincipal, estado);
        setZonasHabilitadas(zonasHabilitadas);
        setEvaluacionesFisicas(evaluacionesFisicas);
    }

    public int getZonasHabilitadas() {
        return zonasHabilitadas;
    }

    public void setZonasHabilitadas(int zonasHabilitadas) {
        if (zonasHabilitadas < 1 || zonasHabilitadas > 4) {
            throw new IllegalArgumentException("Las zonas habilitadas deben estar entre 1 y 4.");
        }
        this.zonasHabilitadas = zonasHabilitadas;
    }

    public int getEvaluacionesFisicas() {
        return evaluacionesFisicas;
    }

    public void setEvaluacionesFisicas(int evaluacionesFisicas) {
        if (evaluacionesFisicas < 0 || evaluacionesFisicas > 4) {
            throw new IllegalArgumentException("Las evaluaciones físicas deben estar entre 0 y 4.");
        }
        this.evaluacionesFisicas = evaluacionesFisicas;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public String getDetalleEspecifico() {
        return "Zonas: " + zonasHabilitadas + " | Evaluaciones: " + evaluacionesFisicas;
    }

    @Override
    public double calcularValorMensual() {
        return VALOR_BASE + (evaluacionesFisicas * VALOR_POR_EVALUACION);
    }
}