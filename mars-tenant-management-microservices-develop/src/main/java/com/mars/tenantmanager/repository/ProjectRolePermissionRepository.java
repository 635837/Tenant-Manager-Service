package com.mars.tenantmanager.repository;

import com.mars.tenantmanager.model.ProjectRolePermissionEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProjectRolePermissionRepository extends JpaRepository<ProjectRolePermissionEntity, Long>,
		JpaSpecificationExecutor<ProjectRolePermissionEntity> {

	List<ProjectRolePermissionEntity> findByProjectRoleId(Long projectRoleId);

	@Query("SELECT projectRoleId FROM ProjectRolePermissionEntity WHERE permissionGroupId=?1 ")
	Long getProjectRoleId(Long permissionId);

	@Query("select permissionGroupId from ProjectRolePermissionEntity where projectRoleId=?1 ")
	Long getPermissionIdByProjectRoleId(Long roleId);

	@Query("SELECT permissionGroupId FROM ProjectRolePermissionEntity WHERE projectRoleId=?1 ")
	Long getPermissionGroupId(Long projectRoleId);

	@Query("select p from ProjectRolePermissionEntity p where p.projectRoleId=?1 ")
	Optional<ProjectRolePermissionEntity> getPermGroupByRoleId(Long projectRoleId);

}
