package com.mars.tenantmanager.repository;

import com.mars.tenantmanager.model.ProjectStatusEntity;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.JpaRepository;

import jakarta.transaction.Transactional;

import java.util.Optional;

@Transactional
public interface ProjectStatusRepository
		extends JpaRepository<ProjectStatusEntity, Long>, JpaSpecificationExecutor<ProjectStatusEntity> {

	@Query("select P from ProjectStatusEntity P where P.projectId=?1")
	Optional<ProjectStatusEntity> getByProjectId(Long projectId);

}
