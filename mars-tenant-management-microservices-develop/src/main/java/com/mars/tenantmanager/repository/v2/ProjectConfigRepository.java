package com.mars.tenantmanager.repository.v2;

import com.mars.tenantmanager.model.v2.ProjectConfigEntity;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ProjectConfigRepository
		extends JpaRepository<ProjectConfigEntity, Long>, JpaSpecificationExecutor<ProjectConfigEntity> {

	Optional<ProjectConfigEntity> findByProjectIdAndRoleId(Long projectId, Long roleId);

}
