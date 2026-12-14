package com.team.dependency_risk_explorer.scan;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "scans")
public class Scan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "snapshot_id", nullable = false)
    private Long snapshotId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ScanStatus status;

    @Column(nullable = false)
    private int totalPackages;

    @Column(nullable = false)
    private int checkedPackages;

    @Column(nullable = false)
    private int failedPackages;

    @Column(nullable = false)
    private Instant startedAt;

    private Instant completedAt;

    public Scan() {
    }

    public Scan(Long snapshotId) {
        this.snapshotId = snapshotId;
        this.status = ScanStatus.RUNNING;
        this.startedAt = Instant.now();
    }

    public Long getId() {
        return id;
    }

    public Long getSnapshotId() {
        return snapshotId;
    }

    public ScanStatus getStatus() {
        return status;
    }

    public int getTotalPackages() {
        return totalPackages;
    }

    public int getCheckedPackages() {
        return checkedPackages;
    }

    public int getFailedPackages() {
        return failedPackages;
    }

    public Instant getStartedAt() {
        return startedAt;
    }

    public Instant getCompletedAt() {
        return completedAt;
    }

    public void setTotalPackages(int totalPackages) {

        if (totalPackages < 0) {
            throw new IllegalArgumentException(
                    "Total packages cannot be negative"
            );
        }

        this.totalPackages = totalPackages;
    }

    public void finish(int checkedPackages, int failedPackages) {

        if (status != ScanStatus.RUNNING) {
            throw new IllegalStateException(
                    "Scan has already finished"
            );
        }

        if (checkedPackages < 0 || failedPackages < 0 ||
                (long) checkedPackages + failedPackages != totalPackages) {

            throw new IllegalArgumentException(
                    "Invalid scan coverage counts"
            );
        }

        this.checkedPackages = checkedPackages;
        this.failedPackages = failedPackages;

        if (failedPackages == 0) {
            this.status = ScanStatus.COMPLETE;
        } else if (checkedPackages == 0) {
            this.status = ScanStatus.FAILED;
        } else {
            this.status = ScanStatus.PARTIAL;
        }

        this.completedAt = Instant.now();
    }

    public void markFailed(int checkedPackages) {

        if (status != ScanStatus.RUNNING) {
            throw new IllegalStateException(
                    "Scan has already finished"
            );
        }

        if (checkedPackages < 0 || checkedPackages > totalPackages) {
            throw new IllegalArgumentException(
                    "Invalid checked package count"
            );
        }

        this.checkedPackages = checkedPackages;
        this.failedPackages = totalPackages - checkedPackages;
        this.status = ScanStatus.FAILED;
        this.completedAt = Instant.now();
    }
}