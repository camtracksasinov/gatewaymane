package pl.piomin.services.gateway.controller;

import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@CrossOrigin
public class FallbackController {

	@GetMapping("/ymaneFallBack")
	public String orderServiceFallback() {
		return "Ymane Service is down!";
	}

}
