import java.util.Scanner;

/**
 * Kümmert sich um alle Eingaben des Spielers.
 * So gibt es nur einen einzigen Scanner im ganzen Programm,
 * und die Fehlerbehandlung steht an einer Stelle.
 *
 * Wird die Eingabe geschlossen (z. B. Strg+D), werfen die Methoden eine
 * NoSuchElementException. Sie wird in Main abgefangen.
 */
public class Eingabe {

    private Scanner scanner;

    public Eingabe() {
        scanner = new Scanner(System.in);
    }

    /**
     * Liest eine ganze Zahl zwischen min und max ein.
     * Fragt so lange nach, bis die Eingabe gültig ist.
     */
    public int zahlLesen(int min, int max) {
        while (true) {
            System.out.print("> ");
            String eingabe = scanner.nextLine().trim();
            try {
                int zahl = Integer.parseInt(eingabe);
                if (zahl >= min && zahl <= max) {
                    return zahl;
                }
            } catch (NumberFormatException e) {
                // keine Zahl: unten kommt die Fehlermeldung
            }
            System.out.println("Bitte gib eine Zahl von " + min + " bis " + max + " ein.");
        }
    }

    /** Liest einen Text. Bei leerer Eingabe wird der Standardwert genommen. */
    public String textLesen(String frage, String standard, int maxLaenge) {
        System.out.print(frage);
        String text = scanner.nextLine().trim();
        if (text.isEmpty()) {
            return standard;
        }
        if (text.length() > maxLaenge) {
            text = text.substring(0, maxLaenge);
        }
        return text;
    }

    /** Wartet auf Enter, damit lange Texte in Ruhe gelesen werden können. */
    public void weiter() {
        System.out.print("\n[Enter drücken] ");
        scanner.nextLine();
        System.out.println();
    }

    public void schliessen() {
        scanner.close();
    }
}