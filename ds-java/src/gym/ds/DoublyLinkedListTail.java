package gym.ds;

import java.util.Comparator;

/**
 * 4) Doubly Linked List WITH Tail.
 * head + tail, every node has next and prev.
 *   addFirst / addLast / removeFirst / removeLast -> O(1)
 *   reverse traversal starts directly from the tail
 *   Sorted Insert -> O(n) (walk until the right place, then link in O(1))
 * Used in the project for: members sorted by name (Sorted Insert),
 * shown A -> Z from the head or Z -> A from the tail.
 */
public class DoublyLinkedListTail<T> {

    public static class Node<T> {
        public T data;
        public Node<T> next;
        public Node<T> prev;
        Node(T data) { this.data = data; }
    }

    private Node<T> head;
    private Node<T> tail;
    private int size;

    public Node<T> getHead() { return head; }
    public Node<T> getTail() { return tail; }
    public int size() { return size; }
    public boolean isEmpty() { return head == null; }

    /** O(1) */
    public void addFirst(T value) {
        Node<T> node = new Node<>(value);
        if (head == null) { head = tail = node; }
        else { node.next = head; head.prev = node; head = node; }
        size++;
    }

    /** O(1) */
    public void addLast(T value) {
        Node<T> node = new Node<>(value);
        if (tail == null) { head = tail = node; }
        else { tail.next = node; node.prev = tail; tail = node; }
        size++;
    }

    /** O(1) */
    public T removeFirst() {
        if (head == null) throw new StructureException("Underflow: the list is empty");
        T value = head.data;
        head = head.next;
        if (head == null) tail = null; else head.prev = null;
        size--;
        return value;
    }

    /** O(1) - this is the big advantage over the singly list with tail. */
    public T removeLast() {
        if (tail == null) throw new StructureException("Underflow: the list is empty");
        T value = tail.data;
        tail = tail.prev;
        if (tail == null) head = null; else tail.next = null;
        size--;
        return value;
    }

    /**
     * Sorted Insert - O(n).
     * Walk from the head until we find the first element that is bigger,
     * then put the new node before it.
     */
    public void sortedInsert(T value, Comparator<T> order) {
        if (head == null || order.compare(value, head.data) < 0) { addFirst(value); return; }
        if (order.compare(value, tail.data) >= 0) { addLast(value); return; }
        Node<T> current = head;
        while (current != null && order.compare(value, current.data) >= 0) current = current.next;
        // current is the first node bigger than value -> insert before it
        Node<T> node = new Node<>(value);
        node.prev = current.prev;
        node.next = current;
        current.prev.next = node;
        current.prev = node;
        size++;
    }

    public Node<T> findNode(Matcher<T> matcher) {
        for (Node<T> c = head; c != null; c = c.next) if (matcher.matches(c.data)) return c;
        return null;
    }

    /** O(1) unlink - handles head, tail and the single node case. */
    public void unlink(Node<T> node) {
        if (node.prev != null) node.prev.next = node.next; else head = node.next;
        if (node.next != null) node.next.prev = node.prev; else tail = node.prev;
        node.next = node.prev = null;
        size--;
    }

    public boolean remove(Matcher<T> matcher) {
        Node<T> n = findNode(matcher);
        if (n == null) return false;
        unlink(n);
        return true;
    }

    /** head -> tail */
    public void forEach(Visitor<T> visitor) {
        for (Node<T> c = head; c != null; c = c.next) visitor.visit(c.data);
    }

    /** tail -> head (reverse) in O(n) without any extra memory. */
    public void forEachReverse(Visitor<T> visitor) {
        for (Node<T> c = tail; c != null; c = c.prev) visitor.visit(c.data);
    }

    public void clear() { head = tail = null; size = 0; }
}
