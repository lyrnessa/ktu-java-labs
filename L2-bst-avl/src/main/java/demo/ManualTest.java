package demo;

import utils.*;
import utils.Set;

import java.util.*;

/*
 * Set testing without Gui
 * Working with Intellij to get a nice rotated tree in the console,
 * You need to change the File -> Settings -> Editor -> File Encodings -> Global encoding to UTF-8
 *
 */
public class ManualTest {

    static Car[] cars;
    static ParsableSortedSet<Car> cSeries = new ParsableBstSet<>(Car::new, Car.byPrice);

    public static void main(String[] args) throws CloneNotSupportedException {
        Locale.setDefault(Locale.US); // Unify number formats
        executeTest();
        testWithCars();
    }

    public static void executeTest() throws CloneNotSupportedException {
        Car c1 = new Car("Renault", "Laguna", 2007, 50000, 1700);
        Car c2 = new Car.Builder()
                .make("Renault")
                .model("Megane")
                .year(2011)
                .mileage(20000)
                .price(3500)
                .build();
        Car c3 = new Car.Builder().buildRandom();
        Car c4 = new Car("Renault Laguna 2011 115900 700");
        Car c5 = new Car("Renault Megane 1946 365100 9500");
        Car c6 = new Car("Honda   Civic  2011  36400 80.3");
        Car c7 = new Car("Renault Laguna 2011 115900 7500");
        Car c8 = new Car("Renault Megane 1946 365100 950");
        Car c9 = new Car("Honda   Civic  2017  36400 850.3");

        Car[] carsArray = {c9, c7, c8, c5, c1, c6};

        Ks.oun("Car set:");
        ParsableSortedSet<Car> carsSet = new ParsableBstSet<>(Car::new);

        for (Car c : carsArray) {
            carsSet.add(c);
            Ks.oun("Set is expanded: " + c + ". Its size: " + carsSet.size());
        }
        Ks.oun("");
        Ks.oun(carsSet.toVisualizedString(""));

        ParsableSortedSet<Car> carsSetCopy = (ParsableSortedSet<Car>) carsSet.clone();

        carsSetCopy.add(c2);
        carsSetCopy.add(c3);
        carsSetCopy.add(c4);
        Ks.oun("The copy of car set is expanded:");
        Ks.oun(carsSetCopy.toVisualizedString(""));

        c9.setMileage(10000);

        Ks.oun("Original set:");
        Ks.ounn(carsSet.toVisualizedString(""));

        Ks.oun("Do elements exist in a set?");
        for (Car c : carsArray) {
            Ks.oun(c + ": " + carsSet.contains(c));
        }
        Ks.oun(c2 + ": " + carsSet.contains(c2));
        Ks.oun(c3 + ": " + carsSet.contains(c3));
        Ks.oun(c4 + ": " + carsSet.contains(c4));
        Ks.oun("");

        Ks.oun("Do elements exist in the copy of the set?");
        for (Car c : carsArray) {
            Ks.oun(c + ": " + carsSetCopy.contains(c));
        }
        Ks.oun(c2 + ": " + carsSetCopy.contains(c2));
        Ks.oun(c3 + ": " + carsSetCopy.contains(c3));
        Ks.oun(c4 + ": " + carsSetCopy.contains(c4));
        Ks.oun("");

        Ks.oun("Car set with iterator:");
        Ks.oun("");
        for (Car c : carsSet) {
            Ks.oun(c);
        }
        Ks.oun("");
        Ks.oun("Car set in the AVL tree:");
        ParsableSortedSet<Car> carsSetAvl = new ParsableAvlSet<>(Car::new);
        for (Car c : carsArray) {
            carsSetAvl.add(c);
        }
        Ks.ounn(carsSetAvl.toVisualizedString(""));

        Ks.oun("Car set with iterator:");
        Ks.oun("");
        for (Car c : carsSetAvl) {
            Ks.oun(c);
        }

        Ks.oun("");
        Ks.oun("Car set with reverse iterator:");
        Ks.oun("");
        Iterator<Car> iter = carsSetAvl.descendingIterator();
        while (iter.hasNext()) {
            Ks.oun(iter.next());
        }

        Ks.oun("");
        Ks.oun("Car set toString() method:");
        Ks.ounn(carsSetAvl);

        // We clean up and form sets by reading from a file
        carsSet.clear();
        carsSetAvl.clear();

        Ks.oun("");
        Ks.oun("Car set in the binary search tree:");
        carsSet.load("data/ban.txt");
        Ks.ounn(carsSet.toVisualizedString(""));
        Ks.oun("Find out why the tree only grew in one direction..");

        Ks.oun("");
        Ks.oun("Car set in the AVL tree:");
        carsSetAvl.load("data/ban.txt");
        Ks.ounn(carsSetAvl.toVisualizedString(""));

        Set<String> carsSet4 = CarMarket.duplicateCarMakes(carsArray);
        Ks.oun("Recurring car makes:\n" + carsSet4);

        Set<String> carsSet5 = CarMarket.uniqueCarModels(carsArray);
        Ks.oun("Unique car models:\n" + carsSet5);
        Set<String> carsSet6 = CarMarket.uniqueCarModelsLambdaStyle(carsArray);
        Ks.oun("Unique car models (lambda):\n" + carsSet6);
    }

    // =====================================================================
    //  TESTS OF THE IMPLEMENTED METHODS WITH CARS (every case of every method)
    //  The car sets are ordered BY PRICE (Car.byPrice), so the price decides
    //  where a car goes in the tree. Every car has a different price.
    //  Each tree line shows: regNo=Make_Model:year mileage PRICE
    // =====================================================================

    static void header(String title) {
        Ks.oun("");
        Ks.oun("==================== " + title + " ====================");
    }

    static ParsableSortedSet<Car> carBst(Car... cars) {
        ParsableSortedSet<Car> s = new ParsableBstSet<>(Car::new, Car.byPrice);
        for (Car c : cars) {
            s.add(c);
        }
        return s;
    }

    static ParsableSortedSet<Car> carAvl(Car... cars) {
        ParsableSortedSet<Car> s = new ParsableAvlSet<>(Car::new, Car.byPrice);
        for (Car c : cars) {
            s.add(c);
        }
        return s;
    }

    static String name(Car c) {
        return c.getMake() + " " + c.getModel() + " (" + (int) c.getPrice() + ")";
    }

    static void showCars(String title, Set<Car> s) {
        Ks.oun(title + "   size = " + s.size());
        Ks.ounn(s.toVisualizedString(""));
    }

    static void removeCar(String title, Set<Car> s, Car x) {
        s.remove(x);
        showCars(title + ": remove(" + name(x) + ")", s);
    }

    public static void testWithCars() {
        Car toyota = new Car("Toyota", "Yaris", 2012, 150000, 1000);
        Car ford = new Car("Ford", "Focus", 2014, 120000, 2000);
        Car vw = new Car("VW", "Golf", 2015, 110000, 3000);
        Car opel = new Car("Opel", "Astra", 2016, 90000, 4000);
        Car audi = new Car("Audi", "A4", 2017, 80000, 5000);
        Car skoda = new Car("Skoda", "Octavia", 2018, 70000, 6000);
        Car bmw = new Car("BMW", "320", 2019, 60000, 7000);
        Car mercedes = new Car("Mercedes", "C200", 2020, 50000, 8000);
        Car tesla = new Car("Tesla", "Model3", 2022, 20000, 9900);   // never added to the base set
        Car kia = new Car("Kia", "Ceed", 2016, 95000, 2500);         // used as a bound only
        Car mazda = new Car("Mazda", "6", 2019, 65000, 7500);        // used as a bound only

        // Base tree by price (same shape as the integer base tree):
        //                Audi 5000
        //              /           \
        //         VW 3000         BMW 7000          VW - two children
        //         /     \               \           Ford - only a LEFT child
        //    Ford 2000  Opel 4000   Mercedes 8000   BMW - only a RIGHT child
        //      /                                    Opel, Toyota, Mercedes - leaves
        // Toyota 1000
        Car[] base = {audi, vw, bmw, ford, opel, mercedes, toyota};

        // ---------------------------------------------------------- BstSet.remove
        header("CARS: BstSet.remove(E)");
        showCars("Base car tree (by price)", carBst(base));
        removeCar("No children (leaf)", carBst(base), opel);
        removeCar("Only a LEFT child", carBst(base), ford);
        removeCar("Only a RIGHT child", carBst(base), bmw);
        removeCar("Two children (replaced by the most expensive car on the left)", carBst(base), vw);
        removeCar("The root (two children)", carBst(base), audi);
        removeCar("Car not in the set (nothing changes)", carBst(base), tesla);

        // ---------------------------------------------------------- Iterator.remove
        header("CARS: Iterator.remove()");
        for (Car target : new Car[]{opel, ford, bmw, vw}) {
            ParsableSortedSet<Car> s = carBst(base);
            Iterator<Car> it = s.iterator();
            while (it.hasNext()) {
                if (it.next() == target) {
                    it.remove();
                }
            }
            showCars("iterator.remove() when next() returned " + name(target), s);
        }
        ParsableSortedSet<Car> expensive = carBst(base);
        Iterator<Car> it = expensive.iterator();
        while (it.hasNext()) {
            if (it.next().getPrice() > 4500) {
                it.remove();
            }
        }
        showCars("iterator.remove() of every car more expensive than 4500 (left: 1000-4000)", expensive);

        // ---------------------------------------------------------- AvlSet.remove
        header("CARS: AvlSet.remove(E)");
        showCars("Base AVL car tree (by price)", carAvl(base));
        removeCar("No children (leaf); VW becomes unbalanced -> rotation", carAvl(base), opel);
        removeCar("Only a LEFT child", carAvl(base), ford);
        removeCar("Only a RIGHT child; the root becomes unbalanced -> rotation", carAvl(base), bmw);
        removeCar("Two children (replaced by the most expensive car on the left)", carAvl(base), vw);
        removeCar("Car not in the set (nothing changes)", carAvl(base), tesla);

        Ks.oun("");
        Ks.oun("---- AVL rotations caused by a removal ----");
        showCars("Tree A", carAvl(opel, ford, skoda, bmw));
        removeCar("Right too tall, straight line (Skoda -> BMW): single LEFT rotation",
                carAvl(opel, ford, skoda, bmw), ford);
        showCars("Tree B", carAvl(opel, ford, skoda, audi));
        removeCar("Right too tall, zigzag (Skoda -> Audi): DOUBLE LEFT rotation",
                carAvl(opel, ford, skoda, audi), ford);
        showCars("Tree C", carAvl(opel, ford, skoda, toyota));
        removeCar("Left too tall, straight line (Ford -> Toyota): single RIGHT rotation",
                carAvl(opel, ford, skoda, toyota), skoda);
        showCars("Tree D", carAvl(opel, ford, skoda, vw));
        removeCar("Left too tall, zigzag (Ford -> VW): DOUBLE RIGHT rotation",
                carAvl(opel, ford, skoda, vw), skoda);

        Ks.oun("---- Double rotations in a bigger tree ----");
        Car[] bigLeft = {audi, ford, bmw, toyota, opel, mercedes, vw};
        showCars("Tree E: left subtree Ford -> Opel -> VW is a zigzag", carAvl(bigLeft));
        removeCar("Remove Mercedes: root left side too tall, zigzag -> DOUBLE RIGHT rotation, Opel becomes the root",
                carAvl(bigLeft), mercedes);
        Car[] bigRight = {opel, bmw, ford, mercedes, audi, toyota, skoda};
        showCars("Tree F: right subtree BMW -> Audi -> Skoda is a zigzag", carAvl(bigRight));
        removeCar("Remove Toyota: root right side too tall, zigzag -> DOUBLE LEFT rotation, Audi becomes the root",
                carAvl(bigRight), toyota);

        // ---------------------------------------------------------- addAll
        header("CARS: addAll(Set)");
        ParsableSortedSet<Car> a = carBst(opel, ford, skoda);
        a.addAll(carBst(toyota, vw, audi, skoda, bmw));
        showCars("{Ford, Opel, Skoda} + {Toyota, VW, Audi, Skoda, BMW}: Skoda not added twice", a);
        a = carBst();
        a.addAll(carBst(base));
        showCars("Base set into an EMPTY set: pre-order copies the same shape, not a chain", a);
        a = carBst(ford, opel);
        a.addAll(carBst());
        showCars("Adding an EMPTY set: nothing changes", a);
        ParsableSortedSet<Car> av = carAvl(toyota, ford);
        av.addAll(carBst(vw, opel, audi, skoda, bmw));
        showCars("AvlSet.addAll: stays balanced", av);

        // ---------------------------------------------------------- containsAll
        header("CARS: containsAll(Set)");
        ParsableSortedSet<Car> b = carBst(base);
        Ks.oun("containsAll({Ford, Opel, Mercedes}) = " + b.containsAll(carBst(ford, opel, mercedes)) + "   (all present -> true)");
        Ks.oun("containsAll({Ford, Tesla})          = " + b.containsAll(carBst(ford, tesla)) + "  (Tesla missing -> false)");
        Ks.oun("containsAll({})                     = " + b.containsAll(carBst()) + "   (empty set -> true)");

        // ---------------------------------------------------------- retainAll
        header("CARS: retainAll(Set)");
        ParsableSortedSet<Car> r = carBst(base);
        r.retainAll(carBst(toyota, vw, audi, tesla));
        showCars("Base retainAll {Toyota, VW, Audi, Tesla}: keeps Toyota, VW, Audi", r);
        r = carBst(base);
        r.retainAll(carBst(tesla, skoda));
        showCars("Base retainAll {Tesla, Skoda}: nothing in common -> empty", r);
        r = carBst(base);
        r.retainAll(carBst(toyota, ford, vw, opel, audi, skoda, bmw, mercedes, tesla));
        showCars("Base retainAll a superset: nothing removed", r);

        // ---------------------------------------------- headSet / tailSet / subSet
        header("CARS: headSet / tailSet / subSet (by price)");
        showCars("headSet(Opel 4000)  - cheaper than 4000, Opel excluded", b.headSet(opel));
        showCars("headSet(Kia 2500)   - bound not in the set", b.headSet(kia));
        showCars("headSet(Toyota 1000) - nothing cheaper -> empty", b.headSet(toyota));
        showCars("tailSet(Opel 4000)  - 4000 and more, Opel included", b.tailSet(opel));
        showCars("tailSet(Tesla 9900) - nothing that expensive -> empty", b.tailSet(tesla));
        showCars("subSet(Ford 2000, BMW 7000) - Ford included, BMW excluded", b.subSet(ford, bmw));
        showCars("subSet(Kia 2500, Mazda 7500) - bounds not in the set", b.subSet(kia, mazda));
        showCars("subSet(Opel 4000, Opel 4000) - empty range", b.subSet(opel, opel));
    }

    static ParsableSortedSet<Car> generateSet(int amount, int n) {
        cars = new Car[n];
        for (int i = 0; i < n; i++) {
            cars[i] = new Car.Builder().buildRandom();
        }
        Collections.shuffle(Arrays.asList(cars));

        cSeries.clear();
        Arrays.stream(cars).limit(amount).forEach(cSeries::add);
        return cSeries;
    }
}
