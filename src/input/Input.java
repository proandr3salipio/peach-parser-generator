package input;

import java.util.Scanner;

public final class Input {
    private Input() {
    }

    public static String requestTerminal(Scanner sc) {
        String terminal;

        for (; ; ) {
            try {
                terminal = defineTerminal(sc);
                return terminal;
            } catch (IllegalArgumentException e) {
                System.err.println(e.getMessage());
            }
        }
    }

    public static String defineTerminal(Scanner sc)
            throws IllegalArgumentException {
        String terminal;

        System.out.print("Defina el terminal:\n");
        terminal = sc.nextLine().trim();

        // Una entrada con muchos guiones bajos seguidos entre palabras
        // puede superar la cantidad de 30 caracteres; en sí se podrían
        // normalizar, pero se prefiere trabajar con una entrada corta.
        if (terminal.length() > 30)
            throw new IllegalArgumentException("Un terminal " +
                    "solo puede tener 30 caracteres o menos.");

        for (char c : terminal.toCharArray()) {
            if (isUppercaseLetter(c) || (!isLetter(c) && c != '_'))
                throw new IllegalArgumentException("Un terminal solo " +
                        "debe tener letras minúsculas y guiones bajos.");
        }
        return normalizeUnderscores(terminal);
    }

    public static String requestLeftHandSide(Scanner sc) {
        String leftHandSide;

        for (; ; ) {
            try {
                leftHandSide = defineLeftHandSide(sc);
                return leftHandSide;
            } catch (IllegalArgumentException e) {
                System.err.println(e.getMessage());
            }
        }
    }

    private static String defineLeftHandSide(Scanner sc)
            throws IllegalArgumentException {
        String input;

        System.out.print("Defina el lado izquierdo:\n");
        input = sc.nextLine();

        if (input.length() != 1 || !isUppercaseLetter(input.charAt(0)))
            throw new IllegalArgumentException("El lado izquierdo " +
                    "debe componerse de una única letra mayúscula.");
        return input;
    }

    public static String normalizeUnderscores(String s) {

        // Omite los guiones bajos adicionales que hay entre cada
        // palabra, dejando solo uno.
        StringBuilder normalizedUnderscores = new StringBuilder();

        boolean isReadingWord = false;

        for (char c : s.toCharArray()) {
            if (c != '_') {
                isReadingWord = true;
                normalizedUnderscores.append(c);
            } else {
                if (isReadingWord) {
                    isReadingWord = false;
                    normalizedUnderscores.append(c);
                }
            }
        }
        return normalizedUnderscores.toString();
    }

    /**
     * Note: this method can return {@code true} when working
     * with characters different of a letter, like a left paren.
     *
     * @param c the given letter.
     * @return {@code true} if the given letter is uppercase;
     * {@code false} otherwise.
     */
    public static boolean isUppercase(char c) {
        String s = String.valueOf(c);
        return s == s.toUpperCase();
    }

    public static boolean isLetter(char c) {
        String s = String.valueOf(c);
        return s.toLowerCase() != s.toUpperCase();
    }

    public static boolean isUppercaseLetter(char c) {
        return isLetter(c) && isUppercase(c);
    }

    private static boolean isNumber(char c) {
        try {
            Integer.parseInt(String.valueOf(c));
            return true;
        } catch (NumberFormatException _) {
            return false;
        }
    }
}
