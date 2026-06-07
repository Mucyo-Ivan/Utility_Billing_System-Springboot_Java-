package com.example.project.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

// Configures the Swagger/OpenAPI docs and the 'Authorize' (JWT) button.
@Configuration
public class SwaggerConfig {

	@Bean
	public OpenAPI openAPI() {
		final String schemeName = "bearerAuth";
		return new OpenAPI()
				.info(new Info()
						.title("WASAC/REG Utility Billing System")
						.description("Secure, automated backend for WASAC (water) and REG (electricity): manages "
								+ "customers, meters, readings, postpaid/prepaid billing, payments and notifications.")
						.version("1.0")
						.contact(new Contact().name("WASAC/REG Engineering").email("billing@wasac.rw")))
				.addSecurityItem(new SecurityRequirement().addList(schemeName))
				.components(new Components().addSecuritySchemes(schemeName,
						new SecurityScheme()
								.name(schemeName)
								.type(SecurityScheme.Type.HTTP)
								.scheme("bearer")
								.bearerFormat("JWT")));
	}
}
