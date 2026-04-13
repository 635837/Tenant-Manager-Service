package com.mars.tenantmanager.repository.v2;

import com.mars.tenantmanager.model.v2.GridColumnPropertiesEntityV2;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

@Transactional
public interface GridColumnPropertiesRepositoryV2 extends JpaRepository<GridColumnPropertiesEntityV2, Long>,
		JpaSpecificationExecutor<GridColumnPropertiesEntityV2> {

	Optional<GridColumnPropertiesEntityV2> findByGridColumnIdAndValue(Long columnId, String value);

	List<GridColumnPropertiesEntityV2> findByGridColumnId(Long columnId);

	@Modifying(clearAutomatically = true)
	@Query("DELETE FROM GridColumnPropertiesEntityV2 g WHERE g.gridColumnId =?1")
	void deleteByGridColumnId(Long gridColumnId);

}
