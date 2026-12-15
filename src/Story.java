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
        System.out.println("=====================================");
        System.out.println("        DER GEFANGENE HÄNDLER");
        System.out.println("=====================================");
        System.out.println();
        System.out.println("Es ist Abend. Du gehst über den Markt deiner Stadt nach Hause,");
        System.out.println("als es plötzlich dunkel wird. Etwas Riesiges packt dich.");
        System.out.println("Du schreist, aber niemand hört dich.");
        eingabe.weiter();

        System.out.println("Du wachst in einem kalten Laden auf. Regale voller Schwerter,");
        System.out.println("Tränke und Rüstungen. Vor dir steht ein Monster, doppelt so groß");
        System.out.println("wie die Tür, und grinst.");
        System.out.println();
        System.out.println("\"Mein letzter Händler hat gekündigt\", knurrt es. \"Also habe ich");
        System.out.println("mir einen neuen gefangen. Du kaufst und verkaufst für mich.\"");
        eingabe.weiter();

        System.out.println("\"Verdiene " + ziel + " Gold, und du kannst dich freikaufen.\"");
        System.out.println("\"Du hast " + maxTage + " Tage. Danach gehörst du mir für immer.\"");
        System.out.println();
        System.out.println("TIPPS:");
        System.out.println("- Kaufe günstig ein und verkaufe teuer. Verhandeln lohnt sich!");
        System.out.println("- Ware, die rumliegt, nutzt sich ab. Die Werkstatt hilft.");
        System.out.println("- Kunden, die nichts finden, hinterlassen Aufträge. Die zahlen extra!");
        System.out.println("- Jeden Tag sind andere Waren gefragt. Achte auf die Gerüchte.");
        System.out.println("- Wenn es eng wird, kannst du einen Fluchtversuch wagen. Aber Vorsicht...");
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

        System.out.println("\n=====================================");
        System.out.println("            ENDE: FREI!");
        System.out.println("=====================================");
        System.out.println("Du legst den schweren Beutel mit " + geld + " Gold auf die Theke.");
        System.out.println("Das Monster zählt langsam nach. Zweimal.");
        System.out.println("\"Stimmt\", knurrt es. \"Verschwinde, " + name + ", bevor ich es mir anders überlege.\"");
        System.out.println("Die Tür öffnet sich. Frische Luft. Du rennst nicht, du gehst. Du bist frei.");
        System.out.println("\nDu hast dich nach " + tag + " Tagen freigekauft.");
        System.out.println("Titel: " + titel);
    }

    public static void endeFlucht(String name) {
        System.out.println("\n=====================================");
        System.out.println("         ENDE: AUSGERISSEN!");
        System.out.println("=====================================");
        System.out.println("Du wartest, bis das Monster wegsieht, und rennst los.");
        System.out.println("Hinter dir ein Brüllen, das die Regale beben lässt.");
        System.out.println("Du rennst durch Gassen und über Dächer, bis die Stimme verklingt.");
        System.out.println("Du bist frei, " + name + ". Aber ohne Gold, und das Monster wird dich suchen...");
    }

    public static void endeZeit(String name, int geld, int ziel) {
        System.out.println("\n=====================================");
        System.out.println("     ENDE: FÜR IMMER GEFANGEN");
        System.out.println("=====================================");
        System.out.println("Die Zeit ist abgelaufen. Das Monster steht in der Tür.");
        System.out.println("Du hast " + geld + " Gold. Dir fehlten " + Math.max(0, ziel - geld) + " Gold.");
        System.out.println("\"Du gehörst mir, " + name + "\", grinst es. \"Für immer.\"");
        System.out.println("Und morgen früh öffnet der Laden wieder.");
    }

    public static void endePleite(String name) {
        System.out.println("\n=====================================");
        System.out.println("           ENDE: PLEITE");
        System.out.println("=====================================");
        System.out.println("Kein Gold, keine Ware. Du kannst nichts mehr handeln.");
        System.out.println("Das Monster seufzt: \"Nutzlos, " + name + ". Völlig nutzlos.\"");
        System.out.println("Du wirst nie erfahren, was es mit dir vorhatte.");
    }
}