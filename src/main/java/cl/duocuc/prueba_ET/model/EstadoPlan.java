package cl.duocuc.prueba_ET.model;

public enum EstadoPlan {
    PENDIENTE_PAGO(1, "Pendiente de pago"),
    ACTIVO(2, "Activo"),
    SUSPENDIDO(3, "Suspendido"),
    FINALIZADO(4, "Finalizado");

    private final int id;
    private final String descripcion;

    EstadoPlan(int id, String descripcion) {
        this.id = id;
        this.descripcion = descripcion;
    }

    public int getId() {
        return id;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public static EstadoPlan fromId(int id) {
        for (EstadoPlan e : values()) {
            if (e.id == id) return e;
        }
        throw new IllegalArgumentException("Estado de plan inválido: " + id);
    }

    @Override
    public String toString() {
        return descripcion;
    }
}