package com.mars.tenantmanager.repository.v2;

import com.mars.tenantmanager.model.v2.ProjectRoleEntityV2;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;

import jakarta.transaction.Transactional;
import java.util.List;

@Transactional
public interface ProjectRoleRepositoryV2
		extends CrudRepository<ProjectRoleEntityV2, Long>, JpaSpecificationExecutor<ProjectRoleEntityV2> {

	List<ProjectRoleEntityV2> findByProjectId(Long projectId);

	@Query("select projectRoleId from ProjectRoleEntityV2 where projectId=?1  and (endDate > NOW() OR endDate IS NULL)")
	List<Long> getProjectRoleIds(Long roleId);

}
