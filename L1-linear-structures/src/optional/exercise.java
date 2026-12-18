//package optional;
//
//public class exercise {
//    //public class LinkedList<E> {
//        private Node<E> first;
//        private Node<E> last;
//        private int size;
//
//        private static class Node<E> {
//            E data;
//            Node<E> next;
//            Node(E data) { this.data = data; }
//        }
//
//        private Node<E> findNode(int k) {
//            Node<E> curr = first;
//            for (int i = 0; i < k; i++) {
//                curr = curr.next;
//            }
//            return curr;
//        }
//
//        // your job: implement this
//        public E remove(int k) {
//            if (k < 0 || k > size) { throw new IndexOutOfBoundsException(); }
//            Node<E> current = findNode(k);
//            if (k > 0) Node<E> previous = findNode(k - 1);
//            if (current == last) {
//                last = previous;
//                return current.data;
//            }
//            if (current == first) {
//                first = first.next;
//                return current.data;
//            }
//            else{
//                previous.next = current.next;
//                return current.data;}
//        }
//    }
//}
