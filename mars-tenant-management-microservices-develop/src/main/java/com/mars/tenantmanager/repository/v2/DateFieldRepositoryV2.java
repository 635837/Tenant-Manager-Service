package com.mars.tenantmanager.repository.v2;

import com.mars.tenantmanager.model.v2.DateFieldEntityV2;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

@Transactional
public interface DateFieldRepositoryV2
		extends JpaRepository<DateFieldEntityV2, Long>, JpaSpecificationExecutor<DateFieldEntityV2> {

	Optional<DateFieldEntityV2> findByFieldId(Long fieldId);

	@Modifying(clearAutomatically = true)
	@Query("DELETE FROM DateFieldEntityV2 d WHERE d.fieldId =?1")
	void deleteByFieldId(Long fieldId);

}
