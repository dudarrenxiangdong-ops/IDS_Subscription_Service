package org.example.util;

import java.util.concurrent.*;

public class CustomThreadPool {
    
    private static final ExecutorService executor = new ThreadPoolExecutor(
            10,
            20,
            60,
            TimeUnit.SECONDS,
            new LinkedBlockingQueue<>(1000),
            new ThreadPoolExecutor.CallerRunsPolicy()
    );
    
    public static ExecutorService getExecutor() {
        return executor;
    }
}
