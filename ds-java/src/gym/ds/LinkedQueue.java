package gym.ds;

/**
 * 8) Queue using a Linked List.
 * head = front (dequeue), tail = rear (enqueue).
 *   enqueue / dequeue -> O(1), no maximum size.
 * Used in the project for: an open review queue (no capacity limit).
 */
public class LinkedQueue<T> implements MyQueue<T> {

    private static class Node<T> {
        T data;
        Node<T> next;
        Node(T data) { this.data = data; }
    }

    private Node<T> front;   // head
    private Node<T> rear;    // tail
    private int size;

    public void enqueue(T value) {
        Node<T> node = new Node<>(value);
        if (rear == null) { front = rear = node; }
        else { rear.next = node; rear = node; }
        size++;
    }

    public T dequeue() {
        if (front == null) throw new StructureException("Underflow: the queue is empty");
        T value = front.data;
        front = front.next;
        if (front == null) rear = null;   // queue became empty
        size--;
        return value;
    }

    public T peek() {
        if (front == null) throw new StructureException("Underflow: the queue is empty");
        return front.data;
    }

    public boolean isEmpty() { return front == null; }
    public boolean isFull() { return false; }
    public int size() { return size; }
    public int capacity() { return -1; }
    public String kind() { return "Queue (Linked List)"; }

    public void forEachFromFront(Visitor<T> visitor) {
        for (Node<T> c = front; c != null; c = c.next) visitor.visit(c.data);
    }
}
