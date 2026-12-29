package gym.ds;

/** A small condition used by Linear Search: returns true when the element is the one we want. */
public interface Matcher<T> {
    boolean matches(T item);
}
