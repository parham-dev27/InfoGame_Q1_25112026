import java.util.NoSuchElementException;

/**
 * Startpunkt des Spiels.
 * Nach jedem Ende kann man direkt eine neue Runde starten.
 */
public class Main {

    public static void main(String[] args) {
        Eingabe eingabe = new Eingabe();
        Ausgabe.waehleGeschwindigkeit(eingabe);

        try {
            boolean nochmal = true;
            while (nochmal) {
                new Spiel(eingabe).starten();

                Ausgabe.println("\nNochmal spielen?");
                Ausgabe.println("1. Ja");
                Ausgabe.println("2. Nein");
                nochmal = eingabe.zahlLesen(1, 2) == 1;
            }
        } catch (NoSuchElementException e) {
            // Eingabe wurde geschlossen (z. B. Strg+D): sauber beenden statt abstürzen
            Ausgabe.println("\nKeine Eingabe mehr.");
        }

        Ausgabe.println("\nDanke fürs Spielen!");
        eingabe.schliessen();
    }
}