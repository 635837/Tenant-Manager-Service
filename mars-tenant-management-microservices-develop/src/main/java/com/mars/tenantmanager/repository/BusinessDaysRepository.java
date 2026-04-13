package com.mars.tenantmanager.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.mars.tenantmanager.model.BusinessDaysEntity;

@Repository
public interface BusinessDaysRepository
		extends JpaRepository<BusinessDaysEntity, Long>, JpaSpecificationExecutor<BusinessDaysEntity> {

	@Query("select b from BusinessDaysEntity b where b.projectId = ?1")
	List<BusinessDaysEntity> findByProjectId(Long projectId);

	@Query("select b from BusinessDaysEntity b where b.projectId = ?1 and b.businessDayName=?2")
	Optional<BusinessDaysEntity> findByProjectIdAndName(Long projectId, String name);

}
