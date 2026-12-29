package gym.ds;

/**
 * One exception for all structure errors:
 * Overflow (full array), Underflow (pop / dequeue from empty), Not found.
 */
public class StructureException extends RuntimeException {
    public StructureException(String message) {
        super(message);
    }
}
