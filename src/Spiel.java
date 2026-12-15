import java.util.ArrayList;
import java.util.Random;

/**
 * Steuert den Spielablauf: Menü, Kunden, Werkstatt, Tageslogik und Enden.
 *
 * Die Texte stehen in Story und Monster, die Eingaben in Eingabe,
 * hier ist nur der Ablauf.
 */
public class Spiel {

    // ---------- Spielregeln (hier kann man das Balancing ändern) ----------
    public static final int ZIEL_GELD = 500; // so viel kostet die Freiheit
    public static final int MAX_TAGE = 20;
    public static final int START_GELD = 100;
    public static final int LAGER_PLAETZE = 10;
    public static final int MIN_KUNDEN = 4; // Kunden pro Tag (mindestens)
    public static final int MAX_KUNDEN = 6; // Kunden pro Tag (höchstens)
    public static final int TEIL_REPARATUR = 25; // Prozentpunkte bei Teilreparatur
    public static final int FLUCHT_VERLUST = 40; // Prozent Geld, die ein misslungener Fluchtversuch kostet

    private Eingabe eingabe;
    private Random zufall;
    private Spieler spieler;
    private Werkstatt werkstatt;

    private int tag;
    private int kundenHeute;
    private int kundenMaxHeute;
    private int geldTagesbeginn;
    private boolean spielLaeuft;

    public Spiel(Eingabe eingabe) {
        this.eingabe = eingabe;
        zufall = new Random();
        werkstatt = new Werkstatt();
        tag = 1;
        spielLaeuft = true;
    }

    // ==========================================================
    // Spielstart und Hauptschleife
    // ==========================================================

    public void starten() {
        Story.intro(eingabe, ZIEL_GELD, MAX_TAGE);

        String name = eingabe.textLesen("Wie heißt du? ", "Fremder", 20);
        System.out.println("\"" + name + "... was für ein lächerlicher Name. Fang an zu arbeiten!\"");
        spieler = new Spieler(name, START_GELD, LAGER_PLAETZE);

        // Zum Start ein paar Items im Lager, damit gleich Käufer etwas finden
        spieler.getLager().hinzufuegen(new Item("Schwert", 100, 80, 1));
        spieler.getLager().hinzufuegen(new Item("Elfenbogen", 150, 60, 2));

        tagBeginnen();

        while (spielLaeuft) {
            hauptmenuAnzeigen();
            int wahl = eingabe.zahlLesen(1, 7);
            menuAuswerten(wahl);

            if (spielLaeuft && istPleite()) {
                Story.endePleite(spieler.getName());
                spielLaeuft = false;
            }
        }
    }

    private void hauptmenuAnzeigen() {
        int geld = spieler.getGeld();

        System.out.println("\n=====================================");
        System.out.println("Tag " + tag + "/" + MAX_TAGE
                + "  |  Geld: " + geld + "/" + ZIEL_GELD + " Gold"
                + "  |  Kunden: " + kundenHeute + "/" + kundenMaxHeute);
        System.out.println("=====================================");
        if (geld >= ZIEL_GELD) {
            System.out.println("*** Du hast genug Gold! Wähle 5, um dich freizukaufen. ***");
        }
        System.out.println("1. Lager ansehen");
        System.out.println("2. Werkstatt besuchen");
        System.out.println("3. Nächsten Kunden empfangen");
        System.out.println("4. Tag beenden");
        System.out.println("5. Dich freikaufen (" + ZIEL_GELD + " Gold)");
        System.out.println("6. Fluchtversuch wagen (Chance: " + fluchtChance() + "%)");
        System.out.println("7. Spiel beenden");
    }

    private void menuAuswerten(int wahl) {
        switch (wahl) {
            case 1:
                System.out.println();
                spieler.getLager().anzeigen();
                break;
            case 2:
                werkstattBesuchen();
                break;
            case 3:
                kundeEmpfangen();
                break;
            case 4:
                tagBeenden();
                break;
            case 5:
                freikaufen();
                break;
            case 6:
                fluchtVersuch();
                break;
            case 7:
                spielLaeuft = false;
                break;
        }
    }

    // ==========================================================
    // Schritt 8: Enden
    // ==========================================================

    /** Gutes Ende: Der Spieler zahlt das Monster aus. */
    private void freikaufen() {
        int fehlt = ZIEL_GELD - spieler.getGeld();
        if (fehlt > 0) {
            System.out.println("\nMonster: \"Du willst dich freikaufen? Mit DEM Geld? "
                    + "Dir fehlen noch " + fehlt + " Gold.\"");
            return;
        }
        Story.endeFreikauf(spieler.getName(), spieler.getGeld(), tag, MAX_TAGE);
        spielLaeuft = false;
    }

    /** Chance auf eine erfolgreiche Flucht: 10 % plus bis zu 40 % je nach Geld. */
    private int fluchtChance() {
        int bonus = Math.min(40, spieler.getGeld() * 40 / ZIEL_GELD);
        return 10 + bonus;
    }

    /** Riskante Alternative: Wer Geld hat, ist schwerer zu fangen. */
    private void fluchtVersuch() {
        int verlust = spieler.getGeld() * FLUCHT_VERLUST / 100;
        System.out.println("\nDu überlegst, einfach wegzurennen.");
        System.out.println("Erfolgschance: " + fluchtChance() + "%");
        System.out.println("Bei Misserfolg verlierst du " + verlust + " Gold und der Tag ist vorbei.");
        System.out.println("1. Fluchtversuch wagen");
        System.out.println("2. Doch lieber nicht");

        if (eingabe.zahlLesen(1, 2) == 2) {
            return;
        }

        if (zufall.nextInt(100) < fluchtChance()) {
            Story.endeFlucht(spieler.getName());
            spielLaeuft = false;
        } else {
            spieler.bezahlen(verlust);
            System.out.println("\nDas Monster packt dich am Kragen und schleift dich zurück.");
            System.out.println("Es nimmt dir " + verlust + " Gold ab. Der Tag ist für dich vorbei.");
            tagBeenden();
        }
    }

    /** Pleite: nichts im Lager und praktisch kein Geld mehr, nichts geht mehr. */
    private boolean istPleite() {
        return spieler.getLager().istLeer() && spieler.getGeld() < 2;
    }

    // ==========================================================
    // Schritt 4 und 5: Kunden (NPCs)
    // ==========================================================

    private void kundeEmpfangen() {
        if (kundenHeute >= kundenMaxHeute) {
            System.out.println("\nHeute kommt niemand mehr in den Laden. Beende den Tag.");
            return;
        }
        kundenHeute++;
        NPC npc = naechsterKunde();

        System.out.println("\n--- Kunde " + kundenHeute + "/" + kundenMaxHeute + " ---");
        System.out.println(npc.getName() + " betritt den Laden und wirkt " + npc.getStimmung() + ".");
        System.out.println(npc.getName() + ": \"" + npc.begruessung() + "\"");

        if (npc.istVerkaeufer()) {
            verkaeuferBesuch(npc);
        } else {
            kaeuferBesuch(npc);
        }
    }

    /** Entscheidet, ob ein Verkäufer oder Käufer kommt (je nach Lager). */
    private NPC naechsterKunde() {
        Lager lager = spieler.getLager();
        if (lager.istLeer()) {
            return NPC.erzeugeVerkaeufer(); // nichts zu verkaufen: es kommt ein Verkäufer
        }
        if (lager.istVoll()) {
            return kaeuferFuerLager(); // kein Platz mehr: es kommt ein Käufer
        }
        if (zufall.nextBoolean()) {
            return NPC.erzeugeVerkaeufer();
        }
        return kaeuferFuerLager();
    }

    /** Käufer: in 70 % der Fälle sucht er etwas, das der Spieler wirklich hat. */
    private NPC kaeuferFuerLager() {
        Lager lager = spieler.getLager();
        String wunsch;
        if (!lager.istLeer() && zufall.nextInt(100) < 70) {
            wunsch = lager.getItem(zufall.nextInt(lager.getAnzahl())).getName();
        } else {
            wunsch = ItemKatalog.zufallsName();
        }
        return NPC.erzeugeKaeufer(wunsch);
    }

    // ---------- NPC verkauft, Spieler kauft ----------

    private void verkaeuferBesuch(NPC npc) {
        Item item = npc.getItem();
        System.out.println(npc.getName() + ": \"" + npc.verkaufsspruch() + "\"");
        System.out.println("  " + item);

        boolean fertig = false;
        while (!fertig) {
            System.out.println("\n" + npc.getName() + " verlangt " + npc.getAktuellerPreis()
                    + " Gold. (Du hast " + spieler.getGeld() + " Gold)");
            System.out.println("1. Annehmen");
            System.out.println("2. Verhandeln");
            System.out.println("3. Ablehnen");
            int wahl = eingabe.zahlLesen(1, 3);

            if (wahl == 1) {
                npc.preisAnnehmen();
                fertig = spielerKauft(npc);
            } else if (wahl == 2) {
                System.out.println("Wie viel Gold bietest du?");
                int angebot = eingabe.zahlLesen(1, 100000);
                int ergebnis = npc.verhandeln(angebot);

                if (ergebnis == NPC.ABSCHLUSS) {
                    System.out.println(npc.getName() + ": \"" + npc.zusage() + "\"");
                    fertig = spielerKauft(npc);
                } else if (ergebnis == NPC.GEGENANGEBOT) {
                    System.out.println(npc.getName() + ": \"" + npc.gegenangebot() + "\"");
                } else {
                    System.out.println(npc.getName() + ": \"" + npc.abbruch() + "\"");
                    fertig = true;
                }
            } else {
                System.out.println(npc.getName() + ": \"" + npc.ablehnung() + "\"");
                fertig = true;
            }
        }
    }

    /** Führt den Kauf aus. Gibt true zurück, wenn er geklappt hat. */
    private boolean spielerKauft(NPC npc) {
        int preis = npc.getAbschlussPreis();
        if (!spieler.hatGenugGeld(preis)) {
            System.out.println("Du hast nicht genug Geld! (" + preis + " Gold nötig)");
            return false;
        }
        if (spieler.getLager().istVoll()) {
            System.out.println("Dein Lager ist voll!");
            return false;
        }
        spieler.kaufen(npc.getItem(), preis);
        System.out.println("Gekauft: " + npc.getItem().getName() + " für " + preis
                + " Gold. Du hast jetzt " + spieler.getGeld() + " Gold.");
        return true;
    }

    // ---------- NPC kauft, Spieler verkauft ----------

    private void kaeuferBesuch(NPC npc) {
        Lager lager = spieler.getLager();
        String wunsch = npc.getGesuchterName();
        int min = npc.getMinZustand();

        String bedingung = (min > 0) ? wunsch + " (mindestens " + min + "% Zustand)" : wunsch;
        System.out.println(npc.getName() + ": \"" + npc.suchspruch(bedingung) + "\"");

        ArrayList<Item> passend = lager.findeAlle(wunsch, min);
        if (passend.isEmpty()) {
            if (!lager.findeAlle(wunsch, 0).isEmpty()) {
                System.out.println("Dein " + wunsch + " ist zu abgenutzt. (Tipp: Werkstatt!)");
            } else {
                System.out.println("Du: \"Tut mir leid, das habe ich nicht.\"");
            }
            System.out.println(npc.getName() + " geht enttäuscht weg.");
            return;
        }

        System.out.println("\nDas kannst du anbieten:");
        for (int i = 0; i < passend.size(); i++) {
            System.out.println((i + 1) + ". " + passend.get(i));
        }
        System.out.println("0. Nichts anbieten");
        int auswahl = eingabe.zahlLesen(0, passend.size());
        if (auswahl == 0) {
            System.out.println(npc.getName() + " geht enttäuscht weg.");
            return;
        }

        Item item = passend.get(auswahl - 1);
        npc.interessiereFuer(item);

        boolean fertig = false;
        while (!fertig) {
            System.out.println("\n" + npc.getName() + " bietet " + npc.getAktuellerPreis()
                    + " Gold für " + item.getName() + ".");
            System.out.println("1. Verkaufen");
            System.out.println("2. Verhandeln");
            System.out.println("3. Ablehnen");
            int wahl = eingabe.zahlLesen(1, 3);

            if (wahl == 1) {
                npc.preisAnnehmen();
                spielerVerkauft(npc, item);
                fertig = true;
            } else if (wahl == 2) {
                System.out.println("Wie viel Gold verlangst du?");
                int forderung = eingabe.zahlLesen(1, 100000);
                int ergebnis = npc.verhandeln(forderung);

                if (ergebnis == NPC.ABSCHLUSS) {
                    System.out.println(npc.getName() + ": \"" + npc.zusage() + "\"");
                    spielerVerkauft(npc, item);
                    fertig = true;
                } else if (ergebnis == NPC.GEGENANGEBOT) {
                    System.out.println(npc.getName() + ": \"" + npc.gegenangebot() + "\"");
                } else {
                    System.out.println(npc.getName() + ": \"" + npc.abbruch() + "\"");
                    fertig = true;
                }
            } else {
                System.out.println(npc.getName() + ": \"" + npc.ablehnung() + "\"");
                fertig = true;
            }
        }
    }

    private void spielerVerkauft(NPC npc, Item item) {
        int preis = npc.getAbschlussPreis();
        spieler.verkaufen(item, preis);
        System.out.println("Verkauft: " + item.getName() + " für " + preis
                + " Gold. Du hast jetzt " + spieler.getGeld() + " Gold.");
    }

    // ==========================================================
    // Schritt 6: Werkstatt
    // ==========================================================

    private void werkstattBesuchen() {
        Lager lager = spieler.getLager();
        System.out.println("\n--- Werkstatt ---");
        System.out.println("Grum, der Werkstattmeister, brummt: \"Kaputtes Zeug? Her damit. Aber nicht umsonst.\"");

        if (lager.istLeer()) {
            System.out.println("Du hast nichts im Lager, das repariert werden könnte.");
            return;
        }

        boolean fertig = false;
        while (!fertig) {
            System.out.println("\nDein Geld: " + spieler.getGeld() + " Gold");
            for (int i = 0; i < lager.getAnzahl(); i++) {
                Item item = lager.getItem(i);
                int fehlend = 100 - item.getHaltbarkeit();
                String info = (fehlend == 0)
                        ? "keine Reparatur nötig"
                        : "komplett reparieren: " + werkstatt.berechneKosten(item, fehlend) + " Gold";
                System.out.println((i + 1) + ". " + item + "  >> " + info);
            }
            System.out.println("0. Werkstatt verlassen");

            int auswahl = eingabe.zahlLesen(0, lager.getAnzahl());
            if (auswahl == 0) {
                fertig = true;
            } else {
                itemReparieren(lager.getItem(auswahl - 1));
            }
        }
        System.out.println("Grum: \"Und komm nicht mit Schrott zurück!\"");
    }

    private void itemReparieren(Item item) {
        int fehlend = 100 - item.getHaltbarkeit();
        if (fehlend == 0) {
            System.out.println("Grum: \"Das Ding ist doch wie neu!\"");
            return;
        }

        boolean teilMoeglich = fehlend > TEIL_REPARATUR;
        System.out.println("\n" + item.getName() + " (Zustand " + item.getHaltbarkeit() + "%)");
        System.out.println("1. Komplett reparieren (+" + fehlend + "%) - "
                + werkstatt.berechneKosten(item, fehlend) + " Gold");
        if (teilMoeglich) {
            System.out.println("2. Teilreparatur (+" + TEIL_REPARATUR + "%) - "
                    + werkstatt.berechneKosten(item, TEIL_REPARATUR) + " Gold");
        }
        int zurueck = teilMoeglich ? 3 : 2;
        System.out.println(zurueck + ". Zurück");

        int wahl = eingabe.zahlLesen(1, zurueck);
        if (wahl == zurueck) {
            return;
        }
        int punkte = (wahl == 1) ? fehlend : TEIL_REPARATUR;
        int kosten = werkstatt.berechneKosten(item, punkte);

        if (werkstatt.reparieren(item, spieler, punkte)) {
            System.out.println("Grum hämmert drauflos... " + item.getName() + " hat jetzt "
                    + item.getHaltbarkeit() + "% Zustand. (-" + kosten + " Gold)");
        } else {
            System.out.println("Grum: \"Ohne Gold kein Hammer! Das kostet " + kosten + " Gold.\"");
        }
    }

    // ==========================================================
    // Schritt 7: Tagessystem
    // ==========================================================

    /**
     * Bereitet einen neuen Tag vor: Kundenzahl auswürfeln, Geld merken, Story
     * zeigen.
     */
    private void tagBeginnen() {
        kundenHeute = 0;
        kundenMaxHeute = MIN_KUNDEN + zufall.nextInt(MAX_KUNDEN - MIN_KUNDEN + 1);
        geldTagesbeginn = spieler.getGeld();

        System.out.println("\n=== Tag " + tag + " beginnt ===");
        String ereignis = Story.tagesAnfang(tag, MAX_TAGE, spieler.getGeld(), ZIEL_GELD);
        if (!ereignis.isEmpty()) {
            System.out.println(ereignis);
        }
    }

    private void tagBeenden() {
        int bilanz = spieler.getGeld() - geldTagesbeginn;

        System.out.println("\nDer Tag ist zu Ende.");
        System.out.println("\n--- Tagesbericht Tag " + tag + " ---");
        System.out.println("Kunden bedient: " + kundenHeute + "/" + kundenMaxHeute);
        System.out.println("Bilanz heute:   " + (bilanz > 0 ? "+" : "") + bilanz + " Gold");
        System.out.println("Geld:           " + spieler.getGeld() + "/" + ZIEL_GELD + " Gold");

        System.out.println("\nDas Monster stampft herein und schaut sich deine Kasse an...");
        System.out.println("Monster: \"" + Monster.tagesKommentar(bilanz, spieler.getGeld(),
                ZIEL_GELD, MAX_TAGE - tag) + "\"");

        nachtAbnutzung();

        tag++;
        if (tag > MAX_TAGE) {
            zeitAbgelaufen();
        } else {
            tagBeginnen();
        }
    }

    /**
     * Nach dem letzten Tag: Wer genug Gold hat, kommt frei, sonst bleibt er
     * gefangen.
     */
    private void zeitAbgelaufen() {
        if (spieler.getGeld() >= ZIEL_GELD) {
            System.out.println("\nDas Monster zählt dein Gold nach und knurrt: \"Na gut. Ich halte mein Wort.\"");
            Story.endeFreikauf(spieler.getName(), spieler.getGeld(), MAX_TAGE, MAX_TAGE);
        } else {
            Story.endeZeit(spieler.getName(), spieler.getGeld(), ZIEL_GELD);
        }
        spielLaeuft = false;
    }

    /** Über Nacht verlieren alle Items im Lager etwas Zustand. */
    private void nachtAbnutzung() {
        if (spieler.getLager().istLeer()) {
            return;
        }
        int punkte = 2 + zufall.nextInt(5); // 2 bis 6 Prozent
        spieler.getLager().alleAbnutzen(punkte);
        System.out.println("\nÜber Nacht nutzen sich deine Items um " + punkte
                + "% ab. (Feuchtigkeit und Ratten...)");
    }
}