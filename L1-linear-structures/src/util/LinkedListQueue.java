package util;
import java.util.LinkedList;
import java.util.NoSuchElementException;

public class LinkedListQueue<E> implements Queue<E> {
    private LinkedList<E> list = new LinkedList<>();
    public LinkedListQueue() {}
    public LinkedListQueue(LinkedList<E> list) {
        this.list = list;
    }

    @Override
    public void enqueue(E item)
    {
        list.addLast(item);
    }

    @Override
    public E dequeue()
    {
        if (isEmpty()) throw new NoSuchElementException();
        return list.removeFirst();
    }

    @Override
    public E peak()
    {
        if (isEmpty()) throw new NoSuchElementException();
        return list.getFirst();
    }

    @Override
    public boolean isEmpty() {
        return  list.isEmpty();
    }
}
