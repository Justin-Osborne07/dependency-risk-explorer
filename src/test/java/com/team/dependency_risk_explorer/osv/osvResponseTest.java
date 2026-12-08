package com.team.dependency_risk_explorer.osv;

import org.junit.jupiter.api.Test;
import tools.jackson.databind.ObjectMapper;

import static org.junit.jupiter.api.Assertions.*;

class OsvResponseTest {

    private final ObjectMapper mapper = new ObjectMapper();

    @Test
    void convertsOsvJsonToResponse() throws Exception {

        String json = """
                {
                    "vulns": [
                        {
                            "id": "GHSA-example",
                            "summary": "A security vulnerability",
                            "references": [
                                {
                                    "type": "ADVISORY",
                                    "url": "https://example.com/advisory"
                                }
                            ]
                        }
                    ],
                    "next_page_token": "page2"
                }
                """;

        OsvResponse response =
                mapper.readValue(json, OsvResponse.class);

        assertEquals(1, response.vulns().size());

        OsvResponse.Vulnerability vulnerability =
                response.vulns().get(0);

        assertEquals("GHSA-example", vulnerability.id());

        assertEquals(
                "A security vulnerability",
                vulnerability.summary()
        );

        assertEquals(
                "https://example.com/advisory",
                vulnerability.references().get(0).url()
        );

        assertEquals("page2", response.nextPageToken());
    }

    @Test
    void handlesEmptyResponse() throws Exception {

        OsvResponse response =
                mapper.readValue("{}", OsvResponse.class);

        assertTrue(response.vulns().isEmpty());
        assertNull(response.nextPageToken());
    }

    @Test
    void handlesMissingOptionalFields() throws Exception {

        String json = """
                {
                    "vulns": [
                        {"id": "GHSA-example"}
                    ]
                }
                """;

        OsvResponse response =
                mapper.readValue(json, OsvResponse.class);

        assertEquals(1, response.vulns().size());

        assertTrue(
                response.vulns().get(0).references().isEmpty()
        );

        assertNull(response.vulns().get(0).summary());
    }
}