package com.mars.tenantmanager.repository;

import com.mars.tenantmanager.model.SectionEntity;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SectionRepository
		extends JpaRepository<SectionEntity, Long>, JpaSpecificationExecutor<SectionEntity> {

	@Query("select s from SectionEntity s where s.pageId=?1")
	List<SectionEntity> getSectionsByPage(Long pageId);

	@Query("select s from SectionEntity s where s.pageId in (?1)")
	List<SectionEntity> findByPageIdIn(List<Long> pageIds);

	@Modifying
	@Query("DELETE FROM SectionEntity WHERE pageId =?1")
	void deleteByPageId(Long pageId);

}
