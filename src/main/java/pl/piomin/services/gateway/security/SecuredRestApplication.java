package pl.piomin.services.gateway.security;

import java.net.URI;
import java.util.Arrays;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableReactiveMethodSecurity;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.web.server.SecurityWebFilterChain;
import org.springframework.security.web.server.authentication.logout.RedirectServerLogoutSuccessHandler;
import org.springframework.security.web.server.authentication.logout.ServerLogoutSuccessHandler;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.reactive.CorsConfigurationSource;
import org.springframework.web.cors.reactive.UrlBasedCorsConfigurationSource;

//import pl.piomin.services.gateway.properties.YamlPropertySourceFactory;

@Configuration
@EnableWebFluxSecurity
@EnableReactiveMethodSecurity
//@PropertySource(value = { "classpath:bootstrap.yml" }, factory = YamlPropertySourceFactory.class)
public class SecuredRestApplication {

	@Bean
	public ServerLogoutSuccessHandler logoutSuccessHandler() {
		RedirectServerLogoutSuccessHandler handler = new RedirectServerLogoutSuccessHandler();
		handler.setLogoutSuccessUrl(URI.create("/"));
		return handler;
	}

	/*
	 * @Bean public SecurityWebFilterChain
	 * springSecurityFilterChain(ServerHttpSecurity http) {
	 * 
	 * return http.csrf(ServerHttpSecurity.CsrfSpec::disable).cors(cors -> {
	 * }).headers(headers ->
	 * headers.cache(ServerHttpSecurity.HeaderSpec.CacheSpec::disable).
	 * contentSecurityPolicy( csp ->
	 * csp.policyDirectives("script-src 'self';object-src 'self';form-action 'self'"
	 * ))) .authorizeExchange(exchanges -> exchanges.pathMatchers("/img/**",
	 * "/noauths/**", "/v3/api-docs/**", "/swagger-ui/**", "/actuator/**",
	 * "/metrics/**").permitAll().anyExchange().authenticated()) .build(); }
	 */
	@Bean
	public SecurityWebFilterChain springSecurityFilterChain(ServerHttpSecurity http) {

	    return http
	        .csrf(ServerHttpSecurity.CsrfSpec::disable)
	        .cors(cors -> cors.configurationSource(corsConfigurationSource()))

	        .headers(headers -> headers
	            .cache(ServerHttpSecurity.HeaderSpec.CacheSpec::disable)
	            .contentSecurityPolicy(csp -> csp.policyDirectives(
	                "script-src 'self' 'unsafe-inline'; object-src 'self';"
	            ))
	        )

	        .authorizeExchange(exchanges -> exchanges

	        	    // Swagger UI
	        	    .pathMatchers(
	        	        "/swagger-ui.html",
	        	        "/swagger-ui/**",
	        	        "/webjars/**"
	        	    ).permitAll()

	        	    // Swagger API DOCS (IMPORTANT FIX)
	        	    .pathMatchers(
	        	        "/v3/api-docs",
	        	        "/v3/api-docs/**",
	        	        "/api/v3/api-docs",
	        	        "/api/v3/api-docs/**"
	        	    ).permitAll()
	        	 // PUBLIC YMane
	        	    .pathMatchers(
	        	        "/ymane/noauths/**",
	        	        "/ymane/**",
	        	        "/ymanevideo/**",
	        	        "/api/noauths/**",
	        	        "/noauths/**"
	        	    ).permitAll()
	        	    // autres publics
	        	    .pathMatchers(
	        	        "/actuator/**",
	        	        "/metrics/**",
	        	        "/img/**"
	        	    ).permitAll()

	        	    .anyExchange().authenticated()
	        	)

	        .build();
	}
	@Bean
	public CorsConfigurationSource corsConfigurationSource() {
		CorsConfiguration configuration = new CorsConfiguration();

		configuration.setAllowedOrigins(Arrays.asList("*"));
		configuration.setAllowedMethods(Arrays.asList("*"));
		configuration.setAllowedHeaders(Arrays.asList("*"));
		configuration.setAllowCredentials(false);

		UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
		source.registerCorsConfiguration("/**", configuration);

		return source;
	}
}