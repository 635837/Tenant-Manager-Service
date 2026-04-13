package com.mars.tenantmanager.repository;

import com.mars.tenantmanager.model.ProjectRoleEndpointEntity;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.JpaRepository;

import jakarta.transaction.Transactional;
import java.util.List;
import java.util.Optional;

@Transactional
public interface ProjectRoleEndpointRepository extends JpaRepository<ProjectRoleEndpointEntity, Long>,
		JpaSpecificationExecutor<ProjectRoleEndpointEntity> {

	@Query("select p from ProjectRoleEndpointEntity p where p.projectRoleId = ?1")
	List<ProjectRoleEndpointEntity> getEndpointsByProjectRoleId(Long projectRoleId);

	@Query("select p from ProjectRoleEndpointEntity p where p.projectRoleId = ?1 and p.endpointId = ?2")
	Optional<ProjectRoleEndpointEntity> getEndpointByProjectRoleIdAndEndpointId(Long projectRoleId, Long endpointId);

}
