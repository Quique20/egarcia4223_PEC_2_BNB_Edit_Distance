package Classes;

import java.util.ArrayList;
import java.util.List;
import java.util.PriorityQueue;

public class DistanciaEdicion {

    private final String X;
    private final String Y;
    private final int cb; // coste borrado
    private final int ci; // coste inserción
    private final int cs; // coste sustitución
    private final int cc; // coste intercambio
    private final boolean traza;

    private int nodosExpandidos;
    private int nodosPodados;

    public DistanciaEdicion(DatosEntrada datos, boolean traza) {
        this.X = datos.getPalabraX();
        this.Y = datos.getPalabraY();
        this.cb = datos.getCosteBorrado();
        this.ci = datos.getCosteInsercion();
        this.cs = datos.getCosteSustitucion();
        this.cc = datos.getCosteIntercambio();
        this.traza = traza;
    }

    public Node resolver() {
        int n = X.length();
        int m = Y.length();

        nodosExpandidos = 0;
        nodosPodados = 0;

        // Montículo de mínimos
        PriorityQueue<Node> monticulo = new PriorityQueue<Node>();

        // Nodo inicial
        int estOptRaiz = Node.calcularEstOpt(n, m, 0, cb, ci);
        List<String> cadenasIniciales = new ArrayList<String>();
        cadenasIniciales.add(X);
        Node raiz = new Node(0, 0, 0, estOptRaiz, new ArrayList<String>(), cadenasIniciales);
        monticulo.add(raiz);

        // Cota global
        int cotaGlobal = (n * cb) + (m * ci); // Borra todo en X e inserta en Y
        Node[] mejorSolucion = new Node[1];

        if (traza) {
            System.out.println("=== INICIO RAMIFICACIÓN Y PODA ===");
            System.out.println("Palabra X: \"" + X + "\" (n=" + n + ")");
            System.out.println("Palabra Y: \"" + Y + "\" (m=" + m + ")");
            System.out.println("Costes: cb=" + cb + ", ci=" + ci + ", cs=" + cs + ", cc=" + cc);
            System.out.println("Estimación optimista raíz: " + estOptRaiz);
            System.out.println("Cota global inicial: " + cotaGlobal);
            System.out.println("----------------------------------");
        }

        // Caso trivial: ambas cadenas vacías
        if (n == 0 && m == 0) {
            if (traza) {
                System.out.println("Ambas cadenas están vacías. Coste óptimo: 0");
                System.out.println("=== FIN RAMIFICACIÓN Y PODA ===");
            }
            return raiz;
        }

        // Bucle principal de Ramificación y Poda
        while (!monticulo.isEmpty() && monticulo.peek().getEstOpt() <= cotaGlobal) {
            // Extraer la cima
            Node actual = monticulo.poll();
            nodosExpandidos++;

            int i = actual.getI();
            int j = actual.getJ();

            if (traza) {
                String estadoActual = Y.substring(0, j) + X.substring(i);
                System.out.println("Paso " + nodosExpandidos + " - Extraído nodo (i=" + i + ", j=" + j + ")"
                        + " | cadena=\"" + estadoActual + "\""
                        + " | coste=" + actual.getCosteT()
                        + " | estOpt=" + actual.getEstOpt()
                        + " | cotaGlobal=" + cotaGlobal);
            }

            // Caso A, son iguales no hay que hacer más
            if (i < n && j < m && X.charAt(i) == Y.charAt(j)) {
                Node nodoHijo = crearHijo(actual, i + 1, j + 1, actual.getCosteT(),
                        "Coincidencia " + X.charAt(i), true, n, m, cb, ci);
                cotaGlobal = procesarHijo(nodoHijo, "Coincidencia " + X.charAt(i), n, m, monticulo, cotaGlobal, mejorSolucion);

            // Caso B, hay que comprobar las soluciones
            } else {
                // Borrar
                if (i < n) {
                    String desc = "Borrado " + X.charAt(i);
                    Node hijoBorrado = crearHijo(actual, i + 1, j, actual.getCosteT() + cb, desc, false, n, m, cb, ci);
                    cotaGlobal = procesarHijo(hijoBorrado, desc, n, m, monticulo, cotaGlobal, mejorSolucion);
                }
                // Insertar
                if (j < m) {
                    String desc = "Insertado " + Y.charAt(j);
                    Node hijoInsertado = crearHijo(actual, i, j + 1, actual.getCosteT() + ci, desc, false, n, m, cb, ci);
                    cotaGlobal = procesarHijo(hijoInsertado, desc, n, m, monticulo, cotaGlobal, mejorSolucion);
                }
                // Sustitución
                if (i < n && j < m && X.charAt(i) != Y.charAt(j)) {
                    String desc = "Sustitución " + X.charAt(i) + " por " + Y.charAt(j);
                    Node hijoSust = crearHijo(actual, i + 1, j + 1, actual.getCosteT() + cs, desc, false, n, m, cb, ci);
                    cotaGlobal = procesarHijo(hijoSust, desc, n, m, monticulo, cotaGlobal, mejorSolucion);
                }
                // Intercambio contiguo
                if (i + 1 < n && j + 1 < m && X.charAt(i) == Y.charAt(j + 1) && X.charAt(i + 1) == Y.charAt(j)) {
                    String desc = "Intercambio contiguo " + X.charAt(i) + X.charAt(i + 1) + " por " + Y.charAt(j) + Y.charAt(j + 1);
                    Node hijoIntercambio = crearHijo(actual, i + 2, j + 2, actual.getCosteT() + cc, desc, false, n, m, cb, ci);
                    cotaGlobal = procesarHijo(hijoIntercambio, desc, n, m, monticulo, cotaGlobal, mejorSolucion);
                }
                // Intercambio adyacentes a la actual
                if (i + 2 < n && j + 2 < m && X.charAt(i) == Y.charAt(j + 2)
                        && X.charAt(i + 1) == Y.charAt(j + 1) && X.charAt(i + 2) == Y.charAt(j)) {
                    String desc = "Intercambio adyacentes " + X.charAt(i) + X.charAt(i + 1) + X.charAt(i + 2)
                            + " por " + Y.charAt(j) + Y.charAt(j + 1) + Y.charAt(j + 2);
                    Node hijoIntercambio = crearHijo(actual, i + 3, j + 3, actual.getCosteT() + cc, desc, false, n, m, cb, ci);
                    cotaGlobal = procesarHijo(hijoIntercambio, desc, n, m, monticulo, cotaGlobal, mejorSolucion);
                }
            }
        }

        if (traza) {
            if (!monticulo.isEmpty()) {
                nodosPodados += monticulo.size();
                System.out.println("Poda final: se descartan " + monticulo.size()
                        + " nodos restantes en el montículo (estOpt cima=" + monticulo.peek().getEstOpt()
                        + " > cotaGlobal=" + cotaGlobal + ")");
            }
            System.out.println("----------------------------------");
            System.out.println("Nodos expandidos: " + nodosExpandidos);
            System.out.println("Nodos podados: " + nodosPodados);
            if (mejorSolucion[0] != null) {
                System.out.println("Secuencia de operaciones: " + mejorSolucion[0].getHistorialTransf());
                System.out.println("Coste óptimo encontrado: " + mejorSolucion[0].getCosteT());
            }
            System.out.println("=== FIN RAMIFICACIÓN Y PODA ===");
        }

        return mejorSolucion[0];
    }

    private Node crearHijo(Node padre, int nuevoI, int nuevoJ, int nuevoCoste, String descOp,
                           boolean esCoincidencia, int n, int m, int cb, int ci) {
        List<String> nuevoHistorial = new ArrayList<String>(padre.getHistorialTransf());
        nuevoHistorial.add(descOp);

        List<String> nuevasCadenas = new ArrayList<String>(padre.getHistorialCadenas());
        if (!esCoincidencia) {
            String nuevaCadena = Y.substring(0, nuevoJ) + X.substring(nuevoI);
            nuevasCadenas.add(nuevaCadena);
        }

        int lonX = n - nuevoI;
        int lonY = m - nuevoJ;

        int estOpt = Node.calcularEstOpt(lonX, lonY, nuevoCoste, cb, ci);

        return new Node(nuevoI, nuevoJ, nuevoCoste, estOpt, nuevoHistorial, nuevasCadenas);
    }

    private int procesarHijo(Node hijo, String descOp, int n, int m, PriorityQueue<Node> monticulo,
                             int cotaGlobal, Node[] mejorSolucion) {
        String estadoHijo = Y.substring(0, hijo.getJ()) + X.substring(hijo.getI());

        // Si ha llegado al final de ambos
        if (hijo.getI() == n && hijo.getJ() == m) {
            // Si el coste es menor que la cota global, o igual si aún no se ha registrado solución
            if (hijo.getCosteT() < cotaGlobal || (mejorSolucion[0] == null && hijo.getCosteT() == cotaGlobal)) {
                cotaGlobal = hijo.getCosteT();
                mejorSolucion[0] = hijo;
                if (traza) {
                    System.out.println("  -> [" + descOp + "] SOLUCIÓN ÓPTIMA ACTUALIZADA: (i=" + hijo.getI() + ", j=" + hijo.getJ() + ")"
                            + " | cadena=\"" + estadoHijo + "\""
                            + " | nueva cotaGlobal=" + cotaGlobal);
                }
            } else {
                nodosPodados++;
                if (traza) {
                    System.out.println("  -> [" + descOp + "] Solución descartada (coste=" + hijo.getCosteT()
                            + " >= cotaGlobal=" + cotaGlobal + ")");
                }
            }
        // Si es solución parcial y su estimación es menor o igual se añade
        } else if (hijo.getEstOpt() <= cotaGlobal) {
            monticulo.add(hijo);
            if (traza) {
                System.out.println("  -> [" + descOp + "] Añadido al montículo: (i=" + hijo.getI() + ", j=" + hijo.getJ() + ")"
                        + " | cadena=\"" + estadoHijo + "\""
                        + " | coste=" + hijo.getCosteT()
                        + " | estOpt=" + hijo.getEstOpt());
            }
        } else {
            nodosPodados++;
            if (traza) {
                System.out.println("  -> [" + descOp + "] PODADO: (i=" + hijo.getI() + ", j=" + hijo.getJ() + ")"
                        + " | coste=" + hijo.getCosteT()
                        + " | estOpt=" + hijo.getEstOpt() + " > cotaGlobal=" + cotaGlobal);
            }
        }

        return cotaGlobal;
    }
}
