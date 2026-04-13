package com.mars.tenantmanager.repository.v2;

import com.mars.tenantmanager.model.v2.UserEntityV2;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface UserRepositoryV2
		extends JpaRepository<UserEntityV2, Long>, JpaSpecificationExecutor<UserEntityV2> {

	@Query("SELECT u FROM UserEntityV2 u WHERE u.projectId = ?1")
	List<UserEntityV2> getUsersByProject(Long projectId);

}
