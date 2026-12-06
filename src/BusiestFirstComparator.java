import java.util.Comparator;

/**
 * Orders attractions from the busiest to the quietest.
 *
 * <p>The park report needs one ordering that has nothing to do with how an
 * attraction is built, so it is written as a separate {@link Comparator} instead
 * of putting it inside {@link Attraction}. That keeps the class free of
 * knowledge about how management happens to want things sorted today: a second
 * report can sort the same objects by name, by id or by anything else without
 * touching the class.</p>
 *
 * @author Jiarui Zhang (25259638)
 * @version 2.0
 */
public class BusiestFirstComparator implements Comparator<Attraction> {

    /**
     * Compares two attractions by the number of visitors they have served, and
     * falls back to the name so that attractions with the same number always
     * come out in the same order.
     *
     * @param first  the first attraction
     * @param second the second attraction
     * @return a negative number when the first is busier
     */
    @Override
    public int compare(Attraction first, Attraction second) {
        if (first.getHistoryCount() > second.getHistoryCount()) {
            return -1;
        }
        if (first.getHistoryCount() < second.getHistoryCount()) {
            return 1;
        }
        return first.getName().compareTo(second.getName());
    }
}
