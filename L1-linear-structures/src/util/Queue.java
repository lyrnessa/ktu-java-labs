package util;

public interface Queue<E> {
    public void enqueue(E item);  // O(1) amortized
    public E dequeue();            // O(1) amortized
    public E peak();                // O(1)
    public boolean isEmpty();       // O(1)
}
