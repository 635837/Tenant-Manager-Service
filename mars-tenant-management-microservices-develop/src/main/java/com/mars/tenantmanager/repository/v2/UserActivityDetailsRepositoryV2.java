package com.mars.tenantmanager.repository.v2;

import com.mars.tenantmanager.contract.CPUserReport;
import com.mars.tenantmanager.model.v2.UserActivityDetailsEntityV2;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.ZonedDateTime;
import java.util.List;

public interface UserActivityDetailsRepositoryV2 extends JpaRepository<UserActivityDetailsEntityV2, Long>,
        JpaSpecificationExecutor<UserActivityDetailsEntityV2> {

	@Query("SELECT new com.mars.tenantmanager.contract.CPUserReport( UAD.activityId, UAD.actionId, UAD.userId, UAD.sessionTime, "
	        + "UAD.sessionTime, "
	        + "DAY(UAD.sessionTime), MONTH(UAD.sessionTime), S.firstName, S.lastName, S.email) "
	        + "FROM UserActivityDetailsEntityV2 UAD, StaffEntityV2 S  where UAD.projectId = ?1 AND UAD.userId = ?2 "
	        + "AND UAD.actionId IS NOT NULL AND UAD.sessionTime IS NOT NULL "
	        + "AND UAD.staffId = S.staffId AND UAD.sessionTime >= ?3 AND UAD.sessionTime <= ?4 order by UAD.activityId asc ")
	List<CPUserReport> getActiveUserReport(Long projectId, Long userId, ZonedDateTime startDate, ZonedDateTime endDate);

}
