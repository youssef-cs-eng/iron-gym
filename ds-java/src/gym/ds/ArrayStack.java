package gym.ds;

/**
 * 5) Stack using an Array.
 * Fixed capacity, top = index of the last element.
 *   push / pop / peek -> O(1)
 *   Must handle Overflow (full) and Underflow (empty).
 * Used in the project for: Undo with a LIMITED number of steps.
 */
public class ArrayStack<T> implements MyStack<T> {

    private final Object[] items;
    private int top = -1;

    public ArrayStack(int capacity) {
        if (capacity <= 0) throw new IllegalArgumentException("capacity must be > 0");
        items = new Object[capacity];
    }

    public void push(T value) {
        if (isFull()) throw new StructureException("Overflow: the Undo stack is full (" + items.length + " steps)");
        items[++top] = value;
    }

    @SuppressWarnings("unchecked")
    public T pop() {
        if (isEmpty()) throw new StructureException("Underflow: nothing to undo");
        T value = (T) items[top];
        items[top--] = null;
        return value;
    }

    @SuppressWarnings("unchecked")
    public T peek() {
        if (isEmpty()) throw new StructureException("Underflow: the stack is empty");
        return (T) items[top];
    }

    public boolean isEmpty() { return top == -1; }
    public boolean isFull() { return top == items.length - 1; }
    public int size() { return top + 1; }
    public int capacity() { return items.length; }
    public int topIndex() { return top; }
    public String kind() { return "Stack (Array)"; }

    /** Raw cell i of the array (null = empty cell) - used to draw the array on the screen. */
    @SuppressWarnings("unchecked")
    public T slot(int i) { return (T) items[i]; }

    @SuppressWarnings("unchecked")
    public void forEachFromTop(Visitor<T> visitor) {
        for (int i = top; i >= 0; i--) visitor.visit((T) items[i]);
    }
}
