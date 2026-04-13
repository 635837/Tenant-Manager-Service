package com.mars.tenantmanager.repository;

import com.mars.tenantmanager.model.ProjectRoleAPIAccessEntity;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ProjectRoleAPIAccessRepository extends JpaRepository<ProjectRoleAPIAccessEntity, Long>,
		JpaSpecificationExecutor<ProjectRoleAPIAccessEntity> {

	@Query("SELECT p FROM ProjectRoleAPIAccessEntity p where p.projectRoleId = :projectRoleId and p.endpointId = :endpointId")
	Optional<ProjectRoleAPIAccessEntity> findByProjectRoleIdAndEndpointId(@Param("projectRoleId") Long projectRoleId,
																		  @Param("endpointId") Long endpointId);

	@Query("SELECT p FROM ProjectRoleAPIAccessEntity p where p.projectRoleId = :projectRoleId and p.endpoint = :endpoint and p.endpointType = :endpointType and p.microserviceName = :microserviceName")
	Optional<ProjectRoleAPIAccessEntity> findByRoleIdAndEndpointDetails(@Param("projectRoleId") Long projectRoleId,
			@Param("endpoint") String endpoint, @Param("endpointType") String endpointType,
			@Param("microserviceName") String microserviceName);

}
