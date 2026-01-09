package utils.performance;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import org.slf4j.Logger;
import utils.common.LoggerUtils;

/**
 * Utility class for performance testing and measuring execution times.
 */
public class PerformanceUtil {
    private static final Logger LOGGER = LoggerUtils.getLogger(PerformanceUtil.class);
    
    // Prevent instantiation
    private PerformanceUtil() {
        throw new IllegalStateException("Utility class");
    }
    
    /**
     * Measures the time taken to execute the given task.
     * 
     * @param task The task to execute
     * @return Execution time in milliseconds
     */
    public static long measureExecutionTime(Runnable task) {
        long startTime = System.currentTimeMillis();
        task.run();
        long endTime = System.currentTimeMillis();
        long executionTime = endTime - startTime;
        
        LOGGER.info("Task executed in {} ms", executionTime);
        return executionTime;
    }
    
    /**
     * Run a task concurrently with specified load and return average execution time.
     * 
     * @param task The task to execute
     * @param load Number of concurrent executions
     * @return Average execution time in milliseconds
     */
    public static double measureConcurrentLoad(Callable<Void> task, int load) {
        LOGGER.info("Starting concurrent load test with {} threads", load);
        
        ExecutorService executor = Executors.newFixedThreadPool(load);
        List<Future<Void>> futures = new ArrayList<>();
        long startTime = System.currentTimeMillis();
        
        // Submit tasks
        for (int i = 0; i < load; i++) {
            futures.add(executor.submit(task));
        }
        
        // Wait for completion
        for (Future<Void> future : futures) {
            try {
                future.get();
            } catch (Exception e) {
                LOGGER.error("Error in concurrent task execution", e);
            }
        }
        
        long endTime = System.currentTimeMillis();
        double averageTime = (double)(endTime - startTime) / load;
        
        executor.shutdown();
        try {
            executor.awaitTermination(1, TimeUnit.MINUTES);
        } catch (InterruptedException e) {
            LOGGER.error("Thread pool termination interrupted", e);
            Thread.currentThread().interrupt();
        }
        
        LOGGER.info("Average execution time per task: {} ms", averageTime);
        return averageTime;
    }
} 