package com.team.dependency_risk_explorer.scan;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class ScanController {

    private final ScanService scanService;

    public ScanController(ScanService scanService) {
        this.scanService = scanService;
    }

    @GetMapping("/scans/{scanId}")
    public ScanResponse.ScanSummary getScan(
            @PathVariable Long scanId
    ) {
        return scanService.getScan(scanId);
    }
}