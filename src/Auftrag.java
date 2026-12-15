/**
 * Ein Auftrag am Auftragsbrett.
 *
 * Wenn ein Kunde nichts Passendes findet, hinterlässt er manchmal einen
 * Auftrag:
 * "Ich suche ein Schwert, ich komme in ein paar Tagen wieder."
 * Wer das Item rechtzeitig liefert, bekommt einen festen Preis (ohne
 * Verhandeln)
 * und dieser liegt über dem normalen Wert.
 */
public class Auftrag {

    public static final double PREIS_FAKTOR = 1.3; // zahlt 130 % vom Warenwert

    private String kundenName;
    private String itemName;
    private int minZustand;
    private int tageUebrig;

    public Auftrag(String kundenName, String itemName, int minZustand, int tageUebrig) {
        this.kundenName = kundenName;
        this.itemName = itemName;
        this.minZustand = minZustand;
        this.tageUebrig = tageUebrig;
    }

    /** Erfüllt das Item den Auftrag (richtiger Name und guter Zustand)? */
    public boolean passt(Item item) {
        return item.getName().equalsIgnoreCase(itemName) && item.getHaltbarkeit() >= minZustand;
    }

    /** Was der Kunde für dieses Item zahlt. */
    public int berechneAuszahlung(Item item) {
        return (int) Math.round(item.berechnePreis() * PREIS_FAKTOR);
    }

    /** Ein Tag vergeht. */
    public void tagVergeht() {
        tageUebrig--;
    }

    public boolean istAbgelaufen() {
        return tageUebrig <= 0;
    }

    public String getKundenName() {
        return kundenName;
    }

    public String getItemName() {
        return itemName;
    }

    public int getMinZustand() {
        return minZustand;
    }

    @Override
    public String toString() {
        String zustand = (minZustand > 0) ? " (mindestens " + minZustand + "% Zustand)" : "";
        return kundenName + " sucht: " + itemName + zustand + " - noch " + tageUebrig + " Tag(e)";
    }
}