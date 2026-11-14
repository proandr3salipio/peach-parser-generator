import grammar.Grammar;
import grammar.Production;

public class Main {
    public static void main(String[] args) {
        Production production = new Production('P', "E");
        production.draw();
        System.out.println();

        Grammar grammar = new Grammar(5);

        Production production1 = new Production(
                'S', "V = E");
        Production production2 = new Production(
                'S', "id");
        Production production3 = new Production(
                'V', "id");
        Production production4 = new Production(
                'V', "id [ E ]");
        Production production5 = new Production(
                'E', "V");

        try {
            grammar.add(production1);
            grammar.add(production2);
            grammar.add(production3);
            grammar.add(production4);
            grammar.add(production5);
        } catch (ArrayIndexOutOfBoundsException e) {
            System.err.println(e.getMessage());
        }

        Grammar grammar1 = new Grammar(new Production[]{production});

        char x = 'g';
        String s = String.valueOf(x);
        System.out.print(s);
        System.out.println();
        System.out.print(s.toUpperCase());
    }
}
