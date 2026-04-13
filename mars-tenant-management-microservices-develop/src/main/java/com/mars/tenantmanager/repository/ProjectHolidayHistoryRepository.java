package com.mars.tenantmanager.repository;

import com.mars.tenantmanager.model.HolidayHistoryEntity;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.JpaRepository;

import jakarta.transaction.Transactional;

@Transactional
public interface ProjectHolidayHistoryRepository
		extends JpaRepository<HolidayHistoryEntity, Long>, JpaSpecificationExecutor<HolidayHistoryEntity> {

}
