package com.team.dependency_risk_explorer.scan;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class ScanControllerTest {

    private MockMvc mockMvc;
    private ScanService scanService;

    @BeforeEach
    void setUp() {
        scanService = mock(ScanService.class);

        mockMvc = MockMvcBuilders
                .standaloneSetup(new ScanController(scanService))
                .build();
    }

    @Test
    void returnsCompletedScan() throws Exception {

        var response = new ScanResponse.ScanSummary(
                1L,
                10L,
                ScanStatus.COMPLETE,
                5,
                5,
                0,
                Instant.now(),
                Instant.now(),
                List.of()
        );

        when(scanService.getScan(1L)).thenReturn(response);

        mockMvc.perform(get("/api/scans/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.snapshotId").value(10))
                .andExpect(jsonPath("$.status").value("COMPLETE"))
                .andExpect(jsonPath("$.totalPackages").value(5))
                .andExpect(jsonPath("$.checkedPackages").value(5))
                .andExpect(jsonPath("$.failedPackages").value(0));

        verify(scanService).getScan(1L);
    }

    @Test
    void returnsPartialScan() throws Exception {

        var response = new ScanResponse.ScanSummary(
                2L,
                10L,
                ScanStatus.PARTIAL,
                5,
                3,
                2,
                Instant.now(),
                Instant.now(),
                List.of()
        );

        when(scanService.getScan(2L)).thenReturn(response);

        mockMvc.perform(get("/api/scans/2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("PARTIAL"))
                .andExpect(jsonPath("$.checkedPackages").value(3))
                .andExpect(jsonPath("$.failedPackages").value(2));
    }

    @Test
    void returnsNotFoundForUnknownScan() throws Exception {

        when(scanService.getScan(999L))
                .thenThrow(new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Scan not found"
                ));

        mockMvc.perform(get("/api/scans/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void returnsBadRequestForInvalidScanId() throws Exception {

        mockMvc.perform(get("/api/scans/abc"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(scanService);
    }
}