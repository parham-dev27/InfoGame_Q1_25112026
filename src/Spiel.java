import java.util.ArrayList;
import java.util.Random;

/**
 * Steuert den Spielablauf: Menü, Kunden, Aufträge, Werkstatt, Tageslogik und
 * Enden.
 *
 * Die Texte stehen in Story und Monster, die Eingaben in Eingabe,
 * hier ist nur der Ablauf.
 */
public class Spiel {

    // ---------- Spielregeln (hier kann man das Balancing ändern) ----------
    public static final int ZIEL_GELD = 900; // so viel kostet die Freiheit
    public static final int MAX_TAGE = 20;
    public static final int START_GELD = 100;
    public static final int LAGER_PLAETZE = 10;
    public static final int MIN_KUNDEN = 4; // Kunden pro Tag (mindestens)
    public static final int MAX_KUNDEN = 6; // Kunden pro Tag (höchstens)
    public static final int VERKAEUFER_CHANCE = 40; // Prozent Verkäufer (der Rest sind Käufer)
    public static final int TEIL_REPARATUR = 25; // Prozentpunkte bei Teilreparatur
    public static final int FLUCHT_VERLUST = 40; // Prozent Geld, die ein misslungener Fluchtversuch kostet
    public static final int MAX_AUFTRAEGE = 4; // so viele Aufträge passen ans Brett

    private Eingabe eingabe;
    private Random zufall;
    private Spieler spieler;
    private Werkstatt werkstatt;
    private ArrayList<Auftrag> auftraege;

    private int tag;
    private int kundenHeute;
    private int kundenMaxHeute;
    private int geldTagesbeginn;
    private String nachfrage; // heute gefragte Kategorie (oder null)
    private boolean spielLaeuft;

    public Spiel(Eingabe eingabe) {
        this.eingabe = eingabe;
        zufall = new Random();
        werkstatt = new Werkstatt();
        auftraege = new ArrayList<>();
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
        spieler.getLager().hinzufuegen(ItemKatalog.erzeuge("Schwert", 80, 1));
        spieler.getLager().hinzufuegen(ItemKatalog.erzeuge("Bogen", 60, 2));

        tagBeginnen();

        while (spielLaeuft) {
            hauptmenuAnzeigen();
            int wahl = eingabe.zahlLesen(1, 8);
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
                + "  |  Kunden: " + kundenHeute + "/" + kundenMaxHeute
                + "  |  Aufträge: " + auftraege.size());
        System.out.println("=====================================");
        if (geld >= ZIEL_GELD) {
            System.out.println("*** Du hast genug Gold! Wähle 6, um dich freizukaufen. ***");
        }
        System.out.println("1. Lager ansehen (sortieren, suchen)");
        System.out.println("2. Werkstatt besuchen");
        System.out.println("3. Nächsten Kunden empfangen");
        System.out.println("4. Auftragsbrett ansehen");
        System.out.println("5. Tag beenden");
        System.out.println("6. Dich freikaufen (" + ZIEL_GELD + " Gold)");
        System.out.println("7. Fluchtversuch wagen (Chance: " + fluchtChance() + "%)");
        System.out.println("8. Spiel beenden");
    }

    private void menuAuswerten(int wahl) {
        switch (wahl) {
            case 1:
                lagerVerwalten();
                break;
            case 2:
                werkstattBesuchen();
                break;
            case 3:
                kundeEmpfangen();
                break;
            case 4:
                auftragsbrettAnsehen();
                break;
            case 5:
                tagBeenden();
                break;
            case 6:
                freikaufen();
                break;
            case 7:
                fluchtVersuch();
                break;
            case 8:
                spielLaeuft = false;
                break;
        }
    }

    // ==========================================================
    // Lager: Sortieren und Suchen
    // ==========================================================

    private void lagerVerwalten() {
        Lager lager = spieler.getLager();

        boolean fertig = false;
        while (!fertig) {
            System.out.println();
            lager.anzeigen();
            if (lager.istLeer()) {
                return;
            }

            System.out.println("\n1. Nach Name sortieren (A bis Z)");
            System.out.println("2. Nach Wert sortieren (teuerste zuerst)");
            System.out.println("3. Nach Zustand sortieren (schlechteste zuerst)");
            System.out.println("4. Item suchen (nach Name)");
            System.out.println("0. Zurück");

            int wahl = eingabe.zahlLesen(0, 4);
            if (wahl == 0) {
                fertig = true;
            } else if (wahl == 1) {
                lager.sortieren(Lager.SORT_NAME, true);
            } else if (wahl == 2) {
                lager.sortieren(Lager.SORT_WERT, false);
            } else if (wahl == 3) {
                lager.sortieren(Lager.SORT_ZUSTAND, true);
            } else {
                lagerDurchsuchen();
            }
        }
    }

    private void lagerDurchsuchen() {
        String name = eingabe.textLesen("Name des Items: ", "", 20);
        if (name.isEmpty()) {
            return;
        }
        // Die binäre Suche sortiert das Lager dabei nach Name
        ArrayList<Item> treffer = spieler.getLager().binaereSuche(name);
        if (treffer.isEmpty()) {
            System.out.println("Du hast kein Item mit dem Namen \"" + name + "\".");
        } else {
            System.out.println("Gefunden (" + treffer.size() + "):");
            for (Item item : treffer) {
                System.out.println("  " + item);
            }
        }
    }

    // ==========================================================
    // Enden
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
    // Kunden (NPCs)
    // ==========================================================

    private void kundeEmpfangen() {
        if (kundenHeute >= kundenMaxHeute) {
            System.out.println("\nHeute kommt niemand mehr in den Laden. Beende den Tag.");
            return;
        }
        kundenHeute++;
        NPC npc = naechsterKunde();

        System.out.println("\n--- Kunde " + kundenHeute + "/" + kundenMaxHeute + " ---");
        System.out.println(npc.getName() + " (" + npc.getBeruf() + ") betritt den Laden. "
                + "Wirkt " + npc.getVermoegenText() + " und " + npc.getStimmung() + ".");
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
            return NPC.erzeugeKaeufer(lager, nachfrage); // kein Platz mehr: es kommt ein Käufer
        }
        if (zufall.nextInt(100) < VERKAEUFER_CHANCE) {
            return NPC.erzeugeVerkaeufer();
        }
        return NPC.erzeugeKaeufer(lager, nachfrage);
    }

    // ---------- NPC verkauft, Spieler kauft ----------

    private void verkaeuferBesuch(NPC npc) {
        Item item = npc.getItem();
        System.out.println(npc.getName() + ": \"" + npc.verkaufsspruch() + "\"");
        System.out.println("  " + item);

        // Tipp, wenn für dieses Item ein Auftrag am Brett hängt
        for (Auftrag auftrag : auftraege) {
            if (auftrag.getItemName().equalsIgnoreCase(item.getName())) {
                System.out.println("  (Tipp: " + auftrag.getKundenName()
                        + " sucht genau dieses Item! Siehe Auftragsbrett.)");
            }
        }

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
        System.out.println(npc.getName() + ": \"" + npc.suchspruch(npc.getWunschText()) + "\"");

        ArrayList<Item> passend = passendeItems(npc);
        if (passend.isEmpty()) {
            keinPassendesItem(npc);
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

    /**
     * Sucht alle Items im Lager, die zum Wunsch des Käufers passen.
     * Bei einem Namen wird die binäre Suche benutzt, bei einer Kategorie
     * werden alle Items der Reihe nach durchgegangen (lineare Suche).
     */
    private ArrayList<Item> passendeItems(NPC npc) {
        ArrayList<Item> passend = new ArrayList<>();
        Lager lager = spieler.getLager();

        if (npc.hatNamenWunsch()) {
            for (Item item : lager.binaereSuche(npc.getGesuchterName())) {
                if (npc.passt(item)) {
                    passend.add(item);
                }
            }
        } else {
            for (int i = 0; i < lager.getAnzahl(); i++) {
                Item item = lager.getItem(i);
                if (npc.passt(item)) {
                    passend.add(item);
                }
            }
        }
        return passend;
    }

    /**
     * Der Spieler hat nichts Passendes: Hinweis, und manchmal bleibt ein Auftrag
     * zurück.
     */
    private void keinPassendesItem(NPC npc) {
        Lager lager = spieler.getLager();

        boolean zuAbgenutzt = false;
        for (int i = 0; i < lager.getAnzahl(); i++) {
            if (npc.passtOhneZustand(lager.getItem(i))) {
                zuAbgenutzt = true;
            }
        }

        if (zuAbgenutzt) {
            System.out.println("Dein Item ist zu abgenutzt. (Tipp: Werkstatt!)");
        } else {
            System.out.println("Du: \"Tut mir leid, das habe ich nicht.\"");
        }

        // Kunden mit einem konkreten Wunsch hinterlassen manchmal einen Auftrag
        boolean platz = auftraege.size() < MAX_AUFTRAEGE;
        if (!zuAbgenutzt && npc.hatNamenWunsch() && platz && zufall.nextInt(100) < 70) {
            Auftrag auftrag = new Auftrag(npc.getName(), npc.getGesuchterName(),
                    npc.getMinZustand(), 3 + zufall.nextInt(3));
            auftraege.add(auftrag);
            System.out.println(npc.getName() + ": \"Ich hinterlasse einen Auftrag am Brett. "
                    + "Ich schaue in ein paar Tagen wieder vorbei.\"");
            System.out.println("[Neuer Auftrag] " + auftrag);
        } else {
            System.out.println(npc.getName() + " geht enttäuscht weg.");
        }
    }

    private void spielerVerkauft(NPC npc, Item item) {
        int preis = npc.getAbschlussPreis();
        spieler.verkaufen(item, preis);
        System.out.println("Verkauft: " + item.getName() + " für " + preis
                + " Gold. Du hast jetzt " + spieler.getGeld() + " Gold.");
    }

    // ==========================================================
    // Auftragsbrett
    // ==========================================================

    private void auftragsbrettAnsehen() {
        System.out.println("\n--- Auftragsbrett ---");
        if (auftraege.isEmpty()) {
            System.out.println("Keine Aufträge. Kunden, die nichts Passendes finden, hinterlassen manchmal einen.");
            return;
        }

        int prozent = (int) Math.round(Auftrag.PREIS_FAKTOR * 100);
        System.out.println("Aufträge zahlen " + prozent + "% vom Warenwert, ohne Verhandeln.");
        for (int i = 0; i < auftraege.size(); i++) {
            System.out.println((i + 1) + ". " + auftraege.get(i));
        }
        System.out.println("0. Zurück");

        int wahl = eingabe.zahlLesen(0, auftraege.size());
        if (wahl > 0) {
            auftragErfuellen(auftraege.get(wahl - 1));
        }
    }

    private void auftragErfuellen(Auftrag auftrag) {
        // Binäre Suche nach dem Namen, dann nach Zustand filtern
        ArrayList<Item> passend = new ArrayList<>();
        for (Item item : spieler.getLager().binaereSuche(auftrag.getItemName())) {
            if (auftrag.passt(item)) {
                passend.add(item);
            }
        }

        if (passend.isEmpty()) {
            System.out.println("Du hast nichts, das den Auftrag erfüllt.");
            return;
        }

        System.out.println("\nWelches Item gibst du ab?");
        for (int i = 0; i < passend.size(); i++) {
            System.out.println((i + 1) + ". " + passend.get(i)
                    + "  >> " + auftrag.berechneAuszahlung(passend.get(i)) + " Gold");
        }
        System.out.println("0. Abbrechen");

        int wahl = eingabe.zahlLesen(0, passend.size());
        if (wahl == 0) {
            return;
        }

        Item item = passend.get(wahl - 1);
        int preis = auftrag.berechneAuszahlung(item);
        spieler.verkaufen(item, preis);
        auftraege.remove(auftrag);
        System.out.println(auftrag.getKundenName() + ": \"Genau, was ich gesucht habe! Danke!\"");
        System.out.println("Auftrag erfüllt: +" + preis + " Gold. Du hast jetzt " + spieler.getGeld() + " Gold.");
    }

    // ==========================================================
    // Werkstatt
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
    // Tagessystem
    // ==========================================================

    /**
     * Bereitet einen neuen Tag vor: Kundenzahl, Nachfrage auswürfeln, Story zeigen.
     */
    private void tagBeginnen() {
        kundenHeute = 0;
        kundenMaxHeute = MIN_KUNDEN + zufall.nextInt(MAX_KUNDEN - MIN_KUNDEN + 1);
        geldTagesbeginn = spieler.getGeld();

        // An der Hälfte der Tage ist eine Kategorie besonders gefragt
        if (zufall.nextBoolean()) {
            nachfrage = Item.ALLE_KATEGORIEN[zufall.nextInt(Item.ALLE_KATEGORIEN.length)];
        } else {
            nachfrage = null;
        }

        System.out.println("\n=== Tag " + tag + " beginnt ===");
        String ereignis = Story.tagesAnfang(tag, MAX_TAGE, spieler.getGeld(), ZIEL_GELD);
        if (!ereignis.isEmpty()) {
            System.out.println(ereignis);
        }
        if (nachfrage != null) {
            int bonus = (int) Math.round((NPC.NACHFRAGE_BONUS - 1) * 100);
            System.out.println("Gerücht auf dem Markt: Heute ist die Kategorie " + nachfrage
                    + " sehr gefragt! Käufer zahlen dafür " + bonus + "% mehr.");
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
        auftraegeAltern();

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

    /**
     * Über Nacht verlieren alle Items im Lager etwas Zustand (je nach Kategorie).
     */
    private void nachtAbnutzung() {
        if (spieler.getLager().istLeer()) {
            return;
        }
        int punkte = 2 + zufall.nextInt(5); // 2 bis 6 Prozent
        spieler.getLager().alleAbnutzen(punkte);
        System.out.println("\nÜber Nacht nutzen sich deine Items ab (Basis: " + punkte
                + "%). Tränke verderben doppelt so schnell, Schmuck nur halb so schnell.");
    }

    /** Aufträge haben eine Frist. Abgelaufene werden vom Brett genommen. */
    private void auftraegeAltern() {
        for (int i = auftraege.size() - 1; i >= 0; i--) {
            Auftrag auftrag = auftraege.get(i);
            auftrag.tagVergeht();
            if (auftrag.istAbgelaufen()) {
                System.out.println("Der Auftrag von " + auftrag.getKundenName()
                        + " (" + auftrag.getItemName() + ") ist abgelaufen.");
                auftraege.remove(i);
            }
        }
    }
}