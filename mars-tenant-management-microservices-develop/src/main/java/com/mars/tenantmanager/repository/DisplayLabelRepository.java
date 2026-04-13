package com.mars.tenantmanager.repository;

import com.mars.tenantmanager.model.DisplayLabelEntity;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

@Transactional
public interface DisplayLabelRepository
		extends JpaRepository<DisplayLabelEntity, Long>, JpaSpecificationExecutor<DisplayLabelEntity> {

	@Modifying
	@Query("DELETE FROM DisplayLabelEntity WHERE sectionId =?1")
	void deleteBySectionId(Long sectionId);

	@Modifying
	@Query("DELETE FROM DisplayLabelEntity WHERE fieldId =?1")
	void deleteByFieldId(Long fieldId);

}
