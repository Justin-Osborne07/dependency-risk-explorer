package com.team.dependency_risk_explorer.scan;

import com.team.dependency_risk_explorer.graph.PackageCoordinate;
import java.time.Instant;
import java.util.List;

public class ScanResponse {

    public record ScanSummary(
            Long id,
            Long snapshotId,
            ScanStatus status,
            int totalPackages,
            int checkedPackages,
            int failedPackages,
            Instant startedAt,
            Instant completedAt,
            List<FindingResponse> findings
    ) {}

    public record FindingResponse(
            Long id,
            PackageCoordinate packageCoordinate,
            String advisoryId,
            String summary
    ) {}

    public record FindingDetailResponse(
            Long id,
            PackageCoordinate packageCoordinate,
            String advisoryId,
            String summary,
            List<String> references,
            List<PackageCoordinate> dependencyPath
    ) {}
}