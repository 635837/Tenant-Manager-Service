package com.mars.tenantmanager.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.mars.tenantmanager.contract.ProjectList;
import com.mars.tenantmanager.contract.UserInfo;
import com.mars.tenantmanager.model.ProjectEntity;

import jakarta.transaction.Transactional;

@Transactional
public interface ProjectRepository
		extends JpaRepository<ProjectEntity, Long>, JpaSpecificationExecutor<ProjectEntity> {

	List<ProjectEntity> findByProjectNameAndProgramNameAndState(@Param("projectName") String projectName,
			@Param("programName") String programName, @Param("state") String state);

	@Query("SELECT DISTINCT(p.projectName) FROM ProjectEntity p WHERE p.projectName LIKE ?1%")
	List<String> findProjectNamesLikeName(String projectName);

	@Query("SELECT DISTINCT(p.programName) FROM ProjectEntity p WHERE p.programName LIKE ?1%")
	List<String> findByProgramName(String programName);

	@Query("SELECT DISTINCT(p.state) FROM ProjectEntity p WHERE p.state LIKE ?1%")
	List<String> findByState(String state);

	@Query("SELECT DISTINCT(p.stateAgencyName) FROM ProjectEntity p WHERE p.stateAgencyName LIKE ?1%")
	List<String> findByStateAgencyName(String stateAgencyName);

	Optional<ProjectEntity> findByProjectId(Long projectId);

	Optional<ProjectEntity> findByProjectName(String name);

	@Query("select P.projectName FROM ProjectEntity P, UserEntity U WHERE U.userId=?1 AND P.projectId = U.projectId")
	String fetchByUserId(Long userId);

	@Query("SELECT new com.mars.tenantmanager.contract.ProjectList(P.projectName, P.projectId) "
			+ "FROM StaffEntity S, UserEntity U , ProjectEntity P, ProjectStatusEntity PS "
			+ "WHERE S.staffId=U.staffId AND S.email= ?1 AND U.projectId = P.projectId AND U.applicationType='ConnectionPoint'"
			+ "AND PS.projectId = P.projectId AND PS.provisioningStatus='Active' "
			+ "AND (PS.effectiveEndDate >=NOW() OR PS.effectiveEndDate is NULL)")
	List<ProjectList> getProjects(String email);

	@Query("SELECT new com.mars.tenantmanager.contract.UserInfo(P.projectId, S.staffId, U.userId, S.firstName, P.projectName,S.lastName) "
			+ "from com.mars.tenantmanager.model.ProjectEntity P "
			+ "JOIN com.mars.tenantmanager.model.UserEntity U ON  P.projectId = U.projectId "
			+ "JOIN com.mars.tenantmanager.model.StaffEntity S ON S.staffId = U.staffId "
			+ "WHERE P.projectName =?1 AND S.firstName = ?2 AND U.applicationType='ConnectionPoint'")
	List<UserInfo> getProjectUserInfo(String projectName, String firstName);

	@Query("select projectName from ProjectEntity where projectId = ?1")
	String getProjectName(Long projectId);

	@Query("SELECT new com.mars.tenantmanager.contract.ProjectList(P.projectName, P.projectId) FROM ProjectEntity P")
	List<ProjectList> fetchProjects();

	@Query("SELECT P.projectId FROM ProjectEntity P WHERE P.projectName = ?1 ")
	Long fetchIdByProjectName(String projectName);

	@Query("SELECT P.projectId FROM ProjectEntity P WHERE P.projectName = ?1 ")
	List<Long> fetchProjectIdByProjectName(String projectName);

}
