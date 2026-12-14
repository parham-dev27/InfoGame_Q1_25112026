import java.util.ArrayList;
import java.util.NoSuchElementException;
import java.util.Random;
import java.util.Scanner;

/**
 * Steuert den Spielablauf: Intro, Hauptmenü, Kunden, Werkstatt und Tageslogik.
 */
public class Spiel {

    // Spielregeln als Konstanten, damit man sie leicht ändern kann
    public static final int ZIEL_GELD = 1500;
    public static final int MAX_TAGE = 20;
    public static final int START_GELD = 100;
    public static final int LAGER_PLAETZE = 10;
    public static final int MIN_KUNDEN = 3; // Kunden pro Tag (mindestens)
    public static final int MAX_KUNDEN = 5; // Kunden pro Tag (höchstens)
    public static final int TEIL_REPARATUR = 25; // Prozentpunkte bei Teilreparatur

    private Scanner scanner;
    private Random zufall;
    private Spieler spieler;
    private Werkstatt werkstatt;

    private int tag;
    private int kundenHeute;
    private int kundenMaxHeute;
    private int geldTagesbeginn;
    private boolean spielLaeuft;

    public Spiel() {
        scanner = new Scanner(System.in);
        zufall = new Random();
        werkstatt = new Werkstatt();
        tag = 1;
        spielLaeuft = true;
    }

    // ---------- Spielstart ----------

    public void starten() {
        intro();
        spieler = new Spieler(namenAbfragen(), START_GELD, LAGER_PLAETZE);

        // Zum Testen: ein paar Start-Items im Lager (kann später entfernt werden)
        spieler.getLager().hinzufuegen(new Item("Schwert", 100, 80, 1));
        spieler.getLager().hinzufuegen(new Item("Elfenbogen", 150, 60, 2));

        tagBeginnen();

        try {
            while (spielLaeuft) {
                hauptmenuAnzeigen();
                int wahl = zahlLesen(1, 5);
                menuAuswerten(wahl);
            }
        } catch (NoSuchElementException e) {
            // Eingabe wurde geschlossen (z. B. Strg+D): sauber beenden statt endlos fragen
            System.out.println("\nKeine Eingabe mehr.");
        }

        System.out.println("\nDanke fürs Spielen!");
        scanner.close();
    }

    private void intro() {
        System.out.println("=====================================");
        System.out.println("        DER GEFANGENE HÄNDLER");
        System.out.println("=====================================");
        System.out.println();
        System.out.println("Du wachst in einem kalten, dunklen Laden auf.");
        System.out.println("Vor dir steht ein riesiges Monster und grinst.");
        System.out.println("\"Du gehörst jetzt mir, Mensch. Du wirst für mich arbeiten.\"");
        System.out.println("\"Verdiene " + ZIEL_GELD + " Gold, und ich lasse dich vielleicht gehen.\"");
        System.out.println("\"Du hast " + MAX_TAGE + " Tage. Enttäusche mich nicht.\"");
        System.out.println();
    }

    private String namenAbfragen() {
        System.out.print("Wie heißt du? ");
        if (!scanner.hasNextLine()) {
            return "Fremder";
        }
        String name = scanner.nextLine().trim();
        if (name.isEmpty()) {
            name = "Fremder";
        }
        System.out.println("\"" + name + "... was für ein lächerlicher Name. Fang an zu arbeiten!\"");
        return name;
    }

    // ---------- Menü ----------

    private void hauptmenuAnzeigen() {
        System.out.println("\n=====================================");
        System.out.println("Tag " + tag + "/" + MAX_TAGE
                + "  |  Geld: " + spieler.getGeld() + "/" + ZIEL_GELD + " Gold"
                + "  |  Kunden: " + kundenHeute + "/" + kundenMaxHeute);
        System.out.println("=====================================");
        System.out.println("1. Lager ansehen");
        System.out.println("2. Werkstatt besuchen");
        System.out.println("3. Nächsten Kunden empfangen");
        System.out.println("4. Tag beenden");
        System.out.println("5. Spiel beenden");
    }

    private void menuAuswerten(int wahl) {
        switch (wahl) {
            case 1:
                lagerAnsehen();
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
                spielLaeuft = false;
                break;
        }
    }

    private void lagerAnsehen() {
        System.out.println();
        spieler.getLager().anzeigen();
    }

    // ==========================================================
    // SCHRITT 4 und 5: Kunden (NPCs)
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

    // ---------- Schritt 4: NPC verkauft, Spieler kauft ----------

    private void verkaeuferBesuch(NPC npc) {
        Item item = npc.getItem();
        System.out.println(npc.getName() + ": \"Ich möchte dir etwas verkaufen:\"");
        System.out.println("  " + item);

        boolean fertig = false;
        while (!fertig) {
            System.out.println("\n" + npc.getName() + " verlangt " + npc.getAktuellerPreis()
                    + " Gold. (Du hast " + spieler.getGeld() + " Gold)");
            System.out.println("1. Annehmen");
            System.out.println("2. Verhandeln");
            System.out.println("3. Ablehnen");
            int wahl = zahlLesen(1, 3);

            if (wahl == 1) {
                npc.preisAnnehmen();
                fertig = spielerKauft(npc);
            } else if (wahl == 2) {
                System.out.println("Wie viel Gold bietest du?");
                int angebot = zahlLesen(1, 100000);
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

    // ---------- Schritt 5: NPC kauft, Spieler verkauft ----------

    private void kaeuferBesuch(NPC npc) {
        Lager lager = spieler.getLager();
        String wunsch = npc.getGesuchterName();
        int min = npc.getMinZustand();

        String bedingung = (min > 0) ? " (mindestens " + min + "% Zustand)" : "";
        System.out.println(npc.getName() + ": \"Ich suche: " + wunsch + bedingung + ".\"");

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
        int auswahl = zahlLesen(0, passend.size());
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
            int wahl = zahlLesen(1, 3);

            if (wahl == 1) {
                npc.preisAnnehmen();
                spielerVerkauft(npc, item);
                fertig = true;
            } else if (wahl == 2) {
                System.out.println("Wie viel Gold verlangst du?");
                int forderung = zahlLesen(1, 100000);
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
    // SCHRITT 6: Werkstatt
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

            int auswahl = zahlLesen(0, lager.getAnzahl());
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

        int wahl = zahlLesen(1, zurueck);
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
    // SCHRITT 7: Tagessystem
    // ==========================================================

    /** Bereitet einen neuen Tag vor: Kundenzahl auswürfeln, Geld merken. */
    private void tagBeginnen() {
        kundenHeute = 0;
        kundenMaxHeute = MIN_KUNDEN + zufall.nextInt(MAX_KUNDEN - MIN_KUNDEN + 1);
        geldTagesbeginn = spieler.getGeld();
    }

    private void tagBeenden() {
        int bilanz = spieler.getGeld() - geldTagesbeginn;

        System.out.println("\nDu schließt den Laden für heute.");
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
            // TODO Schritt 8: richtiges Monster-Ende
            System.out.println("\n[Platzhalter] Die Zeit ist abgelaufen!");
            spielLaeuft = false;
        } else {
            tagBeginnen();
            System.out.println("\n=== Tag " + tag + " beginnt ===");
        }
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

    // ---------- Eingabe ----------

    /**
     * Liest eine ganze Zahl zwischen min und max ein.
     * Fragt so lange nach, bis die Eingabe gültig ist.
     */
    private int zahlLesen(int min, int max) {
        while (true) {
            System.out.print("> ");
            String eingabe = scanner.nextLine().trim();
            try {
                int zahl = Integer.parseInt(eingabe);
                if (zahl >= min && zahl <= max) {
                    return zahl;
                }
            } catch (NumberFormatException e) {
                // keine Zahl: unten kommt die Fehlermeldung
            }
            System.out.println("Bitte gib eine Zahl von " + min + " bis " + max + " ein.");
        }
    }
}