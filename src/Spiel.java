import java.util.Scanner;

/**
 * Steuert den Spielablauf: Intro, Hauptmenü und Tageslogik.
 * Die Menüpunkte NPC und Werkstatt sind noch Platzhalter
 * und werden in den nächsten Schritten gefüllt.
 */
public class Spiel {

    // Spielregeln als Konstanten, damit man sie leicht ändern kann
    public static final int ZIEL_GELD = 5000;
    public static final int MAX_TAGE = 20;
    public static final int START_GELD = 100;
    public static final int LAGER_PLAETZE = 10;

    private Scanner scanner;
    private Spieler spieler;
    private int tag;
    private boolean spielLaeuft;

    public Spiel() {
        scanner = new Scanner(System.in);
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

        while (spielLaeuft) {
            hauptmenuAnzeigen();
            int wahl = zahlLesen(1, 5);
            menuAuswerten(wahl);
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
                + "  |  Geld: " + spieler.getGeld() + "/" + ZIEL_GELD + " Gold");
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

    // ---------- Menüpunkte ----------

    private void lagerAnsehen() {
        System.out.println();
        spieler.getLager().anzeigen();
    }

    private void werkstattBesuchen() {
        // TODO Schritt 6: Werkstatt
        System.out.println("\n[Platzhalter] Die Werkstatt ist noch nicht fertig.");
    }

    private void kundeEmpfangen() {
        // TODO Schritt 4 und 5: NPC-System
        System.out.println("\n[Platzhalter] Es kommt noch kein Kunde.");
    }

    private void tagBeenden() {
        System.out.println("\nDu schließt den Laden für heute.");
        tag++;
        if (tag > MAX_TAGE) {
            // TODO Schritt 8: richtiges Monster-Ende
            System.out.println("[Platzhalter] Die Zeit ist abgelaufen!");
            spielLaeuft = false;
        } else {
            System.out.println("Ein neuer Tag beginnt...");
        }
    }

    // ---------- Eingabe ----------

    /**
     * Liest eine ganze Zahl zwischen min und max ein.
     * Fragt so lange nach, bis die Eingabe gültig ist.
     * So stürzt das Spiel bei Buchstaben oder leeren Eingaben nicht ab.
     */
    private int zahlLesen(int min, int max) {
        while (true) {
            System.out.print("> ");
            if (!scanner.hasNextLine()) {
                return max; // keine Eingabe mehr da (z. B. Testlauf): Spiel beenden
            }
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