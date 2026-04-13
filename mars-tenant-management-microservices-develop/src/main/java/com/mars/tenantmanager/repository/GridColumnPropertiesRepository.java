package com.mars.tenantmanager.repository;

import com.mars.tenantmanager.model.GridColumnPropertiesEntity;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

@Transactional
public interface GridColumnPropertiesRepository
		extends JpaRepository<GridColumnPropertiesEntity, Long>, JpaSpecificationExecutor<GridColumnPropertiesEntity> {

	@Modifying
	@Query("DELETE FROM GridColumnPropertiesEntity WHERE gridColumnId = ?1 ")
	void deleteByGridColumnId(Long gridColumnId);

}
