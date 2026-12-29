package gym.ds;

import java.util.Comparator;

/**
 * 2) Singly Linked List WITH Tail.
 * head + tail pointers.
 *   addFirst / addLast -> O(1)
 *   removeFirst        -> O(1)
 *   removeLast         -> O(n)  (a single link can't go back from the tail)
 * Used in the project for: the main members list in registration order
 * (every new registration coming from the website / database is appended at the tail).
 */
public class SinglyLinkedListTail<T> {

    public static class Node<T> {
        public T data;
        public Node<T> next;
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
        else { node.next = head; head = node; }
        size++;
    }

    /** O(1) thanks to the tail pointer. */
    public void addLast(T value) {
        Node<T> node = new Node<>(value);
        if (head == null) { head = tail = node; }
        else { tail.next = node; tail = node; }
        size++;
    }

    /** O(1) */
    public T removeFirst() {
        if (head == null) throw new StructureException("Underflow: the list is empty");
        T value = head.data;
        head = head.next;
        if (head == null) tail = null;   // list became empty
        size--;
        return value;
    }

    /** O(n) */
    public T removeLast() {
        if (head == null) throw new StructureException("Underflow: the list is empty");
        if (head == tail) {
            T value = head.data;
            head = tail = null;
            size--;
            return value;
        }
        Node<T> current = head;
        while (current.next != tail) current = current.next;
        T value = tail.data;
        current.next = null;
        tail = current;
        size--;
        return value;
    }

    /**
     * Sorted Insert - O(n): walk until the next node is bigger, then link the new node.
     * (Used when Undo brings back a deleted member to its correct place by id.)
     */
    public void sortedInsert(T value, Comparator<T> order) {
        if (head == null || order.compare(value, head.data) < 0) { addFirst(value); return; }
        if (order.compare(value, tail.data) >= 0) { addLast(value); return; }
        Node<T> prev = head;
        while (prev.next != null && order.compare(value, prev.next.data) >= 0) prev = prev.next;
        Node<T> node = new Node<>(value);
        node.next = prev.next;
        prev.next = node;
        size++;
    }

    /** Linear Search - O(n). */
    public T find(Matcher<T> matcher) {
        for (Node<T> c = head; c != null; c = c.next) {
            if (matcher.matches(c.data)) return c.data;
        }
        return null;
    }

    /** Linear Search that returns ALL matches in a new list - O(n). */
    public SinglyLinkedListTail<T> findAll(Matcher<T> matcher) {
        SinglyLinkedListTail<T> result = new SinglyLinkedListTail<>();
        for (Node<T> c = head; c != null; c = c.next) {
            if (matcher.matches(c.data)) result.addLast(c.data);
        }
        return result;
    }

    /** Replace the first matching element - O(n). */
    public boolean replace(Matcher<T> matcher, T newValue) {
        for (Node<T> c = head; c != null; c = c.next) {
            if (matcher.matches(c.data)) { c.data = newValue; return true; }
        }
        return false;
    }

    /** Delete the first matching element - O(n). Handles head, tail and single node. */
    public boolean remove(Matcher<T> matcher) {
        if (head == null) return false;
        if (matcher.matches(head.data)) {
            head = head.next;
            if (head == null) tail = null;
            size--;
            return true;
        }
        Node<T> prev = head;
        while (prev.next != null) {
            if (matcher.matches(prev.next.data)) {
                if (prev.next == tail) tail = prev;   // deleting the tail
                prev.next = prev.next.next;
                size--;
                return true;
            }
            prev = prev.next;
        }
        return false;
    }

    public void forEach(Visitor<T> visitor) {
        for (Node<T> c = head; c != null; c = c.next) visitor.visit(c.data);
    }

    public void clear() { head = tail = null; size = 0; }
}
