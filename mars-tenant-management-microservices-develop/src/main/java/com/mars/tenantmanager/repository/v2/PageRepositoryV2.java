package com.mars.tenantmanager.repository.v2;

import com.mars.tenantmanager.model.v2.PageEntityV2;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Repository
@Transactional
public interface PageRepositoryV2
		extends JpaRepository<PageEntityV2, Long>, JpaSpecificationExecutor<PageEntityV2> {

	Optional<PageEntityV2> findByProjectIdAndKey(Long projectId, String key);

	List<PageEntityV2> findByProjectId(Long projectId);

	@Query(value = "SELECT p FROM PageEntityV2 p where p.key=?1 AND p.projectId=?2")
	Optional<PageEntityV2> findByKeysAndProjectId(String pageKey, Long projectId);

	@Modifying(clearAutomatically = true)
	@Query("DELETE FROM PageEntityV2 where pageId=?1")
	void deleteByPageId(Long pageId);

}
