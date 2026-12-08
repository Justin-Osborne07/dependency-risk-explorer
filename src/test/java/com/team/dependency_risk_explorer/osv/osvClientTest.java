package com.team.dependency_risk_explorer.osv;

import com.team.dependency_risk_explorer.graph.PackageCoordinate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import java.net.SocketTimeoutException;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.*;
import static org.springframework.test.web.client.response.MockRestResponseCreators.*;

class OsvClientTest {

    private MockRestServiceServer server;
    private OsvClient client;

    private static final String URL =
            "https://api.osv.dev/v1/query";

    private static final PackageCoordinate COORDINATE =
            new PackageCoordinate(
                    "Maven",
                    "example:library",
                    "1.0"
            );

    @BeforeEach
    void setUp() {

        RestClient.Builder builder = RestClient.builder();

        server = MockRestServiceServer
                .bindTo(builder)
                .build();

        client = new OsvClient(builder.build());
    }

    @Test
    void returnsVulnerabilities() {

        server.expect(requestTo(URL))
                .andExpect(method(HttpMethod.POST))
                .andExpect(content().json("""
                        {
                            "version": "1.0",
                            "package": {
                                "name": "example:library",
                                "ecosystem": "Maven"
                            }
                        }
                        """))
                .andRespond(withSuccess("""
                        {
                            "vulns": [
                                {
                                    "id": "GHSA-test",
                                    "summary": "Test vulnerability"
                                }
                            ]
                        }
                        """, MediaType.APPLICATION_JSON));

        OsvClient.LookupResult result = client.query(COORDINATE);

        assertTrue(result.success());
        assertEquals(1, result.vulnerabilities().size());
        assertEquals(
                "GHSA-test",
                result.vulnerabilities().get(0).id()
        );

        server.verify();
    }

    @Test
    void returnsNoVulnerabilities() {

        server.expect(requestTo(URL))
                .andRespond(withSuccess(
                        "{}",
                        MediaType.APPLICATION_JSON
                ));

        OsvClient.LookupResult result = client.query(COORDINATE);

        assertTrue(result.success());
        assertTrue(result.vulnerabilities().isEmpty());

        server.verify();
    }

    @Test
    void handlesPagination() {

        server.expect(requestTo(URL))
                .andRespond(withSuccess("""
                        {
                            "vulns": [
                                {"id": "GHSA-first"}
                            ],
                            "next_page_token": "page2"
                        }
                        """, MediaType.APPLICATION_JSON));

        server.expect(requestTo(URL))
                .andExpect(content().json("""
                        {
                            "page_token": "page2"
                        }
                        """))
                .andRespond(withSuccess("""
                        {
                            "vulns": [
                                {"id": "GHSA-second"}
                            ]
                        }
                        """, MediaType.APPLICATION_JSON));

        OsvClient.LookupResult result = client.query(COORDINATE);

        assertTrue(result.success());
        assertEquals(2, result.vulnerabilities().size());

        server.verify();
    }

    @Test
    void removesDuplicateVulnerabilities() {

        server.expect(requestTo(URL))
                .andRespond(withSuccess("""
                        {
                            "vulns": [
                                {"id": "GHSA-test"},
                                {"id": "GHSA-test"}
                            ]
                        }
                        """, MediaType.APPLICATION_JSON));

        OsvClient.LookupResult result = client.query(COORDINATE);

        assertTrue(result.success());
        assertEquals(1, result.vulnerabilities().size());

        server.verify();
    }

    @Test
    void handlesServerError() {

        server.expect(requestTo(URL))
                .andRespond(withServerError());

        OsvClient.LookupResult result = client.query(COORDINATE);

        assertFalse(result.success());
        assertNotNull(result.errorMessage());

        server.verify();
    }

    @Test
    void handlesRateLimitError() {

        server.expect(requestTo(URL))
                .andRespond(withStatus(
                        HttpStatus.TOO_MANY_REQUESTS
                ));

        OsvClient.LookupResult result = client.query(COORDINATE);

        assertFalse(result.success());
        assertNotNull(result.errorMessage());

        server.verify();
    }

    @Test
    void handlesBadRequest() {

        server.expect(requestTo(URL))
                .andRespond(withBadRequest());

        OsvClient.LookupResult result = client.query(COORDINATE);

        assertFalse(result.success());
        assertNotNull(result.errorMessage());

        server.verify();
    }

    @Test
    void handlesTimeout() {

        server.expect(requestTo(URL))
                .andRespond(withException(
                        new SocketTimeoutException("Read timed out")
                ));

        OsvClient.LookupResult result = client.query(COORDINATE);

        assertFalse(result.success());
        assertNotNull(result.errorMessage());

        server.verify();
    }

    @Test
    void handlesMalformedResponse() {

        server.expect(requestTo(URL))
                .andRespond(withSuccess(
                        "{invalid json",
                        MediaType.APPLICATION_JSON
                ));

        OsvClient.LookupResult result = client.query(COORDINATE);

        assertFalse(result.success());
        assertNotNull(result.errorMessage());

        server.verify();
    }

    @Test
    void handlesRepeatedPaginationToken() {

        String response = """
                {
                    "next_page_token": "page2"
                }
                """;

        server.expect(requestTo(URL))
                .andRespond(withSuccess(
                        response,
                        MediaType.APPLICATION_JSON
                ));

        server.expect(requestTo(URL))
                .andRespond(withSuccess(
                        response,
                        MediaType.APPLICATION_JSON
                ));

        OsvClient.LookupResult result = client.query(COORDINATE);

        assertFalse(result.success());

        server.verify();
    }

    @Test
    void preservesFindingsWhenLaterPageFails() {

        server.expect(requestTo(URL))
                .andRespond(withSuccess("""
                        {
                            "vulns": [
                                {"id": "GHSA-first"}
                            ],
                            "next_page_token": "page2"
                        }
                        """, MediaType.APPLICATION_JSON));

        server.expect(requestTo(URL))
                .andRespond(withServerError());

        OsvClient.LookupResult result = client.query(COORDINATE);

        assertFalse(result.success());
        assertEquals(1, result.vulnerabilities().size());
        assertNotNull(result.errorMessage());

        server.verify();
    }
}