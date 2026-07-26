package thaumcraft.api.crafting;

import java.util.*;
import java.util.function.BiPredicate;

/** Exact unordered multiset matcher shared by recipe logic and unit tests. */
public final class InfusionMultisetMatcher {
    private InfusionMultisetMatcher() {
    }

    public static <E, A> boolean matches(
            List<E> expected, List<A> actual, BiPredicate<E, A> predicate) {
        if (expected.size() != actual.size()) return false;
        List<A> remaining = new ArrayList<>(actual);
        for (E expectation : expected) {
            int match = -1;
            for (int index = 0; index < remaining.size(); index++) {
                if (predicate.test(expectation, remaining.get(index))) {
                    match = index;
                    break;
                }
            }
            if (match < 0) return false;
            remaining.remove(match);
        }
        return remaining.isEmpty();
    }
}
