package com.mars.tenantmanager.services;

import com.mars.tenantmanager.contract.MUser;
import com.mars.tenantmanager.contract.StaffSaveResponse;
import com.mars.tenantmanager.contract.StaffVO;
import com.mars.tenantmanager.contract.TeamUser;
import com.mars.tenantmanager.contract.TeamUserDetails;
import com.mars.tenantmanager.contract.TeamUserResponse;
import com.mars.tenantmanager.contract.User;
import com.mars.tenantmanager.contract.UserModel;
import com.mars.tenantmanager.contract.UserProjectRole;
import com.mars.tenantmanager.events.EventPublisher;
import com.mars.tenantmanager.model.StaffEntity;
import com.mars.tenantmanager.model.TeamUserEntity;
import com.mars.tenantmanager.model.UserEntity;
import com.mars.tenantmanager.model.UserHistory;
import com.mars.tenantmanager.model.UserProjectRoleEntity;
import com.mars.tenantmanager.repository.StaffRepository;
import com.mars.tenantmanager.repository.TeamUserRepository;
import com.mars.tenantmanager.repository.UserHistoryRepository;
import com.mars.tenantmanager.repository.UserProjectRoleRepository;
import com.mars.tenantmanager.repository.UserRepository;
import com.mars.tenantmanager.util.ADAuthentication;
import com.mars.tenantmanager.util.ConversionUtility;
import com.mars.tenantmanager.util.TMDozerMapper;
import com.mars.tenantmanager.util.TenantManagerConstants;
import com.mars.tenantmanager.util.UpdateUtility;
import com.maximus.mars.contract.ErrorResponse;
import com.maximus.mars.crm.multitenant.service.DateTimeProvider;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import static com.mars.tenantmanager.util.TenantManagerConstants.APPLICATION_TYPE_CP;
import static com.mars.tenantmanager.util.TenantManagerConstants.FAIL;
import static com.mars.tenantmanager.util.TenantManagerConstants.STAFF_INACTIVE_STATUS;
import static com.mars.tenantmanager.util.TenantManagerConstants.SUCCESS;
import static com.mars.tenantmanager.util.TenantManagerConstants.USER_ACCOUNT_TYPE_SYSTEM;

@Transactional(propagation = Propagation.REQUIRED, noRollbackFor = Exception.class)
@Service
@Slf4j
@RequiredArgsConstructor
public class UserServicesImpl {

	private final EntityManager em;

	private final TMDozerMapper dozerMapperJava8;

	private final ADAuthentication authentication;

	private final StaffRepository staffRepository;

	private final UserProjectRoleRepository userProjectRoleRepository;

	private final UserRepository userRepository;

	private final TeamUserRepository teamUserRepository;

	private final UserHistoryRepository userHistoryRepository;

	private final EventPublisher eventPublisher;

	@CacheEvict(cacheNames = { "usersByProject", "userDetailsByProjectId",
			"tmUsers" }, allEntries = true, cacheManager = "tenantUnawareCacheManager")
	public StaffSaveResponse saveStaff(StaffVO staffRequest, String projectName, String traceId) {

		long start = System.currentTimeMillis();
		final StaffSaveResponse staffSaveResponse = saveStaff(staffRequest);
		log.info("staffRequest---->>> {} {} ", staffRequest, staffRequest.getUser().getStaffId());
		log.info("staffSaveResponse {}", staffSaveResponse.getStaff());

		if (SUCCESS.equals(staffSaveResponse.getStatus())) {

			boolean staffUpdate = staffRequest.getUser().getStaffId() != null;
			boolean userUpdate = staffRequest.getUser().getUserId() != null;
			UserEntity user = getUser(staffSaveResponse, staffRequest);
			log.info("staff update {}", staffUpdate);
			log.info("user update {}", userUpdate);
			log.debug("Before publish event");
			log.debug("UserEntity ----> {}", user);
			log.debug("User project roles {}", user.getUserProjectRoles());
			eventPublisher.generateUserAndStaffUpdateEvents(user, staffUpdate, userUpdate, traceId, projectName);
			log.info("after publish event");
		}

		log.info("Time taken for saving user is {}", System.currentTimeMillis() - start);

		return staffSaveResponse;
	}

	private UserEntity getUser(StaffSaveResponse staffSaveResponse, StaffVO staffRequest) {

		UserEntity userEntity = staffSaveResponse.getUser();

		if (Objects.isNull(userEntity) || Objects.isNull(userEntity.getUserId())) {

			log.info("finding user by staffId={}, projectId={}", staffSaveResponse.getStaff().getStaffId(),
					staffRequest.getUser().getProjectId());
			userEntity = getUser(staffRequest, staffSaveResponse.getStaff());
		}

		if (userEntity.getStaffId() == null) {

			userEntity.setStaffId(staffSaveResponse.getStaff().getStaffId());
		}

		log.info("user Entity {} {}", userEntity.getUserId(), userEntity.getStaffId());

		return userEntity;
	}

	public StaffSaveResponse saveStaff(StaffVO staffRequest) {

		log.info("inside saveStaff");
		StaffSaveResponse staffSaveResponse = new StaffSaveResponse();

		try {

			if (staffRequest != null) {

				existingStaffInActiveValidation(staffRequest);
				StaffEntity existingStaff = existingStaffValidation(staffRequest, staffSaveResponse);

				if (existingStaff == null) {

					staffSaveResponse = createNewStaff(staffRequest);

				} else {

					handleExistingStaff(existingStaff, staffRequest, staffSaveResponse);
				}

				if (staffSaveResponse.getStatus().equalsIgnoreCase(SUCCESS) && !(staffRequest.getUser()
						.getApplicationType().equalsIgnoreCase(TenantManagerConstants.APPLICATION_TYPE_TM))) {

					createUserProjectRole(staffRequest, staffSaveResponse);
				}
			}

		} catch (Exception e) {

			log.error("Exception in saveStaff() -> ", e);
			staffSaveResponse.setErrorResponse(new ErrorResponse());
			staffSaveResponse.getErrorResponse()
					.setErrorMessage("Exception occurred during saveStaff " + e.getLocalizedMessage());
			staffSaveResponse.setStatus(TenantManagerConstants.FAIL);
		}

		return staffSaveResponse;
	}

	private void handleExistingStaff(StaffEntity existingStaff, StaffVO staffRequest,
			StaffSaveResponse staffSaveResponse) {

		UserEntity existingUser = getUser(staffRequest, existingStaff);

		if (existingUser == null) {

			createNewUser(staffRequest, existingStaff, staffSaveResponse);
			staffSaveResponse.setStatus(SUCCESS);

		} else if (staffRequest.getUser().getUserId() != null && staffRequest.getUser().getStaffId() != null) {

			updateUser(existingStaff, existingUser, staffRequest, staffSaveResponse);

		} else if (existingUser.getUserStatus().equalsIgnoreCase(STAFF_INACTIVE_STATUS)
				&& staffRequest.getUser().getUserId() == null) {

			deleteInactiveUserDetails(existingStaff, existingUser, staffRequest, staffSaveResponse);

		} else if (staffRequest.getUser().getUserId() == null && existingUser.getUserStatus()
				.equalsIgnoreCase(TenantManagerConstants.STAFF_ACTIVE_STATUS)) {

			ErrorResponse error = new ErrorResponse();
			error.setErrorCode("User you are trying to create already is an active user in the system");
			staffSaveResponse.setErrorResponse(error);
			staffSaveResponse.setStatus(TenantManagerConstants.FAIL);
		}
	}

	private void deleteInactiveUserDetails(StaffEntity existingStaff, UserEntity existingUser, StaffVO staffRequest,
			StaffSaveResponse staffSaveResponse) {

		storeUserToUserHistory(staffRequest.getUser(), staffRequest);
		List<TeamUserEntity> teamUserEntity = teamUserRepository.findByUserId(existingUser.getUserId());

		if (!teamUserEntity.isEmpty()) {

			teamUserRepository.deleteAll(teamUserEntity);
		}

		List<UserProjectRoleEntity> userProjectRoleEntities = userProjectRoleRepository.findUserProjectByUserId(
				existingUser.getUserId());

		if (!userProjectRoleEntities.isEmpty()) {

			userProjectRoleRepository.deleteAll(userProjectRoleEntities);
		}

		userRepository.deleteById(existingUser.getUserId());
		em.flush();

		createNewUser(staffRequest, existingStaff, staffSaveResponse);
		staffSaveResponse.setStaff(existingStaff);
		staffSaveResponse.setUser(existingStaff.getUsersList().stream().findFirst().orElse(null));
		staffSaveResponse.setStatus(SUCCESS);
	}

	private void existingStaffInActiveValidation(StaffVO staffRequest) {

		if (staffRequest.getStaffId() == null && !USER_ACCOUNT_TYPE_SYSTEM.equalsIgnoreCase(
				staffRequest.getUser().getAccountType())) {

			Optional<StaffEntity> staff = staffRepository.findByEmail(staffRequest.getEmail());

			if (staff.isPresent()) {

				UserEntity userEntity = getUser(staffRequest, staff.get());

				if (userEntity != null && STAFF_INACTIVE_STATUS.equals(userEntity.getUserStatus())) {

					writeToUserHistory(userEntity, staffRequest);
					List<UserProjectRoleEntity> userProjectRoleEntities = userProjectRoleRepository.findUserProjectByUserId(
							userEntity.getUserId());
					List<TeamUserEntity> teamUserEntity = teamUserRepository.findByUserId(userEntity.getUserId());

					if (!userProjectRoleEntities.isEmpty() || !teamUserEntity.isEmpty()) {

						userProjectRoleRepository.deleteAll(userProjectRoleEntities);
						teamUserRepository.deleteAll(teamUserEntity);
					}

					userRepository.deleteById(userEntity.getUserId());
				}
			}
		}
	}

	private UserEntity getUser(StaffVO staffRequest, StaffEntity staffEntity) {

		if (staffRequest.getUser().getApplicationType().equalsIgnoreCase(TenantManagerConstants.APPLICATION_TYPE_CP)) {

			Optional<UserEntity> existingUserOptional = userRepository.findByStaffIdAndProjectIdAndApplicationType(staffEntity.getStaffId(),
					staffRequest.getUser().getProjectId(), APPLICATION_TYPE_CP);
			return existingUserOptional.orElse(null);

		}

		return userRepository.getUserByStaffAndAppTYpe(staffEntity.getStaffId(),
				staffRequest.getUser().getApplicationType()).orElse(null);
	}

	private void storeUserToUserHistory(User user, StaffVO staffRequest) {

		UserHistory userHistory = new UserHistory();
		userHistory.setFirstName(staffRequest.getFirstName());
		userHistory.setMiddleName(staffRequest.getMiddleName());
		userHistory.setLastName(staffRequest.getLastName());
		userHistory.setMaxId(staffRequest.getMaxId());
		userHistory.setEmail(staffRequest.getEmail());
		userHistory.setEndDate(user.getEndDate());
		userHistory.setStaffAccountType(user.getAccountType());
		userHistory.setIsMaximusInternalEmployee(staffRequest.getIsMaximusInternalEmployee());
		userHistory.setAccountAuthorization(user.getAccountAuthorization());
		userHistory.setAccountType(user.getAccountType());
		userHistory.setAccountAuthorizationdate(user.getAccountAuthorizationdate());
		userHistory.setInactivateImmediately(user.isInactivateImmediately());
		userHistory.setStaffId(user.getStaffId());
		userHistory.setOverrideAuthorization(user.getOverrideAuthorization());
		userHistory.setReactivateReason(user.getReactivateReason());
		userHistory.setOverrideAuthorizationReason(user.getOverrideAuthorizationReason());
		userHistory.setProjectId(user.getProjectId());
		userHistory.setReactivateReason(user.getReactivateReason());
		userHistory.setInactivateReason(user.getInactivateReason());
		userHistory.setReasonPIIAccess(user.getReasonPIIAccess());
		userHistory.setRequirePHIAccess(user.getRequirePHIAccess());
		userHistory.setRequirePHIAccess(user.getRequirePHIAccess());
		userHistory.setRequirePIIAccess(user.getRequirePIIAccess());
		userHistory.setUserStatus(user.getUserStatus());
		userHistory.setStaffId(user.getStaffId());
		userHistory.setStartDate(user.getStartDate());
		userHistory.setCorrelationId(staffRequest.getCorrelationId());
		userHistory.setApplicationType(user.getApplicationType());

		userHistoryRepository.save(userHistory);
	}

	private void updateUser(StaffEntity existingStaff, UserEntity existingUser, StaffVO staffRequest,
			StaffSaveResponse staffSaveResponse) {

		ErrorResponse error = new ErrorResponse();
		Optional<StaffEntity> staffOptional = staffRepository.findByEmail(staffRequest.getEmail());
		StaffEntity staff = staffOptional.orElse(null);

		if (staffOptional.isPresent() && !(staff.getStaffId().equals(staff.getStaffId()))) {

			error.setErrorCode(
					"Email is already existing with staff record " + staff.getFirstName() + " with staffId "
							+ staff.getStaffId());
			staffSaveResponse.setErrorResponse(error);
			staffSaveResponse.setStatus(TenantManagerConstants.FAIL);

		} else {

			UserEntity existingUser1 = new UserEntity();
			UpdateUtility.copyNonNullProperties(existingUser, existingUser1);
			UpdateUtility.copyNonNullProperties(staffRequest.getUser(), existingUser);
			existingUser.setProjectId(staffRequest.getUser().getProjectId()); // projectId can be updated to null
			existingUser.setStaffId(staff.getStaffId());
			existingUser.setUserStatus(calculateStatus(existingUser.getStartDate(), existingUser.getEndDate()));
			existingUser.setInactivateImmediately(staffRequest.getUser().isInactivateImmediately());

			if (staffRequest.getUser().isInactivateImmediately()) {

				if (staffRequest.getUser().getInactivateReason() != null) {

					existingUser.setUserStatus("INACTIVE");
					existingUser.setReactivateReason(null);

					if (!Boolean.TRUE.equals(existingUser1.getInactivateImmediately())) {

						writeToUserHistory(existingUser, staffRequest);
					}
				}

			} else {

				activateExistingUser(existingUser, staffRequest, existingUser1);
			}

			existingUser = userRepository.save(existingUser);
			staff.setEmail(staffRequest.getEmail());
			staff.setFirstName(staffRequest.getFirstName());
			staff.setMiddleName(staffRequest.getMiddleName());
			staff.setLastName(staffRequest.getLastName());
			staff.setMaxId(staffRequest.getMaxId());
			staff.setIsMaximusInternalEmployee(staffRequest.getIsMaximusInternalEmployee());
			staff = staffRepository.save(staff);
			staffSaveResponse.setStaff(staff);
			staffSaveResponse.setUser(existingUser);
			staffSaveResponse.setStatus(SUCCESS);
		}
	}

	private void activateExistingUser(UserEntity existingUser, StaffVO staffRequest, UserEntity existingUser1) {

		existingUser.setInactivateReason(staffRequest.getUser().getInactivateReason());
		existingUser.setUserStatus("ACTIVE");
		existingUser.setEndDate(staffRequest.getUser().getEndDate());
		existingUser.setLoginExpiryDate(null);
		existingUser.setReactivateReason(staffRequest.getUser().getReactivateReason());
		existingUser.setInactivateImmediately(false);

		if (staffRequest.getUser().getInactivateReason() != null && staffRequest.getUser().getEndDate() != null) {

			writeToUserHistory(existingUser, staffRequest);
		}

		if (Boolean.TRUE.equals(existingUser1.getInactivateImmediately())) {

			writeToUserHistory(existingUser, staffRequest);
		}
	}

	private void writeToUserHistory(UserEntity existingUser, StaffVO staffRequest) {

		User user = new User();
		user.setStartDate(existingUser.getStartDate());
		user.setUserStatus(existingUser.getUserStatus());
		user.setRequirePHIAccess(existingUser.getRequirePHIAccess());
		user.setRequirePIIAccess(existingUser.getRequirePIIAccess());
		user.setOverrideAuthorization(existingUser.getOverrideAuthorization());
		user.setInactivateImmediately(Boolean.TRUE.equals(existingUser.getInactivateImmediately()));
		user.setCreatedOn(ConversionUtility.dateToZonedDateTime(existingUser.getCreatedOn()));
		user.setCreatedBy(existingUser.getCreatedBy());
		user.setUserId(existingUser.getUserId());
		user.setUpdatedOn(ConversionUtility.dateToZonedDateTime(existingUser.getUpdatedOn()));
		user.setUpdatedBy(existingUser.getUpdatedBy());
		user.setAccountType(existingUser.getAccountType());
		user.setStaffId(existingUser.getStaffId());
		user.setReasonPIIAccess(existingUser.getReasonPIIAccess());
		user.setReasonPHIAccess(existingUser.getReasonPHIAccess());
		user.setReactivateReason(existingUser.getReactivateReason());
		user.setProjectId(existingUser.getProjectId());
		user.setInactivateReason(existingUser.getInactivateReason());
		user.setEndDate(existingUser.getEndDate());
		user.setOverrideAuthorizationReason(existingUser.getOverrideAuthorizationReason());
		user.setCiscoAgentId(existingUser.getCiscoAgentId());
		user.setApplicationType(existingUser.getApplicationType());
		user.setAccountAuthorizationdate(existingUser.getAccountAuthorizationDate());
		user.setAccountAuthorization(existingUser.getAccountAuthorization());

		storeUserToUserHistory(user, staffRequest);
	}

	private void createNewUser(StaffVO staffRequest, StaffEntity existingStaff, StaffSaveResponse staffSaveResponse) {

		log.info("creating new user");

		UserEntity userEntity1 = new UserEntity();
		UpdateUtility.copyNonNullProperties(staffRequest.getUser(), userEntity1);
		userEntity1.setStaffId(existingStaff.getStaffId());
		userEntity1.setUserStatus(calculateStatus(userEntity1.getStartDate(), userEntity1.getEndDate()));
		existingStaff.getUsersList().add(userEntity1);
		existingStaff = staffRepository.save(existingStaff);
		staffSaveResponse.setStaff(existingStaff);
		staffSaveResponse.setUser(userEntity1);

		log.info("end create new user {}", staffSaveResponse);

	}

	private void createUserProjectRole(StaffVO staffRequest, StaffSaveResponse staffSaveResponse) {

		List<UserProjectRoleEntity> userProjectRoleEntities = new ArrayList<>();
		log.info("inside CreateUserProjectRole");
		Long userId;

		if (staffSaveResponse.getStaff() != null && staffRequest.getUser().getProjectId() != null) {

			userId = userRepository.getUserId(staffSaveResponse.getStaff().getStaffId(),
					staffRequest.getUser().getProjectId(), APPLICATION_TYPE_CP);
			userProjectRole(userId, staffSaveResponse, staffRequest, userProjectRoleEntities);
		}
	}

	private void userProjectRole(Long userId, StaffSaveResponse staffSaveResponse, StaffVO staffRequest,
			List<UserProjectRoleEntity> userProjectRoleEntities) {

		if (!staffRequest.getUserProjectRole().isEmpty() && userId != null) {

			for (UserProjectRole userProjectRole : staffRequest.getUserProjectRole()) {

				userProjectRole.setUserId(userId);
				UserProjectRoleEntity userProjectRoleEntity = new UserProjectRoleEntity();
				dozerMapperJava8.map(userProjectRole, userProjectRoleEntity);
				userProjectRoleEntity = userProjectRoleRepository.save(userProjectRoleEntity);
				userProjectRole.setUserProjectRoleId(userProjectRoleEntity.getUserProjectRoleId());
				userProjectRoleEntities.add(userProjectRoleEntity);
			}

			for (UserEntity user : staffSaveResponse.getStaff().getUsersList()) {

				if (user.getUserId().equals(userId)) {

					user.setUserProjectRoles(userProjectRoleEntities);
					break;
				}
			}
		}
	}

	private StaffSaveResponse createNewStaff(StaffVO staffRequest) {

		log.info("inside create new staff");

		boolean mUserHasFirstName = true;
		StaffSaveResponse staffSaveResponse = new StaffSaveResponse();

		if (staffRequest.getIsMaximusInternalEmployee().equalsIgnoreCase("Yes") && staffRequest.getUser() != null
				&& staffRequest.getUser().getAccountType()
				.equalsIgnoreCase(TenantManagerConstants.USER_ACCOUNT_TYPE_INDIVIDUAL_MAXIMUS)) {

			MUser mUser = authentication.activeDirectoryLookup(staffRequest.getMaxId());

			if (mUser != null && mUser.getFirstName() == null) {

				mUserHasFirstName = false;
			}
		}

		if (mUserHasFirstName) {

			log.info("creating staff");
			StaffEntity staffEntity = new StaffEntity();
			dozerMapperJava8.map(staffRequest, staffEntity);

			if (staffRequest.getUser() != null) {

				User user = staffRequest.getUser();
				UserEntity userEntity = ConversionUtility.mapUserToUserEntity(user);
				List<UserEntity> userEntities = new ArrayList<>();
				userEntity.setUserStatus(calculateStatus(userEntity.getStartDate(), userEntity.getEndDate()));
				userEntities.add(userEntity);
				staffEntity.setUsersList(userEntities);
			}

			staffEntity = staffRepository.save(staffEntity);
			staffSaveResponse.setStaff(staffEntity);

			if (CollectionUtils.isNotEmpty(staffEntity.getUsersList())) {

				staffSaveResponse.setUser(getUser(staffEntity, staffRequest.getUser().getProjectId()));
			}

			staffSaveResponse.setStatus(SUCCESS);

		} else {

			ErrorResponse errorResponse = new ErrorResponse();
			errorResponse.setErrorMessage("invalid service account");
			staffSaveResponse.setErrorResponse(errorResponse);
			staffSaveResponse.setStatus(TenantManagerConstants.FAIL);
		}

		return staffSaveResponse;
	}

	private String calculateStatus(LocalDate startDate, LocalDate endDate) {

		String userStatus = STAFF_INACTIVE_STATUS;
		LocalDate currentDate = DateTimeProvider.get().timeNow().toLocalDate();

		if ((startDate.isBefore(currentDate) || startDate.equals(currentDate) || startDate.isAfter(currentDate)) && (
				endDate == null || endDate.isAfter(currentDate) || endDate.equals(currentDate))) {

			log.info("----- ACTIVE ----- {} ------ {} ----- {}", currentDate, startDate, endDate);
			userStatus = TenantManagerConstants.STAFF_ACTIVE_STATUS;
		}

		return userStatus;
	}

	private UserEntity getUser(StaffEntity saveStaff, Long projectId) {

		UserEntity userEntity = null;

		if (CollectionUtils.isNotEmpty(saveStaff.getUsersList()) && Objects.nonNull(projectId)) {

			Optional<UserEntity> user = saveStaff.getUsersList().stream()
					.filter(u -> projectId.equals(u.getProjectId())).findFirst();

			if (user.isPresent()) {

				userEntity = user.get();
			}
		}

		return userEntity;
	}

	private StaffEntity existingStaffValidation(StaffVO staffRequest, StaffSaveResponse staffSaveResponse) {

		StaffEntity existingStaff = null;

		if (staffRequest.getStaffId() != null) {

			Optional<StaffEntity> staffEntity = staffRepository.findById(staffRequest.getStaffId());

			if (staffEntity.isPresent()) {

				existingStaff = staffEntity.get();
			}
		}

		if (existingStaff == null) {

			if (StringUtils.isNotBlank(staffRequest.getEmail())) {

				Optional<StaffEntity> staff = staffRepository.findByEmail(staffRequest.getEmail());
				existingStaff = staff.isPresent() ? staff.get() : null;

			} else if (staffRequest.getFirstName() != null && staffRequest.getUser() != null && staffRequest.getUser()
					.getAccountType().equalsIgnoreCase(USER_ACCOUNT_TYPE_SYSTEM)) {

				staffRequest.setEmail(
						null); // system users don't have email and in case email is empty string, it fails unique constraint check
				Optional<StaffEntity> staff = staffRepository.getStaffByFirstName(staffRequest.getFirstName());
				existingStaff = staff.orElse(null);
				existingStaffEntityUpdate(existingStaff, staffRequest, staffSaveResponse);
			}
		}

		return existingStaff;
	}

	private void existingStaffEntityUpdate(StaffEntity existingStaff, StaffVO staffRequest,
			StaffSaveResponse staffSaveResponse) {

		if (existingStaff != null && staffRequest.getStaffId() != null && !existingStaff.getStaffId()
				.equals(staffRequest.getStaffId())) {

			log.info("Trying to update existing staff entity {} with staff id  {}", existingStaff.getStaffId(),
					staffRequest.getStaffId());
			ErrorResponse errorResponse = new ErrorResponse();
			errorResponse.setErrorMessage("Duplicate firstName " + existingStaff.getFirstName() + " found with id "
					+ existingStaff.getStaffId());
			staffSaveResponse.setErrorResponse(errorResponse);
			staffSaveResponse.setStatus(TenantManagerConstants.FAIL);
		}

	}

	public TeamUserResponse getTeamUserInfoBySupervisor(Long userId) {

		TeamUserResponse teamUserResponse = new TeamUserResponse();
		teamUserResponse.setStatus(SUCCESS);

		try {

			// get all team member details reporting to the supervisor across all the teams
			List<TeamUserDetails> teamMemberDetails = teamUserRepository.findAllReportingTeamMemberDetails(userId);

			if (CollectionUtils.isNotEmpty(teamMemberDetails)) {

				Long currentTeamId = teamMemberDetails.getFirst().getTeamId();
				TeamUser currentTeam = new TeamUser(currentTeamId, teamMemberDetails.getFirst().getTeamName());
				teamUserResponse.getTeamUsers().add(currentTeam);

				for (TeamUserDetails teamUserDetails : teamMemberDetails) {

					if (currentTeamId.equals(teamUserDetails.getTeamId())) {

						currentTeam.addUser(getUserModel(teamUserDetails));
					} else {

						currentTeamId = teamUserDetails.getTeamId();
						currentTeam = new TeamUser(currentTeamId, teamUserDetails.getTeamName());
						currentTeam.addUser(getUserModel(teamUserDetails));
						teamUserResponse.getTeamUsers().add(currentTeam);
					}
				}
			}
		} catch (Exception e) {

			log.error("Exception occurred while fetching team member details for supervisor", e);
			teamUserResponse.setStatus(FAIL);
		}

		return teamUserResponse;
	}

	private static UserModel getUserModel(TeamUserDetails teamUserDetails) {

		UserModel userModel = new UserModel();
		userModel.setEmailAddress(teamUserDetails.getEmail());
		userModel.setUserId(teamUserDetails.getUserId());
		userModel.setStaffId(teamUserDetails.getStaffId());
		userModel.setLastName(teamUserDetails.getLastName());
		userModel.setFirstName(teamUserDetails.getFirstName());
		return userModel;
	}

}
