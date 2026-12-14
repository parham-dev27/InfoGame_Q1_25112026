import java.util.ArrayList;

/**
 * Das Lager des Spielers. Es hat nur begrenzt Platz,
 * deshalb muss man überlegen, was man kauft.
 */
public class Lager {

    private ArrayList<Item> items;
    private int kapazitaet;

    public Lager(int kapazitaet) {
        this.items = new ArrayList<>();
        this.kapazitaet = kapazitaet;
    }

    // ---------- Items hinzufügen / entfernen ----------

    /** Legt ein Item ins Lager. Gibt false zurück, wenn kein Platz mehr ist. */
    public boolean hinzufuegen(Item item) {
        if (istVoll()) {
            return false;
        }
        items.add(item);
        return true;
    }

    /**
     * Entfernt genau dieses Item. Gibt false zurück, wenn es nicht im Lager ist.
     */
    public boolean entfernen(Item item) {
        return items.remove(item);
    }

    // ---------- Suchen ----------

    /** Gibt true zurück, wenn ein Item mit diesem Namen im Lager liegt. */
    public boolean hatItem(String name) {
        return findeItem(name) != null;
    }

    /**
     * Sucht ein Item nach Namen (Groß-/Kleinschreibung egal).
     * Gibt null zurück, wenn nichts gefunden wurde.
     * Gibt es mehrere, wird das mit dem besten Zustand genommen.
     */
    public Item findeItem(String name) {
        Item bestes = null;
        for (Item item : items) {
            if (item.getName().equalsIgnoreCase(name)) {
                if (bestes == null || item.getHaltbarkeit() > bestes.getHaltbarkeit()) {
                    bestes = item;
                }
            }
        }
        return bestes;
    }

    /**
     * Alle Items mit diesem Namen, die mindestens den geforderten Zustand haben.
     */
    public ArrayList<Item> findeAlle(String name, int minZustand) {
        ArrayList<Item> treffer = new ArrayList<>();
        for (Item item : items) {
            if (item.getName().equalsIgnoreCase(name) && item.getHaltbarkeit() >= minZustand) {
                treffer.add(item);
            }
        }
        return treffer;
    }

    /** Gibt das Item an der Stelle index zurück (0 = erstes), sonst null. */
    public Item getItem(int index) {
        if (index < 0 || index >= items.size()) {
            return null;
        }
        return items.get(index);
    }

    // ---------- Infos ----------

    public boolean istVoll() {
        return items.size() >= kapazitaet;
    }

    public boolean istLeer() {
        return items.isEmpty();
    }

    public int getAnzahl() {
        return items.size();
    }

    public int getKapazitaet() {
        return kapazitaet;
    }

    /** Summe aller Itemwerte im Lager. */
    public int berechneGesamtwert() {
        int summe = 0;
        for (Item item : items) {
            summe += item.berechnePreis();
        }
        return summe;
    }

    /** Alle Items abnutzen, z. B. über Nacht. */
    public void alleAbnutzen(int punkte) {
        for (Item item : items) {
            item.abnutzen(punkte);
        }
    }

    // ---------- Ausgabe ----------

    public void anzeigen() {
        System.out.println("--- Dein Lager (" + items.size() + "/" + kapazitaet + ") ---");
        if (items.isEmpty()) {
            System.out.println("Das Lager ist leer.");
        } else {
            for (int i = 0; i < items.size(); i++) {
                System.out.println((i + 1) + ". " + items.get(i));
            }
            System.out.println("Gesamtwert: " + berechneGesamtwert() + " Gold");
        }
    }
}