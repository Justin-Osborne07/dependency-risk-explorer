package com.team.dependency_risk_explorer.scan;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ScanRepository extends JpaRepository<Scan, Long> {

    List<Scan> findBySnapshotIdOrderByStartedAtDesc(Long snapshotId);
}