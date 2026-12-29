package gym.ds;

/** Called once for every element while we traverse a structure. */
public interface Visitor<T> {
    void visit(T item);
}
