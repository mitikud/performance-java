package com.medical.BenchmarkingMultithreadedJMH;

import org.openjdk.jmh.annotations.*;
import org.openjdk.jmh.runner.Runner;
import org.openjdk.jmh.runner.options.Options;
import org.openjdk.jmh.runner.options.OptionsBuilder;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

@BenchmarkMode(Mode.Throughput) // ops/sec
@OutputTimeUnit(TimeUnit.MILLISECONDS)
@State(Scope.Thread)
public class ThreadBenchmark {

    private ExecutorService executor;

    @Setup
    public void setup() {
        executor = Executors.newFixedThreadPool(Runtime.getRuntime().availableProcessors());
    }

    @TearDown
    public void tearDown() {
        executor.shutdown();
    }

    @Benchmark
    public void testFibonacci() throws Exception {
        executor.submit(() -> fibonacci(20)).get();
    }

    private long fibonacci(int n) {
        if (n <= 1) return n;
        return fibonacci(n - 1) + fibonacci(n - 2);
    }

    public static void main(String[] args) throws Exception {
        Options opt = new OptionsBuilder()
                .include(ThreadBenchmark.class.getSimpleName()) // class to benchmark
                .forks(1) // number of forks
                .warmupIterations(3) // warmup iterations
                .measurementIterations(5) // measured iterations
                .build();

        new Runner(opt).run();
    }
}