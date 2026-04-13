package com.mars.tenantmanager.repository.v2;

import jakarta.transaction.Transactional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import com.mars.tenantmanager.model.v2.ProjectEntityV2;

@Transactional
public interface ProjectRepositoryV2
		extends JpaRepository<ProjectEntityV2, Long>, JpaSpecificationExecutor<ProjectEntityV2> {

}
