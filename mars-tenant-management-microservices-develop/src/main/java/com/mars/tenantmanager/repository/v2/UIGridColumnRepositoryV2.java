package com.mars.tenantmanager.repository.v2;

import com.mars.tenantmanager.model.v2.UIGridColumnEntityV2;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import jakarta.transaction.Transactional;
import java.util.List;

@Repository
@Transactional
public interface UIGridColumnRepositoryV2
		extends JpaRepository<UIGridColumnEntityV2, Long>, JpaSpecificationExecutor<UIGridColumnEntityV2> {

	List<UIGridColumnEntityV2> findByGridId(Long gridId);

}
