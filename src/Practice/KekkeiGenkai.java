package Practice;

import java.util.Arrays;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * The bloodline (KKG) choices, each with the number of Tip the Scales (TTS) it starts with.
 */
enum KekkeiGenkai {

    ELEMENTAL("A", "Elemental", 2),
    DUAL_ELEMENTAL("B", "Dual Elemental", 1),
    CUSTOM("C", "Custom", 1),
    DOJUTSU("D", "Dojutsu", 1),
    NONE("E", "None", 3);

    private final String myLetter;

    private final String myLabel;

    private final int myStartingTts;

    KekkeiGenkai(final String letter, final String label, final int startingTts) {
        myLetter = letter;
        myLabel = label;
        myStartingTts = startingTts;
    }

    /**
     * Finds the choice for a typed reply, ignoring case.
     *
     * @param reply what the user typed
     * @return the matching choice, or empty if the letter is not on the menu
     */
    static Optional<KekkeiGenkai> fromReply(final String reply) {
        return Arrays.stream(values())
                .filter(kkg -> kkg.myLetter.equalsIgnoreCase(reply))
                .findFirst();
    }

    /**
     * Builds the menu text from the choices, so a new choice appears in it automatically.
     *
     * @return the menu, such as "A) Elemental, B) Dual Elemental"
     */
    static String menu() {
        return Arrays.stream(values())
                .map(kkg -> kkg.myLetter + ") " + kkg.myLabel)
                .collect(Collectors.joining(", "));
    }

    int getStartingTts() {
        return myStartingTts;
    }
}
