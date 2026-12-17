package Practice;

import java.util.Optional;
import java.util.Random;
import java.util.Scanner;

/**
 * The console conversation: asks the questions, prints the answers, and leaves every dice
 * rule to DicePool.
 */
public final class chakraRoller {

    private static final int MAXIMIZE_COST = 2;

    private static final int REROLL_COST = 1;

    /** Not final, so that a test can supply the typed input. */
    static Scanner console = new Scanner(System.in);

    /** Not final, so that a test can supply the dice. */
    static Random rand = new Random();

    private chakraRoller() {
        super();
    }

    public static void main(final String[] args) {
        final DicePool dice = new DicePool(rand);

        dice.rollOpening(askAgeGroup().getDieCount());
        System.out.println(dice);
        System.out.println("\nYour chakra reserves are at: " + dice.getReserves());

        askKekkeiGenkai().ifPresent(kkg -> spendTts(dice, kkg.getStartingTts()));
    }

    private static AgeGroup askAgeGroup() {
        System.out.println("Enter OC age: ");
        return AgeGroup.forAge(console.nextInt());
    }

    private static Optional<KekkeiGenkai> askKekkeiGenkai() {
        System.out.println("\nDo you have a KKG? " + KekkeiGenkai.menu());
        return KekkeiGenkai.fromReply(console.next());
    }

    /**
     * Lets the user spend Tip the Scales until none are left or they type an unknown letter.
     *
     * @param dice the dice to change
     * @param startingTts the number of Tip the Scales to spend
     */
    private static void spendTts(final DicePool dice, final int startingTts) {
        int tts = startingTts;
        while (tts > 0) {
            System.out.println("\nYou have " + tts
                    + " TTS would you like to \n\nA) Maximize the lowest or B) Re-roll");
            final String reply = console.next();

            if (reply.equalsIgnoreCase("B")) {
                reroll(dice);
                tts -= REROLL_COST;
            } else if (!reply.equalsIgnoreCase("A")) {
                return;
            } else if (tts >= MAXIMIZE_COST) {
                maximize(dice);
                tts -= MAXIMIZE_COST;
            } else {
                System.out.println("Not enough TTS, try again! ");
            }
        }
    }

    private static void maximize(final DicePool dice) {
        dice.maximizeLowest();
        System.out.println("Your new rolls are: ");
        System.out.println(dice);
        System.out.println("Your new reserves are at : " + dice.getReserves());
    }

    private static void reroll(final DicePool dice) {
        final int comparison = dice.rerollLowest();
        if (comparison < 0) {
            // The original prints the dice an extra time after a lower roll. Kept as is.
            System.out.println(dice);
        }
        System.out.println(dice);
        System.out.println("\nYour new chakra reserves are at: " + dice.getReserves());
    }
}
