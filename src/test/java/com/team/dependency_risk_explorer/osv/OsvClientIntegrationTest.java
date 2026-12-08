package com.team.dependency_risk_explorer.osv;

import com.team.dependency_risk_explorer.graph.PackageCoordinate;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;

import static org.junit.jupiter.api.Assertions.*;

class OsvClientIntegrationTest {

    @Test
    @EnabledIfSystemProperty(
            named = "osv.live",
            matches = "true"
    )
    void queriesRealOsvApi() {

        OsvClient client = new OsvClient(
                "https://api.osv.dev",
                "5s",
                "10s"
        );

        PackageCoordinate coordinate =
                new PackageCoordinate(
                        "Maven",
                        "org.apache.logging.log4j:log4j-core",
                        "2.14.1"
                );

        OsvClient.LookupResult result =
                client.query(coordinate);

        assertTrue(
                result.success(),
                result.errorMessage()
        );

        assertFalse(result.vulnerabilities().isEmpty());

        for (OsvResponse.Vulnerability vuln
                : result.vulnerabilities()) {

            System.out.println(
                    vuln.id() + ": " + vuln.summary()
            );
        }
    }
}