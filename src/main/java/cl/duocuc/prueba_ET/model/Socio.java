package cl.duoc.ironfit.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

public class Socio {

    private String rut;
    private String nombreCompleto;
    private String telefono;
    // Colección tipada: planes del socio (colaboración entre objetos Socio <-> Plan)
    private final List<PlanEntrenamiento> planes = new ArrayList<>();

    public Socio(String rut, String nombreCompleto, String telefono) {
        setRut(rut);
        setNombreCompleto(nombreCompleto);
        setTelefono(telefono);
    }

    public String getRut() {
        return rut;
    }

    public void setRut(String rut) {
        if (rut == null || !validarRutChileno(rut)) {
            throw new IllegalArgumentException("El RUT ingresado no es válido (ej: 18.452.310-4 o 19874120-K).");
        }
        this.rut = formatearRut(rut);
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public void setNombreCompleto(String nombreCompleto) {
        if (nombreCompleto == null || nombreCompleto.isBlank()) {
            throw new IllegalArgumentException("El nombre completo del socio es obligatorio.");
        }
        this.nombreCompleto = nombreCompleto.trim();
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        if (telefono == null || !telefono.trim().matches("\\d{9}")) {
            throw new IllegalArgumentException("El teléfono debe tener exactamente 9 dígitos numéricos.");
        }
        this.telefono = telefono.trim();
    }

    public List<PlanEntrenamiento> getPlanes() {
        return Collections.unmodifiableList(planes);
    }

    public void agregarPlan(PlanEntrenamiento plan) {
        if (plan != null) {
            planes.add(plan);
        }
    }

    /** Elimina un plan usando un Iterator (operación de la API de colecciones). */
    public boolean quitarPlan(String codigo) {
        Iterator<PlanEntrenamiento> it = planes.iterator();
        while (it.hasNext()) {
            if (it.next().getCodigo().equals(codigo)) {
                it.remove();
                return true;
            }
        }
        return false;
    }

    /** Cuenta los planes que no están finalizados. */
    public int contarPlanesVigentes() {
        int total = 0;
        for (PlanEntrenamiento p : planes) {
            if (p.getEstado() != EstadoPlan.FINALIZADO) {
                total++;
            }
        }
        return total;
    }

    private boolean validarRutChileno(String rutRaw) {
        String limpio = rutRaw.replace(".", "").replace("-", "").trim().toUpperCase();
        if (!limpio.matches("\\d{7,8}[0-9K]")) {
            return false;
        }
        int cuerpo = Integer.parseInt(limpio.substring(0, limpio.length() - 1));
        char dvIngresado = limpio.charAt(limpio.length() - 1);

        int m = 0, s = 1;
        for (; cuerpo != 0; cuerpo /= 10) {
            s = (s + cuerpo % 10 * (9 - m++ % 6)) % 11;
        }
        char dvEsperado = (char) (s != 0 ? s + 47 : 75);
        return dvIngresado == dvEsperado;
    }

    private String formatearRut(String rutRaw) {
        String limpio = rutRaw.replace(".", "").replace("-", "").trim().toUpperCase();
        String cuerpo = limpio.substring(0, limpio.length() - 1);
        char dv = limpio.charAt(limpio.length() - 1);
        StringBuilder sb = new StringBuilder(cuerpo);
        for (int i = sb.length() - 3; i > 0; i -= 3) {
            sb.insert(i, '.');
        }
        return sb + "-" + dv;
    }

    @Override
    public String toString() {
        return rut + " - " + nombreCompleto;
    }
}
