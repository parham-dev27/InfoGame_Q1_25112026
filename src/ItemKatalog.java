import java.util.Random;

/**
 * Der Katalog aller Gegenstände im Spiel (21 Items in 6 Kategorien).
 * Hier werden zufällige Items für die NPCs erzeugt.
 */
public class ItemKatalog {

    private static final Random ZUFALL = new Random();

    // Namen, Kategorien und Basispreise gehören zusammen (gleicher Index)
    private static final String[] NAMEN = {
            "Schwert", "Bogen", "Dolch", "Streitaxt",
            "Rüstung", "Schild", "Helm", "Stiefel",
            "Heiltrank", "Manatrank", "Gegengift",
            "Zauberstab", "Zauberbuch", "Kristallkugel",
            "Amulett", "Ring", "Silberkette",
            "Hammer", "Spitzhacke", "Fackel", "Seil"
    };
    private static final String[] KATEGORIEN = {
            Item.WAFFE, Item.WAFFE, Item.WAFFE, Item.WAFFE,
            Item.RUESTUNG, Item.RUESTUNG, Item.RUESTUNG, Item.RUESTUNG,
            Item.TRANK, Item.TRANK, Item.TRANK,
            Item.MAGIE, Item.MAGIE, Item.MAGIE,
            Item.SCHMUCK, Item.SCHMUCK, Item.SCHMUCK,
            Item.WERKZEUG, Item.WERKZEUG, Item.WERKZEUG, Item.WERKZEUG
    };
    private static final int[] PREISE = {
            100, 90, 35, 130,
            200, 60, 40, 45,
            30, 40, 25,
            150, 120, 180,
            120, 80, 70,
            25, 35, 10, 15
    };

    // ---------- Namen ----------

    /** Gibt einen zufälligen Itemnamen zurück (ohne ein Item zu erzeugen). */
    public static String zufallsName() {
        return NAMEN[ZUFALL.nextInt(NAMEN.length)];
    }

    /** Zufälliger Itemname aus einer bestimmten Kategorie. */
    public static String zufallsNameAusKategorie(String kategorie) {
        return NAMEN[zufallsIndexAusKategorie(kategorie)];
    }

    // ---------- Items erzeugen ----------

    /** Erzeugt ein komplett zufälliges Item mit Zustand und Seltenheit. */
    public static Item zufallsItem() {
        return itemVonIndex(ZUFALL.nextInt(NAMEN.length));
    }

    /** Erzeugt ein zufälliges Item aus einer bestimmten Kategorie. */
    public static Item zufallsItemAusKategorie(String kategorie) {
        return itemVonIndex(zufallsIndexAusKategorie(kategorie));
    }

    /** Erzeugt ein bestimmtes Item (z. B. für das Start-Lager). */
    public static Item erzeuge(String name, int haltbarkeit, int seltenheit) {
        for (int i = 0; i < NAMEN.length; i++) {
            if (NAMEN[i].equalsIgnoreCase(name)) {
                return new Item(NAMEN[i], KATEGORIEN[i], PREISE[i], haltbarkeit, seltenheit);
            }
        }
        throw new IllegalArgumentException("Unbekanntes Item: " + name);
    }

    // ---------- Hilfsmethoden ----------

    /** Wählt zufällig einen Index, dessen Kategorie passt. */
    private static int zufallsIndexAusKategorie(String kategorie) {
        int[] treffer = new int[NAMEN.length];
        int anzahl = 0;
        for (int i = 0; i < NAMEN.length; i++) {
            if (KATEGORIEN[i].equals(kategorie)) {
                treffer[anzahl] = i;
                anzahl++;
            }
        }
        if (anzahl == 0) {
            return ZUFALL.nextInt(NAMEN.length);
        }
        return treffer[ZUFALL.nextInt(anzahl)];
    }

    private static Item itemVonIndex(int index) {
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

        return new Item(NAMEN[index], KATEGORIEN[index], basisPreis, haltbarkeit, seltenheit);
    }
}