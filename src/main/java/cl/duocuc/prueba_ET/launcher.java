package cl.duoc.ironfit;

/**
 * Lanzador auxiliar: permite ejecutar el JAR/IDE sin el error
 * "JavaFX runtime components are missing" (la clase main no extiende Application).
 */
public class Launcher {
    public static void main(String[] args) {
        App.main(args);
    }
}
