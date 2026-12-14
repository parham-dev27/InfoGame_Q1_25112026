/**
 * Die Werkstatt: Hier kann der Spieler Items gegen Geld reparieren.
 *
 * Die Kosten hängen vom Item ab:
 * Sie betragen 40 % des Werts, den das Item durch die Reparatur gewinnt.
 * Seltene Items sind also teurer zu reparieren, aber die Reparatur lohnt sich
 * trotzdem fast immer.
 */
public class Werkstatt {

    public static final double KOSTEN_FAKTOR = 0.4;

    /**
     * Kosten, um ein Item um "punkte" Prozent zu reparieren (nie mehr als bis 100
     * %).
     */
    public int berechneKosten(Item item, int punkte) {
        int echtePunkte = Math.min(punkte, 100 - item.getHaltbarkeit());
        if (echtePunkte <= 0) {
            return 0;
        }
        double wertzuwachs = item.berechneNeuwert() * echtePunkte / 100.0;
        return Math.max(1, (int) Math.round(wertzuwachs * KOSTEN_FAKTOR));
    }

    /**
     * Repariert das Item und zieht das Geld ab.
     * Gibt false zurück, wenn nichts zu reparieren ist oder das Geld nicht reicht.
     */
    public boolean reparieren(Item item, Spieler spieler, int punkte) {
        int echtePunkte = Math.min(punkte, 100 - item.getHaltbarkeit());
        if (echtePunkte <= 0) {
            return false;
        }
        int kosten = berechneKosten(item, echtePunkte);
        if (!spieler.bezahlen(kosten)) {
            return false;
        }
        item.reparieren(echtePunkte);
        return true;
    }
}