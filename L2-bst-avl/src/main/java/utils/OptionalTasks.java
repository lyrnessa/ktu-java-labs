package utils;

import demo.Car;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Queue;

/**
 * L2 optional part.
 *
 * Task 1 (1 point): check that in a binary search tree the heights of the left and
 *                   right branches of every node differ by at most k. Complexity O(n).
 * Task 2 (1 point): in a complete binary tree, find the internal nodes, i.e. the nodes
 *                   inside the perimeter of the tree (not on the left edge, not on the
 *                   right edge and not leaves).
 *
 * The class is in package utils, so it can read the tree's root and nodes directly.
 */
public class OptionalTasks {

    // ======================================================================
    // TASK 1: is the tree balanced with respect to k?
    // ======================================================================

    /**
     * Checks whether |height(left) - height(right)| <= k at every node of the tree.
     *
     * @param tree binary search tree (elements implement Comparable)
     * @param k    allowed difference of branch heights, k >= 0
     * @return true if the tree is balanced with respect to k
     */
    public static <E extends Comparable<E>> boolean isBalanced(BstSet<E> tree, int k) {
        return findUnbalancedNodes(tree, k).isEmpty(); //returns true if that list is empty
    }

    /**
     * Returns the nodes where the branch heights differ by more than k
     * (an empty list means the tree is balanced).
     */
    public static <E extends Comparable<E>> List<E> findUnbalancedNodes(BstSet<E> tree, int k) {
        if (k < 0) {
            throw new IllegalArgumentException("k must be >= 0, got " + k);
        }
        List<E> unbalanced = new ArrayList<>();
        heightAndCheck(tree.root, k, unbalanced);
        return unbalanced; //returns the list of bad nodes
    }

    /**
     * Post-order traversal (left -> right -> node): first the heights of both
     * subtrees are computed, then the node compares them. Every node is visited
     * exactly once, so the whole check is O(n) (each node visited exactly once)
     * Height of an empty tree is -1, height of a leaf is 0.
     */
    private static <E> int heightAndCheck(BstSet.BstNode<E> node, int k, List<E> unbalanced) {
        if (node == null) {
            return -1;
        }
        //post - order traversal
        int leftHeight = heightAndCheck(node.left, k, unbalanced);
        int rightHeight = heightAndCheck(node.right, k, unbalanced);
        if (Math.abs(leftHeight - rightHeight) > k) {
            unbalanced.add(node.element);
        }
        return Math.max(leftHeight, rightHeight) + 1;
    }

    // ======================================================================
    // TASK 2: internal nodes of a complete binary tree
    // ======================================================================

    /**
     * Returns the internal nodes of a complete binary tree: the nodes that are
     * not on the perimeter. The perimeter is the left edge, the right edge and the leaves.
     *
     * Level-order traversal (breadth-first, with a queue). In a complete tree
     * the first node of every level lies on the left edge and the last node of every
     * level (except possibly the bottom one, whose nodes are leaves anyway) lies on
     * the right edge. So a node is internal if it is neither the first nor the last
     * in its level and has at least one child. Every node is visited once: O(n).
     */
    public static <E extends Comparable<E>> List<E> findInternalNodes(BstSet<E> tree) {
        if (!isComplete(tree)) {
            throw new IllegalArgumentException("The tree is not a complete binary tree");
        }
        List<E> internal = new ArrayList<>();
        if (tree.root == null) {
            return internal;
        }
        Queue<BstSet.BstNode<E>> queue = new ArrayDeque<>();
        queue.add(tree.root);
        while (!queue.isEmpty()) {
            int levelSize = queue.size();               // number of nodes on this level
            for (int i = 0; i < levelSize; i++) {
                BstSet.BstNode<E> node = queue.poll(); //take the next node off the queue
                boolean onLeftEdge = (i == 0); //first one the level
                boolean onRightEdge = (i == levelSize - 1); //last on the level
                boolean isLeaf = node.left == null && node.right == null; //has no children
                if (!onLeftEdge && !onRightEdge && !isLeaf) { //not on the perimeter
                    internal.add(node.element);
                }
                if (node.left != null) { //the children go into the queue
                    queue.add(node.left);
                }
                if (node.right != null) { // they're the next level
                    queue.add(node.right);
                }
            }
        }
        return internal;
    }

    /**
     * A binary tree is complete if every level is full except possibly the last,
     * whose nodes are as far left as possible. Level-order check: after the first
     * missing child, no node may have children.
     */
    public static <E extends Comparable<E>> boolean isComplete(BstSet<E> tree) {
        if (tree.root == null) {
            return true; //empty tree counts as complete
        }
        Queue<BstSet.BstNode<E>> queue = new ArrayDeque<>();
        queue.add(tree.root);
        boolean gapSeen = false; //did we meet an empty spot
        while (!queue.isEmpty()) {
            BstSet.BstNode<E> node = queue.poll(); //take the next node off the front of the queue
            for (BstSet.BstNode<E> child : List.of(childOrEmpty(node.left), childOrEmpty(node.right))) { //go through two child slots
                if (child == EMPTY) {
                    gapSeen = true;
                } else {
                    if (gapSeen) {
                        return false;
                    }
                    queue.add(child); //to check later
                }
            }
        }
        return true;
    }

    @SuppressWarnings("rawtypes")
    private static final BstSet.BstNode EMPTY = new BstSet.BstNode();

    @SuppressWarnings("unchecked")
    private static <E> BstSet.BstNode<E> childOrEmpty(BstSet.BstNode<E> child) {
        return child == null ? (BstSet.BstNode<E>) EMPTY : child;
    }

    // ======================================================================
    // DEMO WITH CARS
    // The trees hold Car objects ordered BY PRICE (Car.byPrice); Car implements
    // Comparable, as the task requires. The example trees from the task statement
    // are rebuilt with prices = example value * 100 (15 -> 1500 EUR, 7 -> 700 EUR ...),
    // so they have exactly the same shape as in the PDF.
    // Each tree line shows: regNo=Make_Model:year mileage PRICE
    // ======================================================================

    private static final String[][] MODELS = {
            {"Toyota", "Yaris"}, {"Ford", "Focus"}, {"VW", "Golf"}, {"Opel", "Astra"},
            {"Audi", "A4"}, {"Skoda", "Octavia"}, {"BMW", "320"}, {"Mercedes", "C200"},
            {"Kia", "Ceed"}, {"Mazda", "6"}, {"Honda", "Civic"}, {"Renault", "Megane"}
    };

    /** Builds a car BST (ordered by price); the cars are added in the given order of prices. */
    private static BstSet<Car> carTree(int... prices) {
        BstSet<Car> t = new BstSet<>(Car.byPrice);
        for (int i = 0; i < prices.length; i++) {
            String[] m = MODELS[i % MODELS.length];
            t.add(new Car(m[0], m[1], 2010 + i % 15, 50000 + 1000 * i, prices[i]));
        }
        return t;
    }

    private static String names(List<Car> cars) {
        StringBuilder sb = new StringBuilder("[");
        for (Car c : cars) {
            if (sb.length() > 1) {
                sb.append(", ");
            }
            sb.append(c.getMake()).append(" ").append(c.getModel())
                    .append(" (").append((int) c.getPrice()).append(")");
        }
        return sb.append("]").toString();
    }

    private static void showTask1(String title, BstSet<Car> t, int k) {
        Ks.oun(title + "   (k = " + k + ")");
        Ks.ounn(t.toVisualizedString(""));
        List<Car> bad = findUnbalancedNodes(t, k);
        if (bad.isEmpty()) {
            Ks.oun("Balanced: at no car do the branch heights differ by more than " + k);
        } else {
            Ks.oun("NOT balanced: the branch heights differ by more than " + k + " at " + names(bad));
        }
        Ks.oun("");
    }

    private static void showTask2(String title, BstSet<Car> t) {
        Ks.oun(title);
        Ks.ounn(t.toVisualizedString(""));
        Ks.oun("Internal nodes: " + names(findInternalNodes(t)));
        Ks.oun("");
    }

    public static void main(String[] args) {
        Locale.setDefault(Locale.US);

        Ks.oun("==================== TASK 1: balance with respect to k (cars by price) ====================");
        // Example 1 from the PDF: 15, 7, 23, 4, 9, 1  -> prices 1500, 700, 2300, 400, 900, 100
        BstSet<Car> example1 = carTree(1500, 700, 2300, 400, 900, 100);
        // Example 2 from the PDF (values * 100), added level by level -> the same shape
        BstSet<Car> example2 = carTree(1500, 500, 2300, 400, 1100, 1800, 5000, 600, 1700, 2000,
                4000, 7400, 800, 1900, 3300, 6900, 7900, 900);
        showTask1("Example 1 from the task statement (expected: balanced)", example1, 2);
        showTask1("Example 2 from the task statement (expected: unbalanced at 1100 and 500)", example2, 2);
        showTask1("Example 2 with a larger k (expected: balanced)", example2, 3);
        showTask1("Example 1 with k = 0 (only perfectly even branches allowed)", example1, 0);
        showTask1("Empty tree (expected: balanced)", new BstSet<>(Car.byPrice), 2);
        showTask1("Cars added from cheapest to most expensive: a chain", carTree(1000, 2000, 3000, 4000, 5000, 6000), 2);
        try {
            findUnbalancedNodes(example1, -1);
        } catch (IllegalArgumentException e) {
            Ks.oun("k = -1: " + e.getMessage() + " - correct");
        }

        Ks.oun("");
        Ks.oun("==================== TASK 2: internal nodes of a complete binary tree (cars by price) ====================");
        // Example from the PDF: 15, 7, 23, 4, 12, 19, 26, 1, 5, 9, 14, 16, 21, 25, 30 (* 100)
        showTask2("Example from the task statement (expected internal nodes: 1200 and 1900)",
                carTree(1500, 700, 2300, 400, 1200, 1900, 2600, 100, 500, 900, 1400, 1600, 2100, 2500, 3000));
        showTask2("Complete tree, last level partly filled (expected: 1200)",
                carTree(1500, 700, 2300, 400, 1200, 1900, 2600, 100, 500, 900));
        showTask2("Full tree with 5 levels (expected: 3000, 5000 and 1500, 2500, 3500, 4500, 5500, 6500)",
                carTree(4000, 2000, 6000, 1000, 3000, 5000, 7000, 500, 1500, 2500, 3500, 4500, 5500, 6500, 7500,
                        200, 700, 1200, 1700, 2200, 2700, 3200, 3700, 4200, 4700, 5200, 5700, 6200, 6700, 7200, 7700));
        showTask2("Only 3 cars: every node is on the perimeter (expected: none)", carTree(2000, 1000, 3000));
        try {
            findInternalNodes(carTree(1000, 2000, 3000));
        } catch (IllegalArgumentException e) {
            Ks.oun("Cars 1000 -> 2000 -> 3000 (a chain): " + e.getMessage() + " - correct");
        }
    }
}
