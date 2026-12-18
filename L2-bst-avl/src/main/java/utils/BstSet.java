package utils;

import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Stack;

/**
 * The binary search tree implementation of a ordered set.
 *
 * @param <E> Aibės elemento tipas. Turi tenkinti interfeisą Comparable<E>, or
 *  * an object that implements Comparator<E> interface must be passed through the class constructor
 * @author darius.matulis@ktu.lt
 * @task Review and understand the provided methods.
 */
public class BstSet<E extends Comparable<E>> implements SortedSet<E>, Cloneable {

    // The roor node of tree
    protected BstNode<E> root = null;
    // Tree size
    protected int size = 0;
    // Pointer to comparator
    protected Comparator<? super E> c;

    /**
     * Creates a set object, whereby comparator is defined by Comparable<E>
     */
    public BstSet() {
        this.c = Comparator.naturalOrder();
    }

    /**
     * Creates a set object with custom Comparator<E> comparator
     *
     * @param c Comparator
     */
    public BstSet(Comparator<? super E> c) {
        this.c = c;
    }

    /**
     * Checks if the set is empty.
     *
     * @return Returns true if the set is empty.
     */
    @Override
    public boolean isEmpty() {
        return root == null;
    }

    /**
     * @return Returns the number of elements in the array.
     */
    @Override
    public int size() {
        return size;
    }

    /**
     * Clears the set.
     */
    @Override
    public void clear() {
        root = null;
        size = 0;
    }

    /**
     * Checks whether an element exists in the array.
     *
     * @param element - element of the array.
     * @return true if an element exists in the set, else false.
     */
    @Override
    public boolean contains(E element) {
        if (element == null) {
            throw new IllegalArgumentException("Element is null in contains(E element)");
        }

        return get(element) != null;
    }

    /**
     * Checks if all elements of the input set exist in the set
     *
     * @param set input set
     * @return
     */
    @Override
    public boolean containsAll(Set<E> set) {
        for  (E e : set) {
            if (!contains(e)) {
                return false;
            }
        }
        return true;
        //throw new UnsupportedOperationException("Students need to implement containsAll(Set<E> set)");
    }

    /**
     Adds a new element to the set.
     *
     * @param element - element.
     */
    @Override
    public void add(E element) {
        if (element == null) {
            throw new IllegalArgumentException("Element is null in add(E element)");
        }

        root = addRecursive(element, root);
    }

    /**
     * Adds all elements of the input set to the set
     *
     * @param set input set
     */
    @Override
    public void addAll(Set<E> set) {
        if (set instanceof BstSet) {
            // Pre-order traversal of the other tree (node -> left -> right).
            // The elements are added in the same order as they stand in the other tree
            // (parents before children), so no chain is formed.
            preOrder(((BstSet<E>) set).root, null, null, this);
        } else {
            // any other Set implementation: just add its elements one by one
            for (E e : set) {
                add(e);
            }
        }
    }

    private BstNode<E> addRecursive(E element, BstNode<E> node) {
        if (node == null) {
            size++;
            return new BstNode<>(element);
        }

        int cmp = c.compare(element, node.element);
        if (cmp < 0) {
            node.left = addRecursive(element, node.left);
        } else if (cmp > 0) {
            node.right = addRecursive(element, node.right);
        }

        return node;
    }

    /**
     * Removes an element from the set.
     *
     * @param element - element.
     */
    @Override
    public void remove(E element) {
        if (element == null) {
            throw new IllegalArgumentException("Element is null in remove(E element)");
        }
        root = removeRecursive(element, root);
        //throw new UnsupportedOperationException("Students need to implement remove(E element)");
    }

    private BstNode<E> removeRecursive(E element, BstNode<E> node) {
        if (node == null) {
            return null;
        }

        int cmp = c.compare(element, node.element);
        if (cmp < 0) {
            node.left = removeRecursive(element, node.left);
        } else if (cmp > 0) {
            node.right = removeRecursive(element, node.right);
        }
        else{ //if the node is found
            if (node.left == null) {
                node = node.right;
            }
            else if (node.right == null) {
                node = node.left;
            }
            else {
                node.element = getMax(node.left).element;
                node.left = removeMax(node.left);
            }
            size--;
        }
        return node;
        //throw new UnsupportedOperationException("Students need to implement removeRecursive(E element, BstNode<E>n)");
    }

    /**
     * Only elements within the input set remain in the set.
     *
     * @param set input set
     */
    @Override
    public void retainAll(Set<E> set) {
        // Copy of this set's elements: we must not change the tree while iterating over it
        Object[] copy = this.toArray();
        for (Object o : copy) {
            E e = (E) o;
            if (!set.contains(e)) {     // not in the other set -> remove it from this set
                remove(e);
            }
        }
    }

    /**
     * Removes node with the max value from the set
     *
     * @param node starting root node
     * @return
     */
    BstNode<E> removeMax(BstNode<E> node) {
        if (node == null) {
            return null;
        } else if (node.right != null) {
            node.right = removeMax(node.right);
            return node;
        } else {
            return node.left;
        }
    }

    /**
     * Returns the node with the maximum value
     *
     * @param node starting root node
     * @return
     */
    BstNode<E> getMax(BstNode<E> node) {
        return get(node, true);
    }

    /**
     * Returns the node with the minimum value
     *
     * @param node starting root node
     * @return
     */
    BstNode<E> getMin(BstNode<E> node) {
        return get(node, false);
    }

    private BstNode<E> get(BstNode<E> node, boolean findMax) {
        BstNode<E> parent = null;
        while (node != null) {
            parent = node;
            node = (findMax) ? node.right : node.left;
        }
        return parent;
    }

    private E get(E element) {
        if (element == null) {
            throw new IllegalArgumentException("Element is null in get(E element)");
        }

        BstNode<E> node = root;
        while (node != null) {
            int cmp = c.compare(element, node.element);

            if (cmp < 0) {
                node = node.left;
            } else if (cmp > 0) {
                node = node.right;
            } else {
                return node.element;
            }
        }

        return null;
    }

    /**
     * Converts set to an array.
     *
     * @return Returns an array of set elements.
     */
    @Override
    public Object[] toArray() {
        Object[] array = new Object[size];
        int i = 0;
        for (E o : this) {
            array[i++] = o;
        }
        return array;
    }

    public E[] toArray(Class<E> clasz) {
        //Generic array
        E[] array = (E[]) Array.newInstance(clasz, size);
        int i = 0;
        for (E o : this) {
            array[i++] = o;
        }
        return array;
    }

    /**
     * Forms an Inorder (ascending order) string of set elements.
     *
     * @return string of set elements
     */
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();

        for (E element : this) {
            sb.append(element.toString()).append(System.lineSeparator());
        }
        return sb.toString();
    }

    /**
     * Box drawing symbols used for tree visualisation, see: unicode.org/charts/PDF/U2500.pdf
     * These are the 4 possible terminal symbols at the end of the tree branch
     */
    private static final String[] term = {"\u2500", "\u2534", "\u252C", "\u253C"};
    private static final String rightEdge = "\u250C";
    private static final String leftEdge = "\u2514";
    private static final String endEdge = "\u25CF";
    private static final String vertical = "\u2502 ";
    private String horizontal;

    /*
     * Method for tree visualisation.
     * @author E. Karčiauskas
     */
    @Override
    public String toVisualizedString(String dataCodeDelimiter) {
        horizontal = term[0] + term[0];
        return root == null ? ">" + horizontal
                : toTreeDraw(root, ">", "", dataCodeDelimiter);
    }

    private String toTreeDraw(BstNode<E> node, String edge, String indent, String dataCodeDelimiter) {
        if (node == null) {
            return "";
        }
        String step = (edge.equals(leftEdge)) ? vertical : " ";
        StringBuilder sb = new StringBuilder();
        sb.append(toTreeDraw(node.right, rightEdge, indent + step, dataCodeDelimiter));
        int t = (node.right != null) ? 1 : 0;
        t = (node.left != null) ? t + 2 : t;
        sb.append(indent).append(edge).append(horizontal).append(term[t]).append(endEdge).append(
                split(node.element.toString(), dataCodeDelimiter)).append(System.lineSeparator());
        step = (edge.equals(rightEdge)) ? vertical : " ";
        sb.append(toTreeDraw(node.left, leftEdge, indent + step, dataCodeDelimiter));
        return sb.toString();
    }

    private String split(String s, String dataCodeDelimiter) {
        int k = s.indexOf(dataCodeDelimiter);
        if (k <= 0) {
            return s;
        }
        return s.substring(0, k);
    }

    /**
     * Creates and returns a copy of the set.
     *
     * @return A copy of the set.
     * @throws java.lang.CloneNotSupportedException
     */
    @Override
    public Object clone() throws CloneNotSupportedException {
        BstSet<E> cl = (BstSet<E>) super.clone();
        if (root == null) {
            return cl;
        }
        cl.root = cloneRecursive(root);
        cl.size = this.size;
        return cl;
    }

    private BstNode<E> cloneRecursive(BstNode<E> node) {
        if (node == null) {
            return null;
        }

        BstNode<E> clone = new BstNode<>(node.element);
        clone.left = cloneRecursive(node.left);
        clone.right = cloneRecursive(node.right);
        return clone;
    }

    /**
     * Pre-order traversal (node -> left subtree -> right subtree).
     * Adds to target every element e with from <= e < to.
     * from == null means no lower bound, to == null means no upper bound.
     *
     * Why pre-order: a parent is always added before its children, so the new
     * tree gets the same shape as this one (no chain). If we added the elements
     * in sorted order (in-order), every new element would be bigger than the
     * previous one and the new tree would become a chain.
     * Complexity: O(n) - every node is visited once.
     */
    private void preOrder(BstNode<E> node, E from, E to, Set<E> target) {
        if (node == null) {
            return;
        }
        boolean notBelowFrom = from == null || c.compare(node.element, from) >= 0;  // node >= from ?
        boolean belowTo = to == null || c.compare(node.element, to) < 0;            // node < to ?
        if (notBelowFrom && belowTo) {      // 1) the node itself, if it is in the range
            target.add(node.element);
        }
        preOrder(node.left, from, to, target);    // 2) left subtree
        preOrder(node.right, from, to, target);   // 3) right subtree
    }

    /**
     * Builds a new set from the elements e with from <= e < to (pre-order traversal).
     */
    private Set<E> rangeSet(E from, E to) {
        Set<E> set = new BstSet<E>(c);          // empty set with the same comparator
        preOrder(root, from, to, set);
        return set;
    }

    /**
     * Returns the subset comprising elements up to a limit defined in the parameter element in a sorted manner (natural order) excluding the element.
     *
     * @param element - limit element.
     * @return the subset comprising elements up to a limit defined in the parameter element in a sorted manner (natural order) excluding the element.
     */
    @Override
    public Set<E> headSet(E element) {
        return rangeSet(null, element);        // e < element
    }

    /**
     * Returns the subset comprising elements from element1 (inclusive) to element2 (exclusive) in a sorted manner (natural order).
     *
     * @param element1 - start element.
     * @param element2 - end element.
     * @return the subset comprising elements from element1 (inclusive) to element2 (exclusive) in a sorted manner (natural order).
     */
    @Override
    public Set<E> subSet(E element1, E element2) {
        return rangeSet(element1, element2);   // element1 <= e < element2
    }

    /**
     * Returns the subset comprising elements starting from parameter element (inclusive) up to the end of the set in a sorted manner (natural order).
     *
     * @param element - element of the set.
     * @return the subset comprising elements starting from parameter element (inclusive) up to the end of the set in a sorted manner (natural order).
     */
    @Override
    public Set<E> tailSet(E element) {
        return rangeSet(element, null);        // e >= element
    }

    /**
     * Returns a natural iterator.
     *
     * @return natural interator.
     */
    @Override
    public Iterator<E> iterator() {
        return new IteratorBst(true);
    }

    /**
     * Returns the inverse iterator.
     *
     * @return inverse iterator.
     */
    @Override
    public Iterator<E> descendingIterator() {
        return new IteratorBst(false);
    }

    /**
     * Internal iterator class. Iterators: ascending and
     * decreasing. The set is iterated by visiting each item once
     * inorder. All visited items are stored on the stack.
     * The stack is taken from the java.util package, but it is possible to create your own.
     */
    private class IteratorBst implements Iterator<E> {

        private final Stack<BstNode<E>> stack = new Stack<>();
        // Specifies the direction of the iterator, true for ascending, false for descending
        private final boolean ascending;
        // Required for the remove() method.
        private BstNode<E> lastInStack;
        private BstNode<E> last;

        IteratorBst(boolean ascendingOrder) {
            this.ascending = ascendingOrder;
            this.toStack(root);
        }

        @Override
        public boolean hasNext() {
            return !stack.empty();
        }

        @Override
        public E next() {// If stack is empty
            if (stack.empty()) {
                lastInStack = root;
                last = null;
                return null;
            } else {
                // Returns the top element of the stack
                BstNode<E> n = stack.pop();
                // The last returned element is saved, as well as the last element in the stack.
                // Needed for remove() method
                lastInStack = stack.isEmpty() ? root : stack.peek();
                last = n;
                BstNode<E> node = ascending ? n.right : n.left;
                // If ascending is true, the minimum element of the right sub-tree is searched,
                // and all elements in the search path are placed on the stack
                toStack(node);
                return n.element;
            }
        }

        @Override
        public void remove() {
            if (last != null) {
                BstSet.this.remove(last.element);
                last = null;
            }
            else {
                throw new IllegalStateException("Node is null (next() was not called)");
            }
            //throw new UnsupportedOperationException("Students need to implement remove()");
        }

        private void toStack(BstNode<E> node) {
            while (node != null) {
                stack.push(node);
                node = ascending ? node.left : node.right;
            }
        }
    }

    /**
     * Inner class of the collection node
     *
     * @param <N> node element data type
     */
    protected static class BstNode<N> {

        // Element
        protected N element;
        // Pointer to the left subtree
        protected BstNode<N> left;
        // Pointer to the right subtree
        protected BstNode<N> right;

        protected BstNode() {
        }

        protected BstNode(N element) {
            this.element = element;
            this.left = null;
            this.right = null;
        }
    }

    // =========================================================================
    //  DEFENCE PRACTICE METHODS (the "possible practical exercises" from the
    //  L2 task statement). Not part of the mandatory task; written for practice.
    //  n = number of elements, h = height of the tree
    //  (h ~ log n for a balanced/random tree, h = n for a chain).
    // =========================================================================

    /**
     * Removes from this set all of its elements that are contained in c.
     * Goes through every element of c and removes it from this set if it is here.
     * Complexity: O(m * h), m = size of c.
     *
     * @param c set whose elements are removed from this set
     * @return true if this set changed (at least one element was removed)
     */
    @SuppressWarnings("unchecked")
    public boolean removeAll(BstSet<?> c) {
        if (c == null) {
            throw new IllegalArgumentException("Set is null in removeAll(BstSet<?> c)");
        }
        int sizeBefore = size;
        // copy first: if c == this, we must not remove while iterating over it
        List<Object> toRemove = new ArrayList<>();
        for (Object o : c) {
            toRemove.add(o);
        }
        for (Object o : toRemove) {
            remove((E) o);              // remove(...) does nothing if the element is not here
        }
        return size != sizeBefore;
    }

    /**
     * Returns the least element in this set greater than or equal to e,
     * or null if there is no such element.
     * Idea: go down from the root. If the node is >= e it is a candidate,
     * remember it and look for a smaller candidate on the LEFT.
     * If the node is < e, everything on its left is even smaller: go RIGHT.
     * Complexity: O(h) - one path from the root down.
     */
    public E ceiling(E e) {
        checkNotNull(e, "ceiling");
        BstNode<E> node = root;
        E result = null;
        while (node != null) {
            int cmp = c.compare(e, node.element);
            if (cmp == 0) {
                return node.element;    // exactly e: that is the answer
            } else if (cmp < 0) {       // node > e: candidate, try to find a smaller one
                result = node.element;
                node = node.left;
            } else {                    // node < e: too small, go right
                node = node.right;
            }
        }
        return result;
    }

    /**
     * Returns the greatest element in this set less than or equal to e,
     * or null if there is no such element.
     * Mirror of ceiling: a node <= e is a candidate, then look for a bigger one on the RIGHT.
     * Complexity: O(h).
     */
    public E floor(E e) {
        checkNotNull(e, "floor");
        BstNode<E> node = root;
        E result = null;
        while (node != null) {
            int cmp = c.compare(e, node.element);
            if (cmp == 0) {
                return node.element;    // exactly e
            } else if (cmp > 0) {       // node < e: candidate, try to find a bigger one
                result = node.element;
                node = node.right;
            } else {                    // node > e: too big, go left
                node = node.left;
            }
        }
        return result;
    }

    /**
     * Returns the least element in this set strictly greater than e,
     * or null if there is no such element.
     * Like ceiling, but a node equal to e is NOT an answer (go right past it).
     * Complexity: O(h).
     */
    public E higher(E e) {
        checkNotNull(e, "higher");
        BstNode<E> node = root;
        E result = null;
        while (node != null) {
            if (c.compare(node.element, e) > 0) {   // node > e: candidate, look left for smaller
                result = node.element;
                node = node.left;
            } else {                                // node <= e: go right
                node = node.right;
            }
        }
        return result;
    }

    /**
     * Returns the greatest element in this set strictly less than e,
     * or null if there is no such element.
     * Like floor, but a node equal to e is NOT an answer (go left past it).
     * Complexity: O(h).
     */
    public E lower(E e) {
        checkNotNull(e, "lower");
        BstNode<E> node = root;
        E result = null;
        while (node != null) {
            if (c.compare(node.element, e) < 0) {   // node < e: candidate, look right for bigger
                result = node.element;
                node = node.right;
            } else {                                // node >= e: go left
                node = node.left;
            }
        }
        return result;
    }

    /**
     * Returns the first (lowest) element currently in this set.
     * The smallest element is the leftmost node. Complexity: O(h).
     *
     * @throws NoSuchElementException if the set is empty
     */
    public E first() {
        if (root == null) {
            throw new NoSuchElementException("The set is empty in first()");
        }
        return getMin(root).element;
    }

    /**
     * Returns the last (highest) element currently in this set.
     * The largest element is the rightmost node: go right while possible.
     * Complexity: O(h).
     *
     * @throws NoSuchElementException if the set is empty
     */
    public E last() {
        if (root == null) {
            throw new NoSuchElementException("The set is empty in last()");
        }
        return getMax(root).element;
    }

    /**
     * Retrieves and removes the first (lowest) element, or returns null if this set is empty.
     * Find the minimum (leftmost node), then remove it with remove(...).
     * remove(...) is overridden in AvlSet, so this works for AVL too (with rebalancing).
     * Complexity: O(h).
     */
    public E pollFirst() {
        if (root == null) {
            return null;
        }
        E min = getMin(root).element;
        remove(min);
        return min;
    }

    /**
     * Retrieves and removes the last (highest) element, or returns null if this set is empty.
     * Find the maximum (rightmost node), then remove it. Complexity: O(h).
     */
    public E pollLast() {
        if (root == null) {
            return null;
        }
        E max = getMax(root).element;
        remove(max);
        return max;
    }

    /**
     * Returns a new set containing the elements of the given set.
     * The new set uses the natural order (compareTo) of the elements.
     * The elements are copied with a pre-order traversal (parent before children),
     * so the copy has the same shape as the original tree, not a chain.
     * Complexity: O(n * h).
     */
    public static <T extends Comparable<T>> SortedSet<T> copyOf(BstSet<? extends T> set) {
        if (set == null) {
            throw new IllegalArgumentException("Set is null in copyOf(BstSet<? extends E> set)");
        }
        BstSet<T> copy = new BstSet<>();
        copyPreOrder(set.root, copy);
        return copy;
    }

    private static <T extends Comparable<T>> void copyPreOrder(BstNode<? extends T> node, BstSet<T> copy) {
        if (node == null) {
            return;
        }
        copy.add(node.element);          // node
        copyPreOrder(node.left, copy);   // left subtree
        copyPreOrder(node.right, copy);  // right subtree
    }

    private void checkNotNull(E e, String method) {
        if (e == null) {
            throw new IllegalArgumentException("Element is null in " + method + "(E e)");
        }
    }
}
