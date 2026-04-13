package com.mars.tenantmanager.repository;

import com.mars.tenantmanager.model.PageEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PageRepository extends JpaRepository<PageEntity, Long>, JpaSpecificationExecutor<PageEntity> {

	@Query("SELECT pg FROM PageEntity pg WHERE pg.projectId=?1")
	List<PageEntity> getPageByProjectId(Long projectId);

	@Query("select p from PageEntity p where p.projectId=?1 and p.key like ?2% ")
	List<PageEntity> getPagesByProjectId(Long projectId, String key);

	@Query("select pageId from PageEntity where projectId=?1")
	List<Long> getPageIds(Long projectId);

	@Modifying
	@Query("DELETE FROM PageEntity WHERE projectId=?1")
	void deleteByProjectId(Long projectId);

}
