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

    /**
     * Alle Items abnutzen, z. B. über Nacht. Tränke verderben schneller, Schmuck
     * langsamer.
     */
    public void alleAbnutzen(int punkte) {
        for (Item item : items) {
            item.abnutzen((int) Math.round(punkte * item.getAbnutzungsFaktor()));
        }
    }

    // ---------- Sortieren (Bubble Sort) ----------

    public static final int SORT_NAME = 1;
    public static final int SORT_WERT = 2;
    public static final int SORT_ZUSTAND = 3;

    /**
     * Sortiert das Lager mit Bubble Sort.
     * Dabei werden immer zwei benachbarte Items verglichen und getauscht,
     * wenn sie in der falschen Reihenfolge stehen. Das wiederholt sich,
     * bis nichts mehr getauscht werden muss.
     */
    public void sortieren(int kriterium, boolean aufsteigend) {
        int n = items.size();
        for (int runde = 0; runde < n - 1; runde++) {
            boolean getauscht = false;
            for (int j = 0; j < n - 1 - runde; j++) {
                int vergleich = vergleiche(items.get(j), items.get(j + 1), kriterium);
                boolean falscheReihenfolge = aufsteigend ? (vergleich > 0) : (vergleich < 0);
                if (falscheReihenfolge) {
                    Item temp = items.get(j);
                    items.set(j, items.get(j + 1));
                    items.set(j + 1, temp);
                    getauscht = true;
                }
            }
            if (!getauscht) {
                break; // schon sortiert: früher aufhören
            }
        }
    }

    /** Negativ: a kommt vor b. Null: gleich. Positiv: b kommt vor a. */
    private int vergleiche(Item a, Item b, int kriterium) {
        switch (kriterium) {
            case SORT_WERT:
                return Integer.compare(a.berechnePreis(), b.berechnePreis());
            case SORT_ZUSTAND:
                return Integer.compare(a.getHaltbarkeit(), b.getHaltbarkeit());
            default:
                return a.getName().compareToIgnoreCase(b.getName());
        }
    }

    // ---------- Suchen ----------

    /**
     * Binäre Suche nach einem Itemnamen. Sie funktioniert nur in einer
     * sortierten Liste, deshalb wird das Lager vorher nach Name sortiert.
     * Dann wird immer die Mitte geprüft und die Suche auf die linke
     * oder rechte Hälfte eingegrenzt. Gibt alle Items mit diesem Namen zurück.
     */
    public ArrayList<Item> binaereSuche(String name) {
        sortieren(SORT_NAME, true);

        int links = 0;
        int rechts = items.size() - 1;
        int fund = -1;
        while (links <= rechts) {
            int mitte = (links + rechts) / 2;
            int vergleich = items.get(mitte).getName().compareToIgnoreCase(name);
            if (vergleich == 0) {
                fund = mitte;
                break;
            } else if (vergleich < 0) {
                links = mitte + 1; // gesuchter Name steht weiter hinten
            } else {
                rechts = mitte - 1; // gesuchter Name steht weiter vorne
            }
        }

        ArrayList<Item> treffer = new ArrayList<>();
        if (fund == -1) {
            return treffer;
        }
        // Items mit gleichem Namen stehen nebeneinander: links und rechts weitersuchen
        int start = fund;
        while (start > 0 && items.get(start - 1).getName().equalsIgnoreCase(name)) {
            start--;
        }
        int ende = fund;
        while (ende < items.size() - 1 && items.get(ende + 1).getName().equalsIgnoreCase(name)) {
            ende++;
        }
        for (int i = start; i <= ende; i++) {
            treffer.add(items.get(i));
        }
        return treffer;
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