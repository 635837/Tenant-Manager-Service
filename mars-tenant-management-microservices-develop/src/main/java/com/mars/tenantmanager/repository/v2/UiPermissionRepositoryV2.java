package com.mars.tenantmanager.repository.v2;

import com.mars.tenantmanager.model.v2.UiPermissionsEntityV2;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface UiPermissionRepositoryV2
		extends JpaRepository<UiPermissionsEntityV2, Long>, JpaSpecificationExecutor<UiPermissionsEntityV2> {

	@Query("select uiPermissionsEntityV2 from UiPermissionsEntityV2 uiPermissionsEntityV2 where uiPermissionsEntityV2.permissionGroupId in ( select pg.permissionGroupId from PermissionGroupEntityV2 pg, ProjectRoleEntityV2  pr, ProjectRolePermissionEntityV2  prp where pr.projectRoleId = prp.projectRoleId and prp.permissionGroupId = pg.permissionGroupId and pr.projectRoleId = ?1)and uiPermissionsEntityV2.objectId = ?2 and uiPermissionsEntityV2.objectType = ?3")
	List<UiPermissionsEntityV2> listPermissionsByProjectRoleIdAndObjectIdAndObjectType(Long projectRoleId,
			Long objectId, String objectType);

	@Query("select uiPermissionsEntityV2 from UiPermissionsEntityV2 uiPermissionsEntityV2 where uiPermissionsEntityV2.permissionGroupId in ( select pg.permissionGroupId from PermissionGroupEntityV2 pg, ProjectRoleEntityV2  pr, ProjectRolePermissionEntityV2  prp where pr.projectRoleId = prp.projectRoleId and prp.permissionGroupId = pg.permissionGroupId and pr.projectRoleId = ?1)")
	List<UiPermissionsEntityV2> listPermissionsByProjectRoleId(Long projectRoleId);

	@Query(" select uiPermissionsEntityV2 from UiPermissionsEntityV2 uiPermissionsEntityV2 "
			+ "where uiPermissionsEntityV2.permissionGroupId = ?1 and uiPermissionsEntityV2.objectId = ?2 "
			+ "and uiPermissionsEntityV2.objectType = ?3 ")
	List<UiPermissionsEntityV2> listPermissionsByObjectTypeAndId(Long permissionGroupId, Long objectId,
			String objectType);

	@Query(" select uiPermissionsEntityV2 from UiPermissionsEntityV2 uiPermissionsEntityV2 "
			+ "where uiPermissionsEntityV2.objectId = ?1 " + "and uiPermissionsEntityV2.objectType = ?2 ")
	List<UiPermissionsEntityV2> findPermissionsByObjectTypeAndId(Long objectId, String objectType);

	List<UiPermissionsEntityV2> findByPermissionGroupId(Long permissionGroupId);

	@Modifying(clearAutomatically = true)
	@Query("DELETE FROM UiPermissionsEntityV2  WHERE objectId = ?1 and objectType = ?2")
	void deleteByObjectIdAndType(Long objectId, String objectType);

}
