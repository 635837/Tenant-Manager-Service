package com.mars.tenantmanager.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import com.mars.tenantmanager.model.BusinessDaysHistoryEntity;

@Repository
public interface BusinessDaysHistoryRepository extends JpaRepository<BusinessDaysHistoryEntity, Long>,
		JpaSpecificationExecutor<BusinessDaysHistoryEntity> {

}
