package com.mars.tenantmanager.repository.v2;

import com.mars.tenantmanager.model.v2.UIFieldEntityV2;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import jakarta.transaction.Transactional;
import java.util.List;

@Repository
@Transactional
public interface UIFieldsRepositoryV2
		extends JpaRepository<UIFieldEntityV2, Long>, JpaSpecificationExecutor<UIFieldEntityV2> {

	List<UIFieldEntityV2> findByTemplateId(Long templateId);

}
