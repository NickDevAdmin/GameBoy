package ch.bbw.gamebbwoy.example;

public class Beispiel5 {

    public static void main(String[] args) {
        Hotel hotel = new Hotel();
        hotel.reistAn(new Gast("Leslie", 5, 2));
        hotel.reistAn(new Gast("John", 1, 0));
        hotel.reistAn(new Gast("Johanne", 3, 1));

        hotel.reistAn(new Gast("Tom", 5, 2));
        hotel.reistAn(new Gast("Trixie", 1, 0));
        hotel.reistAn(new Gast("Jackson", 2, 0));

        hotel.reistAn(new Gast("Henry", 5, 2));
        hotel.reistAn(new Gast("Susanne", 1, 0));
        hotel.reistAn(new Gast("Rebekka", 1, 1));
        hotel.neuerTag();
    }
}


