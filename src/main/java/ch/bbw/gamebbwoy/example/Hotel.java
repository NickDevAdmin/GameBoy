package ch.bbw.gamebbwoy.example;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class Hotel {
    private final int hotelKapazitaet = 12;
    private int anzahlZimmerBelegt;
    private List<Gast> aktuelleAnzahlGaeste = new ArrayList<>(Arrays.asList(
            new Gast("Lena", 4),
            new Gast("Pius", 1),
            new Gast("Berta", 3),
            new Gast("Paul", 2),
            new Gast("Angela", 2),
            new Gast("Markus", 3),
            new Gast("Benjamin", 7),
            new Gast("Flora", 3),
            new Gast("Tanja", 4)
    ));
    private List<Gast> anreisendeGaeste = new ArrayList<>();
    private List<Gast> abgereisteGaeste = new ArrayList<>();

    public Hotel() {
        anzahlZimmerBelegt = aktuelleAnzahlGaeste.size();
    }

    public void reistAn(Gast gast) {
        // Falls der Gast in 0 Tagen anreist, versuchen wir ihn gleich aufzunehmen.
        if (gast.getReistAnInXTagen() == 0) {
            // Falls die Hotel Kapazitaet noch nicht erreicht wurde, nehmen wir den gast auf.
            if (aktuelleAnzahlGaeste.size() < hotelKapazitaet) {
                aktuelleAnzahlGaeste.add(gast);
                System.out.println("Neuer Gast aufgenommen: " + gast.getName());
                System.out.println("Neue Anzahl Gäste: " + aktuelleAnzahlGaeste.size());
            } else {
                // Sonst lehnen wir ihn ab.
                System.out.println("Es hat keinen Platz mehr heute. Hotel Gast " + gast.getName() + " abgelehnt.");
            }
            // Falls der Gast erst in mehr als 0 Tagen anreist, fuegen wir ihn der Liste mit den anreisenden Gaesten hinzu
        } else if (gast.getReistAnInXTagen() > 0) {
            anreisendeGaeste.add(gast);
            System.out.println("Anreisender Gast: " + gast.getName());
            System.out.println("Anzahl Gäste demnächst: " + anreisendeGaeste.size());
        }
    }

    public void neuerTag() {
        for (int i = 0; i < aktuelleAnzahlGaeste.size(); i++) {
            // reduziere bleibtFuerXTage um 1 Tag
            aktuelleAnzahlGaeste.get(i).setBleibtFuerXTage(aktuelleAnzahlGaeste.get(i).getBleibtFuerXTage() - 1);
            // der Gast reist ab, falls bleibtFuerXTage auf 0 fällt.
            if (aktuelleAnzahlGaeste.get(i).getBleibtFuerXTage() == 0) {
                abgereisteGaeste.add(aktuelleAnzahlGaeste.get(i)); // zuerst den Gast in die abgereisteGaeste übertragen
                System.out.println("Abgereister Gast: " + aktuelleAnzahlGaeste.get(i).getName());
                aktuelleAnzahlGaeste.remove(i); // dann von der aktuelleAnzahlGaeste entfernen
                System.out.println("Neue Anzahl Gäste: " + aktuelleAnzahlGaeste.size());
                // und i wieder um 1 reduzieren, weil wir ja jetzt die Liste um 1 Element reduziert haben.
                // An Position i ist nun der Gast, der vorher Position i+1 gehabt hatte.
                i--;
            }
        }
        for (int i = 0; i < anreisendeGaeste.size(); i++) {
            // reduziere reistAnInXTagen um 1 Tag
            anreisendeGaeste.get(i).setReistAnInXTagen(anreisendeGaeste.get(i).getReistAnInXTagen() - 1);
            // der Gast reist an, falls reistAnInXTagen auf 0 fällt.
            if (anreisendeGaeste.get(i).getReistAnInXTagen() == 0) {
                if (aktuelleAnzahlGaeste.size() < hotelKapazitaet) {
                    aktuelleAnzahlGaeste.add(anreisendeGaeste.get(i)); // zuerst den Gast in die aktuelleAnzahlGaeste übertragen
                    System.out.println("Neuer Gast aufgenommen: " + anreisendeGaeste.get(i).getName());
                    System.out.println("Neue Anzahl Gäste: " + aktuelleAnzahlGaeste.size());
                } else {
                    // das Hotel ist voll. Alle Gäste von dem Tag werden abgelehnt.
                    System.out.println("Das Hotel ist voll. Heute keine weiteren Gäste mehr.");
                }
                anreisendeGaeste.remove(i); // dann von der anreisendeGaeste entfernen
                // und i wieder um 1 reduzieren, weil wir ja jetzt die Liste um 1 Element reduziert haben.
                // An Position i ist nun der Gast, der vorher Position i+1 gehabt hatte.
                i--;
            }
        }


    }

}