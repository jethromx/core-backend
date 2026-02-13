package com.mx.core.interfaces.versioning;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

/**
 * Tests de integración para el sistema de versionado de API.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class ApiVersioningIntegrationTest {

    @LocalServerPort
    private int port;

    private final RestTemplate restTemplate = new RestTemplate();

    private String getBaseUrl() {
        return "http://localhost:" + port;
    }

    @Test
    void shouldReturnApiVersionsList() {
        ResponseEntity<List> response = restTemplate.getForEntity(
                getBaseUrl() + "/api/versions",
                List.class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody()).isNotEmpty();
    }

    @Test
    void shouldReturnCurrentVersion() {
        ResponseEntity<Map> response = restTemplate.getForEntity(
                getBaseUrl() + "/api/versions/current",
                Map.class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().get("version")).isEqualTo("v1");
        assertThat(response.getBody().get("status")).isEqualTo("current");
    }

    @Test
    void shouldReturnDeprecationPolicy() {
        ResponseEntity<Map> response = restTemplate.getForEntity(
                getBaseUrl() + "/api/versions/policy",
                Map.class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().get("versioningStrategy")).isNotNull();
        assertThat(response.getBody().get("deprecationNotice"))
                .isEqualTo("6 months minimum before removal");
    }

    @Test
    void shouldReturnDeprecationHeadersForDeprecatedEndpoint() {
        ResponseEntity<Map> response = restTemplate.getForEntity(
                getBaseUrl() + "/api/v1/example/123",
                Map.class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getHeaders().get("Deprecation")).isNotNull();
        assertThat(response.getHeaders().getFirst("Deprecation")).isEqualTo("true");
        assertThat(response.getHeaders().get("X-API-Deprecated-Since")).isNotNull();
        assertThat(response.getHeaders().get("X-API-Remove-In")).isNotNull();
        assertThat(response.getHeaders().get("X-API-Replacement")).isNotNull();
    }

    @Test
    void shouldNotReturnDeprecationHeadersForCurrentEndpoint() {
        ResponseEntity<Map> response = restTemplate.getForEntity(
                getBaseUrl() + "/api/v2/example/123",
                Map.class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getHeaders().get("Deprecation")).isNull();
        assertThat(response.getHeaders().get("X-API-Deprecated-Since")).isNull();
    }

    @Test
    void shouldReturn404ForUnsupportedVersion() {
        assertThatThrownBy(() ->
                restTemplate.getForEntity(
                        getBaseUrl() + "/api/v99/example/123",
                        String.class
                )
        ).isInstanceOf(HttpClientErrorException.NotFound.class);
    }

    @Test
    void shouldAccessPreviewVersion() {
        ResponseEntity<Map> response = restTemplate.getForEntity(
                getBaseUrl() + "/api/v3/example/123",
                Map.class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().get("version")).isEqualTo("3");
        assertThat(response.getBody().get("links")).isNotNull();
    }
}
