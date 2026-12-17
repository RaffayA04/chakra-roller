package Practice;

/**
 * The age bracket an original character falls in, which decides how many dice they open with.
 */
enum AgeGroup {

    /** Up to and including 14. */
    CHILD(14, 3),

    /** 15 to 18. */
    YOUNG(18, 5),

    /** 19 and over. */
    ADULT(Integer.MAX_VALUE, 7);

    private final int myOldestAge;

    private final int myDieCount;

    AgeGroup(final int oldestAge, final int dieCount) {
        myOldestAge = oldestAge;
        myDieCount = dieCount;
    }

    /**
     * Finds the group for an age. The constants are declared youngest first, so the first
     * group whose oldest age is not exceeded is the right one.
     *
     * @param age the character's age
     * @return the group the age falls in
     */
    static AgeGroup forAge(final int age) {
        for (final AgeGroup group : values()) {
            if (age <= group.myOldestAge) {
                return group;
            }
        }
        return ADULT;
    }

    int getDieCount() {
        return myDieCount;
    }
}
