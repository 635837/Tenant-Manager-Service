package com.mars.tenantmanager.repository.v2;

import com.mars.tenantmanager.model.v2.UITemplatesEntityV2;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import jakarta.transaction.Transactional;
import java.util.List;
import java.util.Optional;

@Repository
@Transactional
public interface UITemplatesRepositoryV2
		extends JpaRepository<UITemplatesEntityV2, Long>, JpaSpecificationExecutor<UITemplatesEntityV2> {

	List<UITemplatesEntityV2> findByPageId(Long pageId);

	@Query("SELECT t FROM UITemplatesEntityV2 t INNER JOIN com.mars.tenantmanager.model.PageEntity p ON "
			+ "t.pageId = p.pageId where t.key = ?3 AND p.projectId = ?1 AND p.key = ?2")
	Optional<UITemplatesEntityV2> fetchByKeys(Long projectId, String pageKey, String templateKey);

}
