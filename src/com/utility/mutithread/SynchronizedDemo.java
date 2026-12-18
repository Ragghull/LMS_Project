package com.utility.mutithread;

// [Concept] synchronized: fixes the race condition. Only ONE thread at a time can run a synchronized method,
// the other thread waits for the lock. Result is always 200000 (but a bit slower because threads wait).
public class SynchronizedDemo {
    static long count = 0;

    // [Concept] synchronized method: acts like a lock around count++
    synchronized static void increment(){
        count++;
    }
    void main() throws InterruptedException {
        // Runnable interface allows u to define the task for ur threads
        // [Concept] Runnable + lambda: the task (code) that each thread will run
        Runnable task = () -> {
            for(int i=0;i<100000;i++){
                increment();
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
