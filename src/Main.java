import java.util.NoSuchElementException;

/**
 * Startpunkt des Spiels.
 * Nach jedem Ende kann man direkt eine neue Runde starten.
 */
public class Main {

    public static void main(String[] args) {
        Eingabe eingabe = new Eingabe();

        try {
            boolean nochmal = true;
            while (nochmal) {
                new Spiel(eingabe).starten();

                System.out.println("\nNochmal spielen?");
                System.out.println("1. Ja");
                System.out.println("2. Nein");
                nochmal = eingabe.zahlLesen(1, 2) == 1;
            }
        } catch (NoSuchElementException e) {
            // Eingabe wurde geschlossen (z. B. Strg+D): sauber beenden statt abstürzen
            System.out.println("\nKeine Eingabe mehr.");
        }

        System.out.println("\nDanke fürs Spielen!");
        eingabe.schliessen();
    }
}