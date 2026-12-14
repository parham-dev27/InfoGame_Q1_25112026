import java.util.Random;

/**
 * Das Monster, das den Spieler gefangen hält.
 * Es kommt jeden Abend vorbei und kommentiert, wie der Tag gelaufen ist.
 */
public class Monster {

    private static final Random ZUFALL = new Random();

    private static final String[] MINUS = {
            "Du hast Geld VERLOREN?! Ich sollte dich als Fußhocker benutzen.",
            "Minus? Das gefällt mir ganz und gar nicht."
    };
    private static final String[] NULL = {
            "Nichts verdient? Faulheit schmeckt mir nicht, Mensch.",
            "Ein ganzer Tag ohne Gewinn. Ich beobachte dich."
    };
    private static final String[] WENIG = {
            "Hmpf. Das war wenig, aber besser als nichts.",
            "Das ist kaum der Rede wert. Streng dich mehr an."
    };
    private static final String[] GUT = {
            "Nicht schlecht, Mensch. Du lernst schnell.",
            "Hm! Das gefällt mir. Weiter so."
    };
    private static final String[] SEHR_GUT = {
            "Beeindruckend! Fast schade, dich irgendwann gehen zu lassen.",
            "Was für ein Tag! Vielleicht war es doch kein Fehler, dich zu fangen."
    };

    /**
     * Kommentar des Monsters am Abend.
     * bilanz = Geldveränderung heute, geld = aktuelles Geld,
     * ziel = Betrag zum Freikaufen, verbleibendeTage = Tage nach heute.
     */
    public static String tagesKommentar(int bilanz, int geld, int ziel, int verbleibendeTage) {
        String text;
        if (bilanz < 0) {
            text = waehle(MINUS);
        } else if (bilanz == 0) {
            text = waehle(NULL);
        } else if (bilanz < 40) {
            text = waehle(WENIG);
        } else if (bilanz < 100) {
            text = waehle(GUT);
        } else {
            text = waehle(SEHR_GUT);
        }

        int fehlt = Math.max(0, ziel - geld);
        if (fehlt > 0) {
            text += " Dir fehlen noch " + fehlt + " Gold.";
        }
        if (verbleibendeTage == 1) {
            text += " Du hast nur noch 1 Tag!";
        } else if (verbleibendeTage > 1 && verbleibendeTage <= 3) {
            text += " Du hast nur noch " + verbleibendeTage + " Tage!";
        }
        return text;
    }

    private static String waehle(String[] texte) {
        return texte[ZUFALL.nextInt(texte.length)];
    }
}