package com.mars.tenantmanager.repository.v2;

import com.mars.tenantmanager.model.v2.GridColumnEntityV2;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

@Transactional
public interface GridColumnRepositoryV2
		extends JpaRepository<GridColumnEntityV2, Long>, JpaSpecificationExecutor<GridColumnEntityV2> {

	Optional<GridColumnEntityV2> findByGridIdAndUniqueKey(Long gridId, String uniqueKey);

	List<GridColumnEntityV2> findByGridId(Long gridId);

	@Query(value = "SELECT g from GridColumnEntityV2 g WHERE g.uniqueKey = ?4 and g.gridId in "
			+ "(SELECT r.gridId FROM GridEntityV2 r WHERE r.key=?3 and r.sectionId in "
			+ "(SELECT s.sectionId FROM SectionEntityV2 s WHERE s.key=?2 and s.pageId in (SELECT p.pageId FROM PageEntityV2 p WHERE p.key=?1 and p.projectId=?5)))")
	Optional<GridColumnEntityV2> findColumnByKeysAndProjectId(String pageKey, String sectionKey, String gridKey, String columnKey,
			Long projectId);

	@Modifying(clearAutomatically = true)
	@Query("DELETE FROM GridColumnEntityV2 where gridColumnId=?1")
	void deleteByColumnId(Long gridColumnId);

}
