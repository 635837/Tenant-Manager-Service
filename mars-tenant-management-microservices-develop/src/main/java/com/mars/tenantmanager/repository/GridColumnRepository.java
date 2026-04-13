package com.mars.tenantmanager.repository;

import com.mars.tenantmanager.model.GridColumnEntity;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

@Transactional
public interface GridColumnRepository
		extends JpaRepository<GridColumnEntity, Long>, JpaSpecificationExecutor<GridColumnEntity> {

	@Query("select gc from GridColumnEntity gc where gc.gridId in (?1)")
	List<GridColumnEntity> findByGridIdIn(List<Long> gridIds);

	@Modifying
	@Query("DELETE FROM GridColumnEntity WHERE gridId = ?1")
	void deleteByGridId(Long gridId);

}
