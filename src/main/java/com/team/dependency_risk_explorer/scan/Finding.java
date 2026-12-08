package com.team.dependency_risk_explorer.scan;

public class Finding {

    // Unique ID of the finding
    private Long id;

    // ID of the scan that discovered this vulnerability
    private Long scanId;

    // Information about the affected dependency
    private String ecosystem;
    private String packageName;
    private String version;

    // Information about the vulnerability
    private String vulnerabilityId;
    private String summary;

    // Default constructor
    public Finding() {
    }

    // Creates a finding for a discovered vulnerability
    public Finding(Long scanId, String ecosystem,
                   String packageName, String version,
                   String vulnerabilityId, String summary) {

        this.scanId = scanId;
        this.ecosystem = ecosystem;
        this.packageName = packageName;
        this.version = version;
        this.vulnerabilityId = vulnerabilityId;
        this.summary = summary;
    }

    // Getters and setters

}