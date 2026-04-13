package com.mars.tenantmanager.services;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mars.tenantmanager.contract.FilteredRoleVO;
import com.mars.tenantmanager.contract.ProjectRoleCommonResponse;
import com.mars.tenantmanager.contract.ProjectRolePermissionResponse;
import com.mars.tenantmanager.contract.ProjectRoleRequest;
import com.mars.tenantmanager.contract.ProjectRoleResponse;
import com.mars.tenantmanager.contract.ProjectRoles;
import com.mars.tenantmanager.contract.ProjectRolesAutoCompleteCommonResponse;
import com.mars.tenantmanager.contract.ProjectRolesVO;
import com.mars.tenantmanager.contract.RoleResponse;
import com.mars.tenantmanager.contract.RoleSearchResponse;
import com.mars.tenantmanager.contract.RoleVO;
import com.mars.tenantmanager.contract.TaskTypePermissionGroup;
import com.mars.tenantmanager.contract.TaskTypePermissionGroupRequest;
import com.mars.tenantmanager.contract.UserProjectRoleEventVO;
import com.mars.tenantmanager.contract.UserProjectRoleRequest;
import com.mars.tenantmanager.contract.UserProjectRoleVO;
import com.mars.tenantmanager.events.EventPublisher;
import com.mars.tenantmanager.model.PermissionGroupEntity;
import com.mars.tenantmanager.model.ProjectRoleEntity;
import com.mars.tenantmanager.model.ProjectRolePermissionEntity;
import com.mars.tenantmanager.model.UserProjectRoleEntity;
import com.mars.tenantmanager.repository.PermissionRepository;
import com.mars.tenantmanager.repository.ProjectRolePermissionRepository;
import com.mars.tenantmanager.repository.ProjectRoleRepository;
import com.mars.tenantmanager.repository.ProjectRoleSpecification;
import com.mars.tenantmanager.repository.StaffRepository;
import com.mars.tenantmanager.repository.UserProjectRoleRepository;
import com.mars.tenantmanager.repository.UserRepository;
import com.mars.tenantmanager.util.ConversionUtility;
import com.mars.tenantmanager.util.TMDozerMapper;
import com.mars.tenantmanager.util.TenantManagerConstants;
import com.mars.tenantmanager.util.UpdateUtility;
import com.maximus.mars.contract.ErrorResponse;
import com.maximus.mars.contract.ValidationError;
import com.maximus.mars.crm.multitenant.service.DateTimeProvider;
import jakarta.annotation.PreDestroy;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import static com.mars.tenantmanager.util.ConversionUtility.dateToZonedDateTime;
import static com.mars.tenantmanager.util.TenantManagerConstants.APPLICATION_TYPE_CP;
import static com.mars.tenantmanager.util.TenantManagerConstants.ROLE_STATUS_ACTIVE;
import static com.mars.tenantmanager.util.TenantManagerConstants.ROLE_STATUS_INACTIVE;

@Service
@Transactional(propagation = Propagation.REQUIRED, noRollbackFor = Exception.class)
@Slf4j
@RequiredArgsConstructor
public class ProjectRoleService {

	private final ProjectRoleRepository projectRoleRepository;

	private final UserProjectRoleRepository userProjectRoleRepository;

	private final PermissionRepository permissionRepository;

	private final ProjectRolePermissionRepository projectRolePermissionRepository;

	private final ConversionUtility cUtility;

	private final TMDozerMapper mapper;

	private final StaffRepository staffRepository;

	private final UserRepository userRepository;

	private final UpdateUtility utility;

	private final TMAuditService auditService;

	private final ObjectMapper objectMapper;

	private final RestTemplate restTemplate;

	private final EventPublisher eventPublisher;

	@Value("${taskTemplateUrl}")
	private String taskTemplateUrl;

	private final ExecutorService executor = Executors.newSingleThreadExecutor();

	@CacheEvict(cacheNames = { "rolesByProject" }, allEntries = true, cacheManager = "tenantUnawareCacheManager")
	public ProjectRoleCommonResponse saveProjectRoles(ProjectRoleRequest projectRoleRequest, String traceId) {

		ProjectRoleEntity existingProjectRole = projectRoleRepository.findRoleByProjectId(
				projectRoleRequest.getProjectId(), projectRoleRequest.getRoleName()).orElse(null);
		ProjectRoleCommonResponse projectRoleSaveResponse;
		ProjectRolesVO projectRoleEventResponse = new ProjectRolesVO();
		Pair<String, Boolean> statusAndInd = calculateStatusAndSetInd(projectRoleRequest);

		if (existingProjectRole != null) {

			projectRoleSaveResponse = saveOrUpdateRoles(projectRoleRequest, existingProjectRole, statusAndInd, traceId);

		} else {

			ProjectRoleEntity newProjectRole = new ProjectRoleEntity();
			mapper.map(projectRoleRequest, newProjectRole);
			log.info("--------------------------------------- {}  ", newProjectRole.getUserProjectRoles());
			newProjectRole = saveProjectRoleAndPermissions(newProjectRole);
			projectRoleSaveResponse = createProjectResponse(newProjectRole);
			mapper.map(newProjectRole, projectRoleEventResponse, true);
			projectRoleEventResponse.setRoleStatus(statusAndInd.getLeft());
			projectRoleEventResponse.setActiveInd(statusAndInd.getRight());
			eventPublisher.roleSaveUpdateEvent(projectRoleRequest, projectRoleEventResponse, traceId);
		}

		return projectRoleSaveResponse;
	}

	private ProjectRoleEntity saveProjectRoleAndPermissions(ProjectRoleEntity projectRole) {

		ProjectRoleEntity savedProjectRole = projectRoleRepository.save(projectRole);

		List<ProjectRolePermissionEntity> projectRolePermissionEntityList = Optional.ofNullable(
						projectRolePermissionRepository.findByProjectRoleId(projectRole.getProjectRoleId()))
				.orElse(Collections.emptyList());
		log.info("projectRolePermissionEntityList {}", projectRolePermissionEntityList);

		if (projectRolePermissionEntityList.isEmpty() && validateDuplicatePermissionGrp(projectRole).isEmpty()) {

			createPermission(projectRole, savedProjectRole);

		} else {

			List<TaskTypePermissionGroup> taskTypePermissionGroups = new ArrayList<>();

			for (ProjectRolePermissionEntity projectRolePermissionEntity : projectRolePermissionEntityList) {

				if (projectRolePermissionEntity.getProjectRoleId().equals(projectRole.getProjectRoleId())) {

					updatePermission(projectRolePermissionEntity, projectRole, taskTypePermissionGroups);
				}
			}

			executor.submit(() -> {

				if (!taskTypePermissionGroups.isEmpty()) {

					/* Call Task template API to Update Role Permission with Role name */
					utility.resetMultiTenantRequestContext();
					String projectName = utility.getProjectName(projectRole.getProjectId());
					taskTypePermissionsGroupUpdate(taskTypePermissionGroups, projectName);
				}
			});
		}

		return savedProjectRole;
	}

	private void updatePermission(ProjectRolePermissionEntity projectRolePermissionEntity,
			ProjectRoleEntity projectRole, List<TaskTypePermissionGroup> taskTypePermissionGroups) {

		PermissionGroupEntity permissionGroupEntity = permissionRepository.findById(
				projectRolePermissionEntity.getPermissionGroupId()).orElse(null);
		log.info("Begin permission update");
		List<PermissionGroupEntity> existingPermissionGroupEntity = validateDuplicatePermissionGrpUpdate(projectRole);
		log.info("existingPermissionGroupEntity {}", existingPermissionGroupEntity);

		for (PermissionGroupEntity existingPermissionGrp : existingPermissionGroupEntity) {

			if (permissionGroupEntity != null && (existingPermissionGrp.getPermissionGroupName()
					.equalsIgnoreCase(permissionGroupEntity.getPermissionGroupName()))) {

				permissionGroupEntity.setPermissionGroupName(projectRole.getRoleName());
				permissionGroupEntity.setPermissionGroupDescription(projectRole.getRoleDesc());
				permissionGroupEntity = permissionRepository.save(permissionGroupEntity);
				log.info("end permission update {}", permissionGroupEntity);
			}

			taskTypePermissionGroups.add(new TaskTypePermissionGroup(projectRolePermissionEntity.getPermissionGroupId(),
					projectRole.getRoleName()));
		}
	}

	private void createPermission(ProjectRoleEntity projectRole, ProjectRoleEntity savedProjectRole) {

		log.info("Begin permission create");
		PermissionGroupEntity permissionGroupEntity = new PermissionGroupEntity();
		permissionGroupEntity.setPermissionGroupName(projectRole.getRoleName());
		permissionGroupEntity.setPermissionGroupDescription(projectRole.getRoleDesc());
		permissionGroupEntity = permissionRepository.save(permissionGroupEntity);
		log.info("end permission create {}", permissionGroupEntity);
		ProjectRolePermissionEntity projectRolePermissionEntity = new ProjectRolePermissionEntity();
		projectRolePermissionEntity.setProjectRoleId(savedProjectRole.getProjectRoleId());
		projectRolePermissionEntity.setPermissionGroupId(permissionGroupEntity.getPermissionGroupId());
		projectRolePermissionRepository.save(projectRolePermissionEntity);
		log.info("end projectRolePermissionEntity create {}", permissionGroupEntity);
	}

	private ProjectRoleCommonResponse saveOrUpdateRoles(ProjectRoleRequest projectRoleRequest,
			ProjectRoleEntity existingProjectRole, Pair<String, Boolean> statusAndInd, String traceId) {

		ProjectRoleEntity projectRoleCreated;
		ProjectRoleCommonResponse projectRoleSaveResponse = new ProjectRoleCommonResponse();
		ProjectRolesVO projectRoleEventResponse = new ProjectRolesVO();

		if (projectRoleRequest.getProjectRoleId() != null) {

			checkDuplicateRolesUpdate(projectRoleRequest, existingProjectRole, projectRoleSaveResponse);
		}

		if (validateRoleRequest(projectRoleRequest, existingProjectRole, projectRoleSaveResponse)
				&& projectRoleSaveResponse.getErrorResponse() == null) {

			updateExistingProjectRoleEntity(projectRoleRequest, existingProjectRole);
			projectRoleCreated = saveProjectRoleAndPermissions(existingProjectRole);
			projectRoleSaveResponse = createProjectResponse(projectRoleCreated);
			mapper.map(projectRoleCreated, projectRoleEventResponse, true);
			projectRoleEventResponse.setRoleStatus(statusAndInd.getLeft());
			projectRoleEventResponse.setActiveInd(statusAndInd.getRight());
			eventPublisher.roleSaveUpdateEvent(projectRoleRequest, projectRoleEventResponse, traceId);

		} else {

			List<ValidationError> validationList = new ArrayList<>();
			ValidationError validation = new ValidationError();
			validation.setValidationErrorCode(TenantManagerConstants.ROLE_VALIDATION_CODE_1);
			validationList.add(validation);
			projectRoleSaveResponse.setValidationList(validationList);
			projectRoleSaveResponse.setStatus(TenantManagerConstants.FAIL);
		}

		return projectRoleSaveResponse;
	}

	private void updateExistingProjectRoleEntity(ProjectRoleRequest projectRoleRequest,
			ProjectRoleEntity existingProjectRole) {

		existingProjectRole.setRoleDesc(projectRoleRequest.getRoleDesc());
		existingProjectRole.setRoleName(projectRoleRequest.getRoleName());
		existingProjectRole.setActiveInd(projectRoleRequest.getActiveInd());
		existingProjectRole.setCorrelationId(projectRoleRequest.getCorrelationId());
		existingProjectRole.setEndDate(projectRoleRequest.getEndDate());
		existingProjectRole.setStartDate(projectRoleRequest.getStartDate());
		existingProjectRole.setRoleStatus(projectRoleRequest.getRoleStatus());
		existingProjectRole.setGenericFieldDate1(projectRoleRequest.getGenericFieldDate1());
		existingProjectRole.setGenericFieldDate2(projectRoleRequest.getGenericFieldDate2());
		existingProjectRole.setGenericFieldDate3(projectRoleRequest.getGenericFieldDate3());
		existingProjectRole.setGenericFieldDate4(projectRoleRequest.getGenericFieldDate4());
		existingProjectRole.setGenericFieldNumber1(projectRoleRequest.getGenericFieldNumber1());
		existingProjectRole.setGenericFieldNumber2(projectRoleRequest.getGenericFieldNumber2());
		existingProjectRole.setGenericFieldNumber3(projectRoleRequest.getGenericFieldNumber3());
		existingProjectRole.setGenericFieldNumber4(projectRoleRequest.getGenericFieldNumber4());
		existingProjectRole.setGenericFieldText1(projectRoleRequest.getGenericFieldText1());
		existingProjectRole.setGenericFieldText2(projectRoleRequest.getGenericFieldText2());
		existingProjectRole.setGenericFieldText3(projectRoleRequest.getGenericFieldText3());
		existingProjectRole.setGenericFieldText4(projectRoleRequest.getGenericFieldText4());
	}

	private void checkDuplicateRolesUpdate(ProjectRoleRequest projectRoleRequest, ProjectRoleEntity existingProjectRole,
			ProjectRoleCommonResponse projectRoleSaveResponse) {

		ErrorResponse errorResponse = new ErrorResponse();

		if (!projectRoleRequest.getProjectRoleId().equals(existingProjectRole.getProjectRoleId())) {

			log.info("duplicate project name");
			errorResponse.setErrorMessage("Role Name already exists" + " " + existingProjectRole.getRoleName());
			projectRoleSaveResponse.setErrorResponse(errorResponse);
			projectRoleSaveResponse.setStatus(TenantManagerConstants.FAIL);
		}
	}

	private Pair<String, Boolean> calculateStatusAndSetInd(ProjectRoleRequest projectRoleRequest) {

		if (null == projectRoleRequest.getEndDate() || !projectRoleRequest.getEndDate()
				.isBefore(DateTimeProvider.get().timeNow().toLocalDate())) {

			// is active status
			log.info(" status " + ROLE_STATUS_ACTIVE);

			return Pair.of(ROLE_STATUS_ACTIVE, true);

		}

		log.info(" status else " + ROLE_STATUS_INACTIVE);

		return Pair.of(ROLE_STATUS_INACTIVE, false);
	}

	private ProjectRoleCommonResponse createProjectResponse(ProjectRoleEntity projectRoleCreated) {

		ProjectRoleCommonResponse commonResponse = new ProjectRoleCommonResponse();
		ProjectRoleResponse projectRoleResponse = new ProjectRoleResponse();
		List<ProjectRoleResponse> list = new ArrayList<>();
		mapper.map(projectRoleCreated, projectRoleResponse, true);
		commonResponse.setStatus(TenantManagerConstants.SUCCESS);
		list.add(projectRoleResponse);
		commonResponse.setProjectRoles(list);

		return commonResponse;
	}

	protected boolean validateRoleRequest(ProjectRoleRequest newRoleRequest, ProjectRoleEntity existingProjectRole,
			ProjectRoleCommonResponse projectRoleSaveResponse) {

		boolean status = true;

		try {

			if (null == newRoleRequest.getProjectRoleId()) {

				status = validateRolesForSave(newRoleRequest, existingProjectRole);
				log.info("status inside save role--{}", status);

				if (!status) {

					ErrorResponse errorResponse = new ErrorResponse();
					errorResponse.setErrorMessage("Role Name already exists" + " " + existingProjectRole.getRoleName());
					projectRoleSaveResponse.setErrorResponse(errorResponse);
				}

				return status;

			} else {

				log.info("inside update");
				if (newRoleRequest.getEndDate() != null) {

					status = !newRoleRequest.getEndDate().isBefore(DateTimeProvider.get().timeNow().toLocalDate());
				}

				if (!status) {

					ErrorResponse errorResponse = new ErrorResponse();
					errorResponse.setErrorMessage("End date can not be before start date");
					projectRoleSaveResponse.setErrorResponse(errorResponse);
				}
			}

		} catch (Exception ex) {

			status = false;
			log.error("Exception in validateDuplicateRoles() -> {}", String.valueOf(ex));
		}

		return status;
	}

	private boolean validateRolesForSave(ProjectRoleRequest newRoleRequest, ProjectRoleEntity existingProjectRole) {

		if (existingProjectRole.getRoleName().equals(newRoleRequest.getRoleName())) {

			log.info("existing role {} {} {}", existingProjectRole.getRoleName(), existingProjectRole.getStartDate(),
					existingProjectRole.getEndDate());
			log.info("new role {} {} {}", newRoleRequest.getRoleName(), newRoleRequest.getStartDate(),
					newRoleRequest.getEndDate());
			LocalDate existingRoleEndDate = existingProjectRole.getEndDate();

			//if there is an active role with the same name, mark status as false
			return existingRoleEndDate != null && existingRoleEndDate.isBefore(
					DateTimeProvider.get().timeNow().toLocalDate());
		}

		return true;
	}

	public ProjectRoleCommonResponse getRoles(Long projectId) {

		ProjectRoleCommonResponse commonResponse = new ProjectRoleCommonResponse();
		List<ProjectRoleResponse> projectRoles = new ArrayList<>();
		List<ProjectRoleEntity> projectRoleEntityList = projectRoleRepository.findByProjectIds(projectId);

		if (CollectionUtils.isNotEmpty(projectRoleEntityList)) {

			projectRoleEntityList.forEach(pre -> projectRoles.add(getProjectRoleVO(pre)));
		}

		log.info("Roles == {}", projectRoles.size());

		if (!projectRoles.isEmpty()) {

			commonResponse.setProjectRoles(projectRoles);
		}

		commonResponse.setStatus(TenantManagerConstants.SUCCESS);

		return commonResponse;
	}

	private ProjectRoleResponse getProjectRoleVO(ProjectRoleEntity projectRoleEntity) {

		ProjectRoleResponse roleResponse = new ProjectRoleResponse();
		roleResponse.setActiveInd(projectRoleEntity.getActiveInd());
		roleResponse.setCorrelationId(projectRoleEntity.getCorrelationId());
		roleResponse.setEndDate(projectRoleEntity.getEndDate());
		roleResponse.setGenericFieldDate1(projectRoleEntity.getGenericFieldDate1());
		roleResponse.setGenericFieldDate2(projectRoleEntity.getGenericFieldDate2());
		roleResponse.setGenericFieldDate3(projectRoleEntity.getGenericFieldDate3());
		roleResponse.setGenericFieldDate4(projectRoleEntity.getGenericFieldDate4());
		roleResponse.setGenericFieldNumber1(projectRoleEntity.getGenericFieldNumber1());
		roleResponse.setGenericFieldNumber2(projectRoleEntity.getGenericFieldNumber2());
		roleResponse.setGenericFieldNumber3(projectRoleEntity.getGenericFieldNumber3());
		roleResponse.setGenericFieldNumber4(projectRoleEntity.getGenericFieldNumber4());
		roleResponse.setGenericFieldText1(projectRoleEntity.getGenericFieldText1());
		roleResponse.setGenericFieldText2(projectRoleEntity.getGenericFieldText2());
		roleResponse.setGenericFieldText3(projectRoleEntity.getGenericFieldText3());
		roleResponse.setGenericFieldText4(projectRoleEntity.getGenericFieldText4());
		roleResponse.setProjectId(projectRoleEntity.getProjectId());
		roleResponse.setProjectRoleId(projectRoleEntity.getProjectRoleId());
		roleResponse.setRoleDesc(projectRoleEntity.getRoleDesc());
		roleResponse.setRoleName(projectRoleEntity.getRoleName());
		roleResponse.setRoleStatus(projectRoleEntity.getRoleStatus());
		roleResponse.setStartDate(projectRoleEntity.getStartDate());
		roleResponse.setUiid(projectRoleEntity.getUiid());
		roleResponse.setProjectRolePermissionResponse(getProjectRolePermissionResponse(projectRoleEntity));

		return roleResponse;
	}

	private ProjectRolePermissionResponse getProjectRolePermissionResponse(ProjectRoleEntity projectRoleEntity) {

		ProjectRolePermissionResponse response = new ProjectRolePermissionResponse();

		if (CollectionUtils.isNotEmpty(projectRoleEntity.getProjectRolePermission())) {

			projectRoleEntity.getProjectRolePermission().forEach(permissionEntity -> {

				if (Objects.isNull(response.getProjectRolePermissionId())) {

					response.setCorrelationId(permissionEntity.getCorrelationId());
					response.setCreatedBy(permissionEntity.getCreatedBy());
					response.setCreatedOn(dateToZonedDateTime(permissionEntity.getCreatedOn()));
					response.setEndDate(permissionEntity.getEndDate());
					response.setGenericFieldDate1(permissionEntity.getGenericFieldDate1());
					response.setGenericFieldDate2(permissionEntity.getGenericFieldDate2());
					response.setGenericFieldDate3(permissionEntity.getGenericFieldDate3());
					response.setGenericFieldDate4(permissionEntity.getGenericFieldDate4());
					response.setGenericFieldNumber1(permissionEntity.getGenericFieldNumber1());
					response.setGenericFieldNumber2(permissionEntity.getGenericFieldNumber2());
					response.setGenericFieldNumber3(permissionEntity.getGenericFieldNumber3());
					response.setGenericFieldNumber4(permissionEntity.getGenericFieldNumber4());
					response.setGenericFieldText1(permissionEntity.getGenericFieldText1());
					response.setGenericFieldText2(permissionEntity.getGenericFieldText2());
					response.setGenericFieldText3(permissionEntity.getGenericFieldText3());
					response.setGenericFieldText4(permissionEntity.getGenericFieldText4());
					response.setPermissionType(permissionEntity.getPermissionType());
					response.setProjectRoleId(permissionEntity.getProjectRoleId());
					response.setProjectRolePermissionId(permissionEntity.getProjectRolePermissionId());
					response.setStartDate(permissionEntity.getStartDate());
					response.setUiid(permissionEntity.getUiid());
					response.setUpdatedBy(permissionEntity.getUpdatedBy());
					response.setUpdatedOn(dateToZonedDateTime(permissionEntity.getUpdatedOn()));
				}
			});
		}

		return response;
	}

	public ProjectRolesAutoCompleteCommonResponse autoSearch(ProjectRoleRequest roleRequest, Long projectId) {

		ProjectRolesAutoCompleteCommonResponse commonResponse = new ProjectRolesAutoCompleteCommonResponse();
		List<String> autocompleteList = new ArrayList<>();

		if (roleRequest != null) {

			if (roleRequest.getRoleName() != null && !StringUtils.isBlank(roleRequest.getRoleName())) {

				autocompleteList = projectRoleRepository.findRoleNameByProjectId(roleRequest.getRoleName(), projectId);

			} else if (roleRequest.getRoleDesc() != null && !StringUtils.isBlank(roleRequest.getRoleDesc())) {

				autocompleteList = projectRoleRepository.findRoleDescByProjectId(roleRequest.getRoleDesc(), projectId);
			}
		}

		commonResponse.setStatus(TenantManagerConstants.SUCCESS);
		commonResponse.setAutocompleteList(autocompleteList);

		return commonResponse;
	}

	public RoleSearchResponse viewAll(ProjectRoleRequest projectRoleRequest, Pageable pageable) {

		ProjectRoleEntity roleEntity = new ProjectRoleEntity();
		mapper.map(projectRoleRequest, roleEntity);
		String check = "";
		roleEntity.setEndDate(DateTimeProvider.get().timeNow().toLocalDate());

		ProjectRoleEntity creationDateEntity = UpdateUtility.getDates(projectRoleRequest.getCreation_date());
		ProjectRoleEntity modifiedDateEntity = UpdateUtility.getDates(projectRoleRequest.getModified_date());

		if (null != creationDateEntity) {

			roleEntity.setStartDate(creationDateEntity.getStartDate());
			check = "creationDate";
		}

		if (null != modifiedDateEntity) {

			roleEntity.setStartDate(modifiedDateEntity.getStartDate());
			check = "modifiedDate";
		}

		roleEntity.setProjectId(projectRoleRequest.getProjectId());
		ProjectRoleSpecification specification = new ProjectRoleSpecification(roleEntity, check);
		Page<ProjectRoleEntity> paginatedResponse = projectRoleRepository.findAll(specification, pageable);
		Page<ProjectRoleResponse> paginatedRoleVoList = cUtility.pagedEntityToViewPage(paginatedResponse);

		RoleSearchResponse response = new RoleSearchResponse();
		response.setStatus(TenantManagerConstants.SUCCESS);
		response.setRoleList(paginatedRoleVoList);

		return response;
	}

	public RoleResponse getProjectRole(Long projectRoleId) {

		ProjectRoleEntity roleEntity = projectRoleRepository.findById(projectRoleId).orElse(null);
		RoleResponse roleresponse = new RoleResponse();
		ProjectRoleResponse roleVO = new ProjectRoleResponse();
		roleresponse.setStatus(TenantManagerConstants.SUCCESS);

		if (roleEntity != null) {

			mapper.map(roleEntity, roleVO);
		}

		roleresponse.setRoles(roleVO);

		return roleresponse;
	}

	public RoleResponse getRolesDropDownList(Long projectId, Long userId) {

		RoleResponse roleResponse = new RoleResponse();
		List<ProjectRoleEntity> rolesList;
		List<ProjectRoles> projRoleList = new ArrayList<>();

		if (userId != null) {

			rolesList = projectRoleRepository.getAllRolesByUserId(projectId, userId,
					DateTimeProvider.get().timeNow().toLocalDate());

		} else {

			rolesList = projectRoleRepository.getAllRoles(projectId, DateTimeProvider.get().timeNow().toLocalDate());
		}

		if (!rolesList.isEmpty()) {

			for (ProjectRoleEntity pr : rolesList) {

				ProjectRoles projectRoles = new ProjectRoles();
				projectRoles.setProjectRoleId(pr.getProjectRoleId());
				projectRoles.setRoleName(pr.getRoleName());
				projectRoles.setRoleDesc(pr.getRoleDesc());
				projectRoles.setStartDate(pr.getStartDate());
				projectRoles.setEndDate(pr.getEndDate());
				projRoleList.add(projectRoles);
			}

			roleResponse.setProjectRoles(projRoleList);
			roleResponse.setStatus(TenantManagerConstants.SUCCESS);

		} else {

			roleResponse.setStatus(TenantManagerConstants.FAIL);
			ErrorResponse errorResponse = new ErrorResponse();
			errorResponse.setErrorCode("Roles does not exist for given Project Id");
			roleResponse.setErrorResponse(errorResponse);
		}

		return roleResponse;
	}

	public RoleResponse getRoleDescription(RoleVO roleRequest) {

		RoleResponse roleResponse = new RoleResponse();
		String roleDesc = projectRoleRepository.getRoleDescription(roleRequest.getProjectId(),
				roleRequest.getRoleName(), roleRequest.getProjectRoleId());
		roleResponse.setRoleDescription(roleDesc);
		roleResponse.setStatus(TenantManagerConstants.SUCCESS);

		return roleResponse;
	}

	public Long getUserId(Long projectId, String maxId) {

		Long staffId = staffRepository.getStaffIdByMaxId(maxId);

		return userRepository.getUserId(staffId, projectId, APPLICATION_TYPE_CP);
	}

	public UserProjectRoleRequest saveRoleAssigned(UserProjectRoleRequest userProjectRoleRequest) {

		UserProjectRoleRequest commonResponse = new UserProjectRoleRequest();

		List<UserProjectRoleVO> userProjectRoleReq = userProjectRoleRequest.getUserProjectRoleVOList();

		if (userProjectRoleReq != null) {

			for (UserProjectRoleVO userProjectRoleList : userProjectRoleReq) {

				setUserProjectRoleData(userProjectRoleList, userProjectRoleRequest);
			}
		}

		commonResponse.setStatus(TenantManagerConstants.SUCCESS);

		return commonResponse;
	}

	private void setUserProjectRoleData(UserProjectRoleVO userProjectRoleList,
			UserProjectRoleRequest userProjectRoleRequest) {

		UserProjectRoleEntity userProjectRole;

		if (userProjectRoleList.getUserProjectRoleId() == null) {

			userProjectRole = new UserProjectRoleEntity();
			userProjectRole.setUserId(userProjectRoleRequest.getUserId());
			userProjectRole.setStartDate(userProjectRoleList.getStartDate());
			userProjectRole.setEndDate(userProjectRoleList.getEndDate());
			userProjectRole.setIsDefault(userProjectRoleList.getIsDefault());

			if (userProjectRoleList.getProjectRoleId() != null) {

				userProjectRole.setProjectRoleId(userProjectRoleList.getProjectRoleId());
				userProjectRoleRepository.save(userProjectRole);
			}
		} else {

			Long userProjectRoleId = userProjectRoleList.getUserProjectRoleId();
			UserProjectRoleEntity userRoleExist = userProjectRoleRepository.findById(userProjectRoleId).orElse(null);
			userProjectRoleList.setUserProjectRoleId(userProjectRoleId);

			if (null != userRoleExist) {

				mapper.map(userProjectRoleList, userRoleExist);
				userRoleExist.setUserId(userProjectRoleRequest.getUserId());
				userRoleExist.setStartDate(userProjectRoleList.getStartDate());
				userRoleExist.setEndDate(userProjectRoleList.getEndDate());
				userRoleExist.setIsDefault(userProjectRoleList.getIsDefault());

				if (userProjectRoleList.getProjectRoleId() != null) {

					userRoleExist.setProjectRoleId(userProjectRoleList.getProjectRoleId());
					userProjectRoleRepository.save(userRoleExist);
				}
			}
		}
	}

	public RoleResponse getRoleNames(Long projectId) {

		List<ProjectRoleEntity> roles = projectRoleRepository.findByProjectId(projectId,
				DateTimeProvider.get().timeNow().toLocalDate());
		List<FilteredRoleVO> filtered = new ArrayList<>();

		for (ProjectRoleEntity p : roles) {

			FilteredRoleVO f = new FilteredRoleVO();
			mapper.map(p, f);
			filtered.add(f);
		}

		RoleResponse roleresponse = new RoleResponse();
		roleresponse.setPermissionRoles(filtered);
		roleresponse.setStatus(TenantManagerConstants.SUCCESS);

		return roleresponse;
	}

	public UserProjectRoleRequest removeRoleAssigned(UserProjectRoleVO userProjectRoleVO) {

		UserProjectRoleRequest commonResponse = new UserProjectRoleRequest();
		UserProjectRoleEntity userProjectRole = new UserProjectRoleEntity();
		UserProjectRoleEventVO userRole = new UserProjectRoleEventVO();

		try {

			if (userProjectRoleVO != null) {

				mapper.map(userProjectRoleVO, userProjectRole);
				log.info("end date --- {}", userProjectRole.getEndDate());
				Long projectId = projectRoleRepository.getProjectIdByProjectRoleId(
						userProjectRoleVO.getProjectRoleId());
				String roleName = projectRoleRepository.getRoleName(userProjectRoleVO.getProjectRoleId());
				String projectName = utility.getProjectName(projectId);
				String actionedBy = userProjectRoleVO.getUpdatedBy();
				userRole.setCorrelationId(userProjectRoleVO.getCorrelationId());
				userRole.setCreatedBy(userProjectRoleVO.getCreatedBy());
				userRole.setCreatedOn(userProjectRoleVO.getCreatedOn());
				userRole.setEndDate(userProjectRoleVO.getEndDate());
				userRole.setGenericFieldDate1(userProjectRoleVO.getGenericFieldDate1());
				userRole.setGenericFieldDate2(userProjectRoleVO.getGenericFieldDate2());
				userRole.setGenericFieldDate3(userProjectRoleVO.getGenericFieldDate3());
				userRole.setGenericFieldDate4(userProjectRoleVO.getGenericFieldDate4());
				userRole.setGenericFieldNumber1(userProjectRoleVO.getGenericFieldNumber1());
				userRole.setGenericFieldNumber2(userProjectRoleVO.getGenericFieldNumber2());
				userRole.setGenericFieldNumber3(userProjectRoleVO.getGenericFieldNumber3());
				userRole.setGenericFieldNumber4(userProjectRoleVO.getGenericFieldNumber4());
				userRole.setGenericFieldText1(userProjectRoleVO.getGenericFieldText1());
				userRole.setGenericFieldText2(userProjectRoleVO.getGenericFieldText2());
				userRole.setGenericFieldText3(userProjectRoleVO.getGenericFieldText3());
				userRole.setGenericFieldText4(userProjectRoleVO.getGenericFieldText4());
				userRole.setIsDefault(userProjectRoleVO.getIsDefault());
				userRole.setProjectRoleId(userProjectRoleVO.getProjectRoleId());
				userRole.setStartDate(userProjectRoleVO.getStartDate());
				userRole.setUiid(userProjectRoleVO.getUiid());
				userRole.setUpdatedBy(userProjectRoleVO.getUpdatedBy());
				userRole.setUpdatedOn(userProjectRoleVO.getUpdatedOn());
				userRole.setUserId(userProjectRoleVO.getUserId());
				userRole.setRoleName(roleName);
				userRole.setUserProjectRoleId(userProjectRoleVO.getUserProjectRoleId());

				auditService.saveAuditLog(TenantManagerConstants.AUDIT_EVENT_USER_ROLE,
						TenantManagerConstants.AUDIT_ACTION_TYPE_UPDATE, projectName, null, actionedBy,
						objectMapper.writeValueAsString(userRole));

				Optional<UserProjectRoleEntity> userProjectRoleEntity = userProjectRoleRepository.findById(
						userProjectRoleVO.getUserProjectRoleId());

				if (userProjectRoleEntity.isPresent()) {

					userProjectRoleRepository.deleteById(userProjectRoleVO.getUserProjectRoleId());
					commonResponse.setStatus(TenantManagerConstants.SUCCESS);

				} else {

					log.error("User project role not found for UserProjectRoleId {} ",
							userProjectRole.getUserProjectRoleId());
					commonResponse.setStatus(TenantManagerConstants.FAIL);
				}

			} else {

				commonResponse.setStatus(TenantManagerConstants.FAIL);
			}

		} catch (Exception e) {

			log.error("Exception in removeRoleAssigned() -> ", e);
			commonResponse.setStatus(TenantManagerConstants.FAIL);
		}

		return commonResponse;
	}

	private void taskTypePermissionsGroupUpdate(List<TaskTypePermissionGroup> ttPermissionGroups, String projectName) {

		if (ttPermissionGroups != null && projectName != null && !ttPermissionGroups.isEmpty()) {

			String taskTemplatePermissionUrl = taskTemplateUrl + "/mars/tm/tasktype/permissiongroup";
			TaskTypePermissionGroupRequest taskTypePermissionGroupRequest = new TaskTypePermissionGroupRequest();
			taskTypePermissionGroupRequest.setPayload(ttPermissionGroups);
			log.info("Request Log .. {}", taskTypePermissionGroupRequest);
			HttpHeaders requestHeaders = new HttpHeaders();
			requestHeaders.set("Content-Type", "application/json");
			requestHeaders.set("Project-Name", "BLCRM");
			HttpEntity<Object> requestEntity = new HttpEntity<>(taskTypePermissionGroupRequest, requestHeaders);

			@SuppressWarnings("rawtypes")
			ResponseEntity<Map> responseEntity = restTemplate.exchange(taskTemplatePermissionUrl, HttpMethod.POST,
					requestEntity, Map.class);

			if (responseEntity.getStatusCode().equals(HttpStatus.OK)) {

				log.info("Task Type permission groups updated with Role Name{}", projectName);

			} else {

				log.info("Task Type permission groups not updated with Role Name");
			}
		}
	}

	private List<PermissionGroupEntity> validateDuplicatePermissionGrp(ProjectRoleEntity projectRole) {

		return permissionRepository.findByPermissionNameAndProjectId(projectRole.getProjectId(),
				projectRole.getRoleName());
	}

	private List<PermissionGroupEntity> validateDuplicatePermissionGrpUpdate(ProjectRoleEntity projectRole) {

		return permissionRepository.findByProjectId(projectRole.getProjectId());
	}

	@PreDestroy
	public void shutdown() {

		// needed to avoid resource leak
		executor.shutdown();
	}

}
