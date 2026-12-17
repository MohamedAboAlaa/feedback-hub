package com.testingplatform.feedback_hub.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("OpenApiConfig Unit Tests")
class OpenApiConfigTest {

    private final OpenApiConfig config = new OpenApiConfig();

    @Test
    @DisplayName("customOpenAPI should contain expected info")
    void customOpenApiShouldContainExpectedInfo() {
        OpenAPI openAPI = config.customOpenAPI();

        assertThat(openAPI).isNotNull();
        assertThat(openAPI.getInfo()).isNotNull();
        assertThat(openAPI.getInfo().getTitle()).isEqualTo("Feedback Hub API");
        assertThat(openAPI.getInfo().getVersion()).isEqualTo("1.0.0");
        assertThat(openAPI.getInfo().getDescription()).contains("Feedback Hub");
    }

    @Test
    @DisplayName("customOpenAPI should contain contact")
    void customOpenApiShouldContainContact() {
        OpenAPI openAPI = config.customOpenAPI();

        assertThat(openAPI.getInfo().getContact()).isNotNull();
        assertThat(openAPI.getInfo().getContact().getName()).isEqualTo("Mohamed Alaa");
        assertThat(openAPI.getInfo().getContact().getEmail()).isEqualTo("feedbackhubadmin@gmail.com");
    }

    @Test
    @DisplayName("customOpenAPI should define bearerAuth security scheme")
    void customOpenApiShouldDefineBearerAuthScheme() {
        OpenAPI openAPI = config.customOpenAPI();

        assertThat(openAPI.getComponents()).isNotNull();
        SecurityScheme scheme = openAPI.getComponents()
                .getSecuritySchemes()
                .get("bearerAuth");

        assertThat(scheme).isNotNull();
        assertThat(scheme.getType()).isEqualTo(SecurityScheme.Type.HTTP);
        assertThat(scheme.getScheme()).isEqualTo("bearer");
        assertThat(scheme.getBearerFormat()).isEqualTo("JWT");
    }

    @Test
    @DisplayName("customOpenAPI should add global security requirement")
    void customOpenApiShouldAddSecurityRequirement() {
        OpenAPI openAPI = config.customOpenAPI();

        assertThat(openAPI.getSecurity()).isNotEmpty();
        assertThat(openAPI.getSecurity().get(0)).containsKey("bearerAuth");
    }
}