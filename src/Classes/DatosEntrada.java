package Classes;

public class DatosEntrada {
    private final String palabraX;
    private final String palabraY;
    private final int costeBorrado;
    private final int costeInsercion;
    private final int costeSustitucion;
    private final int costeIntercambio;

    public DatosEntrada(String palabraX, String palabraY, int costeBorrado,
                        int costeInsercion, int costeSustitucion, int costeIntercambio) {
        this.palabraX = palabraX;
        this.palabraY = palabraY;
        this.costeBorrado = costeBorrado;
        this.costeInsercion = costeInsercion;
        this.costeSustitucion = costeSustitucion;
        this.costeIntercambio = costeIntercambio;
    }

    public String getPalabraX() {
        return palabraX;
    }

    public String getPalabraY() {
        return palabraY;
    }

    public int getCosteBorrado() {
        return costeBorrado;
    }

    public int getCosteInsercion() {
        return costeInsercion;
    }

    public int getCosteSustitucion() {
        return costeSustitucion;
    }

    public int getCosteIntercambio() {
        return costeIntercambio;
    }
}
