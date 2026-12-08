package com.team.dependency_risk_explorer.osv;

import com.team.dependency_risk_explorer.graph.PackageCoordinate;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.ObjectMapper;

import static org.junit.jupiter.api.Assertions.*;

class OsvQueryTest {

    private final ObjectMapper mapper = new ObjectMapper();

    private final PackageCoordinate coordinate =
            new PackageCoordinate(
                    "Maven",
                    "org.example:library",
                    "1.0.0"
            );

    @Test
    void convertsCoordinateToOsvJson() throws Exception {

        OsvQuery query = OsvQuery.fromCoordinate(coordinate);

        String json = mapper.writeValueAsString(query);

        String expected = """
                {
                    "version": "1.0.0",
                    "package": {
                        "name": "org.example:library",
                        "ecosystem": "Maven"
                    }
                }
                """;

        assertEquals(
                mapper.readTree(expected),
                mapper.readTree(json)
        );
    }

    @Test
    void includesPaginationToken() throws Exception {

        OsvQuery query = OsvQuery
                .fromCoordinate(coordinate)
                .withPageToken("page2");

        String json = mapper.writeValueAsString(query);

        assertEquals(
                "page2",
                mapper.readTree(json)
                        .get("page_token")
                        .asString()
        );
    }
}