package com.mars.tenantmanager.repository;

import java.time.ZonedDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.mars.tenantmanager.contract.UserProjectRoleInfo;
import com.mars.tenantmanager.model.UserProjectRoleEntity;

@Repository
public interface UserProjectRoleRepository extends JpaRepository<UserProjectRoleEntity, Long>,
		JpaSpecificationExecutor<UserProjectRoleEntity> {

	@Query("SELECT u FROM UserProjectRoleEntity u, ProjectRoleEntity pr where u.userId = :userId and u.projectRoleId = pr.projectRoleId and (pr.endDate > NOW() OR pr.endDate IS NULL)")
	List<UserProjectRoleEntity> findByUserId(@Param("userId") Long userId);

	@Query(value = "SELECT PROJECT_ROLE_ID FROM USER_PROJECT_ROLE upr, USER u, STAFF s "
			+ " where s.EMAIL = :email and " + " s.STAFF_ID = u.STAFF_ID and " + " u.PROJECT_ID = :projectId and "
			+ " u.USER_ID = upr.USER_ID and " + " upr.IS_DEFAULT = 1 and "
			+ " (upr.END_DATE >= :dateTime or upr.END_DATE IS NULL)", nativeQuery = true)
	Long findProjectRoleIdByEmailAndProjectId(@Param("email") String email, @Param("projectId") Long projectId, ZonedDateTime dateTime);

	List<UserProjectRoleEntity> findUserProjectByUserId(Long userId);

	@Query("SELECT new com.mars.tenantmanager.contract.UserProjectRoleInfo(UPR.userId, UPR.projectRoleId, PR.roleName, UPR.isDefault) "
			+ "from com.mars.tenantmanager.model.UserProjectRoleEntity UPR, com.mars.tenantmanager.model.ProjectRoleEntity PR "
			+ "WHERE  UPR.userId = ?1 AND UPR.projectRoleId = PR.projectRoleId and (UPR.endDate > NOW() OR UPR.endDate IS NULL)")
	List<UserProjectRoleInfo> getUserProjectRoles(Long userId);

	@Query("SELECT p FROM UserProjectRoleEntity p where p.userId=?1 and p.projectRoleId In (SELECT pr.projectRoleId From ProjectRoleEntity pr where pr.projectId=?2)")
	List<UserProjectRoleEntity> getUserProjectRolesById(Long userId, Long projectId);

	@Modifying
	@Query("DELETE FROM UserProjectRoleEntity where userId = ?1")
	void deleteByUserId(Long userId);

}
