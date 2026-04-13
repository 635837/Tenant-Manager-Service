package com.mars.tenantmanager.repository;

import com.mars.tenantmanager.model.ProjectRoleEntity;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Transactional
public interface ProjectRoleRepository
		extends JpaRepository<ProjectRoleEntity, Long>, JpaSpecificationExecutor<ProjectRoleEntity> {

	@Query("SELECT p FROM ProjectRoleEntity p where p.projectId = :projectId and (p.endDate >= cast(current_timestamp() as date) OR p.endDate IS NULL) order by p.startDate DESC")
	List<ProjectRoleEntity> findByProjectIds(@Param("projectId") Long projectId);

	@Query("SELECT p FROM ProjectRoleEntity p where p.projectId = ?1 and p.roleName =?2")
	Optional<ProjectRoleEntity> findRoleByProjectId(Long projectId, String roleName);

	@Query("SELECT DISTINCT(r.roleName) FROM ProjectRoleEntity r WHERE r.roleName LIKE ?1% and r.projectId=?2")
	List<String> findRoleNameByProjectId(String roleName, Long projectId);

	@Query("SELECT DISTINCT(r.roleName) FROM ProjectRoleEntity r WHERE r.projectId=?1")
	List<String> getRoleNamesByProjectId(Long projectId);

	@Query("SELECT DISTINCT(r.roleDesc) FROM ProjectRoleEntity r WHERE r.roleDesc LIKE ?1% and r.projectId=?2")
	List<String> findRoleDescByProjectId(String roleDesc, Long projectId);

	@Query("SELECT pr FROM ProjectRoleEntity pr where pr.projectId =?1 and (pr.endDate > ?3 OR pr.endDate IS NULL)"
			+ " and pr.roleName NOT IN(SELECT roleName FROM ProjectRoleEntity WHERE projectRoleId in (SELECT projectRoleId FROM UserProjectRoleEntity WHERE userId=?2))order by pr.roleName")
	List<ProjectRoleEntity> getAllRolesByUserId(Long projectId, Long userId, LocalDate dateTime);

	@Query("select roleDesc from ProjectRoleEntity where roleName=?2 and projectId=?1 and projectRoleId=?3")
	String getRoleDescription(Long projectId, String roleName, Long projectRoleId);

	@Query("select pr from ProjectRoleEntity pr where pr.projectId =?1 and (pr.endDate > ?2 OR pr.endDate IS NULL)")
	List<ProjectRoleEntity> findByProjectId(Long projectId, LocalDate dateTime);

	@Query("select pr FROM ProjectRoleEntity pr WHERE pr.projectId =?1 and pr.roleName =?2 and (pr.endDate > ?3 OR pr.endDate IS NULL)")
	Optional<ProjectRoleEntity> findActiveRoleByProjectIdAndRoleName(Long projectId, String roleName, LocalDate dateTime);

	@Query("select roleName from ProjectRoleEntity where projectRoleId=?1")
	String getRoleName(Long projectRoleId);

	@Query("select projectRoleId from ProjectRoleEntity where roleName=?1 and projectId=?2 and roleDesc=?3 ")
	Long getProjectRoleId(String roleName, Long projectId, String roleDesc);

	Optional<ProjectRoleEntity> findByProjectRoleId(Long projectRoleId);

	@Query("select pr from ProjectRoleEntity pr where pr.projectId=?1 and (pr.endDate > ?2 OR pr.endDate IS NULL) order by pr.roleName")
	List<ProjectRoleEntity> getAllRoles(Long projectId, LocalDate dateTime);

	@Query("select pr FROM ProjectRoleEntity pr WHERE pr.projectRoleId IN (SELECT ur.projectRoleId FROM UserProjectRoleEntity ur WHERE ur.userId=?1 and (ur.endDate >?2 OR ur.endDate IS NULL))")
	List<ProjectRoleEntity> getUserRolesByUserId(Long userId, LocalDate dateTime);

	@Query("select p from ProjectRoleEntity p where p.projectRoleId IN (SELECT pr.projectRoleId FROM ProjectRolePermissionEntity pr WHERE pr.permissionGroupId=?1)")
	Optional<ProjectRoleEntity> getProjectRoles(Long permissionGroupId);

	@Query("select p.projectId from ProjectRoleEntity p where p.projectRoleId = ?1")
	Long getProjectIdByProjectRoleId(Long projectRoleId);

	@Query("select p from ProjectRoleEntity p where p.endDate > ?1 OR p.endDate IS NULL order by p.projectId, p.roleName")
	List<ProjectRoleEntity> getAllProjectRoles(LocalDate dateTime);

}
