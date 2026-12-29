package gym.ds;

/**
 * 7) Queue using a Circular Array.
 * front = index of the first element, rear = index of the last element.
 * Indexes wrap around with (i + 1) % capacity, so we never shift elements.
 *   enqueue / dequeue / peek -> O(1)
 *   Overflow message when full.
 * Used in the project for: the review queue of new registrations with a real capacity.
 */
public class CircularArrayQueue<T> implements MyQueue<T> {

    private final Object[] items;
    private int front = 0;
    private int rear = -1;
    private int count = 0;

    public CircularArrayQueue(int capacity) {
        if (capacity <= 0) throw new IllegalArgumentException("capacity must be > 0");
        items = new Object[capacity];
    }

    public void enqueue(T value) {
        if (isFull()) throw new StructureException("Overflow: the queue is full (" + items.length + ")");
        rear = (rear + 1) % items.length;
        items[rear] = value;
        count++;
    }

    @SuppressWarnings("unchecked")
    public T dequeue() {
        if (isEmpty()) throw new StructureException("Underflow: the queue is empty");
        T value = (T) items[front];
        items[front] = null;
        front = (front + 1) % items.length;
        count--;
        if (count == 0) { front = 0; rear = -1; }   // reset when empty
        return value;
    }

    @SuppressWarnings("unchecked")
    public T peek() {
        if (isEmpty()) throw new StructureException("Underflow: the queue is empty");
        return (T) items[front];
    }

    public boolean isEmpty() { return count == 0; }
    public boolean isFull() { return count == items.length; }
    public int size() { return count; }
    public int capacity() { return items.length; }
    public int frontIndex() { return front; }
    public int rearIndex() { return rear; }
    public String kind() { return "Queue (Circular Array)"; }

    /** Raw cell i of the array (null = empty cell) - used to draw the circle on the screen. */
    @SuppressWarnings("unchecked")
    public T slot(int i) { return (T) items[i]; }

    @SuppressWarnings("unchecked")
    public void forEachFromFront(Visitor<T> visitor) {
        for (int i = 0, idx = front; i < count; i++, idx = (idx + 1) % items.length) {
            visitor.visit((T) items[idx]);
        }
    }
}
