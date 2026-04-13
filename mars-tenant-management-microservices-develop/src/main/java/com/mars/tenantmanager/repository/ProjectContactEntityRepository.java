package com.mars.tenantmanager.repository;

import com.mars.tenantmanager.model.ProjectContactEntity;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ProjectContactEntityRepository
		extends JpaRepository<ProjectContactEntity, Long>, JpaSpecificationExecutor<ProjectContactEntity> {

	@Query("SELECT P FROM ProjectContactEntity P WHERE P.projectId = ?1 AND P.contactEmail=?2")
	Optional<ProjectContactEntity> findByProjectIdAndEmail(Long projectId, String email);

	List<ProjectContactEntity> findProjectContactEntitiesByProjectId(Long projectId);

	@Query("SELECT P FROM ProjectContactEntity P WHERE P.contactEmail = ?1 AND P.projectContactId=?2")
	Optional<ProjectContactEntity> findProjectContactEntitiesByEmailAndContactId(String contactEmail, Long projectContactId);

	@Query("SELECT p.contactEmail FROM ProjectContactEntity p WHERE p.projectContactId=?1")
	String findEmailByProjectContactId(Long projectContactId);

}
