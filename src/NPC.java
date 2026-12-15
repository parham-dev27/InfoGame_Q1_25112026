import java.util.Random;

/**
 * Ein Kunde, der in den Laden kommt.
 *
 * Es gibt zwei Typen:
 * - Verkäufer: will dem Spieler ein Item verkaufen (Spieler kauft)
 * - Käufer: will dem Spieler ein Item abkaufen (Spieler verkauft)
 *
 * Jeder NPC hat eine Persönlichkeit, die Preise, Geduld und Dialoge
 * beeinflusst.
 * Beim Verhandeln gibt es einen "aktuellen Preis" (was der NPC gerade sagt)
 * und einen versteckten "Grenzpreis" (mehr bzw. weniger geht nicht).
 */
public class NPC {

    // Ergebnisse einer Verhandlung
    public static final int ABSCHLUSS = 1;
    public static final int GEGENANGEBOT = 2;
    public static final int ABGEBROCHEN = 3;

    // Persönlichkeiten
    public static final int FREUNDLICH = 0;
    public static final int GEIZIG = 1;
    public static final int LAUNISCH = 2;

    private static final Random ZUFALL = new Random();

    private static final String[] NAMEN = {
            "Gorak", "Elsa", "Bruno", "Mira", "Tom",
            "Fenna", "Henrik", "Lia", "Odo", "Zara"
    };

    // Pro Persönlichkeit ein Wert (Index = FREUNDLICH, GEIZIG, LAUNISCH)
    private static final String[] STIMMUNG = { "freundlich", "geizig", "launisch" };
    private static final int[] GEDULD = { 4, 3, 2 };

    // Verkäufer: Startpreis und niedrigster akzeptierter Preis (Faktor vom
    // Itemwert)
    private static final double[] VK_FORDERUNG = { 1.0, 1.3, 1.15 };
    private static final double[] VK_MINIMUM = { 0.65, 0.85, 0.75 };

    // Käufer: erstes Gebot und höchster gezahlter Preis (Faktor vom Itemwert)
    private static final double[] KF_GEBOT = { 1.1, 0.8, 0.95 };
    private static final double[] KF_MAXIMUM = { 1.4, 1.1, 1.25 };

    // Dialoge: [Persönlichkeit][Variante]
    private static final String[][] BEGRUESSUNG = {
            { "Guten Tag! Schön, dich zu sehen.", "Hallo! Du hast einen netten Laden hier." },
            { "Ich hoffe, wir werden uns beim Preis einig.", "Ich achte genau auf mein Geld, das solltest du wissen." },
            { "Mach schnell, ich habe nicht ewig Zeit!", "Hmpf. Was starrst du mich so an?" }
    };
    private static final String[][] GEGENANGEBOT_TEXT = {
            { "Hmm, da müssen wir uns noch annähern. Wie wäre es hiermit?", "Ich komme dir ein Stück entgegen." },
            { "Pah, was für ein Preis! Aber gut, ein kleines Stück gehe ich mit.",
                    "So nicht! Das hier ist mein Angebot." },
            { "Willst du mich veräppeln? Na gut, ein letzter Versuch.", "Meine Geduld ist gleich am Ende!" }
    };
    private static final String[][] ABBRUCH_TEXT = {
            { "Schade, wir werden uns wohl nicht einig. Auf Wiedersehen!",
                    "Das wird nichts mehr. Ich wünsche dir noch einen schönen Tag." },
            { "Das lohnt sich nicht für mich. Ich gehe.", "Mit dir ist kein Geschäft zu machen. Ich bin weg." },
            { "Jetzt reicht's! Ich gehe!", "Ich lasse mich doch nicht für dumm verkaufen! Tschüss!" }
    };
    private static final String[][] ABSCHLUSS_TEXT = {
            { "Abgemacht! Es war mir ein Vergnügen.", "Einverstanden! Mit dir macht man gern Geschäfte." },
            { "Na gut, abgemacht. Aber das tut weh.",
                    "Abgemacht. Du verstehst es, mir das Geld aus der Tasche zu ziehen." },
            { "Abgemacht! Und jetzt hör auf zu feilschen!", "Schlag ein, und lass mich in Ruhe!" }
    };
    private static final String[][] ABLEHNUNG_TEXT = {
            { "Schade, vielleicht ein andermal.", "Nicht schlimm. Ich komme wieder." },
            { "Dann eben nicht. Dein Verlust.", "Pah, dein Pech. Anderswo zahlt man besser." },
            { "Du verschwendest meine Zeit!", "Unverschämtheit! Das wirst du bereuen!" }
    };
    private static final String[][] VERKAUFSSPRUCH = {
            { "Ich habe etwas, das dich interessieren könnte:", "Schau mal, was ich mitgebracht habe:" },
            { "Ein Schnäppchen, nur für dich:", "Ich verkaufe nicht billig, aber das hier ist es wert:" },
            { "Das hier will ich loswerden, und zwar sofort:", "Nimm es oder lass es:" }
    };
    private static final String[][] SUCHSPRUCH = {
            { "Ich suche etwas Bestimmtes: %s.", "Ich wäre sehr froh, wenn du Folgendes hättest: %s." },
            { "Ich suche: %s. Aber bitte zu einem anständigen Preis!",
                    "Ich brauche Folgendes, aber nicht zu teuer: %s." },
            { "Ich will: %s. Und zwar schnell!", "Her mit: %s, ich habe nicht ewig Zeit!" }
    };

    private String name;
    private boolean verkaeufer;
    private int persoenlichkeit;
    private int geduld;

    private Item item; // Verkäufer: das Item, das er anbietet
    private String gesuchterName; // Käufer: was er sucht
    private int minZustand; // Käufer: Mindestzustand in Prozent

    private int aktuellerPreis;
    private int grenzpreis;
    private int abschlussPreis;

    private NPC(boolean verkaeufer) {
        this.name = NAMEN[ZUFALL.nextInt(NAMEN.length)];
        this.verkaeufer = verkaeufer;
        this.persoenlichkeit = ZUFALL.nextInt(3);
        this.geduld = GEDULD[persoenlichkeit];
    }

    // ---------- NPCs erzeugen ----------

    /** Erzeugt einen Verkäufer mit zufälligem Item. */
    public static NPC erzeugeVerkaeufer() {
        NPC npc = new NPC(true);
        npc.item = ItemKatalog.zufallsItem();
        int wert = npc.item.berechnePreis();
        npc.aktuellerPreis = Math.max(1, (int) Math.round(wert * VK_FORDERUNG[npc.persoenlichkeit]));
        npc.grenzpreis = Math.max(1, (int) Math.round(wert * VK_MINIMUM[npc.persoenlichkeit]));
        return npc;
    }

    /** Erzeugt einen Käufer, der ein bestimmtes Item sucht. */
    public static NPC erzeugeKaeufer(String gesuchterName) {
        NPC npc = new NPC(false);
        npc.gesuchterName = gesuchterName;
        int[] moeglicheZustaende = { 0, 30, 50, 70 };
        npc.minZustand = moeglicheZustaende[ZUFALL.nextInt(moeglicheZustaende.length)];
        return npc;
    }

    /**
     * Ein Käufer legt seine Preise fest, sobald der Spieler ein Item anbietet.
     * Der Preis hängt vom Wert des angebotenen Items ab.
     */
    public void interessiereFuer(Item angebotenesItem) {
        int wert = angebotenesItem.berechnePreis();
        aktuellerPreis = Math.max(1, (int) Math.round(wert * KF_GEBOT[persoenlichkeit]));
        grenzpreis = Math.max(aktuellerPreis, (int) Math.round(wert * KF_MAXIMUM[persoenlichkeit]));
    }

    // ---------- Verhandeln ----------

    /** Der Spieler nimmt den aktuellen Preis des NPCs an. */
    public void preisAnnehmen() {
        abschlussPreis = aktuellerPreis;
    }

    /**
     * Der Spieler macht einen Vorschlag (Verkäufer-NPC: was der Spieler zahlen
     * will,
     * Käufer-NPC: was der Spieler verlangt).
     * Gibt ABSCHLUSS, GEGENANGEBOT oder ABGEBROCHEN zurück.
     */
    public int verhandeln(int vorschlag) {
        if (verkaeufer) {
            // NPC verkauft: ihm reicht alles ab seinem Minimum
            if (vorschlag >= grenzpreis) {
                abschlussPreis = Math.min(vorschlag, aktuellerPreis);
                return ABSCHLUSS;
            }
            geduld--;
            if (geduld <= 0) {
                return ABGEBROCHEN;
            }
            // NPC senkt seinen Preis: die Hälfte des Weges zum Minimum
            aktuellerPreis = grenzpreis + (aktuellerPreis - grenzpreis) / 2;
            return GEGENANGEBOT;
        } else {
            // NPC kauft: er zahlt alles bis zu seinem Maximum
            if (vorschlag <= grenzpreis) {
                abschlussPreis = Math.max(vorschlag, aktuellerPreis);
                return ABSCHLUSS;
            }
            geduld--;
            if (geduld <= 0) {
                return ABGEBROCHEN;
            }
            // NPC erhöht sein Gebot: die Hälfte des Weges zum Maximum
            aktuellerPreis = aktuellerPreis + (grenzpreis - aktuellerPreis + 1) / 2;
            return GEGENANGEBOT;
        }
    }

    // ---------- Dialoge ----------

    public String begruessung() {
        return waehle(BEGRUESSUNG);
    }

    public String gegenangebot() {
        return waehle(GEGENANGEBOT_TEXT);
    }

    public String abbruch() {
        return waehle(ABBRUCH_TEXT);
    }

    public String zusage() {
        return waehle(ABSCHLUSS_TEXT);
    }

    public String ablehnung() {
        return waehle(ABLEHNUNG_TEXT);
    }

    public String verkaufsspruch() {
        return waehle(VERKAUFSSPRUCH);
    }

    /** Satz, mit dem ein Käufer sein gesuchtes Item nennt. */
    public String suchspruch(String wunsch) {
        return String.format(waehle(SUCHSPRUCH), wunsch);
    }

    private String waehle(String[][] texte) {
        String[] varianten = texte[persoenlichkeit];
        return varianten[ZUFALL.nextInt(varianten.length)];
    }

    // ---------- Getter ----------

    public String getName() {
        return name;
    }

    public boolean istVerkaeufer() {
        return verkaeufer;
    }

    public String getStimmung() {
        return STIMMUNG[persoenlichkeit];
    }

    public Item getItem() {
        return item;
    }

    public String getGesuchterName() {
        return gesuchterName;
    }

    public int getMinZustand() {
        return minZustand;
    }

    public int getAktuellerPreis() {
        return aktuellerPreis;
    }

    public int getAbschlussPreis() {
        return abschlussPreis;
    }
}