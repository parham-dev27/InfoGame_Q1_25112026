/**
 * Der Spieler: ein gefangener Mensch, der für das Monster als Händler arbeitet.
 * Er hat Geld und ein Lager.
 */
public class Spieler {

    private String name;
    private int geld;
    private Lager lager;

    public Spieler(String name, int startGeld, int lagerKapazitaet) {
        this.name = name;
        this.geld = startGeld;
        this.lager = new Lager(lagerKapazitaet);
    }

    // ---------- Handeln ----------

    /**
     * Der Spieler KAUFT ein Item (z. B. von einem NPC, der etwas loswerden will).
     * Klappt nur, wenn genug Geld da ist UND Platz im Lager.
     * Gibt true zurück, wenn der Kauf geklappt hat.
     */
    public boolean kaufen(Item item, int preis) {
        if (!hatGenugGeld(preis)) {
            return false;
        }
        if (lager.istVoll()) {
            return false;
        }
        geld -= preis;
        lager.hinzufuegen(item);
        return true;
    }

    /**
     * Der Spieler VERKAUFT ein Item aus seinem Lager (z. B. an einen NPC).
     * Klappt nur, wenn das Item wirklich im Lager liegt.
     * Gibt true zurück, wenn der Verkauf geklappt hat.
     */
    public boolean verkaufen(Item item, int preis) {
        if (!lager.entfernen(item)) {
            return false;
        }
        geld += preis;
        return true;
    }

    // ---------- Geld ----------

    public boolean hatGenugGeld(int betrag) {
        return geld >= betrag;
    }

    /** Zahlt einen Betrag (z. B. für die Werkstatt). false, wenn zu wenig Geld. */
    public boolean bezahlen(int betrag) {
        if (!hatGenugGeld(betrag)) {
            return false;
        }
        geld -= betrag;
        return true;
    }

    public void geldErhalten(int betrag) {
        geld += betrag;
    }

    // ---------- Getter ----------

    public String getName() {
        return name;
    }

    public int getGeld() {
        return geld;
    }

    public Lager getLager() {
        return lager;
    }

    // ---------- Ausgabe ----------

    public void statusAnzeigen() {
        System.out.println("=== " + name + " ===");
        System.out.println("Geld: " + geld + " Gold");
        lager.anzeigen();
    }
}