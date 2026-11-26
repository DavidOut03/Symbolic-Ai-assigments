package leidenuniv.symbolicai;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import leidenuniv.symbolicai.logic.KB;
import leidenuniv.symbolicai.logic.Predicate;
import leidenuniv.symbolicai.logic.Sentence;
import leidenuniv.symbolicai.logic.Term;

public class MyAgent extends Agent {


    @Override
    public KB forwardChain(KB kb) {
        //This method should perform a forward chaining on the kb given as argument, until no new facts are added to the KB.
        //It starts with an empty list of facts. When ready, it returns a new KB of ground facts (bounded).
        //The resulting KB includes all deduced predicates, actions, additions and deletions, and goals.
        //These are then processed by processFacts() (which is already implemented for you)
        //HINT: You should assume that forwardChain only allows *bound* predicates to be added to the facts list for now.

        HashMap<String, Predicate> facts = new HashMap<>();
        int sizeBefore;

        do {
            sizeBefore = facts.size();

            // For each rule try to find substitutions so that a new fact can be produced
            for (Sentence rule : kb.rules()) {
                Collection<HashMap<String, String>> allSubstitutions = new ArrayList<>();

                HashMap<String, Predicate> conditionFacts = new HashMap<>(facts);
                conditionFacts.values().removeIf(Predicate::isAction);

                findAllSubstitutions(allSubstitutions, new HashMap<>(), rule.conditions, conditionFacts);

                // If there are any subsitutions which can be made for the conditions try to update the conclusion
                for (HashMap<String, String> substitution : allSubstitutions) {
                    for (Predicate conclusion : rule.conclusions) {
                        Predicate newFact = substitute(conclusion, substitution);

                        // If there are still any variables its not a fact
                        if (!newFact.bound())
                            continue;


                        facts.put(newFact.toString(), newFact);
                    }
                }

            }

            // While there is new information added to the facts continue
        } while (facts.size() > sizeBefore);


        return new KB(facts.values());
    }

    @Override
    public boolean findAllSubstitutions(Collection<HashMap<String, String>> allSubstitutions,
                                        HashMap<String, String> substitution, Vector<Predicate> conditions, HashMap<String, Predicate> facts) {
        //Recursive method to find *all* valid substitutions for a vector of conditions, given a set of facts

        //The recursion is over Vector<Predicate> conditions (so this vector gets shorter and shorter, the farther you are with finding substitutions)

        //It returns true if at least one substitution is found (can be the empty substitution, if nothing needs to be substituted to unify the conditions with the facts)
        //allSubstitutions is a list of all substitutions that are found, which was passed by reference (so you use it build the list of substitutions)
        //substitution is the one we are currently building recursively.
        //conditions is the list of conditions you  still need to find a subst for (this list shrinks the further you get in the recursion).
        //facts is the list of predicates you need to match against (find substitutions so that a predicate form the conditions unifies with a fact)

        // Base condition nothing to compare so return true.
        if (conditions.isEmpty()) {
            allSubstitutions.add(substitution);
            return true;
        }

        Predicate firstCondition = conditions.getFirst();
        Predicate condition = substitute(firstCondition, substitution);
        Vector<Predicate> remainingConditions = new Vector<>(conditions.stream().skip(1).toList());

        boolean isSpecialConditon = condition.not || condition.eql | condition.neg;
        boolean positiveConditionLeft = remainingConditions.stream().anyMatch(c -> !c.not && !c.eql && !c.neg);

         if(isSpecialConditon && !condition.bound() && positiveConditionLeft) {
            remainingConditions.add(firstCondition);
            return findAllSubstitutions(allSubstitutions, substitution, new Vector<>(remainingConditions), facts);
        }

        // If the current condition is not or equal there is nothing to be unified it just has to compare the values inside and go to the next values
        if (condition.not) {
            if (condition.not())
                return findAllSubstitutions(allSubstitutions, substitution, new Vector<>(remainingConditions), facts);

            return false;
        }

        if (condition.eql) {
            if (condition.eql())
                return findAllSubstitutions(allSubstitutions, substitution, new Vector<>(remainingConditions), facts);

            return false;
        }

        // For other facts we need negation
        if (condition.neg) {
            for (Map.Entry<String, Predicate> factEntry : facts.entrySet()) {
                Predicate fact = factEntry.getValue();
                HashMap<String, String> possibleSubstitutions = unifiesWith(condition, fact);

                if (possibleSubstitutions != null)
                    return false;
            }

            return findAllSubstitutions(allSubstitutions, substitution, new Vector<>(remainingConditions), facts);
        }

        boolean foundAny = false;
        for (Map.Entry<String, Predicate> factEntry : facts.entrySet()) {
            Predicate fact = factEntry.getValue();
            HashMap<String, String> possibleSubstitutions = unifiesWith(condition, fact);

            if (possibleSubstitutions == null)
                continue;

            HashMap<String, String> foundSubstitutions = new HashMap<>(substitution);
            foundSubstitutions.putAll(possibleSubstitutions);

            Vector<Predicate> filledInConditions = new Vector<>(remainingConditions.stream().map(c -> substitute(c, foundSubstitutions)).toList());
            boolean validPath = findAllSubstitutions(allSubstitutions, foundSubstitutions, new Vector<>(filledInConditions), facts);

            if (validPath && !foundAny)
                foundAny = true;
        }

        return foundAny;
    }

    @Override
    public HashMap<String, String> unifiesWith(Predicate p, Predicate f) {
        //Returns the valid substitution for which p predicate unifies with f
        //You may assume that Predicate f is fully bound (i.e., it has no variables anymore)
        //The result can be an empty substitution, if no subst is needed to unify p with f (e.g., if p an f contain the same constants or do not have any terms)
        //Please note because f is bound and p potentially contains the variables, unifiesWith is NOT symmetrical
        //So: unifiesWith("human(X)","human(joost)") returns X=joost, while unifiesWith("human(joost)","human(X)") returns null
        //If no subst is found it returns null

        /**
         *  F is bound so parent(joost, leon)
         *
         *  p is bounded or unbounded:
         *  - Fully Bounded: parent(joost, leon) return empty map because no subsitutions needed
         *  - Partial bounded: parent(joost, X) returns X -> something
         *  - Unbounded: parent(X, Y) return Y -> something
         *
         *  p = f -> hashmap with subsituted variables
         *
         *  pname != fname return null because there is nothing to subsitute because function names are different
         */

        // If name or argument is different so this can never be unified parent(joost, leon) != sibling(joost, leon) and parent(joost,leon) != human(joost)
        if (!p.getName().equals(f.getName()) || p.getTerms().size() != f.getTerms().size())
            return null;

        // Since the predicates match no substitutions are needed.
        if (p.toString().equals(f.toString()))
            return new HashMap<>();

        HashMap<String, String> substitutions = new HashMap<>();
        for (int termId = 0; termId < p.getTerms().size(); termId++) {
            Term pTerm = p.getTerm(termId);
            Term fTerm = f.getTerm(termId);

            boolean pTermIsBounded = !pTerm.var;
            if (pTermIsBounded) {
                if (pTerm.toString().equals(fTerm.toString()))
                    continue;

                /**
                 * If the term from p is already a constant and different than the term from f then they can never be the same
                 * parent(X, peter) != parent(joost, leon)
                 */
                return null;
            }


            /**
             *  If the term is already substituded and doesnt match the fterm than this cant be unified
             *  parent(X,X) X1 = joost and X2 = leon and f = parent(joost, joost)
             */
            if (substitutions.containsKey(pTerm.term) && !substitutions.get(pTerm.term).equals(fTerm.term)) {
                return null;
            }

            substitutions.put(pTerm.term, fTerm.term);
        }
        return substitutions;
    }

    @Override
    public Predicate substitute(Predicate old, HashMap<String, String> s) {
        // Substitutes all variable terms in predicate <old> for values in substitution <s>
        //(only if a key is present in s matching the variable name of course)
        //Use Term.substitute(s)

        Predicate copy = new Predicate(old.toString());

        for (Term term : copy.getTerms()) {
            term.substitute(s);
        }

        return copy;
    }

    @Override
    public Plan idSearch(int maxDepth, KB kb, Predicate goal) {
        //The main iterative deepening loop
        //Returns a plan, when the depthFirst call returns a plan for depth d.
        //Ends at maxDepth
        //Predicate goal is the goal predicate to find a plan for.
        //Return null if no plan is found.

        for(int i = 1; i <= maxDepth; i++) {
            Plan plan = depthFirst(i, 0, kb, goal, new Plan());

            if(plan != null)
                return plan;
        }

        return null;
    }

    @Override
    public Plan depthFirst(int maxDepth, int depth, KB state, Predicate goal, Plan partialPlan) {
        //Performs a depthFirst search for a plan to get to Predicate goal
        //Is a recursive function, with each call a deeper action in the plan, building up the partialPlan
        //Caps when maxDepth=depth
        //Returns (bubbles back through recursion) the plan when the state entails the goal predicate
        //Returns null if capped or if there are no (more) actions to perform in one node (state)
        //HINT: make use of think() and act() using the local state for the node in the search you are in.


        // When an action is taken and the new state contains the goal return the plan
        if(state.contains(goal))
            return partialPlan;

        // When the max amount of actions has been taken return null, no successful plan.
        if(depth >= maxDepth)
            return null;

        KB copyState = new KB().union(state);
        KB possibleActions = new KB();

        think(copyState, null, possibleActions);

        for (Predicate action : possibleActions.rules().stream().map(Predicate::new).toList()) {
            KB postAction = new KB().union(copyState);
            Plan copyPlan = new Plan(partialPlan);

            act(null, action, postAction, null);
            copyPlan.add(action);

            Plan foundPlan = depthFirst(maxDepth, depth + 1, postAction, goal, copyPlan);
            if(foundPlan != null)
                return foundPlan;
        }

        return null;
    }
}
