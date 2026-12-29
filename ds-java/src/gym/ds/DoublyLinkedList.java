package gym.ds;

/**
 * 3) Doubly Linked List WITHOUT Tail.
 * Every node has next AND prev, only a head pointer.
 *   addFirst / removeFirst          -> O(1)
 *   delete a node we already reached -> O(1) (no need for the previous node)
 *   moving forward and backward      -> O(1) per step
 *   addLast                          -> O(n)
 * Used in the project for: Today's Attendance list (check-in at the front,
 * and the admin moves with Previous / Next buttons).
 */
public class DoublyLinkedList<T> {

    public static class Node<T> {
        public T data;
        public Node<T> next;
        public Node<T> prev;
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
        if (head != null) head.prev = node;
        head = node;
        size++;
    }

    /** O(n) - no tail. */
    public void addLast(T value) {
        if (head == null) { addFirst(value); return; }
        Node<T> current = head;
        while (current.next != null) current = current.next;
        Node<T> node = new Node<>(value);
        current.next = node;
        node.prev = current;
        size++;
    }

    /** O(1) */
    public T removeFirst() {
        if (head == null) throw new StructureException("Underflow: the list is empty");
        T value = head.data;
        head = head.next;
        if (head != null) head.prev = null;
        size--;
        return value;
    }

    /** Linear Search returning the NODE (so we can navigate from it with prev / next). */
    public Node<T> findNode(Matcher<T> matcher) {
        for (Node<T> c = head; c != null; c = c.next) {
            if (matcher.matches(c.data)) return c;
        }
        return null;
    }

    public T find(Matcher<T> matcher) {
        Node<T> n = findNode(matcher);
        return n == null ? null : n.data;
    }

    /** Unlink a node in O(1) using its prev pointer. */
    public void unlink(Node<T> node) {
        if (node.prev != null) node.prev.next = node.next;
        else head = node.next;                       // deleting the head
        if (node.next != null) node.next.prev = node.prev;
        node.next = node.prev = null;
        size--;
    }

    /** Search O(n) + unlink O(1). */
    public boolean remove(Matcher<T> matcher) {
        Node<T> n = findNode(matcher);
        if (n == null) return false;
        unlink(n);
        return true;
    }

    /** Index of a node (0-based) - O(n). */
    public int indexOf(Node<T> node) {
        int i = 0;
        for (Node<T> c = head; c != null; c = c.next, i++) if (c == node) return i;
        return -1;
    }

    /** Node at position index - O(n). */
    public Node<T> nodeAt(int index) {
        if (index < 0 || index >= size) return null;
        Node<T> c = head;
        for (int i = 0; i < index; i++) c = c.next;
        return c;
    }

    public void forEach(Visitor<T> visitor) {
        for (Node<T> c = head; c != null; c = c.next) visitor.visit(c.data);
    }

    public void clear() { head = null; size = 0; }
}
