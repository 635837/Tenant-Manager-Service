package com.mars.tenantmanager.repository;

import com.mars.tenantmanager.model.DateFieldEntity;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

@Transactional
public interface DateFieldRepository
		extends JpaRepository<DateFieldEntity, Long>, JpaSpecificationExecutor<DateFieldEntity> {

	@Modifying
	@Query("DELETE FROM DateFieldEntity WHERE fieldId =?1")
	void deleteByFieldId(Long fieldId);

}
