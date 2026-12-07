package cl.duoc.ironfit.model;

import java.util.List;

public abstract class PlanEntrenamiento implements IRenovable {

    public static final int DURACION_MIN = 1;
    public static final int DURACION_MAX = 12;
    public static final List<String> OBJETIVOS_VALIDOS = List.of("Acondicionamiento", "Hipertrofia", "Baja de peso");

    private String codigo;
    private Socio socio;
    private int duracionMeses;
    private String objetivoPrincipal;
    private EstadoPlan estado;

    protected PlanEntrenamiento(String codigo, Socio socio, int duracionMeses, String objetivoPrincipal, EstadoPlan estado) {
        setCodigo(codigo);
        setSocio(socio);
        setDuracionMeses(duracionMeses);
        setObjetivoPrincipal(objetivoPrincipal);
        setEstado(estado != null ? estado : EstadoPlan.PENDIENTE_PAGO);
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        if (codigo == null || !codigo.trim().matches("[A-Z]{3}\\d{4}")) {
            throw new IllegalArgumentException("El código debe tener 3 letras mayúsculas y 4 dígitos (ej: FIT1024).");
        }
        this.codigo = codigo.trim();
    }

    public Socio getSocio() {
        return socio;
    }

    public void setSocio(Socio socio) {
        if (socio == null) {
            throw new IllegalArgumentException("Debe asociar un socio válido al plan.");
        }
        this.socio = socio;
    }

    public int getDuracionMeses() {
        return duracionMeses;
    }

    public void setDuracionMeses(int duracionMeses) {
        if (duracionMeses < DURACION_MIN || duracionMeses > DURACION_MAX) {
            throw new IllegalArgumentException("La duración debe estar entre 1 y 12 meses.");
        }
        this.duracionMeses = duracionMeses;
    }

    public String getObjetivoPrincipal() {
        return objetivoPrincipal;
    }

    public void setObjetivoPrincipal(String objetivoPrincipal) {
        if (objetivoPrincipal == null || !OBJETIVOS_VALIDOS.contains(objetivoPrincipal)) {
            throw new IllegalArgumentException("Objetivo principal inválido.");
        }
        this.objetivoPrincipal = objetivoPrincipal;
    }

    public EstadoPlan getEstado() {
        return estado;
    }

    public void setEstado(EstadoPlan estado) {
        if (estado == null) {
            throw new IllegalArgumentException("El estado del plan es obligatorio.");
        }
        this.estado = estado;
    }

    @Override
    public double calcularMontoRenovacion() {
        double valorMensual = calcularValorMensual();
        if (duracionMeses >= 6) {
            return valorMensual * 0.90;
        }
        return valorMensual;
    }

    /**
     * SOBRECARGA de calcularMontoRenovacion(): misma operación con otra firma.
     * Aplica además un descuento promocional (0 a 50 %) sobre el monto normal.
     */
    public double calcularMontoRenovacion(double porcentajeDescuento) {
        if (porcentajeDescuento < 0 || porcentajeDescuento > 50) {
            throw new IllegalArgumentException("El descuento debe estar entre 0 y 50 %.");
        }
        return calcularMontoRenovacion() * (1 - porcentajeDescuento / 100.0);
    }

    public abstract String getTipo();

    public abstract String getDetalleEspecifico();

    public abstract double calcularValorMensual();
}
