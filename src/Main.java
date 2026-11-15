import grammar.Production;

public class Main {
    public static void main(String[] args) {
        Production production = new Production(
                'E', new String[]{"E", "op", "T"});
        System.out.print("Constructed.");
    }
}
