package edu.masanz.da.dcrof.dto;

public class ObjetoDetectado {

    private static int contador = 1;

    public int id;
    public String clase;
    public double confianza;
    public Rect rect;

    public ObjetoDetectado() {
        id = contador++;
    }

    public ObjetoDetectado(String clase, double confianza, Rect rect) {
        this.id = contador++;
        this.clase = clase;
        this.confianza = confianza;
        this.rect = rect;
    }

    public String desc() {
        return String.format("%2d %s (%.2f%%) %s", id, clase, confianza * 100, rect);
    }

    public String toString() {
        return String.format("%2d. %s (%.2f%%)", id, clase, confianza * 100);
    }

    public static void reset() {
        contador = 1;
    }
}
