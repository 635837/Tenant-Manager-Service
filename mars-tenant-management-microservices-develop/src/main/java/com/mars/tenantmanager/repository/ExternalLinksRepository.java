package com.mars.tenantmanager.repository;

import com.maximus.mars.link.management.model.ExternalLinksEntity;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ExternalLinksRepository
		extends JpaRepository<ExternalLinksEntity, Long>, JpaSpecificationExecutor<ExternalLinksEntity> {

	@Query("SELECT el FROM ExternalLinksEntity el WHERE el.externalId =?1 and el.externalRefType=?2 and el.internalId=?3 and  el.internalRefType=?4")
	Optional<ExternalLinksEntity> findExternalLink(Long externalRefId, String externalRefType, Long internalRefId,
												  String internalRefType);

}
