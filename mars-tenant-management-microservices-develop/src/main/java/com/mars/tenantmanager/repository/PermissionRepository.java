package com.mars.tenantmanager.repository;

import com.mars.tenantmanager.model.PermissionGroupEntity;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.List;

@Transactional
public interface PermissionRepository
		extends JpaRepository<PermissionGroupEntity, Long>, JpaSpecificationExecutor<PermissionGroupEntity> {

	@Query("select permissionGroupDescription from PermissionGroupEntity WHERE permissionGroupName=?1 and permissionGroupId=?2")
	String getPermissionDesc(String permissionName, Long permissionId);

	@Query("select pg from PermissionGroupEntity pg where pg.permissionGroupId in (select permissionGroupId from ProjectRolePermissionEntity where "
			+ "projectRoleId in (select projectRoleId from ProjectRoleEntity where projectId=?1)) and pg.permissionGroupName = ?2")
	List<PermissionGroupEntity> findByPermissionNameAndProjectId(Long projectId, String permissionName);

	@Query("select pg from PermissionGroupEntity pg where pg.permissionGroupId in (select permissionGroupId from ProjectRolePermissionEntity where "
			+ "projectRoleId in (select projectRoleId from ProjectRoleEntity where projectId=?1 and (endDate > ?2 OR endDate IS NULL)))")
	List<PermissionGroupEntity> findPermissionGroupByProjectId(Long projectId, LocalDate dateTime);

	@Query("select pg from PermissionGroupEntity pg where pg.permissionGroupId in (select permissionGroupId from ProjectRolePermissionEntity where "
			+ "projectRoleId in (select projectRoleId from ProjectRoleEntity where projectId=?1))")
	List<PermissionGroupEntity> findByProjectId(Long projectId);

	@Query("select pg from PermissionGroupEntity pg where pg.permissionGroupId in (select permissionGroupId from ProjectRolePermissionEntity where "
			+ "projectRoleId in (select projectRoleId from ProjectRoleEntity where projectId=?1)) and pg.permissionGroupName like ?2% order by pg.permissionGroupName")
	List<PermissionGroupEntity> getPermissionGroup(Long projectId, String permissionName);

	@Query("select permissionGroupDescription from PermissionGroupEntity where permissionGroupName=?2 and  permissionGroupId in (select permissionGroupId from ProjectRolePermissionEntity where "
			+ "projectRoleId in (select projectRoleId from ProjectRoleEntity where projectId=?1))")
	List<String> getPermissionDescByPermName(Long projectId, String permissionName);

	@Query("select p from PermissionGroupEntity p where p.permissionGroupId in (?1)")
	Page<PermissionGroupEntity> findByPermissionId(List<Long> permIdList, Pageable pageable);

	@Query("select p from PermissionGroupEntity p where p.permissionGroupId in (select permissionGroupId from ProjectRolePermissionEntity where projectRoleId =?1)")
	List<PermissionGroupEntity> getPermissionsByProjectRoleId(Long projectRoleId);

	@Query("SELECT p FROM PermissionGroupEntity p WHERE p.permissionGroupId in (SELECT permissionGroupId FROM ProjectRolePermissionEntity "
			+ "WHERE projectRoleId IN (SELECT projectRoleId FROM ProjectRoleEntity WHERE projectId IN (select projectId FROM ProjectRoleEntity WHERE projectRoleId =?1)))")
	List<PermissionGroupEntity> getPermissionGroup(Long projectRoleId);

	@Query("SELECT permissionGroupName FROM PermissionGroupEntity WHERE permissionGroupId in (SELECT permissionGroupId FROM ProjectRolePermissionEntity "
			+ "WHERE projectRoleId IN (SELECT projectRoleId FROM ProjectRoleEntity WHERE projectId IN "
			+ "(select projectId FROM ProjectRoleEntity WHERE projectRoleId =?1))) and permissionGroupId =?2")
	String getPermissionGroupName(Long projectRoleId, Long permissionGroupId);

}
