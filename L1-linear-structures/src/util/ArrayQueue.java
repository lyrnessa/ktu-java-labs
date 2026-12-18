package util;

import java.util.NoSuchElementException;

/**
 * Circular-buffer based queue.
 * enqueue/dequeue/peak/isEmpty are all strict O(1) per call,
 * except for the occasional resize when the buffer is full,
 * which is amortized O(1) (same doubling argument as ArrayList/ArrayStack).
 */
public class ArrayQueue<E> implements Queue<E> {

    private int MIN_CAPACITY = 8;
    private Object[] array = new Object[MIN_CAPACITY]; // initial capacity
    private int head = 0;                   // index of the front element
    private int size = 0;                   // number of elements currently stored

    @Override
    public void enqueue(E item) {
        if (size == array.length) {
            resize(array.length * 2);
        }
        int tail = (head + size) % array.length;
        array[tail] = item;
        size++;
    }

    @Override
    public E dequeue() {
        if (isEmpty()) throw new NoSuchElementException();
        E item = (E) array[head];
        array[head] = null; // let go of the reference (avoid memory leaks)
        head = (head + 1) % array.length;
        size--;

        shrinkIfNeeded();
        return item;
    }

    @Override
    public E peak() {
        if (isEmpty()) throw new NoSuchElementException();
        return (E) array[head];
    }

    @Override
    public boolean isEmpty() {
        return size == 0;
    }

    private void resize(int newCapacity) {
        Object[] newArray = new Object[newCapacity];
        for (int i = 0; i < size; i++) {
            newArray[i] = array[(head + i) % array.length];
        }
        array = newArray;
        head = 0;
    }

    //do the resizing the opposite way to give exact space, so if the array is too sizey, too spacey and there are less elements than size
    private void shrinkIfNeeded() {
        if (array.length > MIN_CAPACITY && size <= array.length / 4) {
            resize(array.length / 2);
        }
    }
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < size; i++) {
            sb.append(array[(head + i) % array.length]);
            if (i < size - 1) {
                sb.append(", ");
            }
        }
        return sb.append("]").toString();
    }
    public int size() {
        return size;
    }

    public int capacity() {
        return array.length;
    }
}
