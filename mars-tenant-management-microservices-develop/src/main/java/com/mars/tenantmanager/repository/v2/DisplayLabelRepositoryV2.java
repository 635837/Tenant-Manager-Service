package com.mars.tenantmanager.repository.v2;

import com.mars.tenantmanager.model.v2.DisplayLabelEntityV2;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

@Transactional
public interface DisplayLabelRepositoryV2
		extends JpaRepository<DisplayLabelEntityV2, Long>, JpaSpecificationExecutor<DisplayLabelEntityV2> {

	Optional<DisplayLabelEntityV2> findBySectionIdAndLanguageCode(Long sectionId, String languageCode);

	Optional<DisplayLabelEntityV2> findByFieldIdAndLanguageCode(Long fieldId, String languageCode);

	List<DisplayLabelEntityV2> findBySectionId(Long sectionId);

	List<DisplayLabelEntityV2> findByFieldId(Long fieldId);

	@Modifying(clearAutomatically = true)
	@Query("DELETE FROM DisplayLabelEntityV2 WHERE fieldId =?1")
	void deleteDisplayLabelForField(Long fieldId);

	@Modifying(clearAutomatically = true)
	@Query("DELETE FROM DisplayLabelEntityV2 WHERE sectionId =?1")
	void deleteDisplayLabelForSection(Long sectionId);

}
