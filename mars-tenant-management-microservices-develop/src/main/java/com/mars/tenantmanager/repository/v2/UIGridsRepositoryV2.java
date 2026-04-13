package com.mars.tenantmanager.repository.v2;

import com.mars.tenantmanager.model.v2.UIGridEntityV2;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import jakarta.transaction.Transactional;

import java.util.Optional;

@Repository
@Transactional
public interface UIGridsRepositoryV2
		extends JpaRepository<UIGridEntityV2, Long>, JpaSpecificationExecutor<UIGridEntityV2> {

	Optional<UIGridEntityV2> findByTemplateId(Long templateId);

	@Query("SELECT gridId FROM UIGridEntityV2 where templateId = ?1")
	Long getGridId(Long templateId);

}
