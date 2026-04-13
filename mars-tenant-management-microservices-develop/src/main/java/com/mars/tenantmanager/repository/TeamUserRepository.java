package com.mars.tenantmanager.repository;

import java.util.List;

import com.mars.tenantmanager.contract.TeamUserDetails;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.mars.tenantmanager.contract.TeamRequest;
import com.mars.tenantmanager.model.TeamUserEntity;

@Repository
public interface TeamUserRepository
        extends JpaRepository<TeamUserEntity, Long>, JpaSpecificationExecutor<TeamUserEntity> {

	@Query("SELECT t FROM TeamUserEntity t WHERE t.teamId=?1")
	List<TeamUserEntity> fetchByTeamId(Long teamId);

	List<TeamUserEntity> findByUserId(Long userId);

	@Query(value = "SELECT new com.mars.tenantmanager.contract.TeamRequest(t.teamId, t.teamName) FROM TeamEntity t, TeamUserEntity tu WHERE (tu.effectiveEndDate is null or tu.effectiveEndDate > now()) and t.teamId = tu.teamId and tu.userId = ?1")
	List<TeamRequest> getTeamIdAndNames(Long userId);

	@Query("SELECT new com.mars.tenantmanager.contract.TeamUserDetails(s.firstName, s.lastName, u.userId, tu.teamId, t.teamName, s.email, s.staffId) "
			+ " FROM StaffEntity s, UserEntity u, TeamEntity t, TeamUserEntity tu "
			+ " WHERE tu.teamId = t.teamId and tu.userId = u.userId and u.staffId = s.staffId "
			+ " and tu.userId != ?1 and (tu.effectiveEndDate is null or tu.effectiveEndDate > now())"
			+ " and t.teamId in ( SELECT tu.teamId from TeamUserEntity tu where tu.userId = ?1 and tu.supervisorFlag = true and (tu.effectiveEndDate is null or tu.effectiveEndDate > now()))")
	List<TeamUserDetails> findAllReportingTeamMemberDetails(Long userId);

}
