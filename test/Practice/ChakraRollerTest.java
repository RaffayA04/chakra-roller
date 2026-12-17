package Practice;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.InputMismatchException;
import java.util.NoSuchElementException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * Characterization tests: they record what the program does, including behavior that looks
 * like a bug, so that a refactor can be checked against it. Every test compares the complete
 * printed output of a session.
 */
class ChakraRollerTest {

    private static final String AGE = "Enter OC age: \n";

    private static final String KKG =
            "\nDo you have a KKG? A) Elemental, B) Dual Elemental, C) Custom, D) Dojutsu, E) None\n";

    private static final String SHORT_OF_TTS = "Not enough TTS, try again! \n";

    /** A child rolling 3, 5 and 7, up to and including the KKG question. */
    private static final String CHILD_357 = AGE + opening("[3, 5, 7]", 150) + KKG;

    private static String opening(final String dice, final int reserves) {
        return dice + "\n\nYour chakra reserves are at: " + reserves + "\n";
    }

    private static String choice(final int tts) {
        return "\nYou have " + tts
                + " TTS would you like to \n\nA) Maximize the lowest or B) Re-roll\n";
    }

    private static String maximized(final String dice, final int reserves) {
        return "Your new rolls are: \n" + dice + "\nYour new reserves are at : " + reserves + "\n";
    }

    private static String rerolled(final String dice, final int reserves) {
        return dice + "\n\nYour new chakra reserves are at: " + reserves + "\n";
    }

    // ---- Age groups. "X" answers the KKG question with an unknown letter, which ends the run.

    @ParameterizedTest
    @ValueSource(ints = {-1, 0, 13, 14})
    @DisplayName("14 and under, including negative ages, rolls 3 dice")
    void childRollsThreeDice(final int age) {
        assertEquals(AGE + opening("[1, 1, 1]", 30) + KKG,
                RollerHarness.play(age + " X", 1, 1, 1));
    }

    @ParameterizedTest
    @ValueSource(ints = {15, 18})
    @DisplayName("15 to 18 rolls 5 dice")
    void youngRollsFiveDice(final int age) {
        assertEquals(AGE + opening("[1, 1, 1, 1, 1]", 50) + KKG,
                RollerHarness.play(age + " X", 1, 1, 1, 1, 1));
    }

    @ParameterizedTest
    @ValueSource(ints = {19, 90})
    @DisplayName("19 and over rolls 7 dice")
    void adultRollsSevenDice(final int age) {
        assertEquals(AGE + opening("[1, 1, 1, 1, 1, 1, 1]", 70) + KKG,
                RollerHarness.play(age + " X", 1, 1, 1, 1, 1, 1, 1));
    }

    @Test
    void ageThatIsNotANumberThrows() {
        assertThrows(InputMismatchException.class, () -> RollerHarness.play("ten"));
    }

    // ---- Opening roll

    @Test
    void openingEightDoesNotExplode() {
        assertEquals(AGE + opening("[8, 1, 1]", 100) + KKG,
                RollerHarness.play("10 X", 8, 1, 1));
    }

    @ParameterizedTest
    @CsvSource({"9, 210", "10, 230"})
    @DisplayName("An opening 9 or 10 adds a die and is listed twice (suspected bug, preserved)")
    void openingExplosionIsListedTwice(final int high, final int reserves) {
        assertEquals(AGE + opening("[" + high + ", " + high + ", 1, 1, 1]", reserves) + KKG,
                RollerHarness.play("10 X", high, 1, 1, 1));
    }

    @Test
    void openingExplosionsChain() {
        assertEquals(AGE + opening("[1, 1, 9, 9, 10, 10, 2]", 420) + KKG,
                RollerHarness.play("10 X", 1, 1, 9, 10, 2));
    }

    // ---- KKG answer sets the starting TTS

    @ParameterizedTest
    @CsvSource({"A, 2", "a, 2", "B, 1", "b, 1", "C, 1", "c, 1", "D, 1", "d, 1", "E, 3", "e, 3"})
    void kkgSetsStartingTts(final String reply, final int tts) {
        assertEquals(CHILD_357 + choice(tts), RollerHarness.play("10 " + reply + " X", 3, 5, 7));
    }

    @Test
    void unknownKkgEndsTheSession() {
        assertEquals(CHILD_357, RollerHarness.play("10 Z A B", 3, 5, 7));
    }

    // ---- Maximize the lowest die

    @Test
    void maximizeReplacesLowestWithTenAndExplodes() {
        assertEquals(CHILD_357 + choice(2) + maximized("[5, 7, 10, 4]", 260),
                RollerHarness.play("10 A A", 3, 5, 7, 4));
    }

    @Test
    void maximizeExplosionsChainAndAreListedOnce() {
        assertEquals(CHILD_357 + choice(2) + maximized("[5, 7, 10, 9, 10, 8]", 490),
                RollerHarness.play("10 a a", 3, 5, 7, 9, 10, 8));
    }

    @Test
    void maximizeRemovesOnlyTheFirstOfTiedLowest() {
        assertEquals(AGE + opening("[2, 6, 2]", 100) + KKG + choice(2)
                        + maximized("[6, 2, 10, 1]", 190),
                RollerHarness.play("10 A A", 2, 6, 2, 1));
    }

    @Test
    void maximizeWithOneTtsIsRefusedAndAsksAgain() {
        assertEquals(CHILD_357 + choice(1) + SHORT_OF_TTS + choice(1) + SHORT_OF_TTS + choice(1),
                RollerHarness.play("10 B A a X", 3, 5, 7));
    }

    // ---- Re-roll the lowest die

    @Test
    void higherRerollReplacesLowest() {
        assertEquals(CHILD_357 + choice(1) + rerolled("[5, 7, 8]", 200),
                RollerHarness.play("10 B B", 3, 5, 7, 8));
    }

    @Test
    void higherRerollExplodesAndIsListedOnce() {
        assertEquals(CHILD_357 + choice(1) + rerolled("[5, 7, 9, 10, 2]", 330),
                RollerHarness.play("10 B b", 3, 5, 7, 9, 10, 2));
    }

    @Test
    @DisplayName("A lower re-roll changes nothing but prints the dice twice")
    void lowerRerollPrintsDiceTwice() {
        assertEquals(CHILD_357 + choice(1) + "[3, 5, 7]\n" + rerolled("[3, 5, 7]", 150),
                RollerHarness.play("10 B B", 3, 5, 7, 2));
    }

    @Test
    @DisplayName("An equal re-roll changes nothing and prints the dice once")
    void equalRerollPrintsDiceOnce() {
        assertEquals(CHILD_357 + choice(1) + rerolled("[3, 5, 7]", 150),
                RollerHarness.play("10 B B", 3, 5, 7, 3));
    }

    // ---- Spending several TTS

    @Test
    void threeTtsBuysMaximizeThenReroll() {
        assertEquals(CHILD_357 + choice(3) + maximized("[5, 7, 10, 4]", 260)
                        + choice(1) + rerolled("[5, 7, 10, 6]", 280),
                RollerHarness.play("10 E A B", 3, 5, 7, 4, 6));
    }

    @Test
    void threeTtsBuysThreeRerolls() {
        assertEquals(CHILD_357 + choice(3) + rerolled("[5, 7, 4]", 160)
                        + choice(2) + rerolled("[5, 7, 6]", 180)
                        + choice(1) + rerolled("[7, 6, 8]", 210),
                RollerHarness.play("10 E B B B", 3, 5, 7, 4, 6, 8));
    }

    @Test
    void rerollThenMaximizeSpendsAllThree() {
        assertEquals(CHILD_357 + choice(3) + rerolled("[5, 7, 4]", 160)
                        + choice(2) + maximized("[5, 7, 10, 1]", 230),
                RollerHarness.play("10 E B A", 3, 5, 7, 4, 1));
    }

    @Test
    void unknownChoiceEndsTheSessionWithTtsLeft() {
        assertEquals(CHILD_357 + choice(3), RollerHarness.play("10 E Q B", 3, 5, 7));
    }

    @Test
    void inputEndingEarlyThrows() {
        assertThrows(NoSuchElementException.class, () -> RollerHarness.play("10 E", 3, 5, 7));
    }
}
