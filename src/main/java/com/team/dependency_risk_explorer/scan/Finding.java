package com.team.dependency_risk_explorer.scan;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(
        name = "findings",
        uniqueConstraints = @UniqueConstraint(
                columnNames = {
                        "scan_id",
                        "ecosystem",
                        "package_name",
                        "version",
                        "advisory_id"
                }
        )
)
public class Finding {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "scan_id", nullable = false)
    private Long scanId;

    @Column(nullable = false)
    private String ecosystem;

    @Column(name = "package_name", nullable = false)
    private String packageName;

    @Column(nullable = false)
    private String version;

    @Column(name = "advisory_id", nullable = false)
    private String advisoryId;

    @Column(columnDefinition = "TEXT")
    private String summary;

    @ElementCollection
    @CollectionTable(
            name = "finding_references",
            joinColumns = @JoinColumn(name = "finding_id")
    )
    @Column(name = "reference_url", columnDefinition = "TEXT")
    private List<String> references = new ArrayList<>();

    public Finding() {
    }

    public Finding(Long scanId, String ecosystem,
                   String packageName, String version,
                   String advisoryId, String summary,
                   List<String> references) {

        this.scanId = scanId;
        this.ecosystem = ecosystem;
        this.packageName = packageName;
        this.version = version;
        this.advisoryId = advisoryId;
        this.summary = summary;
        this.references = references == null
                ? new ArrayList<>()
                : new ArrayList<>(references);
    }

    public Long getId() {
        return id;
    }

    public Long getScanId() {
        return scanId;
    }

    public String getEcosystem() {
        return ecosystem;
    }

    public String getPackageName() {
        return packageName;
    }

    public String getVersion() {
        return version;
    }

    public String getAdvisoryId() {
        return advisoryId;
    }

    public String getSummary() {
        return summary;
    }

    public List<String> getReferences() {
        return new ArrayList<>(references);
    }
}