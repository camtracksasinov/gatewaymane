package pl.piomin.services.gateway;

import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springdoc.core.SwaggerUiConfigParameters;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.gateway.filter.ratelimit.KeyResolver;
import org.springframework.cloud.gateway.route.RouteDefinition;
import org.springframework.cloud.gateway.route.RouteDefinitionLocator;
import org.springframework.context.annotation.Bean;
import org.springframework.web.bind.annotation.CrossOrigin;

import io.netty.resolver.DefaultAddressResolverGroup;
import io.netty.util.internal.StringUtil;
import pl.piomin.services.gateway.entities.User;
import pl.piomin.services.gateway.entities.UserRepository;
import reactor.core.publisher.Mono;
import reactor.netty.http.client.HttpClient;

@SpringBootApplication
@EnableDiscoveryClient
@CrossOrigin
public class GatewayApplication {

	private static final Logger log = LoggerFactory.getLogger(GatewayApplication.class);
	@Autowired
	UserRepository userR;

	// private static final Logger log =
	// LogManager.getLogger(CustomerKeyResolver.class);
	public static void main(String[] args) {
		SpringApplication.run(GatewayApplication.class, args);
	}

	@Bean
	public HttpClient httpClient() {
		return HttpClient.create().resolver(DefaultAddressResolverGroup.INSTANCE);
	}

	@Bean
	public CommandLineRunner openApiGroups(RouteDefinitionLocator locator,
			SwaggerUiConfigParameters swaggerUiParameters) {
		return args -> Objects.requireNonNull(locator.getRouteDefinitions().collectList().block()).stream()
				.map(RouteDefinition::getId).filter(id -> id.matches(".*-service"))
				.map(id -> id.replace("-service", "")).forEach(swaggerUiParameters::addGroup);
	}

	@Bean
	KeyResolver customerKeyResolver() {
		return exchange -> {
			List<String> customerIds;
			String apiName = exchange.getRequest().getPath().toString();
			String IPUSER = Optional.ofNullable(exchange.getRequest().getRemoteAddress())
					.map(InetSocketAddress::getAddress).map(InetAddress::getHostAddress).map(Mono::just)
					.orElse(Mono.empty()).toString();
			List<String> authHeaders = exchange.getRequest().getHeaders().get("Authorization");
			if (!Objects.isNull(authHeaders) && !authHeaders.isEmpty()
					&& !StringUtil.isNullOrEmpty(authHeaders.get(0))) {
				String jwtString = (authHeaders.get(0).split("\\s+")[1]).trim();
				try {
					User user = userR.findByUserToken(jwtString).orElse(null);
					if (!Objects.isNull(user)) {
						return Mono.just(user.getUsername() + StringUtil.COMMA + apiName + StringUtil.COMMA + IPUSER);
					}
				} catch (Exception exception) {
					log.error("Error while decoding JWT: {}", exception.toString());
				}
			}

			customerIds = exchange.getRequest().getHeaders().get("X-Customer-Id");
			if (customerIds != null && !customerIds.isEmpty() && !StringUtil.isNullOrEmpty(customerIds.get(0))) {
				return Mono.just(StringUtil.COMMA + IPUSER + customerIds.get(0) + StringUtil.COMMA + apiName);
			}

			customerIds = exchange.getRequest().getHeaders().get("X-Client-Id");
			if (customerIds != null && !customerIds.isEmpty() && !StringUtil.isNullOrEmpty(customerIds.get(0))) {
				return Mono.just(StringUtil.COMMA + IPUSER + customerIds.get(0) + StringUtil.COMMA + apiName);
			}

			customerIds = exchange.getRequest().getHeaders().get("X-Real-IP");
			if (customerIds != null && !customerIds.isEmpty() && !StringUtil.isNullOrEmpty(customerIds.get(0))) {
				return Mono.just(StringUtil.COMMA + IPUSER + customerIds.get(0) + StringUtil.COMMA + apiName);
			}

			customerIds = exchange.getRequest().getHeaders().get("X-Forwarded-For");
			if (customerIds != null && !customerIds.isEmpty() && !StringUtil.isNullOrEmpty(customerIds.get(0))) {
				return Mono.just(StringUtil.COMMA + IPUSER + customerIds.get(0) + StringUtil.COMMA + apiName);
			}

			return Mono.just(StringUtil.EMPTY_STRING);
		};
	}
	/**
	 * 
	 * @Bean public Mono<String> customerKeyResolver(ServerWebExchange exchange) {
	 * 
	 *       List<String> customerIds ; String apiName =
	 *       exchange.getRequest().getPath().toString(); String
	 *       IPUSER=Optional.ofNullable(exchange.getRequest().getRemoteAddress())
	 *       .map(InetSocketAddress::getAddress) .map(InetAddress::getHostAddress)
	 *       .map(Mono::just) .orElse(Mono.empty()).toString(); List<String>
	 *       authHeaders = exchange.getRequest().getHeaders().get("Authorization");
	 *       if (!Objects.isNull(authHeaders) && ! authHeaders.isEmpty() &&
	 *       !StringUtil.isNullOrEmpty(authHeaders.get(0))) { String jwtString =
	 *       (authHeaders.get(0).split("\\s+")[1]).trim(); try { User
	 *       user=userR.findByUserToken(jwtString).orElse(null);
	 *       if(!Objects.isNull(user)) { return Mono.just(user.getUsername() +
	 *       StringUtil.COMMA + apiName+ StringUtil.COMMA+IPUSER); } } catch
	 *       (Exception exception){ log.error("Error while decoding JWT: {}",
	 *       exception.toString()); } }
	 * 
	 *       customerIds = exchange.getRequest().getHeaders().get("X-Customer-Id");
	 *       if (customerIds != null && ! customerIds.isEmpty() && !
	 *       StringUtil.isNullOrEmpty(customerIds.get(0))) { return
	 *       Mono.just(StringUtil.COMMA+IPUSER+customerIds.get(0) + StringUtil.COMMA
	 *       + apiName); }
	 * 
	 *       customerIds = exchange.getRequest().getHeaders().get("X-Client-Id"); if
	 *       (customerIds != null && ! customerIds.isEmpty() && !
	 *       StringUtil.isNullOrEmpty(customerIds.get(0))) { return
	 *       Mono.just(StringUtil.COMMA+IPUSER+customerIds.get(0) + StringUtil.COMMA
	 *       + apiName); }
	 * 
	 *       customerIds = exchange.getRequest().getHeaders().get("X-Real-IP"); if
	 *       (customerIds != null && ! customerIds.isEmpty() && !
	 *       StringUtil.isNullOrEmpty(customerIds.get(0))) { return
	 *       Mono.just(StringUtil.COMMA+IPUSER+customerIds.get(0) + StringUtil.COMMA
	 *       + apiName); }
	 * 
	 *       customerIds =
	 *       exchange.getRequest().getHeaders().get("X-Forwarded-For"); if
	 *       (customerIds != null && ! customerIds.isEmpty() && !
	 *       StringUtil.isNullOrEmpty(customerIds.get(0))) { return
	 *       Mono.just(StringUtil.COMMA+IPUSER+customerIds.get(0) + StringUtil.COMMA
	 *       + apiName); }
	 * 
	 * 
	 *       return Mono.just(StringUtil.EMPTY_STRING); }
	 */
}
