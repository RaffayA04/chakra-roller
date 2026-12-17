package Practice;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Random;
import java.util.Scanner;

/**
 * Plays one complete session of the roller with typed input and dice chosen by the test,
 * and returns everything it printed.
 * <p>
 * The original program keeps all of its state in static fields, so a second run in the same
 * JVM would start with the first run's dice. Each session therefore loads the program in a
 * new class loader, which gives it new static fields. The harness touches only main, console
 * and rand, so the same tests run against the code before and after the refactor.
 */
final class RollerHarness {

    private RollerHarness() {
        super();
    }

    /**
     * Runs the program from start to finish.
     *
     * @param input everything the user types, separated by spaces
     * @param rolls the dice in the order they come up, each from 1 to 10
     * @return everything the program printed, with line endings normalized to \n
     * @throws IllegalStateException if the program did not use every die it was given
     */
    static String play(final String input, final int... rolls) {
        final ScriptedDice dice = new ScriptedDice(rolls);
        final ByteArrayOutputStream captured = new ByteArrayOutputStream();
        final PrintStream realOut = System.out;
        final URL classes =
                chakraRoller.class.getProtectionDomain().getCodeSource().getLocation();

        try (URLClassLoader loader = new URLClassLoader(new URL[]{classes},
                ClassLoader.getPlatformClassLoader())) {
            final Class<?> roller = loader.loadClass("Practice.chakraRoller");
            setStatic(roller, "console", new Scanner(input));
            setStatic(roller, "rand", dice);
            System.setOut(new PrintStream(captured, true, StandardCharsets.UTF_8));
            roller.getMethod("main", String[].class).invoke(null, (Object) new String[0]);
        } catch (final InvocationTargetException e) {
            if (e.getCause() instanceof final RuntimeException cause) {
                throw cause;
            }
            throw new IllegalStateException(e.getCause());
        } catch (final ReflectiveOperationException | IOException e) {
            throw new IllegalStateException(e);
        } finally {
            System.setOut(realOut);
        }

        if (!dice.isEmpty()) {
            throw new IllegalStateException("Dice never rolled: " + dice);
        }
        return captured.toString(StandardCharsets.UTF_8).replace(System.lineSeparator(), "\n");
    }

    private static void setStatic(final Class<?> type, final String name, final Object value)
            throws ReflectiveOperationException {
        final Field field = type.getDeclaredField(name);
        field.setAccessible(true);
        field.set(null, value);
    }

    /** A Random that returns the dice it was given, in order, instead of random ones. */
    private static final class ScriptedDice extends Random {

        private static final long serialVersionUID = 1L;

        private final transient Deque<Integer> myRolls = new ArrayDeque<>();

        ScriptedDice(final int... rolls) {
            super();
            for (final int roll : rolls) {
                myRolls.add(roll);
            }
        }

        @Override
        public int nextInt(final int bound) {
            if (bound != 10) {
                throw new IllegalStateException("Expected a ten-sided die, got " + bound);
            }
            if (myRolls.isEmpty()) {
                throw new IllegalStateException("The program rolled more dice than expected");
            }
            // The program adds 1 to nextInt(10), so a roll of 1-10 is stored as 0-9.
            return myRolls.remove() - 1;
        }

        boolean isEmpty() {
            return myRolls.isEmpty();
        }

        @Override
        public String toString() {
            return myRolls.toString();
        }
    }
}
