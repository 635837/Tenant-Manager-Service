package com.mars.tenantmanager.repository;

import com.mars.tenantmanager.model.GridEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface GridRepository extends JpaRepository<GridEntity, Long>, JpaSpecificationExecutor<GridEntity> {

	@Query("select g from GridEntity g where g.sectionId=?1")
	List<GridEntity> getGridsBySection(Long sectionId);

	@Query("select g from GridEntity g where g.sectionId in (?1)")
	List<GridEntity> findBySectionIdIn(List<Long> sectionIds);

	@Modifying
	@Query("DELETE FROM GridEntity WHERE sectionId=?1")
	void deleteBySectionId(Long sectionId);

}
