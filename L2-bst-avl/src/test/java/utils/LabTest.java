package utils;

import java.util.*;

public class LabTest {
    static int pass = 0, fail = 0;
    static void check(String name, Object got, Object exp) {
        if (Objects.equals(String.valueOf(got), String.valueOf(exp))) { pass++; }
        else { fail++; System.out.println("FAIL " + name + ": got " + got + ", expected " + exp); }
    }
    static List<Integer> list(Iterable<Integer> s) { List<Integer> l = new ArrayList<>(); for (Integer i : s) l.add(i); return l; }
    static BstSet<Integer> bst(int... xs) { BstSet<Integer> s = new BstSet<>(); for (int x : xs) s.add(x); return s; }
    static AvlSet<Integer> avl(int... xs) { AvlSet<Integer> s = new AvlSet<>(); for (int x : xs) s.add(x); return s; }
    static int height(BstSet.BstNode<Integer> n) { return n == null ? -1 : 1 + Math.max(height(n.left), height(n.right)); }
    static boolean balanced(BstSet.BstNode<Integer> n) { return n == null || (Math.abs(height(n.left) - height(n.right)) <= 1 && balanced(n.left) && balanced(n.right)); }
    static boolean heightsOk(BstSet.BstNode<Integer> n) { if (n == null) return true; AvlSet<Integer>.AVLNode<Integer> a = (AvlSet<Integer>.AVLNode<Integer>) n; return a.height == height(n) && heightsOk(n.left) && heightsOk(n.right); }

    public static void main(String[] a) {
        // remove: leaf, one child, two children, root, missing, empty
        BstSet<Integer> s = bst(5, 3, 8, 1, 4, 6);
        s.remove(1); check("remove leaf", list(s), "[3, 4, 5, 6, 8]"); check("size", s.size(), 5);
        s.remove(8); check("remove one child", list(s), "[3, 4, 5, 6]");
        s = bst(5, 3, 8, 1, 4, 6); s.remove(3); check("remove two children", list(s), "[1, 4, 5, 6, 8]"); check("size", s.size(), 5);
        s.remove(5); check("remove root", list(s), "[1, 4, 6, 8]"); check("size", s.size(), 4);
        s.remove(7); check("remove missing", list(s), "[1, 4, 6, 8]"); check("size after missing", s.size(), 4);
        for (int x : new int[]{1, 4, 6, 8}) s.remove(x);
        check("remove all -> empty", s.isEmpty(), true); check("size 0", s.size(), 0);
        s.remove(1); check("remove from empty", s.size(), 0);
        try { s.remove(null); check("remove null throws", false, true); } catch (IllegalArgumentException e) { pass++; }

        // random stress vs TreeSet
        Random r = new Random(42);
        BstSet<Integer> b = new BstSet<>(); TreeSet<Integer> ref = new TreeSet<>();
        for (int i = 0; i < 5000; i++) { int x = r.nextInt(500); if (r.nextBoolean()) { b.add(x); ref.add(x); } else { b.remove(x); ref.remove(x); } }
        check("BST random vs TreeSet", list(b), ref); check("BST random size", b.size(), ref.size());

        // iterator remove
        s = bst(5, 3, 8, 1, 4, 6);
        Iterator<Integer> it = s.iterator();
        while (it.hasNext()) { int x = it.next(); if (x % 2 == 0) it.remove(); }
        check("iterator remove evens", list(s), "[1, 3, 5]"); check("size", s.size(), 3);
        it = s.iterator();
        try { it.remove(); check("remove before next throws", false, true); } catch (IllegalStateException e) { pass++; }
        it.next(); it.remove();
        try { it.remove(); check("remove twice throws", false, true); } catch (IllegalStateException e) { pass++; }
        // iterator remove of all elements, random tree
        b = new BstSet<>(); ref = new TreeSet<>();
        for (int i = 0; i < 300; i++) { int x = r.nextInt(1000); b.add(x); ref.add(x); }
        it = b.iterator(); while (it.hasNext()) { int x = it.next(); if (x % 3 == 0) { it.remove(); ref.remove(x); } }
        check("iterator remove random", list(b), ref);

        // addAll
        s = bst(1, 3, 5); s.addAll(bst(3, 4, 6)); check("addAll", list(s), "[1, 3, 4, 5, 6]"); check("addAll size", s.size(), 5);
        s = new BstSet<>(); s.addAll(bst(2, 1)); check("addAll into empty", list(s), "[1, 2]");
        // containsAll
        check("containsAll true", bst(1, 2, 3, 4).containsAll(bst(2, 4)), true);
        check("containsAll false", bst(1, 2, 3, 4).containsAll(bst(2, 9)), false);
        check("containsAll empty", bst(1).containsAll(new BstSet<>()), true);
        // retainAll
        s = bst(1, 3, 4, 5, 8); s.retainAll(bst(3, 5, 9)); check("retainAll", list(s), "[3, 5]"); check("retainAll size", s.size(), 2);
        s = bst(1, 2); s.retainAll(new BstSet<>()); check("retainAll empty", s.isEmpty(), true);
        // headSet / tailSet / subSet
        BstSet<Integer> t = bst(5, 3, 8, 1, 4, 6);
        check("headSet(5)", list(t.headSet(5)), "[1, 3, 4]");
        check("headSet(1)", list(t.headSet(1)), "[]");
        check("headSet(100)", list(t.headSet(100)), "[1, 3, 4, 5, 6, 8]");
        check("tailSet(5)", list(t.tailSet(5)), "[5, 6, 8]");
        check("tailSet(7)", list(t.tailSet(7)), "[8]");
        check("subSet(3,6)", list(t.subSet(3, 6)), "[3, 4, 5]");
        check("subSet(2,7)", list(t.subSet(2, 7)), "[3, 4, 5, 6]");
        check("subSet(4,4)", list(t.subSet(4, 4)), "[]");
        check("original unchanged", list(t), "[1, 3, 4, 5, 6, 8]");

        // AVL
        AvlSet<Integer> v = avl(1, 2, 3, 4, 5, 6, 7);
        check("AVL sorted insert root", v.root.element, 4); check("AVL balanced", balanced(v.root), true);
        v.remove(1); v.remove(2); v.remove(3);
        check("AVL after removes", list(v), "[4, 5, 6, 7]"); check("AVL balanced after remove", balanced(v.root), true); check("AVL size", v.size(), 4);
        v = avl(4, 2, 6, 7); v.remove(2); check("AVL straight-line case", list(v), "[4, 6, 7]"); check("AVL root", v.root.element, 6);
        v = avl(4, 2, 6, 5); v.remove(2); check("AVL zigzag case", list(v), "[4, 5, 6]"); check("AVL root zigzag", v.root.element, 5);
        v = avl(4, 2, 6, 1, 3, 5, 7); v.remove(4); check("AVL remove root 2 children", list(v), "[1, 2, 3, 5, 6, 7]"); check("AVL size", v.size(), 6); check("AVL balanced", balanced(v.root), true);
        v.remove(99); check("AVL remove missing size", v.size(), 6);
        AvlSet<Integer> av = new AvlSet<>(); ref = new TreeSet<>();
        boolean ok = true, hok = true;
        for (int i = 0; i < 20000; i++) { int x = r.nextInt(2000); if (r.nextInt(3) > 0) { av.add(x); ref.add(x); } else { av.remove(x); ref.remove(x); }
            if (i % 500 == 0) { ok &= balanced(av.root); hok &= heightsOk(av.root); } }
        check("AVL random vs TreeSet", list(av), ref); check("AVL random size", av.size(), ref.size());
        check("AVL stays balanced (random)", ok, true); check("AVL stored heights correct", hok, true);
        // AVL inherited methods
        v = avl(1, 3, 4, 5, 8); v.retainAll(bst(3, 5, 9)); check("AVL retainAll", list(v), "[3, 5]"); check("AVL retainAll balanced", balanced(v.root), true);
        v = avl(1, 2); v.addAll(avl(3, 4, 5, 6)); check("AVL addAll", list(v), "[1, 2, 3, 4, 5, 6]"); check("AVL addAll balanced", balanced(v.root), true); check("AVL heights ok", heightsOk(v.root), true);
        v = avl(1, 2, 3, 4, 5, 6, 7); it = v.iterator(); while (it.hasNext()) { if (it.next() % 2 == 1) it.remove(); }
        check("AVL iterator remove", list(v), "[2, 4, 6]"); check("AVL iterator remove balanced", balanced(v.root), true);
        // BST vs AVL height on sorted input
        BstSet<Integer> line = new BstSet<>(); AvlSet<Integer> bal = new AvlSet<>();
        for (int i = 1; i <= 1000; i++) { line.add(i); bal.add(i); }
        System.out.println("Sorted 1..1000: BST height = " + height(line.root) + ", AVL height = " + height(bal.root));

        System.out.println("PASSED " + pass + ", FAILED " + fail);
    }
}
