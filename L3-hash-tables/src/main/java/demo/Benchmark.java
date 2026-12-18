package demo;

import utils.HashManager;
import utils.HashMapOa;
import utils.Map;
import org.openjdk.jmh.annotations.*;
import org.openjdk.jmh.infra.BenchmarkParams;
import org.openjdk.jmh.runner.Runner;
import org.openjdk.jmh.runner.RunnerException;
import org.openjdk.jmh.runner.options.Options;
import org.openjdk.jmh.runner.options.OptionsBuilder;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * Task 14: HashMapOa.put() vs java.util.HashMap.put().
 *
 * Measures the time of ONE put into a map that already holds n cars.
 * Before every measured call the map is filled with n cars (not measured).
 * The measured call then puts EXTRA_COUNT new cars into the full map, and
 * JMH divides the time by EXTRA_COUNT (@OperationsPerInvocation),
 * so the result is the average time of a single put.
 */
@BenchmarkMode(Mode.AverageTime)
@State(Scope.Benchmark)
@OutputTimeUnit(TimeUnit.NANOSECONDS)
@Warmup(time = 1, timeUnit = TimeUnit.SECONDS)
@Measurement(time = 1, timeUnit = TimeUnit.SECONDS)
public class Benchmark {

    // How many new cars are put into the full map in one measured call.
    // n + EXTRA_COUNT stays below the rehash limit (75% of capacity) for every size below,
    // so the measured puts never trigger a rehash.
    static final int EXTRA_COUNT = 1000;

    @Param({"10000", "20000", "40000", "80000", "160000", "320000"})
    public int elementCount;

    /**
     * State for HashMapOa: n cars already in the map + EXTRA_COUNT new cars to put.
     */
    @State(Scope.Benchmark)
    public static class FullMapOa {

        List<String> ids;
        List<Car> cars;
        List<String> extraIds;
        List<Car> extraCars;
        HashMapOa<String, Car> carsMap;

        // Once per iteration: generate n cars for the map and EXTRA_COUNT new cars to insert.
        @Setup(Level.Iteration)
        public void generateIdsAndCars(BenchmarkParams params) {
            int n = Integer.parseInt(params.getParam("elementCount"));
            ids = generateIds(n);
            cars = generateCars(n);
            extraIds = generateIds(EXTRA_COUNT);
            extraCars = generateCars(EXTRA_COUNT);
        }

        // Before EVERY measured call: a fresh map with exactly n cars (not measured),
        // because the measured call adds cars and the map must start full each time.
        @Setup(Level.Invocation)
        public void fillCarMap() {
            carsMap = new HashMapOa<>(HashManager.HashType.DIVISION);
            putMappings(ids, cars, carsMap);
        }
    }

    /**
     * State for java.util.HashMap: the same setup as FullMapOa.
     */
    @State(Scope.Benchmark)
    public static class FullJavaMap {

        List<String> ids;
        List<Car> cars;
        List<String> extraIds;
        List<Car> extraCars;
        java.util.HashMap<String, Car> carsMap;

        @Setup(Level.Iteration)
        public void generateIdsAndCars(BenchmarkParams params) {
            int n = Integer.parseInt(params.getParam("elementCount"));
            ids = generateIds(n);
            cars = generateCars(n);
            extraIds = generateIds(EXTRA_COUNT);
            extraCars = generateCars(EXTRA_COUNT);
        }

        @Setup(Level.Invocation)
        public void fillCarMap() {
            carsMap = new java.util.HashMap<>();
            for (int i = 0; i < cars.size(); i++) {
                carsMap.put(ids.get(i), cars.get(i));
            }
        }
    }

    static List<String> generateIds(int count) {
        return new ArrayList<>(CarsGenerator.generateShuffleIds(count));
    }

    static List<Car> generateCars(int count) {
        return new ArrayList<>(CarsGenerator.generateShuffleCars(count));
    }

    // Measured: put EXTRA_COUNT new cars into a HashMapOa that already holds n cars.
    // The result is divided by EXTRA_COUNT, giving the time of one put.
    @org.openjdk.jmh.annotations.Benchmark
    @OperationsPerInvocation(EXTRA_COUNT)
    public Map<String, Car> putHashMapOa(FullMapOa state) {
        putMappings(state.extraIds, state.extraCars, state.carsMap);
        return state.carsMap;
    }

    // Measured: the same for java.util.HashMap.
    @org.openjdk.jmh.annotations.Benchmark
    @OperationsPerInvocation(EXTRA_COUNT)
    public java.util.Map<String, Car> putJavaHashMap(FullJavaMap state) {
        for (int i = 0; i < state.extraCars.size(); i++) {
            state.carsMap.put(state.extraIds.get(i), state.extraCars.get(i));
        }
        return state.carsMap;
    }

    public static void putMappings(List<String> ids, List<Car> cars, Map<String, Car> carsMap) {
        for (int i = 0; i < cars.size(); i++) {
            carsMap.put(ids.get(i), cars.get(i));
        }
    }

    public static void main(String[] args) throws RunnerException {
        Options opt = new OptionsBuilder()
                .include(Benchmark.class.getSimpleName() + ".putHashMapOa$")
                .include(Benchmark.class.getSimpleName() + ".putJavaHashMap$")
                .forks(3)
                .build();
        new Runner(opt).run();
    }
}
