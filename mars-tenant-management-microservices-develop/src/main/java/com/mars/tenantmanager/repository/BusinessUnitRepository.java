package com.mars.tenantmanager.repository;

import com.mars.tenantmanager.contract.TeamCombinedVO;
import com.mars.tenantmanager.model.BusinessUnitEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface BusinessUnitRepository
		extends JpaRepository<BusinessUnitEntity, Long>, JpaSpecificationExecutor<BusinessUnitEntity> {

	@Query("SELECT b FROM BusinessUnitEntity b WHERE b.projectId=?1")
	List<BusinessUnitEntity> fetchByProject(Long projectId);

	@Query("SELECT b FROM BusinessUnitEntity b WHERE b.projectId=?1 AND b.businessUnitName=?2")
	Optional<BusinessUnitEntity> fetchByProjectAndName(Long projectId, String name);

	@Query("SELECT new com.mars.tenantmanager.contract.TeamCombinedVO(t.teamId, t.businessUnitId, t.projectId, t.teamName, t.description,"
			+ "t.effectiveStartDate, t.effectiveEndDate, t.createdOn, t.createdBy, t.updatedOn,"
			+ "t.updatedBy, b.businessUnitName) FROM BusinessUnitEntity b, TeamEntity t WHERE t.projectId=?1 AND t.projectId=b.projectId AND t.businessUnitId=b.businessUnitId")
	List<TeamCombinedVO> fetchByProjectId(Long projectId);

	@Query("SELECT new com.mars.tenantmanager.contract.TeamCombinedVO(t.teamId, t.businessUnitId, t.projectId, t.teamName, t.description,"
			+ "t.effectiveStartDate, t.effectiveEndDate, t.createdOn, t.createdBy, t.updatedOn,"
			+ "t.updatedBy, b.businessUnitName) FROM BusinessUnitEntity b, TeamEntity t WHERE t.projectId=?1 AND t.businessUnitId=?2 AND t.projectId=b.projectId AND t.businessUnitId=b.businessUnitId")
	List<TeamCombinedVO> fetchByBusinessUnitAndProjectId(Long projectId, Long businessUnitId);

	@Query("SELECT b FROM BusinessUnitEntity b WHERE b.projectId=?1 AND ((b.effectiveEndDate >=?2 and b.effectiveStartDate <= ?2) OR (b.effectiveEndDate is null AND b.effectiveStartDate <= ?2))")
	List<BusinessUnitEntity> getBusinessUnitByProjectId(Long projectId, LocalDate dateTime);

	@Query("select b.businessUnitName from BusinessUnitEntity b where b.projectId=?1 and (b.effectiveEndDate is null or b.effectiveEndDate > now())")
	List<String> getActiveBusinessNames(Long projectId);

	@Query(value = "select * from BUSINESS_UNIT b where b.BUSINESS_UNIT_ID in "
			+ "(select distinct(internal_id) from EXTERNAL_LINKS where EXTERNAL_REF_ID in (?1) and (EFFECTIVE_END_DATE is null or DATE(EFFECTIVE_END_DATE) > ?2)) "
			+ "and (EFFECTIVE_START_DATE <= ?2 and (b.EFFECTIVE_END_DATE is null or b.EFFECTIVE_END_DATE >= ?2))", nativeQuery = true)
	List<BusinessUnitEntity> fetchActiveBusinessNames(List<Long> taskTypeIds, ZonedDateTime dateTime);

	@Query("select bu from BusinessUnitEntity bu where bu.businessUnitId "
			+ "in (select t.businessUnitId from TeamEntity t where t.teamId "
			+ "in (select tu.teamId from TeamUserEntity tu where tu.userId = ?1 AND (tu.effectiveEndDate is null or tu.effectiveEndDate > now()) ))")
	List<BusinessUnitEntity> getUnitsByUserId(Long userId);

	List<BusinessUnitEntity> findByManagerId(Long userId);

}
