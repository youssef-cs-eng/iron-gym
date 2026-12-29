package gym.ds;

/**
 * 1) Singly Linked List WITHOUT Tail.
 * Only a head pointer.
 *   addFirst / removeFirst  -> O(1)
 *   addLast / removeLast    -> O(n)  (we must walk to the end)
 * Used in the project for: Activity Log (newest operation is always at the head).
 */
public class SinglyLinkedList<T> {

    public static class Node<T> {
        public T data;
        public Node<T> next;
        Node(T data) { this.data = data; }
    }

    private Node<T> head;
    private int size;

    public Node<T> getHead() { return head; }
    public int size() { return size; }
    public boolean isEmpty() { return head == null; }

    /** O(1) */
    public void addFirst(T value) {
        Node<T> node = new Node<>(value);
        node.next = head;
        head = node;
        size++;
    }

    /** O(n) - no tail, so we walk to the last node. */
    public void addLast(T value) {
        Node<T> node = new Node<>(value);
        if (head == null) { head = node; size++; return; }
        Node<T> current = head;
        while (current.next != null) current = current.next;
        current.next = node;
        size++;
    }

    /** O(1) */
    public T removeFirst() {
        if (head == null) throw new StructureException("Underflow: the list is empty");
        T value = head.data;
        head = head.next;
        size--;
        return value;
    }

    /** O(n) - we need the node BEFORE the last one. */
    public T removeLast() {
        if (head == null) throw new StructureException("Underflow: the list is empty");
        if (head.next == null) {            // only one node
            T value = head.data;
            head = null;
            size--;
            return value;
        }
        Node<T> current = head;
        while (current.next.next != null) current = current.next;
        T value = current.next.data;
        current.next = null;
        size--;
        return value;
    }

    /** Linear Search - O(n). Returns null when not found. */
    public T find(Matcher<T> matcher) {
        for (Node<T> c = head; c != null; c = c.next) {
            if (matcher.matches(c.data)) return c.data;
        }
        return null;
    }

    /** Delete the first matching element - O(n). Returns true if deleted. */
    public boolean remove(Matcher<T> matcher) {
        if (head == null) return false;
        if (matcher.matches(head.data)) { head = head.next; size--; return true; }
        Node<T> prev = head;
        while (prev.next != null) {
            if (matcher.matches(prev.next.data)) {
                prev.next = prev.next.next;
                size--;
                return true;
            }
            prev = prev.next;
        }
        return false;
    }

    /** Keep only the first maxSize elements (used to keep the log short). */
    public void trimTo(int maxSize) {
        while (size > maxSize) removeLast();
    }

    public void forEach(Visitor<T> visitor) {
        for (Node<T> c = head; c != null; c = c.next) visitor.visit(c.data);
    }

    public void clear() { head = null; size = 0; }
}
