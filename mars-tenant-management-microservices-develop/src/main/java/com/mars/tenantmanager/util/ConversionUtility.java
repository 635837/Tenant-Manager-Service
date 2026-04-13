package com.mars.tenantmanager.util;

import com.mars.tenantmanager.contract.ProjectRoleResponse;
import com.mars.tenantmanager.contract.User;
import com.mars.tenantmanager.contract.UserActivityDetailsVO;
import com.mars.tenantmanager.contract.UserProjectRoleVO;
import com.mars.tenantmanager.contract.UserVO;
import com.mars.tenantmanager.model.ProjectRoleEntity;
import com.mars.tenantmanager.model.StaffEntity;
import com.mars.tenantmanager.model.UserActivityDetailsEntity;
import com.mars.tenantmanager.model.UserEntity;
import com.mars.tenantmanager.model.UserProjectRoleEntity;
import com.mars.tenantmanager.repository.UserProjectRoleRepository;
import com.mars.tenantmanager.repository.UserRepository;
import com.maximus.mars.crm.multitenant.service.DateTimeProvider;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.Strings;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import static com.mars.tenantmanager.util.TenantManagerConstants.APPLICATION_TYPE_CP;

@Service
@Slf4j
@RequiredArgsConstructor
public class ConversionUtility {

	private final TMDozerMapper dozerMapperJava8;

	private final UserRepository userRepository;

	private final UserProjectRoleRepository userProjectRoleRepository;

	public List<UserEntity> getUserFromStaff(StaffEntity staffEntity) {

		return staffEntity.getUsersList();
	}

	public Page<ProjectRoleResponse> pagedEntityToViewPage(Page<ProjectRoleEntity> source) {

		return source.map(entity -> {

			ProjectRoleResponse roleVO = new ProjectRoleResponse();
			dozerMapperJava8.map(entity, roleVO, true);

			return roleVO;
		});
	}

	public Page<UserVO> pagedStaffEntityToViewPage(Page<StaffEntity> source, Long projectId) {

		return source.map(entity -> {

			UserVO userVO = new UserVO();
			transform(entity, userVO, projectId);

			return userVO;
		});
	}

	private void transform(StaffEntity entity, UserVO userVO, Long projectId) {

		log.info("transforming StaffEntity for {}", entity.getEmail());
		userVO.setCreatedBy(entity.getCreatedBy());
		userVO.setCreatedOn(dateToZonedDateTime(entity.getCreatedOn()));
		userVO.setEmail(entity.getEmail());
		userVO.setFirstName(entity.getFirstName());
		userVO.setIsMaximusInternalEmployee(entity.getIsMaximusInternalEmployee());
		userVO.setLastName(entity.getLastName());
		userVO.setMaxId(entity.getMaxId());
		userVO.setMiddleName(entity.getMiddleName());
		userVO.setStaffId(entity.getStaffId());
		userVO.setUpdatedBy(entity.getUpdatedBy());
		userVO.setUpdatedOn(dateToZonedDateTime(entity.getUpdatedOn()));

		if (CollectionUtils.isNotEmpty(entity.getUsersList())) {

			List<User> userList = entity.getUsersList().parallelStream()
					.filter(userEntity -> projectId != null && projectId.equals(userEntity.getProjectId())
							&& APPLICATION_TYPE_CP.equals(userEntity.getApplicationType())).map(this::transform)
					.toList();

			userVO.setUsersList(userList);
		}
	}

	private User transform(UserEntity userEntity) {

		log.info("transforming UserEntity for projectId {}", userEntity.getProjectId());

		// get currentEntityStatus, compare later to see if save is needed
		String previousUserEntityStatus = userEntity.getUserStatus();

		User user = new User();
		user.setAccountAuthorization(userEntity.getAccountAuthorization());
		user.setAccountAuthorizationdate(userEntity.getAccountAuthorizationDate());
		user.setAccountType(userEntity.getAccountType());
		user.setApplicationType(userEntity.getApplicationType());
		user.setCiscoAgentId(userEntity.getCiscoAgentId());
		user.setCreatedBy(userEntity.getCreatedBy());
		user.setCreatedOn(dateToZonedDateTime(userEntity.getCreatedOn()));
		user.setEndDate(userEntity.getEndDate());
		user.setInactivateImmediately(Boolean.TRUE.equals(userEntity.getInactivateImmediately()));

		user.setInactivateReason(userEntity.getInactivateReason());
		user.setOverrideAuthorization(userEntity.getOverrideAuthorization());
		user.setOverrideAuthorizationReason(userEntity.getOverrideAuthorizationReason());
		user.setProjectId(userEntity.getProjectId());
		user.setReactivateReason(userEntity.getReactivateReason());
		user.setReasonPHIAccess(userEntity.getReasonPHIAccess());
		user.setReasonPIIAccess(userEntity.getReasonPIIAccess());
		user.setRequirePHIAccess(userEntity.getRequirePHIAccess());
		user.setRequirePIIAccess(userEntity.getRequirePIIAccess());
		user.setStartDate(userEntity.getStartDate());
		user.setStaffId(userEntity.getStaffId());
		user.setUpdatedBy(userEntity.getUpdatedBy());
		user.setUpdatedOn(dateToZonedDateTime(userEntity.getUpdatedOn()));
		user.setUserId(userEntity.getUserId());
		user.setUserStatus(calculateStatus(userEntity.getStartDate(), userEntity.getEndDate()));

		if (null != userEntity.getInactivateReason() && Boolean.TRUE.equals(userEntity.getInactivateImmediately())) {

			user.setUserStatus("INACTIVE");
			userEntity.setUserStatus("INACTIVE");
		}

		List<UserProjectRoleEntity> userProjectRoleEntities = userProjectRoleRepository.findByUserId(
				userEntity.getUserId());

		if (CollectionUtils.isNotEmpty(userProjectRoleEntities)) {

			List<UserProjectRoleVO> userProjectRoleVOS = userProjectRoleEntities.parallelStream().map(this::transform)
					.toList();
			user.setUserProjectRole(userProjectRoleVOS);
		}

		if (!Strings.CS.equals(previousUserEntityStatus, userEntity.getUserStatus())) {

			userRepository.save(userEntity);
		}

		return user;
	}

	private UserProjectRoleVO transform(UserProjectRoleEntity userProjectRoleEntity) {

		UserProjectRoleVO projectRoleVO = new UserProjectRoleVO();

		projectRoleVO.setCreatedBy(userProjectRoleEntity.getCreatedBy());
		projectRoleVO.setCreatedOn(dateToZonedDateTime(userProjectRoleEntity.getCreatedOn()));
		projectRoleVO.setEndDate(userProjectRoleEntity.getEndDate());
		projectRoleVO.setGenericFieldDate1(userProjectRoleEntity.getGenericFieldDate1());
		projectRoleVO.setGenericFieldDate2(userProjectRoleEntity.getGenericFieldDate2());
		projectRoleVO.setGenericFieldDate3(userProjectRoleEntity.getGenericFieldDate3());
		projectRoleVO.setGenericFieldDate4(userProjectRoleEntity.getGenericFieldDate4());
		projectRoleVO.setGenericFieldNumber1(userProjectRoleEntity.getGenericFieldNumber1());
		projectRoleVO.setGenericFieldNumber2(userProjectRoleEntity.getGenericFieldNumber2());
		projectRoleVO.setGenericFieldNumber3(userProjectRoleEntity.getGenericFieldNumber3());
		projectRoleVO.setGenericFieldNumber4(userProjectRoleEntity.getGenericFieldNumber4());
		projectRoleVO.setGenericFieldText1(userProjectRoleEntity.getGenericFieldText1());
		projectRoleVO.setGenericFieldText2(userProjectRoleEntity.getGenericFieldText2());
		projectRoleVO.setGenericFieldText3(userProjectRoleEntity.getGenericFieldText3());
		projectRoleVO.setGenericFieldText4(userProjectRoleEntity.getGenericFieldText4());
		projectRoleVO.setIsDefault(userProjectRoleEntity.getIsDefault());
		projectRoleVO.setProjectRoleId(userProjectRoleEntity.getProjectRoleId());
		projectRoleVO.setStartDate(userProjectRoleEntity.getStartDate());
		projectRoleVO.setUpdatedBy(userProjectRoleEntity.getUpdatedBy());
		projectRoleVO.setUpdatedOn(dateToZonedDateTime(userProjectRoleEntity.getUpdatedOn()));
		projectRoleVO.setUserId(userProjectRoleEntity.getUserId());
		projectRoleVO.setUserProjectRoleId(userProjectRoleEntity.getUserProjectRoleId());

		return projectRoleVO;
	}

	private String calculateStatus(LocalDate startDate, LocalDate endDate) {

		String userStatus = TenantManagerConstants.STAFF_INACTIVE_STATUS;
		LocalDate currentDate = DateTimeProvider.get().timeNow().toLocalDate();

		if ((startDate.isBefore(currentDate) || startDate.equals(currentDate) || startDate.isAfter(currentDate)) && (
				endDate == null || endDate.isAfter(currentDate) || endDate.equals(currentDate))) {

			log.info("----- ACTIVE -----{} ------ {} ----- {}", currentDate, startDate, endDate);
			userStatus = TenantManagerConstants.STAFF_ACTIVE_STATUS;
		}

		return userStatus;
	}

	public static ZonedDateTime dateToZonedDateTime(Date date) {

		ZonedDateTime zdt = null;

		if (null != date) {

			zdt = ZonedDateTime.ofInstant(date.toInstant(), ZoneOffset.UTC);
		}

		return zdt;
	}

	public User mapUserEntityToUser(UserEntity userEntity) {

		User user = new User();
		user.setAccountAuthorization(userEntity.getAccountAuthorization());
		user.setAccountAuthorizationdate(userEntity.getAccountAuthorizationDate());
		user.setAccountType(userEntity.getAccountType());
		user.setApplicationType(userEntity.getApplicationType());
		user.setCiscoAgentId(userEntity.getCiscoAgentId());
		user.setCreatedBy(userEntity.getCreatedBy());
		user.setCreatedOn(dateToZonedDateTime(userEntity.getCreatedOn()));
		user.setEndDate(userEntity.getEndDate());
		user.setInactivateImmediately(Boolean.TRUE.equals(userEntity.getInactivateImmediately()));
		user.setInactivateReason(userEntity.getInactivateReason());
		user.setOverrideAuthorization(userEntity.getOverrideAuthorization());
		user.setOverrideAuthorizationReason(userEntity.getOverrideAuthorizationReason());
		user.setProjectId(userEntity.getProjectId());
		user.setReactivateReason(userEntity.getReactivateReason());
		user.setReasonPHIAccess(userEntity.getReasonPHIAccess());
		user.setReasonPIIAccess(userEntity.getReasonPIIAccess());
		user.setRequirePHIAccess(userEntity.getRequirePHIAccess());
		user.setRequirePIIAccess(userEntity.getRequirePIIAccess());
		user.setStaffId(userEntity.getStaffId());
		user.setStartDate(userEntity.getStartDate());
		user.setUpdatedBy(userEntity.getUpdatedBy());
		user.setUpdatedOn(dateToZonedDateTime(userEntity.getUpdatedOn()));
		user.setUserId(userEntity.getUserId());

		if (CollectionUtils.isNotEmpty(userEntity.getUserProjectRoles())) {

			List<UserProjectRoleVO> userProjectRoles = new ArrayList<>();

			userEntity.getUserProjectRoles().forEach(role -> {

				UserProjectRoleVO userProjectRole = new UserProjectRoleVO();
				dozerMapperJava8.map(role, userProjectRole);
				userProjectRoles.add(userProjectRole);
			});

			user.setUserProjectRole(userProjectRoles);
		}

		user.setUserStatus(userEntity.getUserStatus());

		return user;
	}

	public static UserActivityDetailsEntity mapUserActivityDetailsVOToUserActivityDetailsEntity(
			UserActivityDetailsVO userActivityVO, Long projectId, Long staffId) {

		UserActivityDetailsEntity userActivityDetailsEntity = new UserActivityDetailsEntity();
		userActivityDetailsEntity.setActionId(userActivityVO.getActionId());
		userActivityDetailsEntity.setActivityId(userActivityVO.getActivityId());
		userActivityDetailsEntity.setApplicationType(userActivityVO.getApplicationType());
		userActivityDetailsEntity.setCorrelationId(userActivityVO.getCorrelationId());
		userActivityDetailsEntity.setCreatedBy(userActivityVO.getCreatedBy());
		userActivityDetailsEntity.setCreatedOn(zonedDateTimeToDate(userActivityVO.getCreatedOn()));
		userActivityDetailsEntity.setGenericFieldDate1(userActivityVO.getGenericFieldDate1());
		userActivityDetailsEntity.setGenericFieldDate2(userActivityVO.getGenericFieldDate2());
		userActivityDetailsEntity.setGenericFieldDate3(userActivityVO.getGenericFieldDate3());
		userActivityDetailsEntity.setGenericFieldDate4(userActivityVO.getGenericFieldDate4());
		userActivityDetailsEntity.setGenericFieldNumber1(userActivityVO.getGenericFieldNumber1());
		userActivityDetailsEntity.setGenericFieldNumber2(userActivityVO.getGenericFieldNumber2());
		userActivityDetailsEntity.setGenericFieldNumber3(userActivityVO.getGenericFieldNumber3());
		userActivityDetailsEntity.setGenericFieldNumber4(userActivityVO.getGenericFieldNumber4());
		userActivityDetailsEntity.setGenericFieldText1(userActivityVO.getGenericFieldText1());
		userActivityDetailsEntity.setGenericFieldText2(userActivityVO.getGenericFieldText2());
		userActivityDetailsEntity.setGenericFieldText3(userActivityVO.getGenericFieldText3());
		userActivityDetailsEntity.setGenericFieldText4(userActivityVO.getGenericFieldText4());
		userActivityDetailsEntity.setProjectId(projectId);
		userActivityDetailsEntity.setReferenceobjectId(userActivityVO.getReferenceobjectId());
		userActivityDetailsEntity.setSessionTime(userActivityVO.getSessionTime());
		userActivityDetailsEntity.setStaffId(staffId);
		userActivityDetailsEntity.setUiid(userActivityVO.getUiid());
		userActivityDetailsEntity.setUpdatedBy(userActivityVO.getUpdatedBy());
		userActivityDetailsEntity.setUpdatedOn(zonedDateTimeToDate(userActivityVO.getUpdatedOn()));
		userActivityDetailsEntity.setUserId(userActivityVO.getUserId());

		return userActivityDetailsEntity;
	}

	public static Date zonedDateTimeToDate(ZonedDateTime zdt) {

		Date dt = null;

		if (null != zdt) {

			dt = Date.from(zdt.toInstant());
		}

		return dt;
	}

	public static UserEntity mapUserToUserEntity(User user) {

		UserEntity userEntity = new UserEntity();
		userEntity.setAccountAuthorization(user.getAccountAuthorization());
		userEntity.setAccountAuthorizationDate(user.getAccountAuthorizationdate());
		userEntity.setAccountType(user.getAccountType());
		userEntity.setApplicationType(user.getApplicationType());
		userEntity.setCiscoAgentId(user.getCiscoAgentId());
		userEntity.setCorrelationId(null); // not in user object
		userEntity.setCreatedBy(user.getCreatedBy());
		userEntity.setCreatedOn(zonedDateTimeToDate(user.getCreatedOn()));
		userEntity.setEndDate(user.getEndDate());
		userEntity.setInactivateImmediately(user.isInactivateImmediately());
		userEntity.setInactivateReason(user.getInactivateReason());
		userEntity.setLoginExpiryDate(null); // not in user object
		userEntity.setOverrideAuthorization(user.getOverrideAuthorization());
		userEntity.setOverrideAuthorizationReason(user.getOverrideAuthorizationReason());
		userEntity.setProjectId(user.getProjectId());
		userEntity.setReactivateReason(user.getReactivateReason());
		userEntity.setReasonPHIAccess(user.getReasonPHIAccess());
		userEntity.setReasonPIIAccess(user.getReasonPIIAccess());
		userEntity.setRequirePHIAccess(user.getRequirePHIAccess());
		userEntity.setRequirePIIAccess(user.getRequirePIIAccess());
		userEntity.setStaffId(user.getStaffId());
		userEntity.setStartDate(user.getStartDate());
		userEntity.setUpdatedBy(user.getUpdatedBy());
		userEntity.setUpdatedOn(zonedDateTimeToDate(user.getUpdatedOn()));
		userEntity.setUserId(user.getUserId());

		List<UserProjectRoleEntity> userRoleEntitiesSet = new ArrayList<>();

		if (CollectionUtils.isNotEmpty(user.getUserProjectRole())) {

			user.getUserProjectRole().forEach(t -> userRoleEntitiesSet.add(mapUserProjectRoleToEntity(t)));
		}

		userEntity.setUserProjectRoles(userRoleEntitiesSet);
		userEntity.setUserStatus(user.getUserStatus());
		userEntity.setUuid(null); // not in user object

		return userEntity;
	}

	protected static UserProjectRoleEntity mapUserProjectRoleToEntity(UserProjectRoleVO userProjectRoleVO) {

		UserProjectRoleEntity userProjectRoleEntity = new UserProjectRoleEntity();
		userProjectRoleEntity.setCorrelationId(userProjectRoleVO.getCorrelationId());
		userProjectRoleEntity.setEndDate(userProjectRoleVO.getEndDate());
		userProjectRoleEntity.setGenericFieldDate1(userProjectRoleVO.getGenericFieldDate1());
		userProjectRoleEntity.setGenericFieldDate2(userProjectRoleVO.getGenericFieldDate2());
		userProjectRoleEntity.setGenericFieldDate3(userProjectRoleVO.getGenericFieldDate3());
		userProjectRoleEntity.setGenericFieldDate4(userProjectRoleVO.getGenericFieldDate4());
		userProjectRoleEntity.setGenericFieldNumber1(userProjectRoleVO.getGenericFieldNumber1());
		userProjectRoleEntity.setGenericFieldNumber2(userProjectRoleVO.getGenericFieldNumber2());
		userProjectRoleEntity.setGenericFieldNumber3(userProjectRoleVO.getGenericFieldNumber3());
		userProjectRoleEntity.setGenericFieldNumber4(userProjectRoleVO.getGenericFieldNumber4());
		userProjectRoleEntity.setGenericFieldText1(userProjectRoleVO.getGenericFieldText1());
		userProjectRoleEntity.setGenericFieldText2(userProjectRoleVO.getGenericFieldText2());
		userProjectRoleEntity.setGenericFieldText3(userProjectRoleVO.getGenericFieldText3());
		userProjectRoleEntity.setGenericFieldText4(userProjectRoleVO.getGenericFieldText4());
		userProjectRoleEntity.setIsDefault(Boolean.TRUE.equals(userProjectRoleVO.getIsDefault()));
		userProjectRoleEntity.setProjectRoleId(userProjectRoleVO.getProjectRoleId());
		userProjectRoleEntity.setStartDate(userProjectRoleVO.getStartDate());
		userProjectRoleEntity.setUiid(userProjectRoleVO.getUiid());
		userProjectRoleEntity.setUserId(userProjectRoleVO.getUserId());
		userProjectRoleEntity.setUserProjectRoleId(userProjectRoleVO.getUserProjectRoleId());
		return userProjectRoleEntity;
	}

}
