package pl.piomin.services.gateway.security.ratelimit;

import java.util.List;

import org.springframework.cloud.gateway.filter.ratelimit.RedisRateLimiter;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DesactivateHeaderRateLimit {
	public DesactivateHeaderRateLimit(List<RedisRateLimiter> rateLimiters) {
		rateLimiters.forEach(rateLimiter -> rateLimiter.setIncludeHeaders(false));
	}
}