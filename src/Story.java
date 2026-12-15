import java.util.Random;

/**
 * Alle Geschichtentexte des Spiels: Intro, Ereignisse zu Tagesbeginn und die
 * Enden.
 * Hier steht nur Text, keine Spiellogik.
 */
public class Story {

    private static final Random ZUFALL = new Random();

    private static final String[] ALLTAG = {
            "Draußen kracht etwas gegen die Hauswand. Das Monster murmelt eine Entschuldigung.",
            "Unter der Theke findest du eine Notiz: \"Es schläft tief. Nur wenn es satt ist.\"",
            "Irgendwo tropft Wasser. Es riecht nach nassem Fell.",
            "Das Monster pfeift schief vor sich hin. Es klingt furchtbar.",
            "Eine Ratte sitzt auf deinem Lager und mustert deine Ware."
    };

    // ---------- Intro ----------

    public static void intro(Eingabe eingabe, int ziel, int maxTage) {
        Ausgabe.println("=====================================");
        Ausgabe.println("        DER GEFANGENE HÄNDLER");
        Ausgabe.println("=====================================");
        Ausgabe.println();
        Ausgabe.println("Es ist Abend. Du gehst über den Markt deiner Stadt nach Hause,");
        Ausgabe.println("als es plötzlich dunkel wird. Etwas Riesiges packt dich.");
        Ausgabe.println("Du schreist, aber niemand hört dich.");
        eingabe.weiter();

        Ausgabe.println("Du wachst in einem kalten Laden auf. Regale voller Schwerter,");
        Ausgabe.println("Tränke und Rüstungen. Vor dir steht ein Monster, doppelt so groß");
        Ausgabe.println("wie die Tür, und grinst.");
        Ausgabe.println();
        Ausgabe.println("\"Mein letzter Händler hat gekündigt\", knurrt es. \"Also habe ich");
        Ausgabe.println("mir einen neuen gefangen. Du kaufst und verkaufst für mich.\"");
        eingabe.weiter();

        Ausgabe.println("\"Verdiene " + ziel + " Gold, und du kannst dich freikaufen.\"");
        Ausgabe.println("\"Du hast " + maxTage + " Tage. Danach gehörst du mir für immer.\"");
        Ausgabe.println();
        Ausgabe.println("TIPPS:");
        Ausgabe.println("- Kaufe günstig ein und verkaufe teuer. Verhandeln lohnt sich!");
        Ausgabe.println("- Ware, die rumliegt, nutzt sich ab. Die Werkstatt hilft.");
        Ausgabe.println("- Kunden, die nichts finden, hinterlassen Aufträge. Die zahlen extra!");
        Ausgabe.println("- Jeden Tag sind andere Waren gefragt. Achte auf die Gerüchte.");
        Ausgabe.println("- Wenn es eng wird, kannst du einen Fluchtversuch wagen. Aber Vorsicht...");
        eingabe.weiter();
    }

    // ---------- Tagesbeginn ----------

    /**
     * Story-Ereignis zum Tagesbeginn (bestimmte Tage fest, sonst manchmal Zufall).
     */
    public static String tagesAnfang(int tag, int maxTage, int geld, int ziel) {
        if (tag == 1) {
            return "Das Monster: \"Dein erster Tag. Versau ihn nicht.\"";
        }
        if (tag == 5) {
            return "Eine Kundin flüstert: \"Du bist nicht der Erste, den es gefangen hält. "
                    + "Der letzte Händler... hat es nicht geschafft.\"";
        }
        if (tag == maxTage / 2) {
            return "Halbzeit! Das Monster brummt: \"Du hast " + geld + " von " + ziel
                    + " Gold. Ich bin gespannt.\"";
        }
        if (tag == maxTage) {
            return "LETZTER TAG! Das Monster: \"Heute entscheidet sich alles. "
                    + "Zahle, oder bleibe für immer.\"";
        }
        if (ZUFALL.nextInt(100) < 35) {
            return ALLTAG[ZUFALL.nextInt(ALLTAG.length)];
        }
        return "";
    }

    // ---------- Enden ----------

    public static void endeFreikauf(String name, int geld, int tag, int maxTage) {
        int uebrig = maxTage - tag;
        String titel;
        if (uebrig >= 10) {
            titel = "Meisterhändler";
        } else if (uebrig >= 4) {
            titel = "Geschickter Händler";
        } else {
            titel = "Knapp entkommen";
        }

        Ausgabe.println("\n=====================================");
        Ausgabe.println("            ENDE: FREI!");
        Ausgabe.println("=====================================");
        Ausgabe.println("Du legst den schweren Beutel mit " + geld + " Gold auf die Theke.");
        Ausgabe.println("Das Monster zählt langsam nach. Zweimal.");
        Ausgabe.println("\"Stimmt\", knurrt es. \"Verschwinde, " + name + ", bevor ich es mir anders überlege.\"");
        Ausgabe.println("Die Tür öffnet sich. Frische Luft. Du rennst nicht, du gehst. Du bist frei.");
        Ausgabe.println("\nDu hast dich nach " + tag + " Tagen freigekauft.");
        Ausgabe.println("Titel: " + titel);
    }

    public static void endeFlucht(String name) {
        Ausgabe.println("\n=====================================");
        Ausgabe.println("         ENDE: AUSGERISSEN!");
        Ausgabe.println("=====================================");
        Ausgabe.println("Du wartest, bis das Monster wegsieht, und rennst los.");
        Ausgabe.println("Hinter dir ein Brüllen, das die Regale beben lässt.");
        Ausgabe.println("Du rennst durch Gassen und über Dächer, bis die Stimme verklingt.");
        Ausgabe.println("Du bist frei, " + name + ". Aber ohne Gold, und das Monster wird dich suchen...");
    }

    public static void endeZeit(String name, int geld, int ziel) {
        Ausgabe.println("\n=====================================");
        Ausgabe.println("     ENDE: FÜR IMMER GEFANGEN");
        Ausgabe.println("=====================================");
        Ausgabe.println("Die Zeit ist abgelaufen. Das Monster steht in der Tür.");
        Ausgabe.println("Du hast " + geld + " Gold. Dir fehlten " + Math.max(0, ziel - geld) + " Gold.");
        Ausgabe.println("\"Du gehörst mir, " + name + "\", grinst es. \"Für immer.\"");
        Ausgabe.println("Und morgen früh öffnet der Laden wieder.");
    }

    public static void endePleite(String name) {
        Ausgabe.println("\n=====================================");
        Ausgabe.println("           ENDE: PLEITE");
        Ausgabe.println("=====================================");
        Ausgabe.println("Kein Gold, keine Ware. Du kannst nichts mehr handeln.");
        Ausgabe.println("Das Monster seufzt: \"Nutzlos, " + name + ". Völlig nutzlos.\"");
        Ausgabe.println("Du wirst nie erfahren, was es mit dir vorhatte.");
    }
}