package com.team.dependency_risk_explorer.scan;

import com.team.dependency_risk_explorer.graph.PackageCoordinate;
import com.team.dependency_risk_explorer.osv.OsvClient;
import com.team.dependency_risk_explorer.osv.OsvResponse;

import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import java.util.*;

@Service
public class ScanService {

    private final ScanRepository scanRepository;
    private final FindingRepository findingRepository;
    private final OsvClient osvClient;
    private final TransactionTemplate transactionTemplate;

    public ScanService(
            ScanRepository scanRepository,
            FindingRepository findingRepository,
            OsvClient osvClient,
            PlatformTransactionManager transactionManager
    ) {
        this.scanRepository = scanRepository;
        this.findingRepository = findingRepository;
        this.osvClient = osvClient;
        this.transactionTemplate =
                new TransactionTemplate(transactionManager);
    }

    public ScanResponse.ScanSummary runScan(
            Long snapshotId,
            Collection<PackageCoordinate> reachablePackages
    ) {

        Set<PackageCoordinate> packages =
                new LinkedHashSet<>(reachablePackages);

        Scan scan = new Scan(snapshotId);
        scan.setTotalPackages(packages.size());

        Scan savedScan = scanRepository.save(scan);

        int checked = 0;
        int failed = 0;

        List<Finding> findings = new ArrayList<>();

        try {
            for (PackageCoordinate coordinate : packages) {

                OsvClient.LookupResult result =
                        osvClient.query(coordinate);

                Set<String> advisoryIds = new HashSet<>();

                for (OsvResponse.Vulnerability vulnerability
                        : result.vulnerabilities()) {

                    if (!advisoryIds.add(vulnerability.id())) {
                        continue;
                    }

                    List<String> references =
                            vulnerability.references()
                                    .stream()
                                    .map(OsvResponse.Reference::url)
                                    .filter(Objects::nonNull)
                                    .filter(url -> !url.isBlank())
                                    .distinct()
                                    .toList();

                    Finding finding = new Finding(
                            savedScan.getId(),
                            coordinate.ecosystem(),
                            coordinate.name(),
                            coordinate.version(),
                            vulnerability.id(),
                            vulnerability.summary(),
                            references
                    );

                    findings.add(finding);
                }

                if (result.success()) {
                    checked++;
                } else {
                    failed++;
                }
            }

            savedScan.finish(checked, failed);

        } catch (RuntimeException exception) {
            savedScan.markFailed(checked);
        }

        return transactionTemplate.execute(status -> {

            List<Finding> savedFindings =
                    findingRepository.saveAll(findings);

            Scan completedScan =
                    scanRepository.save(savedScan);

            return toResponse(completedScan, savedFindings);
        });
    }

    @Transactional(readOnly = true)
    public ScanResponse.ScanSummary getScan(Long scanId) {

        Scan scan = scanRepository.findById(scanId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Scan not found: " + scanId
                ));

        List<Finding> findings =
                findingRepository.findByScanId(scanId);

        return toResponse(scan, findings);
    }

    private ScanResponse.ScanSummary toResponse(
            Scan scan,
            List<Finding> findings
    ) {

        List<ScanResponse.FindingResponse> responses =
                findings.stream()
                        .map(finding ->
                                new ScanResponse.FindingResponse(
                                        finding.getId(),
                                        new PackageCoordinate(
                                                finding.getEcosystem(),
                                                finding.getPackageName(),
                                                finding.getVersion()
                                        ),
                                        finding.getAdvisoryId(),
                                        finding.getSummary()
                                )
                        )
                        .toList();

        return new ScanResponse.ScanSummary(
                scan.getId(),
                scan.getSnapshotId(),
                scan.getStatus(),
                scan.getTotalPackages(),
                scan.getCheckedPackages(),
                scan.getFailedPackages(),
                scan.getStartedAt(),
                scan.getCompletedAt(),
                responses
        );
    }
}