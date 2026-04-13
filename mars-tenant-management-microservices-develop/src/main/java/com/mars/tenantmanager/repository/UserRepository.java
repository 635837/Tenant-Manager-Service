package com.mars.tenantmanager.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import com.mars.tenantmanager.contract.UserDetails;
import com.mars.tenantmanager.contract.UserInfo;
import com.mars.tenantmanager.contract.UserStaffCombinedVO;
import com.mars.tenantmanager.model.UserEntity;

import jakarta.transaction.Transactional;

@Transactional
public interface UserRepository
		extends JpaRepository<UserEntity, Long>, JpaSpecificationExecutor<UserEntity> {

	@Modifying(clearAutomatically = true)
	@Query(value = "UPDATE USER SET USER_STATUS='INACTIVE' WHERE USER_STATUS = 'ACTIVE' AND END_DATE <= CURDATE() + INTERVAL 1 DAY;", nativeQuery = true)
	int inactivate();

	@Query("SELECT userId FROM UserEntity WHERE staffId=?1 and projectId=?2 and applicationType=?3")
	Long getUserId(Long staffId, Long projectId, String applicationType);

	@Query("SELECT new com.mars.tenantmanager.contract.UserDetails(s.firstName, s.lastName, u.userId, u.projectId,u.accountType, s.maxId)"
			+ " FROM StaffEntity s, UserEntity u WHERE u.projectId=?1 AND  u.userStatus=?2 AND u.staffId=s.staffId")
	List<UserDetails> getUsersByProjectId(Long projectId, String status);

	@Query("SELECT new com.mars.tenantmanager.contract.UserDetails(s.firstName, s.lastName, u.userId, u.projectId,u.accountType, s.maxId)"
			+ " FROM StaffEntity s, UserEntity u WHERE u.projectId=?1 AND u.staffId=s.staffId")
	List<UserDetails> getAllUsersByProjectId(Long projectId);

	@Query("SELECT new com.mars.tenantmanager.contract.UserDetails(s.firstName, s.lastName, u.userId, u.projectId,u.accountType, s.maxId)"
			+ " FROM StaffEntity s, UserEntity u WHERE u.applicationType='Tenant Manager' AND u.staffId=s.staffId")
	List<UserDetails> getAllTMUsers();

	@Query("SELECT U FROM UserEntity U WHERE U.staffId=?1 and U.applicationType=?2")
	Optional<UserEntity> getUserByStaffAndAppTYpe(Long staffId, String applicationType);

	@Query("SELECT U FROM UserEntity U WHERE U.staffId=?1 and U.projectId=?2 and U.applicationType=?3")
	Optional<UserEntity> findByStaffIdAndProjectIdAndApplicationType(Long staffId, Long projectId, String applicationType);

	@Query("SELECT new com.mars.tenantmanager.contract.UserStaffCombinedVO(u.staffId,u.userId, u.projectId,u.accountType, u.userStatus,"
			+ "s.firstName, s.lastName, s.middleName, s.email, s.maxId)"
			+ " FROM StaffEntity s, UserEntity u WHERE u.userId=?1 AND  u.projectId=?2 AND u.staffId=s.staffId")
	UserStaffCombinedVO fetchUserAndStaffByIds(Long userId, Long projectId);

	@Query("SELECT U FROM UserEntity U WHERE U.projectId=?2 AND U.userId IN (SELECT UPR.userId FROM UserProjectRoleEntity UPR WHERE UPR.projectRoleId=?1 )")
	List<UserEntity> getUsersByActiveProjectRoles(Long projectRoleId, Long projectId);

	@Query("select projectId from UserEntity where userId = ?1")
	Long getProjectId(Long userId);

	@Query("select U from UserEntity U where U.staffId = ?1 AND U.applicationType=?2")
	Optional<UserEntity> getTenantManagerUser(Long staffId, String applicationType);

	@Query("SELECT new com.mars.tenantmanager.contract.UserStaffCombinedVO(u.staffId,u.userId, u.projectId,u.accountType, u.userStatus,"
			+ "s.firstName, s.lastName, s.middleName, s.email, s.maxId)"
			+ " FROM StaffEntity s, UserEntity u WHERE u.userId=?1 AND  u.applicationType=?2 AND u.staffId=s.staffId")
	Optional<UserStaffCombinedVO> fetchUserAndStaffByApplicationType(Long userId, String applicationType);

	@Query("SELECT new com.mars.tenantmanager.contract.UserInfo(P.projectId, S.staffId, U.userId, S.firstName, P.projectName,S.lastName) "
			+ "from com.mars.tenantmanager.model.UserEntity U "
			+ "Inner Join com.mars.tenantmanager.model.StaffEntity S ON  S.staffId = U.staffId "
			+ "Inner Join com.mars.tenantmanager.model.ProjectEntity P ON P.projectId = U.projectId "
			+ "WHERE U.accountType =?1 and P.projectName=?2 and S.firstName=?3")
	Optional<UserInfo> getUserInfo(String accountType, String projectName, String firstName);

	@Query("SELECT new com.mars.tenantmanager.contract.UserInfo(P.projectId, S.staffId, U.userId, S.firstName, P.projectName,S.lastName) "
			+ "from com.mars.tenantmanager.model.UserEntity U "
			+ "Inner Join com.mars.tenantmanager.model.StaffEntity S ON  S.staffId = U.staffId "
			+ "Inner Join com.mars.tenantmanager.model.ProjectEntity P ON P.projectId = U.projectId"
			+ " WHERE U.userId =?1")
	Optional<UserInfo> getUserInfoByUserId(Long userId);

	@Query("SELECT new com.mars.tenantmanager.contract.UserInfo(U.projectId, S.staffId, U.userId, S.firstName, S.lastName, S.middleName, S.maxId, S.email) "
			+ "from UserEntity U, StaffEntity S "
			+ "WHERE  U.projectId = ?2 AND S.email = ?1 AND S.staffId = U.staffId AND U.applicationType=?3")
	Optional<UserInfo> getUserInfoByEmailAndProjectIdAndApplicationType(String emailId, Long projectId, String applicationType);

}
