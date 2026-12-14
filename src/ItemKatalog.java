import java.util.Random;

/**
 * Der Katalog aller Gegenstände im Spiel.
 * Hier werden zufällige Items für die NPCs erzeugt.
 */
public class ItemKatalog {

    private static final Random ZUFALL = new Random();

    // Namen und Basispreise gehören zusammen (gleicher Index)
    private static final String[] NAMEN = {
            "Schwert", "Schild", "Heiltrank", "Bogen", "Ruestung",
            "Helm", "Zauberstab", "Dolch", "Amulett", "Fackel"
    };
    private static final int[] PREISE = {
            100, 60, 30, 90, 200,
            40, 150, 35, 120, 10
    };

    /** Gibt einen zufälligen Itemnamen zurück (ohne ein Item zu erzeugen). */
    public static String zufallsName() {
        return NAMEN[ZUFALL.nextInt(NAMEN.length)];
    }

    /** Erzeugt ein komplett zufälliges Item mit Zustand und Seltenheit. */
    public static Item zufallsItem() {
        int index = ZUFALL.nextInt(NAMEN.length);

        // Preis schwankt leicht: 90 % bis 110 % vom Grundpreis
        int basisPreis = (int) Math.round(PREISE[index] * (90 + ZUFALL.nextInt(21)) / 100.0);

        // Zustand: 15 bis 100 Prozent
        int haltbarkeit = 15 + ZUFALL.nextInt(86);

        // Seltenheit: 70 % gewöhnlich, 23 % selten, 7 % legendär
        int wurf = ZUFALL.nextInt(100);
        int seltenheit = 1;
        if (wurf >= 93) {
            seltenheit = 3;
        } else if (wurf >= 70) {
            seltenheit = 2;
        }

        return new Item(NAMEN[index], basisPreis, haltbarkeit, seltenheit);
    }
}