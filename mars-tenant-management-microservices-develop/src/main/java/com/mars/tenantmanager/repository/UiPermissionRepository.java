package com.mars.tenantmanager.repository;

import com.mars.tenantmanager.model.UiPermissionsEntity;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface UiPermissionRepository
		extends JpaRepository<UiPermissionsEntity, Long>, JpaSpecificationExecutor<UiPermissionsEntity> {

	@Override
	@CacheEvict(cacheNames = { "pagesByProjectId" }, allEntries = true, cacheManager = "tenantUnawareCacheManager")
	<S extends UiPermissionsEntity> S save(S entity);

	@Query("select u from UiPermissionsEntity u where u.objectType =?1 and u.objectId =?2 ")
	List<UiPermissionsEntity> getUiPermissionByObjectByTypeAndId(String objectType, Long objectId);

	@Query("select permissionGroupId from UiPermissionsEntity where objectId =?1 and uiPermissionId =?2 ")
	Long getPermissionGroupId(Long objectId, Long uiPermissionId);

	List<UiPermissionsEntity> findByPermissionGroupId(Long permissionGroupId);

	@Modifying
	@Query("DELETE FROM UiPermissionsEntity  where objectId =?1 ")
	void deleteUiPermissionsByObjectId(Long objectId);

}
