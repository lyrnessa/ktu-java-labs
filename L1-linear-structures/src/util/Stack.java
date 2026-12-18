package util;

public interface Stack<E> {
    E pop();
    E peak();
    void push(E item);
    boolean isEmpty();
}
