package com.mars.tenantmanager.repository.v2;

import com.mars.tenantmanager.model.v2.UIFieldsDataTypeEntityV2;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import jakarta.transaction.Transactional;

@Repository
@Transactional
public interface UIFieldsDataTypeRepositoryV2 extends JpaRepository<UIFieldsDataTypeEntityV2, String>,
		JpaSpecificationExecutor<UIFieldsDataTypeEntityV2> {

}
