package com.mars.tenantmanager.repository.v2;

import com.mars.tenantmanager.model.v2.GridEntityV2;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface GridRepositoryV2 extends JpaRepository<GridEntityV2, Long>, JpaSpecificationExecutor<GridEntityV2> {

	Optional<GridEntityV2> findBySectionIdAndKey(Long sectionId, String key);

	List<GridEntityV2> findBySectionId(Long sectionId);

	@Query(value = "SELECT g from GridEntityV2 g WHERE g.key = ?3 and g.sectionId in "
			+ "(SELECT s.sectionId FROM SectionEntityV2 s WHERE s.key=?2 and s.pageId in (SELECT p.pageId FROM PageEntityV2 p WHERE p.key=?1 and p.projectId=?4))")
	Optional<GridEntityV2> findByKeysAndProjectId(String pageKey, String sectionKey, String gridKey, Long projectId);

	@Modifying(clearAutomatically = true)
	@Query("DELETE FROM GridEntityV2 where gridId=?1")
	void deleteByGridId(Long gridId);

}
