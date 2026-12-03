import java.util.Comparator;

/**
 * Orders visitors by name and, when two visitors share a name, by ticket type.
 *
 * <p>This is the second ordering the park needs for the visit history. It is
 * deliberately kept out of {@link Visitor} because a visitor has one natural
 * ordering (by age) and can be sorted in many other ways; a
 * {@link Comparator} adds those alternative orderings without touching the
 * class being compared.</p>
 */
public class VisitorNameComparator implements Comparator<Visitor> {

    @Override
    public int compare(Visitor first, Visitor second) {
        int byName = first.getName().compareTo(second.getName());
        if (byName != 0) {
            return byName;
        }
        return first.getTicketType().compareTo(second.getTicketType());
    }
}
