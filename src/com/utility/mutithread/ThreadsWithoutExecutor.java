package com.utility.mutithread;

// [Concept] Creating a new Thread for EVERY task: works, but with 10,000 emails we'd create 10,000 threads
// (too much memory, and no control). A slow task (ron, 500s sleep) keeps its thread busy for a long time.
public class ThreadsWithoutExecutor {
    String[] emails = {"harry@gmail.com", "ron@gmail.com", "hermione@gmail.com",
    "neville@gmail.com", "ginni@gmail.com"};

    void main() throws InterruptedException {
        for(String email : emails){
            // one brand-new thread per email
            Thread t = new Thread(()-> {
                try {
                    sendEmail(email);
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
            });
             // [Concept] start(): creates a NEW thread and runs the task in parallel (calling run() directly would NOT create a thread)
             t.start();
        }
    }

    static void sendEmail(String email) throws InterruptedException {
        if(email.equals("ron@gmail.com"))
            Thread.sleep(500000);
        IO.println(Thread.currentThread().getName() + " thread sent email to " + email);
    }
}
