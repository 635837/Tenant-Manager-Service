package com.mars.tenantmanager.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.mars.tenantmanager.model.TeamEntity;

@Repository
public interface TeamRepository
		extends JpaRepository<TeamEntity, Long>, JpaSpecificationExecutor<TeamEntity> {

	@Query("SELECT t FROM TeamEntity t WHERE t.businessUnitId=?1")
	List<TeamEntity> fetchByBusinessUnitId(Long businessUnitId);

	@Query("select t.teamName from TeamEntity t where t.projectId=?1 and (t.effectiveEndDate > now() or t.effectiveEndDate is null)")
	List<String> getActiveTeamNames(Long projectId);

	@Query("select t from TeamEntity t where t.businessUnitId in (?1) and (t.effectiveStartDate <= ?2 and (t.effectiveEndDate >= ?2 or t.effectiveEndDate is null))")
	List<TeamEntity> fetchActiveTeamNames(List<Long> businessUnitId, LocalDate dateTime);

	@Query("select t from TeamEntity t where t.businessUnitId=?2 and t.teamName=?1")
	Optional<TeamEntity> fetchTeamByNameAndBusinessUnit(String teamName, Long businessUnitId);
}
