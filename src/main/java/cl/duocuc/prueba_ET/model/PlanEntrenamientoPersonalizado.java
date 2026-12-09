package cl.duocuc.prueba_ET.model;

import java.util.List;

public class PlanEntrenamientoPersonalizado extends PlanEntrenamiento {

    public static final String TIPO = "Plan Entrenamiento Personalizado";
    public static final List<String> ESPECIALIDADES_VALIDAS = List.of("Alto rendimiento", "Rehabilitación", "Nutrición deportiva");
    private static final double VALOR_BASE = 50000;
    private static final double VALOR_POR_SESION = 8500;

    private int sesionesMensuales;
    private String especialidad;

    public PlanEntrenamientoPersonalizado(String codigo, Socio socio, int duracionMeses, String objetivoPrincipal,
                                          EstadoPlan estado, int sesionesMensuales, String especialidad) {
        super(codigo, socio, duracionMeses, objetivoPrincipal, estado);
        setSesionesMensuales(sesionesMensuales);
        setEspecialidad(especialidad);
    }

    public int getSesionesMensuales() {
        return sesionesMensuales;
    }

    public void setSesionesMensuales(int sesionesMensuales) {
        if (sesionesMensuales < 4 || sesionesMensuales > 20) {
            throw new IllegalArgumentException("Las sesiones mensuales deben estar entre 4 y 20.");
        }
        this.sesionesMensuales = sesionesMensuales;
    }

    public String getEspecialidad() {
        return especialidad;
    }

    public void setEspecialidad(String especialidad) {
        if (especialidad == null || !ESPECIALIDADES_VALIDAS.contains(especialidad)) {
            throw new IllegalArgumentException("Especialidad inválida.");
        }
        this.especialidad = especialidad;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public String getDetalleEspecifico() {
        return "Sesiones/mes: " + sesionesMensuales + " | Especialidad: " + especialidad;
    }

    @Override
    public double calcularValorMensual() {
        return VALOR_BASE + (sesionesMensuales * VALOR_POR_SESION);
    }
}
