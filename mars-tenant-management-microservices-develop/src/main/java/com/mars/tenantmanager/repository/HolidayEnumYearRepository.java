package com.mars.tenantmanager.repository;

import com.mars.tenantmanager.model.EnumYearEntity;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.JpaRepository;

import jakarta.transaction.Transactional;

import java.util.Optional;

@Transactional
public interface HolidayEnumYearRepository
		extends JpaRepository<EnumYearEntity, String>, JpaSpecificationExecutor<EnumYearEntity> {

	@Query("SELECT h FROM EnumYearEntity h WHERE  h.value = ?1")
	Optional<EnumYearEntity> findByYear(String year);

}
