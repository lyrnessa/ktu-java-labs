package util;

import java.util.ArrayList;
import java.util.EmptyStackException;

public class ArrayStack<E> implements Stack<E> {

    private ArrayList<E> array = new ArrayList<>();

    @Override
    public E pop(){
        if (isEmpty()){ throw new EmptyStackException();}
        return array.remove(array.size()-1);
    }
    @Override
    public E peak(){
        if (isEmpty()){ throw new EmptyStackException();}
        return array.get(array.size()-1);
    }
    @Override
    public void push(E item){
        array.add(item);
    }
    @Override
    public boolean isEmpty() {
        return array.isEmpty();
    }
}