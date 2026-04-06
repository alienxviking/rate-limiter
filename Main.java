package ratelimiter;

public class Main {
    public static void main(String[] args) throws InterruptedException {
        int limit = 5;
        long window = 2000; 

        System.out.println("--- Fixed Window Rate Limiter Test ---");
        RateLimiter fixed = new FixedWindowRateLimiter(limit, window);
        ExternalService service = new ExternalService(fixed);

        for (int i = 0; i < 7; i++) {
            service.processRequest("user123");
        }

        Thread.sleep(2000);
        System.out.println("\nAfter window expiration:");
        service.processRequest("user123");

        System.out.println("\n--- Switching to Sliding Window Rate Limiter ---");
        service.setRateLimiter(new SlidingWindowRateLimiter(limit, window));

        for (int i = 0; i < 7; i++) {
            service.processRequest("user456");
        }
    }
}
