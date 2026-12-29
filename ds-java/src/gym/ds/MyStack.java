package gym.ds;

/**
 * Same interface for both stack implementations,
 * so the program can switch between ArrayStack and LinkedStack.
 */
public interface MyStack<T> {
    void push(T value);      // Overflow when an array stack is full
    T pop();                 // Underflow when empty
    T peek();
    boolean isEmpty();
    boolean isFull();
    int size();
    int capacity();          // -1 means unlimited
    String kind();           // name shown on the screen
    void forEachFromTop(Visitor<T> visitor);
}
