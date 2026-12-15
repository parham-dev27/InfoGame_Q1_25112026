/**
 * Ein Gegenstand, den der Spieler handeln kann.
 *
 * Der Wert eines Items hängt ab von:
 * - dem Basispreis (was es in perfektem Zustand wert ist)
 * - der Haltbarkeit (0 bis 100 Prozent)
 * - der Seltenheit (1 = gewöhnlich, 2 = selten, 3 = legendär)
 *
 * Jedes Item gehört zu einer Kategorie. Die Kategorie bestimmt,
 * wie schnell es über Nacht verdirbt (Tränke schnell, Schmuck kaum).
 */
public class Item {

    // Kategorien
    public static final String WAFFE = "Waffe";
    public static final String RUESTUNG = "Rüstung";
    public static final String TRANK = "Trank";
    public static final String MAGIE = "Magie";
    public static final String SCHMUCK = "Schmuck";
    public static final String WERKZEUG = "Werkzeug";
    public static final String[] ALLE_KATEGORIEN = { WAFFE, RUESTUNG, TRANK, MAGIE, SCHMUCK, WERKZEUG };

    // Konstanten, damit man das Balancing leicht ändern kann
    public static final double ANKAUF_FAKTOR = 0.7; // Spieler kauft zu 70 % des Werts
    public static final double VERKAUF_FAKTOR = 1.2; // Spieler verkauft zu 120 % des Werts

    private String name;
    private String kategorie;
    private int basisPreis;
    private int haltbarkeit; // 0 bis 100
    private int seltenheit; // 1, 2 oder 3

    public Item(String name, String kategorie, int basisPreis, int haltbarkeit, int seltenheit) {
        this.name = name;
        this.kategorie = kategorie;
        this.basisPreis = basisPreis;
        this.haltbarkeit = begrenzeHaltbarkeit(haltbarkeit);
        this.seltenheit = Math.max(1, Math.min(3, seltenheit));
    }

    // Kürzere Konstruktoren (Kategorie "Sonstiges")
    public Item(String name, int basisPreis, int haltbarkeit, int seltenheit) {
        this(name, "Sonstiges", basisPreis, haltbarkeit, seltenheit);
    }

    public Item(String name, int basisPreis) {
        this(name, basisPreis, 100, 1);
    }

    // ---------- Preise ----------

    /** Aktueller Wert des Items (Basispreis x Zustand x Seltenheit). */
    public int berechnePreis() {
        double faktor = haltbarkeit / 100.0;
        return (int) Math.round(basisPreis * faktor * seltenheitsFaktor());
    }

    /** Preis, den der Spieler zahlt, wenn er das Item einem NPC abkauft. */
    public int berechneAnkaufspreis() {
        return (int) Math.round(berechnePreis() * ANKAUF_FAKTOR);
    }

    /** Preis, den der Spieler verlangen kann, wenn er das Item verkauft. */
    public int berechneVerkaufspreis() {
        return (int) Math.round(berechnePreis() * VERKAUF_FAKTOR);
    }

    /**
     * Wert des Items in perfektem Zustand (100 %). Die Werkstatt braucht das für
     * die Kosten.
     */
    public int berechneNeuwert() {
        return (int) Math.round(basisPreis * seltenheitsFaktor());
    }

    private double seltenheitsFaktor() {
        switch (seltenheit) {
            case 2:
                return 1.5;
            case 3:
                return 2.5;
            default:
                return 1.0;
        }
    }

    // ---------- Zustand ----------

    /** Das Item nutzt sich ab (z. B. durch Kampf oder über Nacht). */
    public void abnutzen(int punkte) {
        haltbarkeit = begrenzeHaltbarkeit(haltbarkeit - punkte);
    }

    /**
     * Wie stark sich das Item über Nacht abnutzt:
     * Tränke verderben doppelt so schnell, Schmuck nur halb so schnell.
     */
    public double getAbnutzungsFaktor() {
        if (kategorie.equals(TRANK)) {
            return 2.0;
        }
        if (kategorie.equals(SCHMUCK)) {
            return 0.5;
        }
        return 1.0;
    }

    /** Setzt die Haltbarkeit wieder auf 100 (wird von der Werkstatt benutzt). */
    public void reparieren() {
        haltbarkeit = 100;
    }

    /** Teilreparatur: stellt eine bestimmte Anzahl Prozentpunkte wieder her. */
    public void reparieren(int punkte) {
        haltbarkeit = begrenzeHaltbarkeit(haltbarkeit + punkte);
    }

    public boolean istKaputt() {
        return haltbarkeit == 0;
    }

    /** Beschreibt den Zustand in Worten, passt gut zu Dialogen. */
    public String getZustandText() {
        if (haltbarkeit >= 90)
            return "Neuwertig";
        if (haltbarkeit >= 70)
            return "Gut";
        if (haltbarkeit >= 40)
            return "Abgenutzt";
        if (haltbarkeit >= 10)
            return "Fast kaputt";
        return "Schrott";
    }

    public String getSeltenheitText() {
        switch (seltenheit) {
            case 2:
                return "Selten";
            case 3:
                return "Legendär";
            default:
                return "Gewöhnlich";
        }
    }

    // Hilfsmethode: Haltbarkeit immer zwischen 0 und 100 halten
    private int begrenzeHaltbarkeit(int wert) {
        return Math.max(0, Math.min(100, wert));
    }

    // ---------- Getter ----------

    public String getName() {
        return name;
    }

    public String getKategorie() {
        return kategorie;
    }

    public int getBasisPreis() {
        return basisPreis;
    }

    public int getHaltbarkeit() {
        return haltbarkeit;
    }

    public int getSeltenheit() {
        return seltenheit;
    }

    // ---------- Ausgabe ----------

    @Override
    public String toString() {
        return name + " (" + kategorie + ", " + getSeltenheitText() + ") - Zustand: "
                + haltbarkeit + "% (" + getZustandText() + ") - Wert: "
                + berechnePreis() + " Gold";
    }
}