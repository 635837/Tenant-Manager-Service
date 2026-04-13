package com.mars.tenantmanager.repository.v2;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import com.mars.tenantmanager.model.v2.ApigeeErrorLog;

public interface ApigeeErrorLogRepository
		extends JpaRepository<ApigeeErrorLog, Long>, JpaSpecificationExecutor<ApigeeErrorLog> {
}
