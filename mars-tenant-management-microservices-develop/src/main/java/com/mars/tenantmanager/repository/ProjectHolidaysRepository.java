package com.mars.tenantmanager.repository;

import com.mars.tenantmanager.model.HolidaysEntity;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.JpaRepository;

import jakarta.transaction.Transactional;
import java.util.List;
import java.util.Optional;

@Transactional
public interface ProjectHolidaysRepository
		extends JpaRepository<HolidaysEntity, Long>, JpaSpecificationExecutor<HolidaysEntity> {

	@Query("SELECT h FROM HolidaysEntity h WHERE  h.holidayYear = ?1 AND h.projectId = ?2")
	List<HolidaysEntity> fetchAllByYear(String year, Long projectId);

	@Query("SELECT h FROM HolidaysEntity h WHERE  h.projectId = ?1")
	List<HolidaysEntity> fetchByProject(Long projectId);

	@Query("SELECT h FROM HolidaysEntity h WHERE  h.projectId = ?1 AND h.holidayName = ?2 AND h.holidayYear = ?3")
	Optional<HolidaysEntity> fetchByProjectIdNameYear(Long projectId, String name, String year);

}
