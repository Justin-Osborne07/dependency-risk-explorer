package com.team.dependency_risk_explorer.scan;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface FindingRepository extends JpaRepository<Finding, Long> {

    List<Finding> findByScanId(Long scanId);

    Optional<Finding> findByIdAndScanId(Long id, Long scanId);

    long countByScanId(Long scanId);
}