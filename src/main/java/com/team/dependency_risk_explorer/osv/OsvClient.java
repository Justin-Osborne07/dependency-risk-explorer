package com.team.dependency_risk_explorer.osv;

import com.team.dependency_risk_explorer.graph.PackageCoordinate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.convert.DurationStyle;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.*;

@Service
public class OsvClient {

    private final RestClient restClient;
    private final String osvUrl;

    @Autowired
    public OsvClient(
            @Value("${osv.base-url:https://api.osv.dev}")
            String baseUrl,

            @Value("${osv.connect-timeout:5s}")
            String connectTimeout,

            @Value("${osv.read-timeout:10s}")
            String readTimeout
    ) {
        SimpleClientHttpRequestFactory factory =
                new SimpleClientHttpRequestFactory();

        factory.setConnectTimeout(
                DurationStyle.detectAndParse(connectTimeout)
        );

        factory.setReadTimeout(
                DurationStyle.detectAndParse(readTimeout)
        );

        this.restClient = RestClient.builder()
                .requestFactory(factory)
                .build();

        this.osvUrl = baseUrl.replaceAll("/+$", "")
                + "/v1/query";
    }

    OsvClient(RestClient restClient) {
        this.restClient = restClient;
        this.osvUrl = "https://api.osv.dev/v1/query";
    }

    public record LookupResult(
            boolean success,
            List<OsvResponse.Vulnerability> vulnerabilities,
            String errorMessage
    ) {
        public LookupResult {
            vulnerabilities = List.copyOf(vulnerabilities);
        }
    }

    public LookupResult query(PackageCoordinate coordinate) {

        Map<String, OsvResponse.Vulnerability> vulnerabilities =
                new LinkedHashMap<>();

        Set<String> visitedTokens = new HashSet<>();

        String pageToken = null;

        try {
            do {
                OsvQuery request = OsvQuery
                        .fromCoordinate(coordinate)
                        .withPageToken(pageToken);

                OsvResponse response = restClient.post()
                        .uri(osvUrl)
                        .contentType(MediaType.APPLICATION_JSON)
                        .body(request)
                        .retrieve()
                        .body(OsvResponse.class);

                if (response == null) {
                    return new LookupResult(
                            false,
                            new ArrayList<>(vulnerabilities.values()),
                            "Empty response from OSV"
                    );
                }

                for (OsvResponse.Vulnerability vuln : response.vulns()) {

                    if (vuln.id() == null || vuln.id().isBlank()) {
                        return new LookupResult(
                                false,
                                new ArrayList<>(vulnerabilities.values()),
                                "OSV returned an invalid advisory ID"
                        );
                    }

                    vulnerabilities.putIfAbsent(
                            vuln.id(),
                            vuln
                    );
                }

                pageToken = response.nextPageToken();

                if (pageToken != null && !pageToken.isBlank()) {

                    if (!visitedTokens.add(pageToken)) {
                        return new LookupResult(
                                false,
                                new ArrayList<>(vulnerabilities.values()),
                                "Repeated OSV pagination token"
                        );
                    }
                }

            } while (pageToken != null && !pageToken.isBlank());

            return new LookupResult(
                    true,
                    new ArrayList<>(vulnerabilities.values()),
                    null
            );

        } catch (RestClientException e) {

            return new LookupResult(
                    false,
                    new ArrayList<>(vulnerabilities.values()),
                    e.getMessage()
            );
        }
    }
}