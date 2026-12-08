package com.team.dependency_risk_explorer.osv;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record OsvResponse(
        List<Vulnerability> vulns,

        @JsonProperty("next_page_token")
        String nextPageToken
) {

    public OsvResponse {
        vulns = vulns == null
                ? List.of()
                : List.copyOf(vulns);
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Vulnerability(
            String id,
            String summary,
            List<Reference> references
    ) {
        public Vulnerability {
            references = references == null
                    ? List.of()
                    : List.copyOf(references);
        }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Reference(
            String type,
            String url
    ) {}
}