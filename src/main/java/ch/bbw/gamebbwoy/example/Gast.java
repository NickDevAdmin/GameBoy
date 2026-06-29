package ch.bbw.gamebbwoy.example;

public class Gast {
    private String name;
    private int bleibtFuerXTage;
    private int reistAnInXTagen = 0; // Der Wert 0 bedeutet, dass der Gast schon im Hotel ist.

    // Konstruktor fuer Gaeste, die sich bereits im Hotel befinden
    public Gast(String name, int bleibtFuerXTage) {
        this.name = name;
        this.bleibtFuerXTage = bleibtFuerXTage;
    }

    // Konstruktor fuer neue Gaeste
    public Gast(String name, int bleibtFuerXTage, int reistAnInXTagen) {
        this.name = name;
        this.bleibtFuerXTage = bleibtFuerXTage;
        this.reistAnInXTagen = reistAnInXTagen;
    }

    public String getName() {
        return name;
    }

    public int getBleibtFuerXTage() {
        return bleibtFuerXTage;
    }

    public void setBleibtFuerXTage(int bleibtFuerXTage) {
        this.bleibtFuerXTage = bleibtFuerXTage;
    }

    public int getReistAnInXTagen() {
        return reistAnInXTagen;
    }

    public void setReistAnInXTagen(int reistAnInXTagen) {
        this.reistAnInXTagen = reistAnInXTagen;
    }

    //okey
}