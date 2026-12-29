package gym.ds;

/**
 * 6) Stack using a Linked List.
 * push and pop happen at the head -> O(1).
 * No fixed capacity (no Overflow), only Underflow when empty.
 * Used in the project for: Undo with UNLIMITED steps.
 */
public class LinkedStack<T> implements MyStack<T> {

    private static class Node<T> {
        T data;
        Node<T> next;
        Node(T data, Node<T> next) { this.data = data; this.next = next; }
    }

    private Node<T> head;   // head = top
    private int size;

    public void push(T value) {
        head = new Node<>(value, head);
        size++;
    }

    public T pop() {
        if (head == null) throw new StructureException("Underflow: nothing to undo");
        T value = head.data;
        head = head.next;
        size--;
        return value;
    }

    public T peek() {
        if (head == null) throw new StructureException("Underflow: the stack is empty");
        return head.data;
    }

    public boolean isEmpty() { return head == null; }
    public boolean isFull() { return false; }
    public int size() { return size; }
    public int capacity() { return -1; }
    public String kind() { return "Stack (Linked List)"; }

    public void forEachFromTop(Visitor<T> visitor) {
        for (Node<T> c = head; c != null; c = c.next) visitor.visit(c.data);
    }
}
