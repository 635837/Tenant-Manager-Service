package com.mars.tenantmanager.services;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mars.tenantmanager.contract.CRMConfiguration;
import com.mars.tenantmanager.contract.ConfigResponse;
import com.mars.tenantmanager.contract.ConfiguredProjects;
import com.mars.tenantmanager.contract.FieldNewVO;
import com.mars.tenantmanager.contract.GridVO;
import com.mars.tenantmanager.contract.PageNewVO;
import com.mars.tenantmanager.contract.PageResponse;
import com.mars.tenantmanager.contract.Pages;
import com.mars.tenantmanager.contract.ProjectBaseResponse;
import com.mars.tenantmanager.contract.ProjectDetailResponse;
import com.mars.tenantmanager.contract.ProjectInfoResponse;
import com.mars.tenantmanager.contract.ProjectList;
import com.mars.tenantmanager.contract.ProjectRolePermissionVO;
import com.mars.tenantmanager.contract.ProjectRoleRequest;
import com.mars.tenantmanager.contract.ProjectVO;
import com.mars.tenantmanager.contract.SectionConfigVO;
import com.mars.tenantmanager.contract.SectionNewVO;
import com.mars.tenantmanager.contract.StaffUserResponse;
import com.mars.tenantmanager.contract.StaffVO;
import com.mars.tenantmanager.contract.TimeWarpOffsetResponse;
import com.mars.tenantmanager.contract.TmAccessResponse;
import com.mars.tenantmanager.contract.TransactionsRequest;
import com.mars.tenantmanager.contract.TransactionsResponse;
import com.mars.tenantmanager.contract.TransactionsVO;
import com.mars.tenantmanager.contract.UiPermissionsVO;
import com.mars.tenantmanager.contract.User;
import com.mars.tenantmanager.contract.UserInfo;
import com.mars.tenantmanager.contract.UserProjectRole;
import com.mars.tenantmanager.contract.UserProjectRoleInfo;
import com.mars.tenantmanager.contract.UserProjectRoleResponse;
import com.mars.tenantmanager.events.EventPublisher;
import com.mars.tenantmanager.events.PublishEvents;
import com.mars.tenantmanager.exception.OperationErrorException;
import com.mars.tenantmanager.exception.TenantNotFoundException;
import com.mars.tenantmanager.model.FieldEntity;
import com.mars.tenantmanager.model.GridColumnEntity;
import com.mars.tenantmanager.model.GridEntity;
import com.mars.tenantmanager.model.PageEntity;
import com.mars.tenantmanager.model.ProjectEntity;
import com.mars.tenantmanager.model.ProjectRoleEntity;
import com.mars.tenantmanager.model.SectionEntity;
import com.mars.tenantmanager.model.StaffEntity;
import com.mars.tenantmanager.model.TransactionsEntity;
import com.mars.tenantmanager.model.UiPermissionsEntity;
import com.mars.tenantmanager.model.UserEntity;
import com.mars.tenantmanager.model.UserProjectRoleEntity;
import com.mars.tenantmanager.model.uiconfig.GridNewEntity;
import com.mars.tenantmanager.model.uiconfig.PageNewEntity;
import com.mars.tenantmanager.model.uiconfig.SectionNewEntity;
import com.mars.tenantmanager.repository.DateFieldRepository;
import com.mars.tenantmanager.repository.DisplayLabelRepository;
import com.mars.tenantmanager.repository.FieldRepository;
import com.mars.tenantmanager.repository.GridColumnPropertiesRepository;
import com.mars.tenantmanager.repository.GridColumnRepository;
import com.mars.tenantmanager.repository.GridRepository;
import com.mars.tenantmanager.repository.PageRepository;
import com.mars.tenantmanager.repository.PageUiConfigRepository;
import com.mars.tenantmanager.repository.ProjectRepository;
import com.mars.tenantmanager.repository.ProjectRolePermissionRepository;
import com.mars.tenantmanager.repository.ProjectRoleRepository;
import com.mars.tenantmanager.repository.SectionRepository;
import com.mars.tenantmanager.repository.StaffRepository;
import com.mars.tenantmanager.repository.TransactionsRepository;
import com.mars.tenantmanager.repository.UiPermissionRepository;
import com.mars.tenantmanager.repository.UserProjectRoleRepository;
import com.mars.tenantmanager.repository.UserRepository;
import com.mars.tenantmanager.util.ConversionUtility;
import com.mars.tenantmanager.util.TMDozerMapper;
import com.mars.tenantmanager.util.UpdateUtility;
import com.maximus.mars.contract.BaseResponse;
import com.maximus.mars.contract.ErrorResponse;
import com.maximus.mars.contract.MarsContext;
import com.maximus.mars.crm.multitenant.model.TimeWarpConfiguration;
import com.maximus.mars.crm.multitenant.service.DateTimeProvider;
import com.maximus.mars.crm.multitenant.service.TimeWarpCustomClockConfigurationService;
import jakarta.annotation.PreDestroy;
import jakarta.persistence.NonUniqueResultException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.dao.IncorrectResultSizeDataAccessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import static com.mars.tenantmanager.util.TenantManagerConstants.APPLICATION_TYPE_CP;
import static com.mars.tenantmanager.util.TenantManagerConstants.APPLICATION_TYPE_TM;
import static com.mars.tenantmanager.util.TenantManagerConstants.DEFAULT_PROJECT_NAME;
import static com.mars.tenantmanager.util.TenantManagerConstants.DELETE_UI_CONFIGURATION_EVENT;
import static com.mars.tenantmanager.util.TenantManagerConstants.FAIL;
import static com.mars.tenantmanager.util.TenantManagerConstants.SECTION;
import static com.mars.tenantmanager.util.TenantManagerConstants.STAFF_ACTIVE_STATUS;
import static com.mars.tenantmanager.util.TenantManagerConstants.STAFF_INACTIVE_STATUS;
import static com.mars.tenantmanager.util.TenantManagerConstants.SUCCESS;
import static java.util.Objects.isNull;
import static java.util.Objects.nonNull;

@Transactional(propagation = Propagation.REQUIRED, noRollbackFor = { Exception.class, OperationErrorException.class,
		IncorrectResultSizeDataAccessException.class, NonUniqueResultException.class })
@Service
@Slf4j
@RequiredArgsConstructor
public class ProjectServiceImpl implements ProjectServices {

	private final TimeWarpCustomClockConfigurationService timeWarpCustomClockConfigurationService;

	private final ProjectRepository projectRepository;

	private final PageRepository pageRepository;

	private final PageUiConfigRepository pageUiConfigRepository;

	private final SectionRepository sectionRepository;

	private final FieldRepository fieldRepository;

	private final GridRepository gridRepository;

	private final DisplayLabelRepository displayLabelRepository;

	private final GridColumnRepository gridColumnRepository;

	private final GridColumnPropertiesRepository gridColumnPropertiesRepository;

	private final DateFieldRepository dateFieldRepository;

	private final UserProjectRoleRepository userProjectRoleRepository;

	private final TMDozerMapper mapper;

	private final StaffRepository staffRepository;

	private final UserRepository userRepository;

	private final ProjectRoleRepository projectRoleRepository;

	private final TransactionsRepository transactionsRepository;

	private final ConversionUtility conversionUtility;

	private final UpdateUtility utility;

	private final ProjectRolePermissionRepository projectRolePermissionRepository;

	private final UiPermissionRepository uiPermissionRepository;

	private final EventPublisher eventPublisher;

	private final PublishEvents publishEvents;

	private final ObjectMapper objectMapper;

	private final ConfiguredProjects configuredProjects;

	private final ExecutorService executor = Executors.newSingleThreadExecutor();

	private static final String FIELD = "field";

	@Override
	public ProjectDetailResponse getProjectById(Long projectId) {

		ProjectDetailResponse response = new ProjectDetailResponse();
		ProjectEntity project = projectRepository.findById(projectId).orElse(null);
		response.setStatus(SUCCESS);

		if (project != null) {

			response.setProjectDetail(project);
		}

		return response;
	}

	@Override
	public PageResponse getPageNamesByProjectId(Long projectId, String pageName) {

		PageResponse response = new PageResponse();
		List<Pages> pagesList = new ArrayList<>();
		List<PageEntity> pageEntityList = pageRepository.getPagesByProjectId(projectId, pageName);

		for (PageEntity p : pageEntityList) {

			Pages page = new Pages();
			page.setPageId(p.getPageId());
			page.setKey(p.getKey());
			page.setProjectId(p.getProjectId());
			pagesList.add(page);
		}

		response.setPages(pagesList);
		response.setStatus(SUCCESS);

		return response;
	}

	@Override
	public CRMConfiguration fetchProjectConfigurationDetails(Long projectId, Long projectRoleId) {

		CRMConfiguration crmConfiguration = new CRMConfiguration();
		List<UiPermissionsEntity> uiPermList = new ArrayList<>();

		try {

			long start = System.currentTimeMillis();
			List<PageNewEntity> pages = pageUiConfigRepository.getPageByProjectId(projectId);
			log.info("Time taken DB fetch {} ", (System.currentTimeMillis() - start / 1000));
			log.info("pages {} ", pages);
			start = System.currentTimeMillis();
			Long permissionGroupId = projectRolePermissionRepository.getPermissionGroupId(projectRoleId);

			if (permissionGroupId != null) {

				uiPermList = uiPermissionRepository.findByPermissionGroupId(permissionGroupId);
			}

			if (!uiPermList.isEmpty()) {

				List<PageNewVO> pagesList = new ArrayList<>();

				pages.parallelStream().forEach(pageEntity -> {

					log.info("Page key {}", pageEntity.getKey());
					PageNewVO pageNewVO = new PageNewVO();
					mapper.map(pageEntity, pageNewVO, true);
					List<UiPermissionsVO> permissions = getPermissionsForObjectByPermissionGroupId("page",
							pageNewVO.getPermissions(), permissionGroupId);

					if (!permissions.isEmpty()) {

						pageNewVO.setPermissions(permissions);
						List<SectionNewVO> sectionList = new ArrayList<>();
						List<SectionNewEntity> sectionSet = pageEntity.getSections();

						sectionSet.forEach(sectionEntity -> {

							SectionNewVO sectionNewVO = new SectionNewVO();
							mapper.map(sectionEntity, sectionNewVO, true);
							List<UiPermissionsVO> sectionPermissions = getPermissionsForObjectByPermissionGroupId(
									SECTION, sectionNewVO.getPermissions(), permissionGroupId);
							sectionNewVO.setPermissions(sectionPermissions);
							List<FieldNewVO> fieldList = sectionEntity.getFields().stream().map(fieldNewEntity -> {
								FieldNewVO fieldNewVO = new FieldNewVO();
								mapper.map(fieldNewEntity, fieldNewVO, true);
								List<UiPermissionsVO> fieldPermissions = getPermissionsForObjectByPermissionGroupId(
										FIELD, fieldNewVO.getPermissions(), permissionGroupId);
								fieldNewVO.setPermissions(fieldPermissions);
								return fieldNewVO;
							}).toList();

							List<GridVO> gridList = new ArrayList<>();
							List<GridNewEntity> gridSet = sectionEntity.getGrids();
							getGridPermission(gridSet, gridList, permissionGroupId);
							sectionNewVO.setGrids(gridList);
							sectionNewVO.setFields(fieldList);
							sectionList.add(sectionNewVO);
						});

						pageNewVO.setSections(sectionList);
						pagesList.add(pageNewVO);
					}
				});

				log.info("Time taken end {} ", (System.currentTimeMillis() - start / 1000));
				crmConfiguration.setPages(pagesList);
				crmConfiguration.setStatus(SUCCESS);
			}

		} catch (Exception ex) {

			log.error("Exception in fetchProjectConfigurationDetails() -> ", ex);
			crmConfiguration.setStatus(FAIL);
			ErrorResponse errorResponse = new ErrorResponse();
			errorResponse.setErrorCode("Permissions are not set for the role.");
			log.info("error response-->>{}", errorResponse);
			crmConfiguration.setErrorResponse(errorResponse);
		}

		return crmConfiguration;
	}

	private void getGridPermission(List<GridNewEntity> gridSet, List<GridVO> gridList, Long permissionGroupId) {

		for (GridNewEntity gridEntity : gridSet) {

			GridVO gridVO = new GridVO();
			mapper.map(gridEntity, gridVO, true);
			List<UiPermissionsVO> gridPermissions = getPermissionsForObjectByPermissionGroupId("grid",
					gridVO.getPermissions(), permissionGroupId);
			gridVO.setPermissions(gridPermissions);
			gridList.add(gridVO);
		}
	}

	private List<UiPermissionsVO> getPermissionsForObjectByPermissionGroupId(String objectType,
			List<UiPermissionsVO> permissions, Long permissionGroupId) {

		List<UiPermissionsVO> tempPermissions = new ArrayList<>();

		permissions.parallelStream().forEach(uiPermissionsVO -> {

			if (uiPermissionsVO.getPermissionGroupId() != null && (uiPermissionsVO.getObjectType().equals(objectType)
					&& uiPermissionsVO.getPermissionGroupId().equals(permissionGroupId))) {

				tempPermissions.add(uiPermissionsVO);
			}
		});

		return tempPermissions;
	}

	@Override
	public byte[] getConfigJson(Long projectId, Long projectRoleId) {

		try {

			return objectMapper.writeValueAsBytes(fetchProjectConfigurationDetails(projectId, projectRoleId));

		} catch (JsonProcessingException e) {

			log.error("Exception in getConfigJson() -> ", e);
		}

		return new byte[0];
	}

	@Override
	public ProjectBaseResponse getProjects(String emailId) {

		ProjectBaseResponse baseResponse = new ProjectBaseResponse();
		baseResponse.setStatus(FAIL);

		List<ProjectList> projectList;

		try {

			if (emailId != null) {

				if (!emailId.contains("@")) {

					StaffEntity staffEntity = staffRepository.findByMaxId(emailId).orElse(null);
					emailId = staffEntity.getEmail();
				}

				final String email = emailId;
				projectList = projectRepository.getProjects(email);
				baseResponse.setListProjects(projectList);

				projectList.forEach(project -> {

					UserInfo userInfo = userRepository.getUserInfoByEmailAndProjectIdAndApplicationType(email,
							project.getProjectId(), APPLICATION_TYPE_CP).orElse(null);

					if (userInfo != null) {

						List<UserProjectRoleInfo> userProjectRoleInfoList = userProjectRoleRepository.getUserProjectRoles(
								userInfo.getUserId());
						userInfo.setUserProjectRoleInfo(userProjectRoleInfoList);
						project.setUserInfo(userInfo);
					}
				});

				baseResponse.setStatus(SUCCESS);
			}

		} catch (Exception ex) {

			log.error("Exception in getProjects() -> ", ex);
		}

		return baseResponse;
	}

	void updateLoginExpiryDate(UserEntity user, String projectName, String traceId) {

		user.setLoginExpiryDate(DateTimeProvider.get().timeNow().toLocalDate()
				.plusDays(getMaxInactiveDaysAllowedByProject(projectName)));
		user.setLoginExpiryDate(getLesserEffectiveDate(user));
		log.info("updateLoginExpiryDate - before User Entity {}", user);

		userRepository.save(user);

		log.info("updateLoginExpiryDate - after User Entity {}", user);

		eventPublisher.generateUserAndStaffUpdateEvents(user, true, true, traceId, projectName);
	}

	private void inactivateUser(UserEntity user, String projectName, String traceId) {

		if (nonNull(user) && STAFF_ACTIVE_STATUS.equalsIgnoreCase(user.getUserStatus())) {

			user.setInactivateReason("Due to Inactivity");
			user.setUserStatus(STAFF_INACTIVE_STATUS);
			LocalDate lesserEffectiveDate = getLesserEffectiveDate(user);
			user.setEndDate(lesserEffectiveDate);
			user.setLoginExpiryDate(lesserEffectiveDate);
			log.info("inactivateUser - before User Entity {}", user);
			userRepository.save(user);
			log.info("inactivateUser - after User Entity {}", user);

			eventPublisher.generateUserAndStaffUpdateEvents(user, true, true, traceId, projectName);
		}
	}

	boolean isActiveUser(UserEntity user) {

		boolean isActive = false;

		if (nonNull(user)) {

			if ("System".equals(user.getAccountType())) {

				isActive = true;

			} else {

				if (STAFF_ACTIVE_STATUS.equalsIgnoreCase(user.getUserStatus())) {

					if (isNull(user.getEndDate()) && isNull(user.getLoginExpiryDate())) {

						isActive = true;

					} else {

						LocalDate lesserEffectiveDate = getLesserEffectiveDate(user);
						isActive = DateTimeProvider.get().timeNow().toLocalDate().minusDays(1L)
								.isBefore(lesserEffectiveDate);
					}
				}
			}
		}

		log.info("isActive ------ {}", isActive);

		return isActive;
	}

	LocalDate getLesserEffectiveDate(UserEntity user) {

		LocalDate result = user.getEndDate();

		if (isNull(result)) {

			result = user.getLoginExpiryDate();

		} else {

			if (nonNull(user.getLoginExpiryDate()) && user.getLoginExpiryDate().isBefore(result)) {

				result = user.getLoginExpiryDate();
			}
		}

		return result;
	}

	@Override
	public UserProjectRoleResponse fetchUsers(String emailId, Long projectId, String traceId, String accessToken) {

		UserProjectRoleResponse userProjectResponse = new UserProjectRoleResponse();
		userProjectResponse.setStatus(FAIL);
		log.info("HEADER_AUTHORIZATION {}", accessToken);
		StaffUserResponse response = new StaffUserResponse();
		StaffEntity staff;

		try {

			if (!emailId.contains("@")) {

				StaffEntity staffEntity = staffRepository.findByMaxId(emailId).orElse(null);
				emailId = staffEntity.getEmail();
			}

			staff = emailId != null ? staffRepository.getStaffByEmail(emailId).orElse(null) : null;

			if (nonNull(staff)) {

				Optional<UserEntity> userEntityOptional = userRepository.findByStaffIdAndProjectIdAndApplicationType(staff.getStaffId(),
						projectId, APPLICATION_TYPE_CP);
				UserEntity userEntity = userEntityOptional.orElse(null);

				if (nonNull(userEntity)) {

					if (isActiveUser(userEntity)) {

						StaffVO staffVO = new StaffVO();
						mapper.map(staff, staffVO, true);
						response.setStatus(SUCCESS);
						User user = conversionUtility.mapUserEntityToUser(userEntity);
						staffVO.setUser(user);
						response.setStaffVO(staffVO);
						List<ProjectRoleEntity> projectRoles = projectRoleRepository.getUserRolesByUserId(
								userEntity.getUserId(), DateTimeProvider.get().timeNow().toLocalDate());

						userProjectRoleSet(projectRoles, response, userEntity.getUserId());

						updateLoginExpiryDate(userEntity, null, traceId);

						checkUserRoleStatus(userProjectResponse, userEntity);

					} else {

						inactivateUser(userEntity, null, traceId);
						userProjectResponse.setErrorResponse(getInactiveError());
					}
				}

				if (userProjectResponse.getStatus().equals(SUCCESS)) {

					userProjectResponse.setStatus(SUCCESS);
					userProjectResponse.setUser(response);

				} else {

					ErrorResponse errorResponse = new ErrorResponse();
					errorResponse.setErrorMessage("The Role you are trying to access is not accessible ");
					userProjectResponse.setErrorResponse(errorResponse);
					userProjectResponse.setStatus(FAIL);
				}
			}

		} catch (Exception ex) {

			log.error("Exception in fetchUsers() -> ", ex);
		}

		return userProjectResponse;
	}

	private void checkUserRoleStatus(UserProjectRoleResponse userProjectResponse, UserEntity userEntity) {

		List<UserProjectRoleEntity> userProjectRole = userProjectRoleRepository.getUserProjectRolesById(
				userEntity.getUserId(), userEntity.getProjectId());
		log.info("userProjectRole {}", userProjectRole);

		if (userProjectRole != null) {

			for (UserProjectRoleEntity userProjectRole1 : userProjectRole) {

				if (userProjectRole1.getIsDefault().equals(true)) {

					LocalDate currentDate = DateTimeProvider.get().timeNow().toLocalDate();
					log.info("userRole.getStartDate() {}", userProjectRole1.getStartDate());
					log.info("userRole.getEndDate() {}", userProjectRole1.getEndDate());

					if (userProjectRole1.getStartDate().isAfter(currentDate) || (userProjectRole1.getEndDate() != null
							&& userProjectRole1.getEndDate().isBefore(currentDate))) {

						log.info("access denied {}", userProjectRole1.getProjectRoleId());
						userProjectResponse.setStatus(FAIL);

					} else {

						userProjectResponse.setStatus(SUCCESS);
					}
				}
			}
		}
	}

	private ErrorResponse getInactiveError() {

		ErrorResponse errorResponse = new ErrorResponse();
		errorResponse.setErrorCode("User has been inactive for more than threshold period of time");

		return errorResponse;
	}

	private void userProjectRoleSet(List<ProjectRoleEntity> projectRoles, StaffUserResponse response, Long userId) {

		List<ProjectRoleRequest> projectRoleRequestList = new ArrayList<>();

		if (projectRoles != null && !projectRoles.isEmpty()) {

			for (ProjectRoleEntity pr : projectRoles) {

				if (pr.getUserProjectRoles() != null && !pr.getUserProjectRoles().isEmpty()) {

					ProjectRoleRequest projectRoleVo = new ProjectRoleRequest();
					projectRoleVo.setProjectRoleId(pr.getProjectRoleId());
					projectRoleVo.setProjectId(pr.getProjectId());
					projectRoleVo.setRoleDesc(pr.getRoleDesc());
					projectRoleVo.setRoleName(pr.getRoleName());
					projectRoleVo.setStartDate(pr.getStartDate());
					projectRoleVo.setEndDate(pr.getEndDate());
					projectRoleVo.setActiveInd(pr.getActiveInd()); // end Project role assignment

					List<UserProjectRole> userProjectRoleSet = new ArrayList<>();

					pr.getUserProjectRoles().forEach(userProjectRoleEntity -> {

						if (userProjectRoleEntity.getUserId() != null && userProjectRoleEntity.getUserId()
								.equals(userId)) {

							UserProjectRole userProjectRole = new UserProjectRole();
							userProjectRole.setUserProjectRoleId(userProjectRoleEntity.getUserProjectRoleId());
							userProjectRole.setUserId(userProjectRoleEntity.getUserId());
							userProjectRole.setIsDefault(userProjectRoleEntity.getIsDefault());
							userProjectRole.setStartDate(userProjectRoleEntity.getStartDate());
							userProjectRole.setEndDate(userProjectRoleEntity.getEndDate());
							userProjectRoleSet.add(userProjectRole);
						}
					});

					projectRoleVo.setUserProjectRoles(userProjectRoleSet); // end UserProjectRole assignment
					log.info("userProjectRoleSet size-->>{}", userProjectRoleSet.size());

					List<ProjectRolePermissionVO> projectRolePermission = new ArrayList<>();

					pr.getProjectRolePermission().forEach(projectRolePermissionEntity -> {

						ProjectRolePermissionVO projectRolePermissionVO = new ProjectRolePermissionVO();
						projectRolePermissionVO.setProjectRoleId(projectRolePermissionEntity.getProjectRoleId());
						projectRolePermissionVO.setProjectRolePermissionId(
								projectRolePermissionEntity.getProjectRolePermissionId());
						projectRolePermissionVO.setPermissionGroupId(
								projectRolePermissionEntity.getPermissionGroupId());
						projectRolePermissionVO.setPermissionType(projectRolePermissionEntity.getPermissionType());
						projectRolePermission.add(projectRolePermissionVO);
					});

					projectRoleVo.setProjectRolePermission(projectRolePermission);
					// assignment
					log.info("projectRolePermissionSet size-->>{}", projectRolePermission.size());

					projectRoleRequestList.add(projectRoleVo);
				}
			}

			response.setProjectRole(projectRoleRequestList);
		}
	}

	public String getProjectName(Long userId) {

		return projectRepository.fetchByUserId(userId);
	}

	@Override
	public ProjectInfoResponse getProjectInfoById(Long projectId) {

		ProjectInfoResponse projectInfoResponse = new ProjectInfoResponse();

		try {

			ProjectEntity projectEntity = projectRepository.findByProjectId(projectId).orElse(null);

			if (null == projectEntity)
				throw new TenantNotFoundException("projectId (" + projectId + ") not found");

			ProjectVO projectVO = new ProjectVO();
			mapper.map(projectEntity, projectVO, true);
			projectInfoResponse.setProject(projectVO);
			projectInfoResponse.setStatus(SUCCESS);

		} catch (Exception ex) {

			log.error("Exception in getProjectInfoById() -> ", ex);
			projectInfoResponse.setStatus(FAIL);
		}

		return projectInfoResponse;
	}

	@Override
	public ProjectInfoResponse getProjectInfoByName(String projectName) {

		ProjectInfoResponse projectInfoResponse = new ProjectInfoResponse();

		try {

			ProjectEntity projectEntity = projectRepository.findByProjectName(projectName).orElse(null);

			if (null == projectEntity)
				throw new TenantNotFoundException("projectName (" + projectName + ") not found");

			ProjectVO projectVO = new ProjectVO();
			mapper.map(projectEntity, projectVO, true);
			projectInfoResponse.setProject(projectVO);
			projectInfoResponse.setStatus(SUCCESS);

		} catch (Exception ex) {

			log.error("Exception in getProjectInfoByName() -> ", ex);
			projectInfoResponse.setStatus(FAIL);
		}

		return projectInfoResponse;
	}

	@Override
	public TmAccessResponse validateTmUserAccess(String maxId, String oneloginJWTToken, String traceId,
			boolean generateToken) {

		TmAccessResponse tmAccessResponse = new TmAccessResponse();
		tmAccessResponse.setStatus(FAIL);

		try {

			if (maxId != null) {

				StaffEntity staffEntity;

				if (maxId.contains("@")) {

					Optional<StaffEntity> staff = staffRepository.findByEmail(maxId);
					staffEntity = staff.isPresent() ? staff.get() : null;

				} else {

					staffEntity = staffRepository.findByMaxId(maxId).orElse(null);
				}

				if (staffEntity != null) {

					UserEntity userEntity = userRepository.getTenantManagerUser(staffEntity.getStaffId(),
							APPLICATION_TYPE_TM).orElse(null);

					if (userEntity != null) {

						if (StringUtils.isBlank(MarsContext.getUserId())) {

							MarsContext.setUserId(String.valueOf(userEntity.getUserId()));
						}

						updateUser(userEntity, staffEntity, tmAccessResponse, generateToken, traceId);
					}
				}

			} else {

				log.error("Failed reason with no maxId");
			}

		} catch (Exception ex) {

			log.error("Exception in validateTmUserAccess() -> ", ex);
		}

		return tmAccessResponse;
	}

	private void updateUser(UserEntity userEntity, StaffEntity staffEntity, TmAccessResponse tmAccessResponse,
			boolean generateToken, String traceId) {

		if (isActiveUser(userEntity)) {

			User user = conversionUtility.mapUserEntityToUser(userEntity);
			tmAccessResponse.setUser(user);

			if (generateToken) {

				tmAccessResponse.setAccessToken(
						ProjectIdRoleIdHeaderUtil.createHeadersForProjectIdAndRoleId(null, null));
			}

			StaffVO staffVo = new StaffVO();
			mapper.map(staffEntity, staffVo, true);
			tmAccessResponse.setStaff(staffVo);
			tmAccessResponse.setStatus(SUCCESS);
			updateLoginExpiryDate(userEntity, DEFAULT_PROJECT_NAME, traceId);

		} else {

			inactivateUser(userEntity, DEFAULT_PROJECT_NAME, traceId);
			tmAccessResponse.setErrorResponse(getInactiveError());
		}
	}

	private Integer getMaxInactiveDaysAllowedByProject(String projectName) {

		Map<String, Integer> maxDaysAllowedMap = configuredProjects.getMaxInactiveDaysAllowed();
		Integer maxDays = maxDaysAllowedMap.get("default");
		log.info("projectName ========== {}", projectName);
		log.info("maxInactiveDaysAllowed ========== {}", maxDays);

		if (maxDaysAllowedMap.containsKey(projectName)) {

			maxDays = maxDaysAllowedMap.get(projectName);
		}

		return maxDays;
	}

	@Override
	public ConfigResponse fetchConfiguration(Long projectId) {

		ConfigResponse configResponse = new ConfigResponse();
		log.info("get pageConfigRepository by project id ");
		List<PageEntity> pageEntities = pageRepository.getPageByProjectId(projectId);
		List<PageNewVO> pageVolist = new ArrayList<>();

		pageEntities.forEach(pageEntity -> {

			PageNewVO page = new PageNewVO();
			page.setPageId(pageEntity.getPageId());
			page.setKey(pageEntity.getKey());
			page.setName(pageEntity.getName());
			page.setProjectId(pageEntity.getProjectId());
			List<UiPermissionsVO> permissionList = new ArrayList<>();

			pageEntity.getPermissions().forEach(permission -> {

				if (permission.getObjectId().equals(pageEntity.getPageId()) && permission.getObjectType()
						.equalsIgnoreCase("page")) {

					UiPermissionsVO uiPermissionsVO = new UiPermissionsVO();
					mapper.map(permission, uiPermissionsVO, true);
					permissionList.add(uiPermissionsVO);
				}
			});

			page.setPermissions(permissionList);
			pageVolist.add(page);
		});

		pageVolist.sort(Comparator.comparing(PageNewVO::getKey));
		configResponse.setPages(pageVolist);
		configResponse.setStatus(SUCCESS);

		return configResponse;
	}

	@Override
	public ConfigResponse fetchPageConfiguration(Long pageId) {

		ConfigResponse configResponse = new ConfigResponse();
		List<SectionEntity> sectionSet = sectionRepository.getSectionsByPage(pageId);

		if (sectionSet != null && !sectionSet.isEmpty()) {

			List<SectionConfigVO> sectionVoList = new ArrayList<>();

			sectionSet.forEach(sectionEntity -> {

				SectionConfigVO sectionConfigVO = new SectionConfigVO();
				sectionConfigVO.setKey(sectionEntity.getKey());
				sectionConfigVO.setSectionId(sectionEntity.getSectionId());
				sectionConfigVO.setName(sectionEntity.getName());
				sectionConfigVO.setPageId(sectionEntity.getPageId());
				List<UiPermissionsVO> permissionList = new ArrayList<>();

				sectionEntity.getPermissions().forEach(permission -> {

					if (permission.getObjectId().equals(sectionEntity.getSectionId()) && permission.getObjectType()
							.equalsIgnoreCase(SECTION)) {

						UiPermissionsVO uiPermissionsVO = new UiPermissionsVO();
						mapper.map(permission, uiPermissionsVO, true);
						permissionList.add(uiPermissionsVO);
					}
				});

				sectionConfigVO.setPermissions(permissionList);
				sectionVoList.add(sectionConfigVO);
			});

			sectionVoList.sort(Comparator.comparing(SectionConfigVO::getKey));
			configResponse.setSections(sectionVoList);
			log.info("finished fetchPageConfiguration by pageId");
			configResponse.setStatus(SUCCESS);

		} else {

			configResponse.setStatus(FAIL);
		}

		return configResponse;
	}

	@Override
	public ConfigResponse fetchSectionConfiguration(Long sectionId) {

		ConfigResponse configResponse = new ConfigResponse();
		SectionEntity sectionEntity = sectionRepository.findById(sectionId).orElse(null);

		if (sectionEntity != null) {

			SectionNewVO sectionVO = new SectionNewVO();
			mapper.map(sectionEntity, sectionVO, true);
			log.info("Fields size {}", sectionVO.getFields().size());
			log.info("Grids size {}", sectionVO.getGrids().size());
			sectionVO.getFields().sort(Comparator.comparing(FieldNewVO::getKey));

			List<UiPermissionsVO> sectionPermissionList = new ArrayList<>();
			removeDuplicateId(sectionPermissionList, sectionVO);
			sectionVO.setPermissions(sectionPermissionList);

			sectionVO.getFields().forEach(field -> {// This is added to remove the duplicate id of different objectType

				List<UiPermissionsVO> fieldPermissionList = new ArrayList<>();

				field.getPermissions().forEach(permissionField -> {

					if (permissionField.getObjectId().equals(field.getFieldId()) && permissionField.getObjectType()
							.equalsIgnoreCase(FIELD)) {

						UiPermissionsVO uiPermissionsVOField = new UiPermissionsVO();
						mapper.map(permissionField, uiPermissionsVOField);
						fieldPermissionList.add(uiPermissionsVOField);
					}
				});

				field.setPermissions(fieldPermissionList);
			});

			sectionVO.getGrids().forEach(grid -> { // This is added to remove the duplicate id of different objectType

				List<UiPermissionsVO> gridPermissionList = new ArrayList<>();
				grid.getPermissions().forEach(permissionGrid -> {

					if (permissionGrid.getObjectId().equals(grid.getGridId()) && permissionGrid.getObjectType()
							.equalsIgnoreCase("grid")) {

						UiPermissionsVO uiPermissionsVOGrid = new UiPermissionsVO();
						mapper.map(permissionGrid, uiPermissionsVOGrid);
						gridPermissionList.add(uiPermissionsVOGrid);
					}
				});
				grid.setPermissions(gridPermissionList);
			});

			configResponse.setFieldsAndGrid(sectionVO);
			configResponse.setStatus(SUCCESS);

		} else {

			configResponse.setStatus(FAIL);
		}

		return configResponse;
	}

	private void removeDuplicateId(List<UiPermissionsVO> sectionPermissionList, SectionNewVO sectionVO) {

		sectionVO.getPermissions().forEach(permission -> { // This is added to remove the duplicate id of different

			// objectType
			if (permission.getObjectId().equals(sectionVO.getSectionId()) && permission.getObjectType()
					.equalsIgnoreCase(SECTION)) {

				UiPermissionsVO uiPermissionsVO = new UiPermissionsVO();
				mapper.map(permission, uiPermissionsVO);
				sectionPermissionList.add(uiPermissionsVO);
			}
		});
	}

	@Override
	public TransactionsResponse saveTransactionDetail(TransactionsRequest transactionsVO, String projectName) {

		TransactionsResponse transactionsResponse = new TransactionsResponse();

		try {

			Long projectId = projectRepository.fetchIdByProjectName(projectName);
			int leftLimit = 97;
			int rightLimit = 122;
			int targetStringLength = 10;
			String csrfToken = new SecureRandom().ints(leftLimit, rightLimit + 1).limit(targetStringLength)
					.collect(StringBuilder::new, StringBuilder::appendCodePoint, StringBuilder::append).toString();
			TransactionsVO transactions = new TransactionsVO();

			TransactionsEntity transactionsEntity = new TransactionsEntity();
			transactionsEntity.setCorelationId(csrfToken);
			transactionsEntity.setModuleName(transactionsVO.getModuleName());
			transactionsEntity.setTransactionType(transactionsVO.getTransactionType());
			transactionsEntity.setFileName(transactionsVO.getFileName());
			transactionsEntity.setStatus("In-Progress");
			transactionsEntity.setProjectId(projectId);
			transactionsEntity = transactionsRepository.save(transactionsEntity);
			mapper.map(transactionsEntity, transactions, true);
			transactionsResponse.setTransaction(transactions);
			transactionsResponse.setStatus(SUCCESS);

		} catch (Exception ex) {

			transactionsResponse.setStatus(FAIL);
		}

		return transactionsResponse;
	}

	@Override
	@Transactional
	public List<Map<String, Object>> fetchAllFields(String projectName) {

		return fieldRepository.fetchFieldsByProjectId(projectRepository.fetchIdByProjectName(projectName));
	}

	@Override
	public List<Map<String, Object>> fetchFieldInfoByFieldName(String projectName, String fieldName) {

		return fieldRepository.fetchFieldsByFieldName(projectRepository.fetchIdByProjectName(projectName), fieldName);
	}

	@Override
	public BaseResponse deleteConfig(Long projectId, String traceId) {

		BaseResponse response = new BaseResponse();

		try {

			if (projectId != null) {

				List<Long> pageIds = pageRepository.getPageIds(projectId);

				List<Long> sectionIds = null;
				List<Long> gridIds = null;
				List<Long> fieldIds = null;
				List<Long> gridColumnIds = null;

				if (pageIds != null && !pageIds.isEmpty()) {

					List<SectionEntity> sectionEntity = sectionRepository.findByPageIdIn(pageIds);

					sectionIds = sectionEntity.parallelStream().map(SectionEntity::getSectionId).toList();
				}

				if (sectionIds != null && !sectionIds.isEmpty()) {

					List<GridEntity> gridEntity = gridRepository.findBySectionIdIn(sectionIds);

					gridIds = gridEntity.parallelStream().map(GridEntity::getGridId).toList();

					List<FieldEntity> fieldEntity = fieldRepository.findBySectionIdIn(sectionIds);

					fieldIds = fieldEntity.parallelStream().map(FieldEntity::getFieldId).toList();
				}

				if (gridIds != null && !gridIds.isEmpty()) {

					List<GridColumnEntity> gridColumnEntity = gridColumnRepository.findByGridIdIn(gridIds);

					gridColumnIds = gridColumnEntity.parallelStream().map(GridColumnEntity::getGridColumnId).toList();
				}

				String proName = projectRepository.getProjectName(projectId);
				deleteConfigExt(gridIds, sectionIds, pageIds, projectId, fieldIds, gridColumnIds);
				log.info("Event for delete started");

				executor.submit(() -> {

					utility.resetMultiTenantRequestContext();
					String threadName = Thread.currentThread().getName();
					Thread.currentThread().setName(proName + projectId);
					publishEvents.publishEventsToTopic(projectId, projectId, DELETE_UI_CONFIGURATION_EVENT, proName,
							traceId);
					Thread.currentThread().setName(threadName);
				});

				response.setStatus(SUCCESS);

				return response;
			}

		} catch (Exception e) {

			response.setStatus(FAIL);
			log.error("Exception in deleteConfig() -> ", e);
		}

		response.setStatus(FAIL);

		return response;
	}

	private void deleteConfigExt(List<Long> gridIds, List<Long> sectionIds, List<Long> pageIds, Long projectId,
			List<Long> fieldIds, List<Long> gridColumnIds) {

		if (gridColumnIds != null && !gridColumnIds.isEmpty()) {

			for (Long gridColumnId : gridColumnIds) {

				uiPermissionRepository.deleteUiPermissionsByObjectId(gridColumnId);
				gridColumnPropertiesRepository.deleteByGridColumnId(gridColumnId);
			}
		}

		if (gridIds != null && !gridIds.isEmpty()) {

			for (Long gridId : gridIds) {

				uiPermissionRepository.deleteUiPermissionsByObjectId(gridId);
				gridColumnRepository.deleteByGridId(gridId);
			}
		}

		deleteConfigurations(sectionIds, fieldIds);

		if (pageIds != null && !pageIds.isEmpty()) {

			for (Long pageId : pageIds) {

				uiPermissionRepository.deleteUiPermissionsByObjectId(pageId);
				sectionRepository.deleteByPageId(pageId);
			}

			pageRepository.deleteByProjectId(projectId);
		}
	}

	private void deleteConfigurations(List<Long> sectionIds, List<Long> fieldIds) {

		if (fieldIds != null && !fieldIds.isEmpty()) {

			for (Long fieldId : fieldIds) {

				uiPermissionRepository.deleteUiPermissionsByObjectId(fieldId);
				displayLabelRepository.deleteByFieldId(fieldId);
				dateFieldRepository.deleteByFieldId(fieldId);
			}
		}

		if (sectionIds != null && !sectionIds.isEmpty()) {

			for (Long sectionId : sectionIds) {

				uiPermissionRepository.deleteUiPermissionsByObjectId(sectionId);
				displayLabelRepository.deleteBySectionId(sectionId);
				gridRepository.deleteBySectionId(sectionId);
				fieldRepository.deleteBySectionId(sectionId);
			}
		}
	}

	public TimeWarpOffsetResponse getTimeWarpOffset(String projectName) {

		TimeWarpOffsetResponse timeWarpOffsetResponse = new TimeWarpOffsetResponse();
		final Optional<TimeWarpConfiguration> timeWarpConfiguration = timeWarpCustomClockConfigurationService.get(
				projectName);
		Long offsetDays = 0L;

		// if time warp enabled then set offset
		if (timeWarpConfiguration.isPresent() && timeWarpConfiguration.get().isEnabled()
				&& null != timeWarpConfiguration.get().getOffsetDays()) {

			offsetDays = timeWarpConfiguration.get().getOffsetDays();
			log.debug("time-warp is enabled for {} with offset: {} ", projectName, offsetDays);
		}

		timeWarpOffsetResponse.setOffsetDays(offsetDays);

		return timeWarpOffsetResponse;
	}

	@PreDestroy
	public void shutdown() {

		// needed to avoid resource leak
		executor.shutdown();
	}

}
