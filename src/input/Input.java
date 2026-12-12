package input;

import java.util.ArrayList;
import java.util.Scanner;

public final class Input {

    // Stores the terminals wrote by the user.
    private static String[] terminals;

    private Input() {
    }

    public static void requestTerminals(Scanner sc) {
        ArrayList<String> ts = new ArrayList<>();

        int tokenNumber = 0;
        String input;

        loop:
        for (; ; ) {
            try {
                input = startMenu(sc);
                int answer = Integer.parseInt(input);

                switch (answer) {
                    case 1 -> {
                        tokenNumber++;
                        String terminal = requestTerminal(
                                tokenNumber, sc);
                        ts.add(terminal);
                    }
                    case 2 -> {
                        break loop;
                    }
                }
            } catch (IllegalArgumentException e) {
                // This catch is only for the startMenu method.
                System.err.println(e.getMessage());
            }
        }
        terminals = ts.toArray(new String[0]);
    }

    private static String startMenu(Scanner sc)
            throws IllegalArgumentException {
        String answer;

        System.out.print("Defina los terminales de su gramática:\n");
        System.out.print("1 - definir un terminal\n");
        System.out.print("2 - salir\n");
        answer = sc.nextLine();

        if (!answer.equals("1") && !answer.equals("2"))
            throw new IllegalArgumentException(
                    "Seleccione alguna de las opciones válidas.");
        return answer;
    }

    private static String requestTerminal(int number, Scanner sc) {
        String terminal;

        for (; ; ) {
            try {
                System.out.print("Defina el terminal " + number + ": ");
                terminal = defineTerminal(sc);
                return terminal;
            } catch (IllegalArgumentException e) {
                System.err.println(e.getMessage());
            }
        }
    }

    private static String defineTerminal(Scanner sc)
            throws IllegalArgumentException {
        String terminal = sc.nextLine().trim();

        if (terminal.isEmpty())
            throw new IllegalArgumentException("No puede estar vacío.");

        if (terminal.length() > 30)
            throw new IllegalArgumentException("Un terminal " +
                    "solo puede tener 30 caracteres o menos.");

        for (char c : terminal.toCharArray()) {
            if (isUppercaseLetter(c) || (!isLetter(c) && c != ' '))
                throw new IllegalArgumentException(
                        "Un terminal solo admite letras minúsculas" +
                                " y un espacio entre las palabras.");
        }
        return normalizeSpacesBetweenWords(terminal);
    }

    private static String normalizeSpacesBetweenWords(String s) {
        StringBuilder normalizedSpaces = new StringBuilder();

        boolean isReadingWord = false;

        for (char c : s.toCharArray()) {
            if (c != ' ') {
                isReadingWord = true;
                normalizedSpaces.append(c);
            } else {
                if (isReadingWord) {
                    isReadingWord = false;
                    normalizedSpaces.append(c);
                }
            }
        }
        return normalizedSpaces.toString();
    }

    public static void requestProductions(Scanner sc) {
    }

    private static class Production {
        String leftHandSide;
        String rightHandSide;

        private Production(String leftHandSide, String rightHandSide) {
            this.leftHandSide = leftHandSide;
            this.rightHandSide = rightHandSide;
        }
    }

    private static String requestLeftHandSide(Scanner sc) {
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

        System.out.print("Defina el lado izquierdo: ");
        input = sc.nextLine();

        if (input.length() != 1 || !isUppercaseLetter(input.charAt(0)))
            throw new IllegalArgumentException("El lado izquierdo " +
                    "debe componerse de una única letra mayúscula.");
        return input;
    }

    public static String requestRightHandSide(Scanner sc) {
        String rightHandSide;

        for (; ; ) {
            try {
                rightHandSide = defineRightHandSide(sc);
                return rightHandSide;
            } catch (IllegalArgumentException e) {
                System.err.println(e.getMessage());
            }
        }
    }

    private static String defineRightHandSide(Scanner sc)
            throws IllegalArgumentException {
        String input;

        System.out.print("Defina el lado derecho: ");
        input = sc.nextLine().trim();

        boolean symbolWasRead = false;

        for (int i = 0; i < input.length(); ) {
            if (symbolWasRead) {
                if (input.charAt(i) != ' ')
                    throw new IllegalArgumentException(
                            "Entre cada símbolo debe haber un" +
                                    " espacio que los separe.");
                i++;
                symbolWasRead = false;
            } else {
                if (isUppercaseLetter(input.charAt(i))) {
                    i++;
                    symbolWasRead = true;
                } else if (input.charAt(i) == 't') {
                    i += scanTokenWord(input.substring(i)).length();
                    symbolWasRead = true;
                } else if (input.charAt(i) != ' ')
                    throw new IllegalArgumentException(
                            "El lado derecho debe componerse únicamente " +
                                    "de terminales (la palabra 'token' y" +
                                    " su número), no-terminales (letras " +
                                    "mayúsculas) y espacios para separar" +
                                    " los símbolos.");
                else // it is a space.
                    i++;
            }
        }
        return normalizeSpacesBetweenWords(input);
    }

    private static String scanTokenWord(String s)
            throws IllegalArgumentException {
        StringBuilder sb = new StringBuilder();

        enum State {
            START,
            T_FOUND,
            O_FOUND,
            K_FOUND,
            E_FOUND,
            N_FOUND,
            TOKEN_NUMBER // Accepting state.
        }
        State state = State.START;

        loop:
        for (char c : s.toCharArray()) {
            switch (state) {
                case START -> {
                    if (c == 't') {
                        sb.append(c);
                        state = State.T_FOUND;
                    }
                }
                case T_FOUND -> {
                    if (c == 'o') {
                        sb.append(c);
                        state = State.O_FOUND;
                    } else
                        throw new IllegalArgumentException(
                                "Símbolo 'token' incompleto.");
                }
                case O_FOUND -> {
                    if (c == 'k') {
                        sb.append(c);
                        state = State.K_FOUND;
                    } else
                        throw new IllegalArgumentException(
                                "Símbolo 'token' incompleto.");
                }
                case K_FOUND -> {
                    if (c == 'e') {
                        sb.append(c);
                        state = State.E_FOUND;
                    } else
                        throw new IllegalArgumentException(
                                "Símbolo 'token' incompleto.");
                }
                case E_FOUND -> {
                    if (c == 'n') {
                        sb.append(c);
                        state = State.N_FOUND;
                    } else
                        throw new IllegalArgumentException(
                                "Símbolo 'token' incompleto.");
                }
                case N_FOUND -> {
                    if (isNonZeroDigit(c)) {
                        sb.append(c);
                        state = State.TOKEN_NUMBER;
                    } else
                        throw new IllegalArgumentException(
                                "Símbolo 'token' incompleto.");
                }
                case TOKEN_NUMBER -> {
                    if (isDigit(c))
                        sb.append(c);
                    else
                        break loop;
                }
            }
        }
        if (state != State.TOKEN_NUMBER)
            throw new IllegalArgumentException(
                    "Símbolo 'token' incompleto.");
        return sb.toString();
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
        return s.equals(s.toUpperCase());
    }

    public static boolean isLetter(char c) {
        String s = String.valueOf(c);
        return !s.toLowerCase().equals(s.toUpperCase());
    }

    public static boolean isUppercaseLetter(char c) {
        return isLetter(c) && isUppercase(c);
    }

    public static boolean isDigit(char c) {
        return c >= '0' && c <= '9';
    }

    /**
     * Compares the Unicode values of the chars.
     *
     * @param c the given char.
     * @return {@code true} if the given char is a number
     * between 1 and 9, inclusive; {@code false} otherwise.
     */
    public static boolean isNonZeroDigit(char c) {
        return c >= '1' && c <= '9';
    }

    public static String[] getTerminals() {
        return terminals;
    }
}
