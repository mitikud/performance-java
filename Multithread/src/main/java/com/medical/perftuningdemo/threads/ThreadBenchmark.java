package com.medical.perftuningdemo.threads;

import org.openjdk.jmh.annotations.*;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

@BenchmarkMode(Mode.Throughput)   // measure ops/sec
@OutputTimeUnit(TimeUnit.MILLISECONDS)
@State(Scope.Thread)
public class ThreadBenchmark {

    private ExecutorService executor;

    @Setup
    public void setup() {
        int cores = Runtime.getRuntime().availableProcessors();
        executor = Executors.newFixedThreadPool(cores); // tuned pool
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
}
