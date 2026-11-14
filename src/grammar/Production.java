package grammar;

public class Production {

    // A non-terminal. It must be an uppercase letter,
    // not any another character.
    private char leftHand;

    /**
     * @param x the given character.
     * @return {@code true} if the given character is an uppercase
     * letter; {@code false} if not.
     */
    public static boolean isUppercase(char x) {
        char[] letters = {
                'A', 'B', 'C', 'D', 'E',
                'F', 'G', 'H', 'I', 'J',
                'K', 'L', 'M', 'N', 'O',
                'P', 'Q', 'R', 'S', 'T',
                'U', 'V', 'W', 'X', 'Y', 'Z'};

        for (char letter : letters) {
            if (x == letter)
                return true;
        }
        return false;
    }

    // A sentential form: terminals and/or non-terminals.
    private String rightHand;

    public Production(char leftHand, String rightHand) {
        if (!isUppercase(leftHand))
            throw new IllegalArgumentException(
                    "The left-hand side of a production " +
                            "must be an uppercase letter.");
        this.leftHand = leftHand;

        // For now, the right-hand side allows any sequence of characters.
        this.rightHand = rightHand;
    }

    public void setLeftHand(char leftHand) {
        if (!isUppercase(leftHand))
            throw new IllegalArgumentException(
                    "The left-hand side of a production " +
                            "must be an uppercase letter.");
        this.leftHand = leftHand;
    }

    public void setRightHand(String rightHand) {
        this.rightHand = rightHand;
    }

    public void draw() {
        System.out.print(leftHand + " -> " + rightHand);
    }
}
