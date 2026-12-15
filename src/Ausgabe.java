/**
 * Gibt Text langsam im Terminal aus, damit man den Überblick behält.
 *
 * - Erzählender Text (Dialoge, Story) wird Zeichen für Zeichen geschrieben.
 * - Menüs und Listen erscheinen Zeile für Zeile mit einer kurzen Pause.
 *
 * Die Geschwindigkeit kann der Spieler einstellen (1 bis 4).
 * Alle Klassen benutzen Ausgabe.println(...) statt System.out.println(...).
 */
public class Ausgabe {

    // 1 = langsam, 2 = normal, 3 = schnell, 4 = sofort (ohne Verzögerung)
    private static int geschwindigkeit = 2;

    // Pausen in Millisekunden, Index 0 bis 3 gehört zur Geschwindigkeit 1 bis 4
    private static final int[] ZEICHEN_PAUSE = { 25, 12, 4, 0 }; // pro Buchstabe
    private static final int[] ZEILEN_PAUSE = { 450, 250, 100, 0 }; // nach einer Textzeile
    private static final int[] MENUE_PAUSE = { 120, 70, 30, 0 }; // nach einer Menüzeile

    private static final String[] NAMEN = { "Langsam", "Normal", "Schnell", "Sofort" };

    // ---------- Ausgeben ----------

    /** Leere Zeile. */
    public static void println() {
        System.out.println();
    }

    /** Gibt eine Zeile aus: Menüzeilen sofort, Text Buchstabe für Buchstabe. */
    public static void println(Object objekt) {
        String text = String.valueOf(objekt);

        if (geschwindigkeit == 4) {
            System.out.println(text);
            return;
        }

        if (istMenueZeile(text)) {
            System.out.println(text);
            pause(MENUE_PAUSE[geschwindigkeit - 1]);
        } else {
            for (int i = 0; i < text.length(); i++) {
                System.out.print(text.charAt(i));
                System.out.flush();
                pause(ZEICHEN_PAUSE[geschwindigkeit - 1]);
            }
            System.out.println();
            pause(ZEILEN_PAUSE[geschwindigkeit - 1]);
        }
    }

    /**
     * Erkennt Zeilen, die nicht langsam getippt werden sollen:
     * Überschriften, nummerierte Menüpunkte, Statuszeile und eingerückte Listen.
     */
    private static boolean istMenueZeile(String text) {
        if (text.isEmpty()) {
            return true;
        }
        if (text.startsWith("===") || text.startsWith("---")) {
            return true;
        }
        if (text.matches("\\d+\\. .*")) {
            return true;
        }
        if (text.startsWith("  ")) {
            return true;
        }
        return text.contains(" | ");
    }

    private static void pause(int millisekunden) {
        if (millisekunden <= 0) {
            return;
        }
        try {
            Thread.sleep(millisekunden);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    // ---------- Geschwindigkeit einstellen ----------

    /** Lässt den Spieler die Textgeschwindigkeit wählen. */
    public static void waehleGeschwindigkeit(Eingabe eingabe) {
        System.out.println("\nTextgeschwindigkeit:");
        System.out.println("1. Langsam");
        System.out.println("2. Normal");
        System.out.println("3. Schnell");
        System.out.println("4. Sofort (kein Effekt)");
        geschwindigkeit = eingabe.zahlLesen(1, 4);
        System.out.println("Textgeschwindigkeit: " + NAMEN[geschwindigkeit - 1]);
    }
}