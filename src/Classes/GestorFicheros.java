package Classes;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.List;

public class GestorFicheros {

    /**
     * Lee los datos de entrada desde un fichero de texto con el formato:
     * Línea 1: Palabra X
     * Línea 2: Palabra Y
     * Línea 3: Coste de borrado (cb)
     * Línea 4: Coste de inserción (ci)
     * Línea 5: Coste de sustitución (cs)
     * Línea 6: Coste de intercambio (cc)
     */
    public static DatosEntrada leerFicheroEntrada(String rutaEntrada) throws IOException {
        Path path = Paths.get(rutaEntrada);
        if (!Files.exists(path)) {
            throw new IOException("El fichero de entrada no existe: " + rutaEntrada);
        }
        if (!Files.isRegularFile(path) || !Files.isReadable(path)) {
            throw new IOException("No se puede leer el fichero de entrada: " + rutaEntrada);
        }

        try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            String palabraX = leerLineaObligatoria(reader, "Palabra X (línea 1)");
            String palabraY = leerLineaObligatoria(reader, "Palabra Y (línea 2)");
            int cb = leerCoste(reader, "Coste de borrado cb (línea 3)");
            int ci = leerCoste(reader, "Coste de inserción ci (línea 4)");
            int cs = leerCoste(reader, "Coste de sustitución cs (línea 5)");
            int cc = leerCoste(reader, "Coste de intercambio cc (línea 6)");

            return new DatosEntrada(palabraX, palabraY, cb, ci, cs, cc);
        }
    }

    /**
     * Comprueba que el fichero de salida no exista ya.
     */
    public static void verificarFicheroSalidaNoExiste(String rutaSalida) throws IOException {
        if (rutaSalida != null) {
            Path path = Paths.get(rutaSalida);
            if (Files.exists(path)) {
                throw new IOException("El fichero de salida ya existe: " + rutaSalida);
            }
        }
    }

    /**
     * Escribe los pasos realizados y el coste final en el fichero de salida,
     * o por pantalla si rutaSalida es null.
     * Si el fichero de salida ya existe, lanza IOException.
     */
    public static void escribirResultado(String rutaSalida, List<String> pasos, int costeFinal) throws IOException {
        if (rutaSalida == null) {
            for (String paso : pasos) {
                System.out.println(paso);
            }
            System.out.println(costeFinal);
            return;
        }

        verificarFicheroSalidaNoExiste(rutaSalida);

        Path path = Paths.get(rutaSalida);
        Path parent = path.getParent();
        if (parent != null && !Files.exists(parent)) {
            throw new IOException("El directorio de destino no existe: " + parent);
        }

        try (BufferedWriter writer = Files.newBufferedWriter(
                path, StandardCharsets.UTF_8, StandardOpenOption.CREATE_NEW)) {
            for (String paso : pasos) {
                writer.write(paso);
                writer.newLine();
            }
            writer.write(String.valueOf(costeFinal));
            writer.newLine();
        }
    }

    private static String leerLineaObligatoria(BufferedReader reader, String descripcion) throws IOException {
        String linea = reader.readLine();
        if (linea == null) {
            throw new IOException("Formato de fichero incorrecto: falta " + descripcion);
        }
        return linea.trim();
    }

    private static int leerCoste(BufferedReader reader, String descripcion) throws IOException {
        String linea = leerLineaObligatoria(reader, descripcion);
        try {
            int valor = Integer.parseInt(linea);
            if (valor < 0) {
                throw new IOException("Formato de fichero incorrecto: " + descripcion + " no puede ser negativo (" + valor + ")");
            }
            return valor;
        } catch (NumberFormatException e) {
            throw new IOException("Formato de fichero incorrecto: " + descripcion + " debe ser un número entero (recibido: '" + linea + "')");
        }
    }
}
