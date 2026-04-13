package com.mars.tenantmanager.repository.v2;

import com.mars.tenantmanager.model.v2.FieldEntityV2;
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
public interface FieldRepositoryV2 extends JpaRepository<FieldEntityV2, Long>, JpaSpecificationExecutor<FieldEntityV2> {

	Optional<FieldEntityV2> findBySectionIdAndKey(Long sectionId, String key);

	List<FieldEntityV2> findBySectionId(Long sectionId);

	@Query(value = "SELECT f from FieldEntityV2 f WHERE f.key = ?3 and f.sectionId in "
			+ "(SELECT s.sectionId FROM SectionEntityV2 s WHERE s.key=?2 and s.pageId IN (SELECT p.pageId FROM PageEntityV2 p WHERE p.key=?1 and p.projectId=?4))")
	Optional<FieldEntityV2> findByKeysAndProjectId(String pageKey, String sectionKey, String fieldKey, Long projectId);

	@Modifying(clearAutomatically = true)
	@Query("DELETE FROM FieldEntityV2 d WHERE d.fieldId =?1")
	void deleteByFieldId(Long fieldId);

}
