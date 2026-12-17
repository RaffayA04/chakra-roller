package Practice;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * A character's dice and the rules for rolling and replacing them. This class never reads
 * input or prints.
 */
final class DicePool {

    private static final int SIDES = 10;

    /** A die showing this or higher explodes: it earns another die. */
    private static final int EXPLODES_AT = 9;

    private static final int CHAKRA_PER_PIP = 10;

    private final Random myRandom;

    private final List<Integer> myDice = new ArrayList<>();

    DicePool(final Random random) {
        myRandom = random;
    }

    /**
     * Makes the opening roll. Each exploding die adds one more die to roll.
     * <p>
     * An exploding die is also listed twice here, but only once in addWithExplosions. That
     * looks like a bug. It is kept because this refactor must not change behavior.
     *
     * @param dieCount the number of dice to start with
     */
    void rollOpening(final int dieCount) {
        int remaining = dieCount;
        while (remaining > 0) {
            final int die = rollDie();
            myDice.add(die);
            if (explodes(die)) {
                myDice.add(die);
            } else {
                remaining--;
            }
        }
    }

    /** Replaces the lowest die with the highest possible one, which then explodes. */
    void maximizeLowest() {
        replaceLowest(SIDES);
    }

    /**
     * Rolls one die and keeps it in place of the lowest die if it is higher.
     *
     * @return how the new die compared with the lowest: negative if lower, 0 if equal,
     *         positive if higher
     */
    int rerollLowest() {
        final int die = rollDie();
        final int comparison = Integer.compare(die, Collections.min(myDice));
        if (comparison > 0) {
            replaceLowest(die);
        }
        return comparison;
    }

    int getReserves() {
        return myDice.stream().mapToInt(Integer::intValue).sum() * CHAKRA_PER_PIP;
    }

    /**
     * Lists the dice in the order they were added.
     *
     * @return the dice, such as "[3, 5, 7]"
     */
    @Override
    public String toString() {
        return myDice.toString();
    }

    private void replaceLowest(final int die) {
        // Collections.min returns an Integer, so this removes by value and not by index.
        myDice.remove(Collections.min(myDice));
        addWithExplosions(die);
    }

    private void addWithExplosions(final int firstDie) {
        int die = firstDie;
        myDice.add(die);
        while (explodes(die)) {
            die = rollDie();
            myDice.add(die);
        }
    }

    private int rollDie() {
        return myRandom.nextInt(SIDES) + 1;
    }

    private static boolean explodes(final int die) {
        return die >= EXPLODES_AT;
    }
}
