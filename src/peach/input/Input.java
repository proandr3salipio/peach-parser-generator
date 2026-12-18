package peach.input;

import java.util.*;

public final class Input {

    // Stores the productions defined by the user.
    private static String[] productions;

    private Input() {
    }

    public static void run() {
        try (Scanner sc = new Scanner(System.in)) {
            requestProductions(sc);
        }
    }

    private static void requestProductions(Scanner sc) {

        // To implement an optimal algorithm for detecting repeated
        // elements.
        LinkedHashSet<String> ps = new LinkedHashSet<>();

        // To get access to the productions using an index.
        // When an element is added to the Set, it is also added here.
        ArrayList<String> psList = new ArrayList<>();

        int productionNumber = 1;
        String input;

        loop:
        for (; ; ) {
            if (ps.size() > 3) {
                System.err.println("The maximum limit for productions has" +
                        " been reached.");
                break;
            }
            System.out.println("Welcome to Peach PG! Define your grammar.");
            System.out.println("1 - Write a production");
            System.out.println("2 - Show written productions");
            System.out.println("3 - Exit");
            input = sc.nextLine();

            if (!input.equals("1") && !input.equals("2") &&
                    !input.equals("3")) {
                System.err.println("Invalid option.");
                continue;
            }
            int answer = Integer.parseInt(input);

            switch (answer) {
                case 1 -> {
                    System.out.println(
                            "Define production " + productionNumber + ".");
                    String lhs = requestLHS(sc);
                    String rhs = requestRHS(sc);
                    String production = lhs + " -> " + rhs;

                    int lengthBeforeAdding = ps.size();
                    ps.add(production);
                    psList.add(production);

                    if (lengthBeforeAdding == ps.size()) {
                        System.err.println(
                                "Written production already exists.");
                        psList.remove(production);
                        continue;
                    }
                    for (; ; ) {
                        System.out.println("Are you sure that this is" +
                                " the production you want to define?");
                        System.out.println(production);
                        System.out.println("1 - Yes");
                        System.out.println("2 - No");
                        input = sc.nextLine();

                        if (!input.equals("1") && !input.equals("2")) {
                            System.err.println("Invalid option.");
                            continue;
                        }
                        answer = Integer.parseInt(input);

                        switch (answer) {
                            case 1 -> productionNumber++;
                            case 2 -> {
                                ps.remove(production);
                                psList.remove(production);
                            }
                        }
                        break;
                    }
                }
                case 2 -> {
                    if (ps.isEmpty()) {
                        System.err.println("There are no productions yet.");
                    } else {
                        for (int i = 0; i < psList.size(); i++) {
                            System.out.println(
                                    i + 1 + ". " + psList.get(i));
                        }
                    }
                }
                case 3 -> {
                    break loop;
                }
            }
        }
        productions = ps.toArray(new String[0]);
    }

    private static String requestLHS(Scanner sc) {
        String lhs;

        for (; ; ) {
            try {
                lhs = defineLHS(sc);
                return lhs;
            } catch (IllegalArgumentException e) {
                System.err.println(e.getMessage());
            }
        }
    }

    private static String defineLHS(Scanner sc)
            throws IllegalArgumentException {
        String input;

        System.out.print("Left-hand side: ");
        input = sc.nextLine();

        if (input.length() != 1 ||
                !Utils.isUppercaseLetter(input.charAt(0))) {
            throw new IllegalArgumentException(
                    "The left-hand side must consist of" +
                            " a single uppercase letter.");
        }
        return input;
    }

    private static String requestRHS(Scanner sc) {
        String rhs;

        for (; ; ) {
            try {
                rhs = defineRHS(sc);
                return rhs;
            } catch (IllegalArgumentException e) {
                System.err.println(e.getMessage());
            }
        }
    }

    private static String defineRHS(Scanner sc)
            throws IllegalArgumentException {
        String input;

        System.out.print("Right-hand side: ");
        input = sc.nextLine().trim();

        if (input.isEmpty()) {
            throw new IllegalArgumentException("Cannot be empty.");
        }

        // Reconstructs the input while it is being validated.
        // Also omits extra spaces between symbols.
        StringBuilder sB = new StringBuilder();

        boolean symbolWasRead = false;

        for (int i = 0; i < input.length(); ) {
            if (symbolWasRead) {
                if (input.charAt(i) != ' ') {
                    throw new IllegalArgumentException(
                            "There must be a space between the symbols.");
                }
                sB.append(input.charAt(i));
                i++;
                symbolWasRead = false;
            } else {
                if (Utils.isLowercaseLetter(input.charAt(i))) {
                    String terminal = scanTerminal(input.substring(i));
                    sB.append(terminal);
                    i += terminal.length();
                    symbolWasRead = true;
                } else if (Utils.isUppercaseLetter(input.charAt(i))) {
                    sB.append(input.charAt(i));
                    i++;
                    symbolWasRead = true;
                } else if (input.charAt(i) == ' ') {
                    i++;
                } else {
                    String unexpectedChar = "Unexpected '" +
                            input.charAt(i) + "' character.\n";
                    String explanation = """
                            The right-hand side only recognizes the \
                            following characters:
                            Lowercase letters (terminals)
                            Uppercase letters (non-terminals)
                            Space (to separate symbols)
                            """;
                    throw new IllegalArgumentException(
                            unexpectedChar + explanation);
                }
            }
        }
        return sB.toString();
    }

    private static String scanTerminal(String s)
            throws IllegalArgumentException {
        StringBuilder sB = new StringBuilder();

        enum State {
            START,
            LOWERCASE, // accepting state.
            UNDERSCORE
        }
        State state = State.START;

        int index = 1;

        loop:
        for (char c : s.toCharArray()) {
            if (index > 30) {
                throw new IllegalArgumentException("Terminal length " +
                        "exceeded: a terminal must be 30 characters " +
                        "or less.");
            }
            switch (state) {
                case START -> {
                    if (Utils.isLowercaseLetter(c)) {
                        sB.append(c);
                        state = State.LOWERCASE;
                    }
                    // An else here doesn't exist because this method
                    // is only invoked if a lowercase letter is found.
                }
                case LOWERCASE -> {
                    if (Utils.isLowercaseLetter(c)) {
                        sB.append(c);
                    } else if (c == '_') {
                        sB.append(c);
                        state = State.UNDERSCORE;
                    } else {
                        break loop;
                    }
                }
                case UNDERSCORE -> {
                    if (Utils.isLowercaseLetter(c)) {
                        sB.append(c);
                        state = State.LOWERCASE;
                    } else {
                        throw new IllegalArgumentException("Incomplete" +
                                " terminal: an underscore is always " +
                                "followed by a lowercase letter.");
                    }
                }
            }
            index++;
        }
        if (state != State.LOWERCASE) {
            throw new IllegalArgumentException("Incomplete terminal: an " +
                    "underscore is always followed by a lowercase letter.");
        }
        return sB.toString();
    }

    private static class Utils {
        private Utils() {
        }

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

        public static boolean isLowercaseLetter(char c) {
            return isLetter(c) && !isUppercase(c);
        }
    }
}
