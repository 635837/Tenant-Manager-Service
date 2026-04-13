package com.mars.tenantmanager.repository;

import com.mars.tenantmanager.model.UserHistory;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserHistoryRepository
		extends JpaRepository<UserHistory, Long>, JpaSpecificationExecutor<UserHistory> {

}
