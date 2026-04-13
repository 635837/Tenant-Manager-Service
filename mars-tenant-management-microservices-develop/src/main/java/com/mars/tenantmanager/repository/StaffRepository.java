package com.mars.tenantmanager.repository;

import com.mars.tenantmanager.contract.CommonResponse;
import com.mars.tenantmanager.model.StaffEntity;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Transactional
@Repository
public interface StaffRepository extends JpaRepository<StaffEntity, Long>, JpaSpecificationExecutor<StaffEntity> {

	Optional<StaffEntity> findByMaxId(@Param("maxId") String maxId);

	@Query(value = "SELECT * FROM STAFF s WHERE s.MAXIMUS_ID LIKE ?1%", nativeQuery = true)
	List<StaffEntity> findListByMaxId(@Param("maxId") String maxId);

	@Query("select s FROM StaffEntity s WHERE s.staffId in (select staffId from UserEntity where projectId=?2) and (s.maxId LIKE ?1%)")
	List<StaffEntity> findListByMaxIdAndProject(String maxId, Long projectId);

	@Query(value = "SELECT * FROM STAFF s WHERE s.FIRST_NAME LIKE ?1% AND s.MIDDLE_NAME LIKE ?2% AND s.LAST_NAME LIKE ?3%", nativeQuery = true)
	Optional<StaffEntity> findByFullName(@Param("firstName") String firstName, @Param("middleName") String middleName,
			@Param("lastName") String lastName);

	@Query(value = "SELECT * FROM STAFF s WHERE s.FIRST_NAME LIKE ?1% AND s.LAST_NAME LIKE ?2%", nativeQuery = true)
	Optional<StaffEntity> findByFirstAndLastName(@Param("firstName") String firstName, @Param("lastName") String lastName);

	Optional<StaffEntity> findByEmail(String email);

	@Query("select staffId from StaffEntity where maxId=?1 ")
	Long getStaffIdByMaxId(String maxId);

	@Query("from StaffEntity se where se.staffId in (select ue.staffId from UserEntity ue where ue.userId =?1)")
	Optional<StaffEntity> findStaffByUserId(Long userId);

	@Query("select s FROM StaffEntity s WHERE s.staffId in (select staffId from UserEntity where projectId=?2) and (s.firstName LIKE ?1% or s.lastName LIKE ?1%)")
	List<StaffEntity> findByFirstName(String createdBy, Long projectId);

	@Query("select s FROM StaffEntity s WHERE s.staffId in (select staffId from UserEntity where projectId=?1)")
	List<StaffEntity> getAllUsersByProjectId(Long projectId);

	@Query("select s FROM StaffEntity s WHERE s.firstName LIKE ?1%")
	List<StaffEntity> findByFirstName(String firstName);

	@Query("SELECT s FROM StaffEntity s where s.staffId in (select u.staffId from UserEntity u where u.userId in :Ids and u.projectId=:projectId)")
	List<StaffEntity> findByUserIdIn(@Param("Ids") List<Long> userId, @Param("projectId") Long projectId);

	Optional<StaffEntity> getStaffByEmail(String emailId);

	@Query("select s from StaffEntity s where s.firstName =?1 and s.email is null")
	Optional<StaffEntity> getStaffByFirstName(String firstName);

	@Query("select distinct new com.mars.tenantmanager.contract.CommonResponse(concat(s.firstName ,' ', s.lastName) as username, u.userId ) "
			+ " from StaffEntity s, UserEntity u, UserProjectRoleEntity upr, ProjectRolePermissionEntity prp "
			+ "  where u.staffId = s.staffId and u.userId = upr.userId "
			+ "  and upr.projectRoleId= prp.projectRoleId  and prp.permissionGroupId in (?1) and u.userStatus ='Active'")
	List<CommonResponse> fetchActiveUsers(List<Long> permissionGroupIds);

}
