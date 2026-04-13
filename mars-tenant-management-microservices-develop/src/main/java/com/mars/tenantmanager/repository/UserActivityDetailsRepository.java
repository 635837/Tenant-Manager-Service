package com.mars.tenantmanager.repository;

import com.mars.tenantmanager.model.UserActivityDetailsEntity;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.JpaRepository;

import jakarta.transaction.Transactional;
import java.util.List;

@Transactional
public interface UserActivityDetailsRepository extends JpaRepository<UserActivityDetailsEntity, Long>,
		JpaSpecificationExecutor<UserActivityDetailsEntity> {

	@Query("select UAD from UserActivityDetailsEntity UAD where UAD.userId=?1")
	List<UserActivityDetailsEntity> findUserActivityDetailsEntitiesByUserId(Long userId);

}
