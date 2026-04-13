package com.mars.tenantmanager.repository.v2;

import com.mars.tenantmanager.model.v2.SectionEntityV2;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@Transactional
public interface SectionRepositoryV2
		extends JpaRepository<SectionEntityV2, Long>, JpaSpecificationExecutor<SectionEntityV2> {

	Optional<SectionEntityV2> findByPageIdAndKey(Long pageId, String key);

	List<SectionEntityV2> findByPageId(Long pageId);

	@Query("select s from SectionEntityV2 s where s.pageId=?1")
	List<SectionEntityV2> findSectionsByPageId(Long pageId);

	@Query("SELECT s FROM SectionEntityV2 s where s.key = ?2 and s.pageId in (SELECT p.pageId FROM PageEntityV2 p where p.key=?1 and p.projectId=?3)")
	Optional<SectionEntityV2> findByKeysAndProjectId(String pageKey, String sectionKey, Long projectId);

	@Modifying(clearAutomatically = true)
	@Query("DELETE FROM SectionEntityV2 where sectionId=?1")
	void deleteBySectionId(Long sectionId);

}
