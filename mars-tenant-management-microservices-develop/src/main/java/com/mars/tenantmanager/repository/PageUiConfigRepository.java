package com.mars.tenantmanager.repository;

import com.mars.tenantmanager.model.uiconfig.PageNewEntity;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PageUiConfigRepository
		extends JpaRepository<PageNewEntity, Long>, JpaSpecificationExecutor<PageNewEntity> {

	@Cacheable(value = "pagesByProjectId", cacheManager = "tenantUnawareCacheManager")
	@Query("SELECT pg FROM PageNewEntity pg WHERE pg.projectId=?1")
	List<PageNewEntity> getPageByProjectId(Long projectId);

}
