import grammar.Grammar;
import grammar.Production;

public class Main {
    public static void main(String[] args) {
        Production production = new Production(
                'T', new String[]{"T", "star", "N"}, false);
        Production production1 = new Production(
                'T', new String[]{"T", "slash", "N"}, false);
        Production production2 = new Production(
                'T', new String[]{"N"}, false);
        Production production3 = new Production(
                'T', new String[]{"T", "circumflex", "N"}, false);
        Production production4 = new Production(
                'E', new String[]{"T"}, false);
        Production production5 = new Production(
                'E', new String[]{"E", "op", "T"}, false);
        Production production6 = new Production(
                'P', new String[]{"E"}, false);
        Production production7 = new Production(
                'N', new String[]{"op", "nl"}, true);
        Production production8 = new Production(
                'N', new String[]{"nl"}, false);
        Production production9 = new Production(
                'T', new String[]{"T", "percent", "N"}, false);

        Production[] productions = {
                production, production1,
                production2, production3,
                production4, production5,
                production6, production7,
                production8, production9};

        Grammar grammar = new Grammar(productions);
        System.out.println("Well done.");
    }
}
