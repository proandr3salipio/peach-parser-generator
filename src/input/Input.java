package input;

import java.util.ArrayList;
import java.util.Scanner;

public final class Input {

    // Stores the terminals wrote by the user.
    // It has a maximum capacity of 100 terminals.
    private static String[] terminals;

    // Stores the productions defined by the user.
    private static Production[] productions;

    // This class is not instantiated.
    private Input() {
    }

    public static void requestTerminals(Scanner sc) {
        ArrayList<String> ts = new ArrayList<>();

        int tokenNumber = 1;
        String input;

        loop:
        for (; ; ) {
            try {
                if (tokenNumber > 100)
                    throw new IllegalStateException("Capacidad " +
                            "máxima de 100 terminales alcanzada.");
            } catch (IllegalStateException e) {
                System.err.println(e.getMessage());
                break;
            }
            System.out.print("Defina los terminales de su gramática.\n");
            System.out.print("1 - definir un terminal\n");
            System.out.print("2 - salir\n");
            input = sc.nextLine();

            try {
                if (!isOptionAvailable(
                        input, 1, 2))
                    throw new IllegalArgumentException(
                            "Seleccione alguna de las " +
                                    "opciones válidas.");
            } catch (IllegalArgumentException e) {
                System.err.println(e.getMessage());
                continue;
            }
            int answer = Integer.parseInt(input);

            switch (answer) {
                case 1 -> {
                    System.out.print("Defina el terminal "
                            + tokenNumber + ": ");
                    String terminal = requestTerminal(sc);

                    // Se revisa que el terminal dado no esté repetido.
                    for (String t : ts) {
                        try {
                            if (t.equals(terminal))
                                throw new IllegalArgumentException(
                                        "El terminal '" + terminal
                                                + "' ya existe.");
                        } catch (IllegalArgumentException e) {
                            System.err.println(e.getMessage());
                            continue loop;
                        }
                    }

                    for (; ; ) {
                        System.out.print("¿Confirma que es este " +
                                "el terminal que quiere definir?\n");
                        System.out.print(terminal);
                        System.out.println();

                        System.out.print("1 - sí\n");
                        System.out.print("2 - no\n");
                        input = sc.nextLine();

                        try {
                            if (!isOptionAvailable(
                                    input, 1, 2))
                                throw new IllegalArgumentException(
                                        "Seleccione alguna de las " +
                                                "opciones válidas.");
                        } catch (IllegalArgumentException e) {
                            System.err.println(e.getMessage());
                            continue;
                        }
                        answer = Integer.parseInt(input);

                        switch (answer) {
                            case 1 -> {
                                ts.add(terminal);
                                tokenNumber++;
                            }
                            case 2 -> {
                                continue loop;
                            }
                        }

                        // Solo se llega hasta aquí si se confirma el
                        // terminal.
                        break;
                    }
                }
                case 2 -> {
                    break loop;
                }
            }
        }
        terminals = ts.toArray(new String[0]);
    }

    /**
     * Verifica si la entrada recibida coincide con alguna de
     * las opciones de un menú numérico, en donde el número de
     * las opciones aumenta de 1 en 1.
     * <p>No se valida si el límite inferior es efectivamente menor
     * o si el límite superior es mayor, porque esta es una función
     * utilizada por otras partes del sistema en el que los valores
     * son constantes.
     *
     * @param input      la entrada recibida.
     * @param lowerBound la opción inicial del menú.
     * @param upperBound la opción final del menú.
     * @return {@code true} si la entrada coincide con alguno de
     * los números del menú; {@code false} de lo contrario.
     */
    public static boolean isOptionAvailable(
            String input, int lowerBound, int upperBound) {
        boolean matches = false;

        for (int i = lowerBound; i <= upperBound; i++) {
            if (input.equals(String.valueOf(i))) {
                matches = true;
                break;
            }
        }
        return matches;
    }

    private static String requestTerminal(Scanner sc) {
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
        ArrayList<Production> ps = new ArrayList<>();

        int productionNumber = 1;
        String input;

        loop:
        for (; ; ) {
            System.out.print("Defina las producciones de su gramática.\n");
            System.out.print("1 - definir una producción\n");
            System.out.print("2 - mostrar las producciones escritas\n");
            System.out.print("3 - salir\n");
            input = sc.nextLine();

            try {
                if (!isOptionAvailable(
                        input, 1, 3))
                    throw new IllegalArgumentException(
                            "Seleccione alguna de las " +
                                    "opciones válidas.");
            } catch (IllegalArgumentException e) {
                System.err.println(e.getMessage());
                continue;
            }
            int answer = Integer.parseInt(input);

            switch (answer) {
                case 1 -> {
                    System.out.print("Defina la producción "
                            + productionNumber + ".\n");
                    String lhs = requestLeftHandSide(sc);
                    String rhs = requestRightHandSide(sc);

                    // Se revisa si realmente existen los tokens
                    // recibidos.
                    for (String symbol : rhs.split(" ")) {
                        if (symbol.length() != 1) { // it's a terminal.
                            String tokenNumber = symbol.substring(
                                    5);
                            try {
                                if (tokenNumber.length() > 3 ||
                                        Integer.parseInt(tokenNumber) >
                                                terminals.length)
                                    throw new IllegalArgumentException(
                                            "El token '" + symbol +
                                                    "' no existe.");
                            } catch (IllegalArgumentException e) {
                                System.err.println(e.getMessage());
                                continue loop;
                            }
                        }
                    }
                    for (; ; ) {
                        System.out.print("¿Confirma que es esta la" +
                                " producción que quiere definir?\n");
                        Production.display(lhs, rhs);
                        System.out.println();

                        System.out.print("1 - sí\n");
                        System.out.print("2 - no\n");
                        input = sc.nextLine();

                        try {
                            if (!isOptionAvailable(
                                    input, 1, 2))
                                throw new IllegalArgumentException(
                                        "Seleccione alguna de las " +
                                                "opciones válidas.");
                        } catch (IllegalArgumentException e) {
                            System.err.println(e.getMessage());
                            continue;
                        }
                        answer = Integer.parseInt(input);

                        switch (answer) {
                            case 1 -> {
                                ps.add(new Production(lhs, rhs));
                                productionNumber++;
                            }
                            case 2 -> {
                                continue loop;
                            }
                        }

                        // Solo se llega hasta aquí si se confirma la
                        // producción.
                        break;
                    }
                }
                case 2 -> {
                    if (ps.isEmpty())
                        System.err.println("No hay producciones aún.");
                    else {
                        for (Production p : ps) {
                            p.display();
                            System.out.println();
                        }
                    }
                }
                case 3 -> {
                    break loop;
                }
            }
        }
        productions = ps.toArray(new Production[0]);
    }

    private static class Production {
        String leftHandSide;
        String rightHandSide;

        private Production(String leftHandSide, String rightHandSide) {
            this.leftHandSide = leftHandSide;
            this.rightHandSide = rightHandSide;
        }

        /**
         * Imprime la representación básica de una producción mostrada
         * en la teoría de compiladores.
         * <p>No devuelve un objeto como un String porque no sería
         * utilizado por nada; esta función tiene como finalidad mostrar
         * una representación conocida de las producciones.
         */
        private void display() {
            String[] rhs = rightHandSide.split(" ");
            System.out.print(leftHandSide + " -> ");

            for (int i = 0; i < rhs.length; i++) {
                if (rhs[i].length() != 1)
                    System.out.print(terminals[Integer.parseInt(
                            rhs[i].substring(5)) - 1]);
                else
                    System.out.print(rhs[i]);

                if (i != rhs.length - 1)
                    System.out.print(" ");
            }
        }

        /**
         * Funciona igual que la función de instancia display, pero
         * la utilidad de esta es mostrar la representación de una
         * producción sin tener que crear un objeto Production.
         *
         * @param leftHandSide  el lado izquierdo de la producción.
         * @param rightHandSide el lado derecho de la producción.
         */
        private static void display(
                String leftHandSide, String rightHandSide) {
            String[] rhs = rightHandSide.split(" ");
            System.out.print(leftHandSide + " -> ");

            for (int i = 0; i < rhs.length; i++) {
                if (rhs[i].length() != 1)
                    System.out.print(terminals[Integer.parseInt(
                            rhs[i].substring(5)) - 1]);
                else
                    System.out.print(rhs[i]);

                if (i != rhs.length - 1)
                    System.out.print(" ");
            }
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

        System.out.print("Lado izquierdo: ");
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

        System.out.print("Lado derecho: ");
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
                else // it's a space.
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
