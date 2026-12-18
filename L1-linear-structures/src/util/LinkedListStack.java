package util;

import java.util.LinkedList;
import java.util.EmptyStackException;

public class LinkedListStack<E> implements Stack<E> {

    private LinkedList<E> list = new LinkedList<>();
    public LinkedListStack() {}
    public LinkedListStack(LinkedList<E> list) {
        this.list = list;
    }
    @Override
    public E pop() {
        if(isEmpty()){
            throw new EmptyStackException();
        }
        return list.removeLast();
    }
    @Override
    public E peak() {
        if(isEmpty()){
            throw new EmptyStackException();
        }
        return list.peekLast();
    }
    @Override
    public void  push(E item){
        list.add(item);
    }
    @Override
    public boolean isEmpty() {
        return list.isEmpty();
    }
}