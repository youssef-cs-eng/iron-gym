package gym.ds;

/**
 * Same interface for both queue implementations,
 * so the program can switch between CircularArrayQueue and LinkedQueue.
 */
public interface MyQueue<T> {
    void enqueue(T value);   // Overflow when an array queue is full
    T dequeue();             // Underflow when empty
    T peek();
    boolean isEmpty();
    boolean isFull();
    int size();
    int capacity();          // -1 means unlimited
    String kind();
    void forEachFromFront(Visitor<T> visitor);
}
