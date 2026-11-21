package grammar;

import java.util.ArrayList;

public class Grammar {
    private final Production[] productions;

    public Grammar(Production[] productions) {
        Production currentProduction = null;
        int reviewedProductions = 0;

        // To find the first kernel.
        for (Production production : productions) {
            if (production.isKernel()) {
                if (production.getLeftHand() ==
                        production.getRightHand()[0].charAt(0))
                    throw new IllegalArgumentException(
                            "The kernel cannot have left recursion.");
                currentProduction = production;
                production.setShouldSkip(true);
                reviewedProductions++;
            }
        }
        ArrayList<String> nonTerminalsToAdd = new ArrayList<>();

        do {
            for (String symbol : currentProduction.getRightHand()) {
                if (symbol.length() == 1)
                    if (!nonTerminalsToAdd.contains(symbol))
                        nonTerminalsToAdd.add(symbol);
            }
            // Because the following loop can end in one of two ways:
            // either the production was found, or it was not found.
            boolean productionFound = false;

            // Search one production of the non-terminal being reviewed.
            for (Production production : productions) {
                if (!production.isShouldSkip()) {
                    if (production.getLeftHand() ==
                            nonTerminalsToAdd.getFirst().charAt(0)) {
                        currentProduction = production;
                        production.setShouldSkip(true);
                        productionFound = true;
                        reviewedProductions++;
                        break;
                    }
                }
            }
            // Remove the non-terminal we reviewed, because all of
            // its rules have been checked.
            if (!productionFound)
                nonTerminalsToAdd.removeFirst();
        } while (!nonTerminalsToAdd.isEmpty());

        if (reviewedProductions != productions.length)
            throw new IllegalArgumentException("Given the kernel, " +
                    "the road to the other productions doesn't reach all of them.");
        this.productions = productions;
    }

    public Production[] getProductions() {
        return productions;
    }
}
