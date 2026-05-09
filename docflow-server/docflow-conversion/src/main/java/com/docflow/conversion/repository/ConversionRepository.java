package com.docflow.conversion.repository;

import com.docflow.conversion.model.Conversion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ConversionRepository extends JpaRepository<Conversion, Long> {
    List<Conversion> findByUserIdOrderByCreatedAtDesc(Long userId);
    List<Conversion> findByStatus(Conversion.Status status);
}
