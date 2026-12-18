package com.utility.mutithread;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

// [Concept] ExecutorService (thread pool): a FIXED number of threads is created once and REUSED for many tasks.
public class ThreadsWithExecutor {
    String[] emails = {"harry@gmail.com", "ron@gmail.com", "hermione@gmail.com",
            "neville@gmail.com", "ginni@gmail.com"};

    void main() throws InterruptedException {
        // [Concept] newFixedThreadPool(2): only 2 worker threads; 5 emails wait in a queue and are sent 2 at a time
        ExecutorService executor = Executors.newFixedThreadPool(2);
        for(String email : emails){
            // [Concept] submit(task): give a task to the pool; a free thread will run it
            executor.submit(()-> {
                try {
                    sendEmail(email);
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
            });
        }
        // [Concept] shutdown(): no new tasks accepted; the pool closes after finishing the submitted ones
        executor.shutdown();
    }

    static void sendEmail(String email) throws InterruptedException {
//        if(email.equals("ron@gmail.com"))
//            Thread.sleep(500000);
        Thread.sleep(2000);
        IO.println(Thread.currentThread().getName() + " thread sent email to " + email);

    }
}
