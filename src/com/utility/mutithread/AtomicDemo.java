package com.utility.mutithread;

import java.util.concurrent.atomic.AtomicInteger;

// [Concept] Atomic variables: another fix for the race condition, without synchronized/locks.
public class AtomicDemo { // this is an alternative to Synchronized...
    // [Concept] AtomicInteger: a thread-safe int; its operations happen as ONE step that cannot be interrupted
    AtomicInteger count = new AtomicInteger(0);

    void main() throws InterruptedException {
        // Runnable interface allows u to define the task for ur threads
        Runnable task = () -> {
            for(int i=0;i<100000;i++){
                // [Concept] incrementAndGet(): thread-safe version of count++ (adds 1 and returns the new value)
                count.incrementAndGet();
            }
        };
        Thread t1 = new Thread(task);
        Thread t2 = new Thread(task);

        t1.start();
        t2.start();

        t1.join(); // stop main until t1 is done
        t2.join(); // stop main until t2 is done

        IO.println("Count = " + count); // main thread will display this
        IO.println("Excepted Count = 200000");
    }
}
