package demo;

import utils.*;

import java.util.Locale;

import static utils.HashMap.DEFAULT_INITIAL_CAPACITY;
import static utils.HashMap.DEFAULT_LOAD_FACTOR;

public class ManualTest {

    public static void main(String[] args) {
        Locale.setDefault(Locale.US); // Unify number formats
        executeTest();
    }

    public static void executeTest() {
        Car car1 = new Car("Renault", "Laguna", 1997, 50000, 1700);
        Car car2 = new Car("Renault", "Megane", 2001, 20000, 3500);
        Car car3 = new Car("Toyota", "Corolla", 2001, 20000, 8500.8);
        Car car4 = new Car("Renault Laguna 2001 115900 7500");
        Car car5 = new Car.Builder().buildRandom();
        Car car6 = new Car("Honda   Civic  2007  36400 8500.3");
        Car car7 = new Car("Renault Laguna 2001 115900 7500");
        Car car8  = new Car("Volkswagen Golf 2012 145000 6200");
        Car car9  = new Car("BMW 320d 2015 98000 14500");
        Car car10 = new Car("Audi A4 2010 210000 5400");
        Car car11 = new Car("Skoda Octavia 2018 76000 13900");
        Car car12 = new Car("Ford Focus 2009 189000 2800");
        Car car13 = new Car("Opel Astra 2014 132000 5600");
        Car car14 = new Car("Mercedes C200 2016 88000 19800");
        Car car15 = new Car("Volvo V60 2019 64000 23500");
        Car car16 = new Car("Kia Ceed 2021 41000 15700");
        Car car17 = new Car("Hyundai i30 2020 52000 14200");
        Car car18 = new Car("Nissan Qashqai 2017 101000 12400");
        Car car19 = new Car("Mazda 6 2013 167000 7300");
        Car car20 = new Car("Tesla Model3 2022 38000 31900");

        // array of hash map keys
        String[] carsIds = {"TA156", "TA102", "TA178", "TA126", "TA105", "TA106", "TA107", "TA108"};
        String[] carsExtraIds = {"TA200", "TA201", "TA202", "TA203", "TA204", "TA205", "TA206", "TA207", "TA208", "TA209", "TA210",  "TA211", "TA212"};
        // array of hash map values
        Car[] cars = {car1, car2, car3, car4, car5, car6, car7};
        Car[] carsExtra = {car8, car9, car10, car11, car12, car13, car14, car15, car16, car17, car18, car19, car20};
        executeCarMapTests(carsIds, cars, carsExtraIds, carsExtra);
        executeCarMapOaTests(carsIds, cars, carsExtraIds, carsExtra);
    }

    private static void executeCarMapTests(String[] carsIds, Car[] cars, String[] extraIds, Car[] extraCars) {
        ParsableHashMap<String, Car> carsMap = new ParsableHashMap<>(
                String::new,
                Car::new,
                DEFAULT_INITIAL_CAPACITY,
                DEFAULT_LOAD_FACTOR,
                HashManager.HashType.DIVISION
        );

        for (int id = 0; id < cars.length; id++) {
            carsMap.put(carsIds[id], cars[id]);
        }

        Ks.oun("Distribution of key-value pairs in the hash map:");
        carsMap.println("");
        Ks.oun("Does key exists in the hash map?");
        Ks.oun(carsMap.contains(carsIds[6]));
        Ks.oun(carsMap.contains(carsIds[7]));
        Ks.oun("Distribution of key-value pairs in the hash map. Only keys displayed:");
        carsMap.println("=");

        Ks.oun("Lookup by key:");
        Ks.oun(carsMap.get(carsIds[2]));
        Ks.oun(carsMap.get(carsIds[7]));
        Ks.oun("Print the string of key-value pairs:");
        Ks.ounn(carsMap);
        Ks.oun("averageChainSize - 7 pairs in 6 chains (expected 1):");
        Ks.oun(carsMap.averageChainSize());
        testNewMethods(carsMap, carsIds, cars, extraIds, extraCars);
        Ks.oun("averageChainSize after the rehash - 19 pairs (expected 19 / number of chains):");
        Ks.oun(carsMap.averageChainSize());
    }

    private static void executeCarMapOaTests(String[] carsIds, Car[] cars, String[] extraIds, Car[] extraCars) {
        ParsableMap<String, Car> carsMapOa = new ParsableHashMapOa<>(
                String::new,
                Car::new,
                DEFAULT_INITIAL_CAPACITY,
                DEFAULT_LOAD_FACTOR,
                HashManager.HashType.DIVISION,
                HashMapOa.OpenAddressingType.LINEAR
        );

        for (int id = 0; id < cars.length; id++) {
            carsMapOa.put(carsIds[id], cars[id]);
        }

        Ks.oun("Distribution of key-value pairs in the hash map based on the open addressing:");
        carsMapOa.println("");
        Ks.oun("Does key exists in the hash map?");
        Ks.oun(carsMapOa.contains(carsIds[6]));
        Ks.oun(carsMapOa.contains(carsIds[7]));
        Ks.oun("Distribution of key-value pairs in the hash map based on the open addressing. Only keys displayed:");
        carsMapOa.println("=");

        Ks.oun("Lookup by key:");
        Ks.oun(carsMapOa.get(carsIds[2]));
        Ks.oun(carsMapOa.get(carsIds[7]));
        Ks.oun("Print the string of key-value pairs:");
        Ks.ounn(carsMapOa);
        testNewMethods(carsMapOa, carsIds, cars, extraIds, extraCars);
    }

    // Tests for remove, containsValue and replace. Used for both HashMap and HashMapOa.
    // cars[0..6] are in the map, carsIds[7] ("TA108") was never added.
    private static void testNewMethods(ParsableMap<String, Car> map, String[] carsIds, Car[] cars,
                                       String[] extraIds, Car[] extraCars) {
        Ks.oun("===== Testing new methods =====");

        Ks.oun("containsValue - car in map (expected true):");
        Ks.oun(map.containsValue(cars[2]));
        Ks.oun("containsValue - car never added (expected false):");
        Ks.oun(map.containsValue(extraCars[0]));
        //remove first, last node, in the middle and null methods.
        //print the table structure first before all the tests
        Ks.oun("remove - existing key TA156 (expected Renault_Laguna:1997):");
        Ks.oun(map.remove(carsIds[0]));
        Ks.oun("get after remove (expected null):");
        Ks.oun(map.get(carsIds[0]));
        Ks.oun("get TA178, which collided with TA156 (expected Toyota_Corolla):");
        Ks.oun(map.get(carsIds[2]));
        Ks.oun("containsValue - removed car (expected false):");
        Ks.oun(map.containsValue(cars[0]));
        Ks.oun("remove - missing key TA108 (expected null):");
        Ks.oun(map.remove(carsIds[7]));
        Ks.oun("size after remove (expected 6):");
        Ks.oun(map.size());
        Ks.oun("Table after remove:");
        map.println("");

        Ks.oun("replace - correct old value (expected true):");
        Ks.oun(map.replace(carsIds[2], cars[2], cars[1]));
        Ks.oun("get TA178 after replace (expected Renault_Megane):");
        Ks.oun(map.get(carsIds[2]));
        Ks.oun("replace - wrong old value (expected false):");
        Ks.oun(map.replace(carsIds[3], cars[0], cars[1]));
        Ks.oun("get TA126, must be unchanged (expected Renault_Laguna:2001):");
        Ks.oun(map.get(carsIds[3]));
        Ks.oun("replace - missing key TA108 (expected false):");
        Ks.oun(map.replace(carsIds[7], cars[6], cars[1]));
        Ks.oun("Table after replace (TA178 now holds Renault_Megane):");
        map.println("");

        Ks.oun("Adding " + extraCars.length + " extra cars to force a rehash after remove:");
        for (int i = 0; i < extraCars.length; i++) {
            map.put(extraIds[i], extraCars[i]);
        }
        Ks.oun("size after adding (expected " + (6 + extraCars.length) + "):");
        Ks.oun(map.size());
        Ks.oun("get last extra car (expected Tesla_Model3):");
        Ks.oun(map.get(extraIds[extraIds.length - 1]));
        Ks.oun("get TA178 after rehash (expected Renault_Megane):");
        Ks.oun(map.get(carsIds[2]));
        Ks.oun("Table after rehash (should have 32 slots):");
        map.println("");
    }

}
