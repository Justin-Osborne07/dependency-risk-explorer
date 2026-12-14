package com.team.dependency_risk_explorer.scan;

import com.team.dependency_risk_explorer.graph.PackageCoordinate;
import com.team.dependency_risk_explorer.osv.OsvClient;
import com.team.dependency_risk_explorer.osv.OsvResponse;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.SimpleTransactionStatus;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ScanServiceTest {

    private ScanRepository scanRepository;
    private FindingRepository findingRepository;
    private OsvClient osvClient;
    private ScanService scanService;

    private final PackageCoordinate package1 =
            new PackageCoordinate("Maven", "org.example:library", "1.0.0");

    private final PackageCoordinate package2 =
            new PackageCoordinate("Maven", "org.example:library", "2.0.0");

    @BeforeEach
    void setUp() {

        scanRepository = mock(ScanRepository.class);
        findingRepository = mock(FindingRepository.class);
        osvClient = mock(OsvClient.class);

        PlatformTransactionManager transactionManager =
                mock(PlatformTransactionManager.class);

        when(transactionManager.getTransaction(any()))
                .thenReturn(new SimpleTransactionStatus());

        when(scanRepository.save(any(Scan.class)))
                .thenAnswer(invocation -> {
                    Scan scan = invocation.getArgument(0);
                    ReflectionTestUtils.setField(scan, "id", 1L);
                    return scan;
                });

        when(findingRepository.saveAll(anyList()))
                .thenAnswer(invocation -> invocation.getArgument(0));

        scanService = new ScanService(
                scanRepository,
                findingRepository,
                osvClient,
                transactionManager
        );
    }

    @Test
    void completesScanWithVulnerability() {

        OsvResponse.Vulnerability vulnerability =
                new OsvResponse.Vulnerability(
                        "GHSA-example",
                        "Example vulnerability",
                        List.of()
                );

        when(osvClient.query(package1))
                .thenReturn(new OsvClient.LookupResult(
                        true, List.of(vulnerability), null
                ));

        var result = scanService.runScan(10L, List.of(package1));

        assertEquals(ScanStatus.COMPLETE, result.status());
        assertEquals(1, result.totalPackages());
        assertEquals(1, result.checkedPackages());
        assertEquals(0, result.failedPackages());
        assertEquals(1, result.findings().size());
        assertEquals("GHSA-example",
                result.findings().getFirst().advisoryId());
    }

    @Test
    void avoidsDuplicatePackageQueries() {

        when(osvClient.query(package1))
                .thenReturn(new OsvClient.LookupResult(
                        true, List.of(), null
                ));

        var result = scanService.runScan(
                10L, List.of(package1, package1)
        );

        assertEquals(1, result.totalPackages());

        verify(osvClient, times(1)).query(package1);
    }

    @Test
    void treatsDifferentVersionsSeparately() {

        when(osvClient.query(any(PackageCoordinate.class)))
                .thenReturn(new OsvClient.LookupResult(
                        true, List.of(), null
                ));

        var result = scanService.runScan(
                10L, List.of(package1, package2)
        );

        assertEquals(2, result.totalPackages());
        assertEquals(2, result.checkedPackages());

        verify(osvClient).query(package1);
        verify(osvClient).query(package2);
    }

    @Test
    void completesScanWithNoFindings() {

        when(osvClient.query(package1))
                .thenReturn(new OsvClient.LookupResult(
                        true, List.of(), null
                ));

        var result = scanService.runScan(10L, List.of(package1));

        assertEquals(ScanStatus.COMPLETE, result.status());
        assertTrue(result.findings().isEmpty());
    }

    @Test
    void marksPartialScanWhenOneLookupFails() {

        when(osvClient.query(package1))
                .thenReturn(new OsvClient.LookupResult(
                        true, List.of(), null
                ));

        when(osvClient.query(package2))
                .thenReturn(new OsvClient.LookupResult(
                        false, List.of(), "OSV unavailable"
                ));

        var result = scanService.runScan(
                10L, List.of(package1, package2)
        );

        assertEquals(ScanStatus.PARTIAL, result.status());
        assertEquals(2, result.totalPackages());
        assertEquals(1, result.checkedPackages());
        assertEquals(1, result.failedPackages());
    }

    @Test
    void marksFailedScanWhenAllLookupsFail() {

        when(osvClient.query(package1))
                .thenReturn(new OsvClient.LookupResult(
                        false, List.of(), "OSV unavailable"
                ));

        var result = scanService.runScan(10L, List.of(package1));

        assertEquals(ScanStatus.FAILED, result.status());
        assertEquals(0, result.checkedPackages());
        assertEquals(1, result.failedPackages());
    }

    @Test
    void preservesSnapshotId() {

        when(osvClient.query(package1))
                .thenReturn(new OsvClient.LookupResult(
                        true, List.of(), null
                ));

        var result = scanService.runScan(25L, List.of(package1));

        assertEquals(25L, result.snapshotId());
    }
}