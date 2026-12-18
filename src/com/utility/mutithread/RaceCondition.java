package com.utility.mutithread;

// [Concept] Race condition: 2 threads change the SAME variable at the same time, and some updates get lost.
// count++ is really 3 steps (read, add 1, write); two threads can read the same old value. Result is often < 200000.
public class RaceCondition {
    // [Concept] shared data: one static variable used by both threads (that's the danger)
    static long count = 0;
    static void increment(){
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

        // [Concept] start(): creates a NEW thread and runs the task in parallel (calling run() directly would NOT create a thread)
        t1.start();
        t2.start();

        // [Concept] join(): the main thread WAITS here until that thread finishes
        t1.join(); // stop main until t1 is done
        t2.join(); // stop main until t2 is done

        IO.println("Count = " + count); // main thread will display this
        IO.println("Excepted Count = 200000");
    }
}
