package ratelimiter;

public class ExternalService {
    private RateLimiter rateLimiter;

    public ExternalService(RateLimiter rateLimiter) {
        this.rateLimiter = rateLimiter;
    }

    public void setRateLimiter(RateLimiter rateLimiter) {
        this.rateLimiter = rateLimiter;
    }

    public void processRequest(String clientId) {
        if (rateLimiter.isAllowed(clientId)) {
            callExternalApi(clientId);
        } else {
            System.out.println("Rate limit exceeded for client: " + clientId);
        }
    }

    private void callExternalApi(String clientId) {
        System.out.println("Successfully called external API for client: " + clientId);
    }
}
