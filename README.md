# Pluggable Rate Limiting System

## Design Decisions
The system uses the Strategy Pattern to decouple rate limiting logic from the service handling requests. RateLimiter is an interface, allowing the ExternalService to switch algorithms at runtime via a setter. Thread safety is handled by ConcurrentHashMap and AtomicLong, avoiding slow synchronized blocks.

## Algorithm Trade-offs

| Algorithm | Pros | Cons |
|:---|:---|:---|
| **Fixed Window** | Low memory, very simple logic. | Suffers from traffic spikes at window boundaries. |
| **Sliding Window** | Smoother limiting across boundaries, more accurate. | Requires slightly more memory and calculation. |

## Switching Algorithms
A caller can change the limiter for the ExternalService without changing any business logic:
```java
ExternalService service = new ExternalService(new FixedWindowRateLimiter(5, 1000));
service.setRateLimiter(new SlidingWindowRateLimiter(5, 1000));
```
