package com.aas.repository;

import com.aas.model.entity.AlgorithmComparison;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AlgorithmComparisonRepository extends JpaRepository<AlgorithmComparison, Long> {

    List<AlgorithmComparison> findByExperimentId(Long experimentId);

    @Modifying
    @Query("DELETE FROM AlgorithmComparison c WHERE c.experiment.id = :experimentId")
    void deleteByExperimentId(Long experimentId);
}
