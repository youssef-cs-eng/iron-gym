package gym.ds;

/**
 * 9) Array (helper structure).
 * Fixed size known in advance, direct access by index -> O(1).
 * Used in the project for: the 4 membership plans and their prices,
 * and a counter for how many members chose each plan.
 */
public class FixedArray<T> {

    private final Object[] items;

    public FixedArray(int length) {
        items = new Object[length];
    }

    /** O(1) */
    @SuppressWarnings("unchecked")
    public T get(int index) {
        checkIndex(index);
        return (T) items[index];
    }

    /** O(1) */
    public void set(int index, T value) {
        checkIndex(index);
        items[index] = value;
    }

    public int length() { return items.length; }

    /** Linear Search for the index - O(n). Returns -1 when not found. */
    @SuppressWarnings("unchecked")
    public int indexOf(Matcher<T> matcher) {
        for (int i = 0; i < items.length; i++) {
            if (items[i] != null && matcher.matches((T) items[i])) return i;
        }
        return -1;
    }

    private void checkIndex(int index) {
        if (index < 0 || index >= items.length) {
            throw new StructureException("Index " + index + " is outside the array (0.." + (items.length - 1) + ")");
        }
    }
}
