package grammar;

/**
 * Represents the grammar of an LR parser.
 */
public class Grammar {

    // Note that the non-terminal of the first production
    // is the start symbol.
    private Production[] productions;

    private int index;

    /**
     * Creates the grammar with a previous created production array.
     *
     * @param productions the given production array.
     */
    public Grammar(Production[] productions) {
        this.productions = productions;

        // to not add productions later.
        index = this.productions.length;
    }

    /**
     * Creates the production array attribute specifying how many
     * productions will be in there.
     *
     * @param productions number of productions.
     */
    public Grammar(int productions) {
        this.productions = new Production[productions];
    }

    /**
     * Adds one production to the production array attribute.
     *
     * @param production the production to be added.
     */
    public void add(Production production) {
        if (index >= productions.length)
            throw new ArrayIndexOutOfBoundsException(
                    "There's no more space to add productions.");
        productions[index] = production;
        index++;
    }

    public void setProductions(Production[] productions) {
        this.productions = productions;
    }

    public Production[] getProductions() {
        return productions;
    }
}
