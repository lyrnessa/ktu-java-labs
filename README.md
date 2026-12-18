# KTU Java Labs – Data Structures & Algorithms

Java lab work from my third semester at Kaunas University of Technology (*Data Structures* and *Discrete Structures* courses): linear data structures, binary search trees, hash tables and a graph algorithm.

The labs are built on a course template provided by KTU (helper classes such as `Ks`, `Parsable`, the GUI, and parts of the data structures). The sections below list **what I implemented myself** in each lab.

> For my standalone B-tree project with a visual viewer, JUnit tests and JMH benchmarks, see **[btree-java](https://github.com/lyrnessa/btree-java)**.

## L1 – Linear data structures

`L1-linear-structures/`

- **Stacks and queues** behind common `Stack<E>` / `Queue<E>` interfaces, each in two versions: array-based (`ArrayStack`, `ArrayQueue`) and linked-list-based (`LinkedListStack`, `LinkedListQueue`)
- **Singly linked list** – implemented `add(int k, E e)` (insert at index) and `set(int k, E e)`
- **Model classes** – `Car`, `CarList`, `CarMarket` for storing and filtering car data
- **Algorithm tasks:**
  - `BracketChecker` – checks that `()`, `[]`, `{}` are balanced, using a stack
  - `SlidingWindowMax` – maximum of every window of size *k* in O(n), using a monotonic deque

## L2 – Binary search trees (BST & AVL)

`L2-bst-avl/` · Maven project

- **BST** – implemented `remove` (all three cases: leaf, one child, two children), `containsAll`, and the iterator's `remove()`
- **AVL tree** – implemented `remove` with rebalancing (rotations) to keep the tree height-balanced
- **`BstSetIterative`** – an iterative (non-recursive) version of insertion
- **Extra tree algorithms** (`OptionalTasks`): checking if a tree is balanced within *k*, finding unbalanced nodes, finding internal nodes, checking if a tree is complete
- **Benchmark** comparing BST and AVL performance – results in `L2_Benchmark_Report.pdf`

## L3 – Hash tables

`L3-hash-tables/` · Maven project

- **Hash map with separate chaining** – implemented `remove(K key)`, `containsValue(Object value)` and `replace(K key, V oldValue, V newValue)`
- Works with an **open-addressing hash map** (`HashMapOa`) supporting linear probing, quadratic probing and double hashing, with different hash functions (`HashManager`)
- **Benchmark** of the hash table versions – results in `L3_benchmark_report.docx`
- PlantUML class diagrams in `diagrams/`

## Graph task – maximum car height (widest path)

`graph-max-car-height/` · Discrete Structures homework, written fully by me

Towns are connected by roads, and every road has a height limit. The program finds the **maximum height of a car that can drive from a chosen town to every other town** – the *widest path* (maximum bottleneck path) problem.

- Solved with a **modified Dijkstra's algorithm**: instead of minimising the total distance, it maximises the smallest height limit along the path
- Graph stored as an **adjacency list**
- `GraphWindow` draws the graph and the result in a Swing window

## Tech

Java · Maven · JUnit · Swing · IntelliJ IDEA

## How to run

Open a lab folder in IntelliJ IDEA (L2 and L3 import as Maven projects), then run:

- **L1** – `tests/ManualTest` or `tests/SimpleBenchmark`
- **L2 / L3** – `demo/DemoExecution` (GUI), `demo/ManualTest` or `demo/Benchmark`
- **Graph task** – `MaxCarHeight`

## Author

Anastasija Saveljeva – Artificial Intelligence student, Kaunas University of Technology
