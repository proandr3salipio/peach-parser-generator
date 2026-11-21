package grammar;

public class Production {
    private final char leftHand;

    // The Strings with length = 1 are going to be considered
    // non-terminals, and the Strings with length > 1, terminals.
    // Non-terminals must be written in uppercase;
    // terminals, in lowercase.
    private final String[] rightHand;

    private final boolean isKernel;
    private boolean shouldSkip;

    public Production(char lHand, String[] rHand, boolean isKernel) {
        if (!(isLetter(lHand) && isUppercase(lHand)))
            throw new IllegalArgumentException(
                    "The left-hand side is a non-terminal, " +
                            "so it must be an uppercase letter.");

        for (String s : rHand) {
            if (s.isEmpty())
                throw new IllegalArgumentException(
                        "A symbol on the right-hand side must not be empty.");

            if (s.length() == 1) { // a non-terminal.
                if (!(isLetter(s.charAt(0)) && isUppercase(s.charAt(0))))
                    throw new IllegalArgumentException("A non-terminal on the " +
                            "right-hand side must be an uppercase letter.");
            } else { // a terminal.
                for (char c : s.toCharArray()) {
                    if (!(isLetter(c) && !isUppercase(c)))
                        throw new IllegalArgumentException("A terminal located " +
                                "on the right-hand side must consist only of " +
                                "lowercase letters.");
                }
            }
        }
        leftHand = lHand;
        rightHand = rHand;
        this.isKernel = isKernel;
        shouldSkip = false;
    }

    private static boolean isUppercase(char c) {
        String s = String.valueOf(c);
        return s == s.toUpperCase();
    }

    private static boolean isLetter(char c) {
        String s = String.valueOf(c);
        return s.toLowerCase() != s.toUpperCase();
    }

    public char getLeftHand() {
        return leftHand;
    }

    public String[] getRightHand() {
        return rightHand;
    }

    public boolean isKernel() {
        return isKernel;
    }

    public void setShouldSkip(boolean shouldSkip) {
        this.shouldSkip = shouldSkip;
    }

    public boolean isShouldSkip() {
        return shouldSkip;
    }
}
