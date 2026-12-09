package cl.duocuc.prueba_ET.model;

import java.util.List;

public class PlanClasesGrupales extends PlanEntrenamiento {

    public static final String TIPO = "Plan Clases Grupales";
    public static final List<String> DISCIPLINAS_VALIDAS = List.of("Spinning", "Funcional", "Yoga");
    private static final double VALOR_BASE = 32000;
    private static final double RECARGO_MAS_DE_4_CLASES = 6000;
    private static final double RECARGO_SPINNING = 4000;

    private int clasesSemanales;
    private String disciplina;

    public PlanClasesGrupales(String codigo, Socio socio, int duracionMeses, String objetivoPrincipal,
                              EstadoPlan estado, int clasesSemanales, String disciplina) {
        super(codigo, socio, duracionMeses, objetivoPrincipal, estado);
        setClasesSemanales(clasesSemanales);
        setDisciplina(disciplina);
    }

    public int getClasesSemanales() {
        return clasesSemanales;
    }

    public void setClasesSemanales(int clasesSemanales) {
        if (clasesSemanales < 2 || clasesSemanales > 7) {
            throw new IllegalArgumentException("Las clases semanales deben estar entre 2 y 7.");
        }
        this.clasesSemanales = clasesSemanales;
    }

    public String getDisciplina() {
        return disciplina;
    }

    public void setDisciplina(String disciplina) {
        if (disciplina == null || !DISCIPLINAS_VALIDAS.contains(disciplina)) {
            throw new IllegalArgumentException("Disciplina principal inválida.");
        }
        this.disciplina = disciplina;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public String getDetalleEspecifico() {
        return "Clases/sem: " + clasesSemanales + " | Disciplina: " + disciplina;
    }

    @Override
    public double calcularValorMensual() {
        double total = VALOR_BASE;
        if (clasesSemanales > 4) {
            total += RECARGO_MAS_DE_4_CLASES;
        }
        if ("Spinning".equalsIgnoreCase(disciplina)) {
            total += RECARGO_SPINNING;
        }
        return total;
    }
}
