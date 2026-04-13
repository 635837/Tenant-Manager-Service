package com.mars.tenantmanager.repository.v2;

import com.mars.tenantmanager.model.v2.ProjectRolePermissionEntityV2;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ProjectRolePermissionRepositoryV2 extends CrudRepository<ProjectRolePermissionEntityV2, Long>,
		JpaSpecificationExecutor<ProjectRolePermissionEntityV2> {

	@Query("select permissionGroupId from ProjectRolePermissionEntityV2 where projectRoleId=?1 ")
	Long getPermissionIdByProjectRoleId(Long roleId);

}
