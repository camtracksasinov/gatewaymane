package pl.piomin.services.gateway;

import java.util.function.Predicate;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.cloud.gateway.handler.predicate.AbstractRoutePredicateFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;

@Component
public class FaviconRoutePredicateFactory extends AbstractRoutePredicateFactory<FaviconRoutePredicateFactory.Config> {
	private static final Log log = LogFactory.getLog(FaviconRoutePredicateFactory.class);

	public FaviconRoutePredicateFactory() {
		super(Config.class);
	}

	@Override
	public Predicate<ServerWebExchange> apply(Config config) {
		return exchange -> {
			String path = exchange.getRequest().getURI().getRawPath();
			return !path.equals("/favicon.ico") && path.endsWith("favicon.ico");
		};
	}

	public static class Config {
	}
}