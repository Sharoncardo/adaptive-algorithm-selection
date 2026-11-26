package com.aas.repository;

import com.aas.model.entity.Experiment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ExperimentRepository extends JpaRepository<Experiment, Long> {

    List<Experiment> findAllByOrderByCreatedAtDesc();

    @Query("SELECT e FROM Experiment e LEFT JOIN FETCH e.comparisons WHERE e.id = :id")
    Optional<Experiment> findByIdWithComparisons(Long id);
}
