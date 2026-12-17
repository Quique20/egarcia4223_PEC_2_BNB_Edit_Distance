import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import Classes.DatosEntrada;
import Classes.DistanciaEdicion;
import Classes.GestorFicheros;
import Classes.Node;

public class CosteCadenas {

    public static void main(String[] args) {
        boolean traza = false;
        boolean ayuda = false;
        List<String> posicionales = new ArrayList<String>();

        for (String arg : args) {
            if ("-h".equals(arg)) {
                ayuda = true;
            } else if ("-t".equals(arg)) {
                traza = true;
            } else if ("-th".equals(arg) || "-ht".equals(arg)) {
                traza = true;
                ayuda = true;
            } else if (arg.startsWith("-")) {
                System.err.println("Error: Argumento desconocido '" + arg + "'.");
                mostrarAyuda();
                System.exit(1);
            } else {
                posicionales.add(arg);
            }
        }

        if (ayuda) {
            mostrarAyuda();
            return;
        }

        if (posicionales.isEmpty()) {
            System.err.println("Error: Debe especificar un fichero de entrada.");
            mostrarAyuda();
            System.exit(1);
        }

        if (posicionales.size() > 2) {
            System.err.println("Error: Demasiados argumentos.");
            mostrarAyuda();
            System.exit(1);
        }

        String ficheroEntrada = posicionales.get(0);
        String ficheroSalida = (posicionales.size() == 2) ? posicionales.get(1) : null;

        try {
            // Comprobar antes de ejecutar que el fichero de salida no exista
            GestorFicheros.verificarFicheroSalidaNoExiste(ficheroSalida);

            // Leer datos del fichero de entrada
            DatosEntrada datos = GestorFicheros.leerFicheroEntrada(ficheroEntrada);

            // Ejecutar el algoritmo de Ramificación y Poda
            DistanciaEdicion solver = new DistanciaEdicion(datos, traza);
            Node solucion = solver.resolver();

            if (solucion == null) {
                System.err.println("Error: No se encontró ninguna solución.");
                System.exit(1);
            }

            // Escribir resultado en fichero o por pantalla
            GestorFicheros.escribirResultado(ficheroSalida, solucion.getHistorialCadenas(), solucion.getCosteT());

        } catch (IOException e) {
            System.err.println("Error: " + e.getMessage());
            System.exit(1);
        } catch (Exception e) {
            System.err.println("Error inesperado: " + e.getMessage());
            System.exit(1);
        }
    }

    // Muestra ayuda en la terminal
    private static void mostrarAyuda() {
        System.out.println("SINTAXIS: CosteCadenas [-t][-h] [fichero entrada] [fichero salida]");
        System.out.println("    -t                 Traza cada paso");
        System.out.println("    -h                 Muestra esta ayuda");
        System.out.println("    [fichero entrada]  Palabras X,Y y los costes");
        System.out.println("    [fichero salida]   Pasos realizados, y coste final");
    }
}
