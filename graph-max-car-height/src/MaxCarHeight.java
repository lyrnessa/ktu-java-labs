import java.util.ArrayList;
import java.util.List;
//explicitely define edges without using add road
/**
 * Discrete Structures homework, problem B27.
 * Pairs of towns are connected by roads, every road has a height limit.
 * Finds the maximal height of a car that can go from a given town to each of the others
 * (widest path problem, solved with a modification of Dijkstra's algorithm).
 *
 * @author Anastasija Saveljeva
 */
public class MaxCarHeight {

    /**
     * One road leaving a town.
     * The town where the road starts is not stored:
     * the road is kept in the list of that town.
     */
    static class Road
    {
        int to;
        double limit;

        /**
         * Creates a road.
         *
         * @param to    town the road leads to
         * @param limit maximal height of a car that can use the road
         */
        Road(int to, double limit)
        {
            this.to = to;
            this.limit = limit;
        }
    }

    /** Adjacency list: graph.get(town) = roads leaving the town (index 0 not used). */
    static List<List<Road>> graph = new ArrayList<List<Road>>();
    /** Number of towns. */
    static int n;

    /**
     * Creates towns 1..townCount without roads and removes the previous graph.
     *
     * @param townCount number of towns
     */
    static void createTowns(int townCount){
        n = townCount;
        graph.clear();
        for(int i = 0; i <= n; i++){
            graph.add(new ArrayList<>());
        }
    }

    /**
     * Adds a two-way road between towns a and b.
     *
     * @param a     first town
     * @param b     second town
     * @param limit maximal height of a car that can use the road
     */
    static void addRoad(int a, int b, double limit){
        graph.get(a).add(new Road(b, limit));
        graph.get(b).add(new Road(a, limit));
    }

    /**
     * Prints every town and the roads leaving it (the adjacency list).
     */
    static void printGraph()
    {
        for (int town = 1; town <= n; town++)
        {
            System.out.println("Town " + town + ":");
            for (Road road : graph.get(town))
            {
                System.out.println(" ---> " + road.to + " ( " + road.limit + " ) ");
            }
            System.out.println();
        }
    }

    /** best[town] = max height of a car that can reach the town (0 = unreachable). */
    static double[] best;
    /** prev[town] = previous town on the best route to the town (0 = none). */
    static int[] prev;
    /** done[town] = true when best[town] is final. */
    static boolean[] done;

    /**
     * Finds the maximal car height from the start town to every town
     * and fills the arrays best, prev and done.
     * In every round the unfinished town with the largest best value is finished,
     * then its roads are checked: the height through a road is
     * min(best[chosen], limit).
     *
     * @param start town the cars start from
     */
    static void maxHeights(int start) {
        best = new double[n + 1];
        prev = new int[n + 1];
        done = new boolean[n + 1];
        // any car can "reach" its own town
        best[start] = Double.POSITIVE_INFINITY;

        // one round = one town gets finished
        for (int step = 1; step <= n; step++) {

            // 1) Choose the unfinished town with the LARGEST best
            int chosen = -1;   // -1 = no town chosen yet
            for (int town = 1; town <= n; town++) {
                if (!done[town] && (chosen == -1 || best[town] > best[chosen])) {
                    chosen = town;
                }
            }
            if (best[chosen] == 0) {
                break;   // the rest of the towns cannot be reached at all
            }
            done[chosen] = true;   // best[chosen] is final now

            // 2) Try every road from the chosen town
            for (Road road : graph.get(chosen)) {
                int neighbour = road.to;
                // tallest car that can use this route
                double h = Math.min(best[chosen], road.limit);
                // is it better than what the neighbour has?
                if (h > best[neighbour]) {
                    best[neighbour] = h;
                    // remember we came from the chosen town
                    prev[neighbour] = chosen;
                }
            }
        }
    }
    /**
     * Restores the best route from the start town to the given town
     * by following prev[] backwards. maxHeights() has to be called first.
     *
     * @param target town the route ends in
     * @return towns of the route from the start town to target, e.g. [1, 3, 5, 4];
     *         an empty list if target cannot be reached
     */
    static List<Integer> route(int target) {
        List<Integer> path = new ArrayList<>();
        if (best[target] == 0) {
            return path;   // unreachable: empty route
        }
        int town = target;
        while (town != 0) {   // 0 = we went past the start town
            path.add(0, town);   // put the town at the FRONT of the list
            town = prev[town];   // step back to where we came from
        }
        return path;
    }

    static boolean smallestRoute() {
        n = 2;
        List<Double> graph1 = new ArrayList<>(3);
        List<Double> graph2 = new ArrayList<>(3);
        graph1.add(1.0);
        graph2.add(2.0);

        double lowest = Double.POSITIVE_INFINITY;
        double lowest2 = Double.POSITIVE_INFINITY;
        for (int i = 0; i < n; i++) {
            if (lowest >  graph1.get(i)) {
                lowest = graph1.get(i);
            }
        }
        System.out.println("Lowest height: " + lowest);
        for (int i = 0; i < n; i++) {
            if (lowest2 >  graph2.get(i)) {
                lowest2 = graph2.get(i);
            }
        }
        System.out.println("Lowest height2: " + lowest2);
        if (lowest2 > lowest) return true;
        return false;

    }

    /**
     * Runs the algorithm from the start town, opens a window with the drawn graph
     * and prints the maximal height and the route for every other town.
     *
     * @param start town the cars start from
     */
    static void solveAndPrint(int start) {
        maxHeights(start);
        GraphWindow.show(start);   // draw the graph and the result in a window
        System.out.println("Start town: " + start);
        for (int town = 1; town <= n; town++) {
            if (town == start) continue;
            if (best[town] == 0) {
                System.out.println("Town " + town + ": cannot be reached");
            } else {
                System.out.println("Town " + town + ": max height = " + best[town]
                        + ", route: " + route(town));
            }
        }
        System.out.println();
    }

    /**
     * Runs the three test examples.
     *
     * @param args not used
     */
    public static void main(String[] args) {
//        // ---------- Test example 1: a longer route can be better ----------
//        System.out.println("=== Example 1 ===");
//        createTowns(6);
//        addRoad(1, 2, 4.0);
//        addRoad(1, 3, 3.5);
//        addRoad(2, 3, 2.0);
//        addRoad(2, 4, 3.0);
//        addRoad(3, 5, 4.5);
//        addRoad(4, 5, 3.8);
//        addRoad(4, 6, 5.0);
//        addRoad(5, 6, 2.5);
//        // positions of the towns in the window (only for drawing)
//        GraphWindow.setLayout(new double[][]{null,
//                {0, 1}, {1, 2}, {1, 0}, {2.3, 2}, {2.3, 0}, {3.3, 1}});
//        printGraph();
//        solveAndPrint(1);
//
//        // ---------- Test example 2: unreachable towns ----------
//        System.out.println("=== Example 2 ===");
//        createTowns(5);
//        addRoad(1, 2, 3.0);
//        addRoad(2, 3, 4.0);
//        addRoad(1, 3, 2.0);
//        addRoad(4, 5, 6.0);   // towns 4 and 5 are cut off from 1, 2, 3
//        GraphWindow.setLayout(new double[][]{null,
//                {0, 0}, {1, 1.2}, {2, 0}, {3.3, 1.2}, {4.3, 0}});
//        printGraph();
//        solveAndPrint(1);
//
//        // ---------- Test example 3: bigger graph, start town 5 ----------
//        System.out.println("=== Example 3 ===");
//        createTowns(8);
//        addRoad(1, 2, 2.5);
//        addRoad(1, 4, 4.2);
//        addRoad(2, 3, 3.9);
//        addRoad(2, 5, 4.0);
//        addRoad(3, 6, 2.8);
//        addRoad(4, 5, 3.1);
//        addRoad(4, 7, 4.6);
//        addRoad(5, 6, 3.7);
//        addRoad(5, 8, 2.9);
//        addRoad(6, 8, 4.4);
//        addRoad(7, 8, 3.3);
//        GraphWindow.setLayout(new double[][]{null,
//                {0, 2}, {1, 2}, {2, 2}, {0, 1}, {1, 1}, {2, 1}, {0, 0}, {1, 0}});
//        printGraph();
//        solveAndPrint(5);

        System.out.println("=== Example 4 ===");

        createTowns(2);
        addRoad(1, 2, 1.0);
        solveAndPrint(1);


        System.out.println("=== Example 5 ===");
        createTowns(2);
        addRoad(3, 4, 2.0);
        solveAndPrint(3);



//        createTowns(3);
//        addRoad(1, 2, 3.5);
//        addRoad(2, 3, 1.0);
//        addRoad(1, 3, 0.5);
//
//        solveAndPrint(1);
//        createTowns(3);
//        addRoad(4, 5, 0.7);
//        addRoad(4, 6, 0.6);
//        addRoad(4, 5, 0.8);
//        solveAndPrint(4);

//        boolean pravaziuos = smallestRoute();
//        if (pravaziuos) {
//            System.out.println("Pravaziuos");
//        }
//        else {
//            System.out.println("Nepravaziuos");
//        }
//        GraphWindow.setLayout(new double[][]{null,
//                {0, 1}, {1, 2}, {1, 0}, {2.3, 2}, {2.3, 0}, {3.3, 1}});
//        printGraph();
//        solveAndPrint(1);
    }
}