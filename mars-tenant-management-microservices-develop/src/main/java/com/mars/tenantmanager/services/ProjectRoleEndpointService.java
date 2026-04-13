package com.mars.tenantmanager.services;

import com.mars.tenantmanager.contract.EndpointPermission;
import com.mars.tenantmanager.contract.EndpointPermissionVO;
import com.mars.tenantmanager.contract.EndpointPermissionsVO;
import com.mars.tenantmanager.contract.ProjectBaseResponse;
import com.mars.tenantmanager.contract.ProjectEndpointsResponse;
import com.mars.tenantmanager.contract.ProjectEndpointsVO;
import com.mars.tenantmanager.contract.ProjectRoleEndpointRequest;
import com.mars.tenantmanager.contract.ProjectRoleEndpointResponse;
import com.mars.tenantmanager.contract.ProjectRoleEndpointVO;
import com.mars.tenantmanager.contract.ProjectRoleEndpointsResponse;
import com.mars.tenantmanager.model.MicroServiceEndpointEntity;
import com.mars.tenantmanager.model.ProjectRoleAPIAccessEntity;
import com.mars.tenantmanager.model.ProjectRoleEndpointEntity;
import com.mars.tenantmanager.model.ProjectRoleEntity;
import com.mars.tenantmanager.repository.MicroserviceEndpointRepository;
import com.mars.tenantmanager.repository.ProjectRoleAPIAccessRepository;
import com.mars.tenantmanager.repository.ProjectRoleEndpointRepository;
import com.mars.tenantmanager.repository.ProjectRoleRepository;
import com.mars.tenantmanager.repository.UserProjectRoleRepository;
import com.mars.tenantmanager.util.TMDozerMapper;
import com.maximus.mars.contract.BaseResponse;
import com.maximus.mars.contract.ValidationError;
import com.maximus.mars.crm.multitenant.service.DateTimeProvider;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.IncorrectResultSizeDataAccessException;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

import static com.mars.tenantmanager.util.TenantManagerConstants.FAIL;
import static com.mars.tenantmanager.util.TenantManagerConstants.SUCCESS;
import static com.mars.tenantmanager.util.TenantManagerConstants.TRANSACTION_STATUS_FAILED;

@Service
@Slf4j
@EnableScheduling
@RequiredArgsConstructor
public class ProjectRoleEndpointService {

	private final ProjectRoleEndpointRepository projectRoleEndpointRepository;

	private final ProjectRoleRepository projectRoleRepository;

	private final MicroserviceEndpointRepository endpointRepository;

	private final UserProjectRoleRepository userProjectRoleRepository;

	private final ProjectRoleAPIAccessRepository projectRoleAPIAccessRepository;

	private final TMDozerMapper mapper;

	@Value("${grant-api-access:Y}")
	String grantAccess;

	@Transactional
	public ProjectRoleEndpointResponse saveProjectRoleEndpoints(ProjectRoleEndpointRequest request) {

		ProjectRoleEndpointResponse response = new ProjectRoleEndpointResponse();
		Optional<ProjectRoleEntity> projectRoleEntity = projectRoleRepository.findById(request.getProjectRoleId());

		if (isProjectRoleValid(projectRoleEntity)) {

			if (CollectionUtils.isNotEmpty(request.getEndpoints())) {

				List<MicroServiceEndpointEntity> allEndpoints = endpointRepository.getAllEndpoints();
				request.getEndpoints()
						.forEach(t -> saveProjectRoleEndpoint(t, allEndpoints, request.getProjectRoleId()));
			}

			response = getAllEndpointsByProjectRoleId(request.getProjectRoleId(), false);

		} else {

			log.error("Project Role ID is either not present or invalid {}", request.getProjectRoleId());
			generateErrorResponse("ProjectRoleId is invalid!", "projectRoleId", response);
		}

		return response;
	}

	@Transactional
	public BaseResponse saveEndpointsToProjectRolesMapping(List<EndpointPermissionsVO> request) {

		BaseResponse response = new BaseResponse();
		response.setStatus(SUCCESS);

		if (CollectionUtils.isNotEmpty(request)) {

			List<MicroServiceEndpointEntity> allEndpoints = endpointRepository.getAllEndpoints();
			request.forEach(
					endpointPermissionsVO -> saveEndpointPermissions(endpointPermissionsVO, response, allEndpoints));

			if (CollectionUtils.isNotEmpty(response.getValidationList())) {

				response.setStatus(FAIL);
			}
		}

		return response;
	}

	@Transactional
	public ProjectRoleEndpointResponse getAllEndpointsByProjectRoleId(Long projectRoleId, boolean activeInd) {

		ProjectRoleEndpointResponse response = new ProjectRoleEndpointResponse();
		log.info("Retrieving endpoints for projectRoleId {}", projectRoleId);
		Optional<ProjectRoleEntity> projectRoleEntity = projectRoleRepository.findById(projectRoleId);

		if (isProjectRoleValid(projectRoleEntity)) {

			List<ProjectRoleEndpointEntity> projectRoleEndpointEntities = projectRoleEndpointRepository.getEndpointsByProjectRoleId(
					projectRoleId);
			Map<String, List<EndpointPermission>> endpointsMap = new HashMap<>();
			List<MicroServiceEndpointEntity> allEndpoints = endpointRepository.getAllEndpoints();
			projectRoleEndpointEntities.forEach(
					entity -> addProjectRoleEndpointVOToEndpointMap(entity, allEndpoints, endpointsMap, activeInd));
			response.setEndpointsMap(endpointsMap);
			response.setProjectRoleId(projectRoleId);
			response.setStatus(SUCCESS);

		} else {

			log.error("In getAllEndpointsByProjectRoleId, Project Role ID is either not present or invalid {}",
					projectRoleId);
			generateErrorResponse("ProjectRoleId is invalid!", "projectRoleId", response);
		}

		return response;
	}

	@Transactional
	public ProjectRoleEndpointResponse getAllEndpointByProjectRoleId(String emailId, Long projectId) {

		Long projectRoleId = userProjectRoleRepository.findProjectRoleIdByEmailAndProjectId(emailId, projectId,
				DateTimeProvider.get().timeNow());

		if (Objects.isNull(projectRoleId)) {

			log.error("No default project role id found for email : {}, projectId : {}", emailId, projectId);
			ProjectRoleEndpointResponse response = new ProjectRoleEndpointResponse();
			generateErrorResponse("No roles found", "", response);

			return response;
		}

		return getAllEndpointsByProjectRoleId(projectRoleId, true);
	}

	@Transactional
	public ProjectEndpointsResponse getActiveEndpointsForAllAccessibleProjects(ProjectBaseResponse projectBaseResponse,
			String emailId) {

		ProjectEndpointsResponse response = new ProjectEndpointsResponse();

		if (CollectionUtils.isNotEmpty(projectBaseResponse.getListProjects())) {

			List<ProjectEndpointsVO> projectEndpointsVOS = new ArrayList<>();

			projectBaseResponse.getListProjects().forEach(t -> {

				ProjectEndpointsVO projectEndpointsVO = new ProjectEndpointsVO();
				projectEndpointsVO.setProjectId(t.getProjectId());
				projectEndpointsVO.setProjectName(t.getProjectName());

				try {

					projectEndpointsVO.setProjectRoleId(
							userProjectRoleRepository.findProjectRoleIdByEmailAndProjectId(emailId, t.getProjectId(),
									DateTimeProvider.get().timeNow()));

				} catch (IncorrectResultSizeDataAccessException e) {

					log.error("Multiple default project roles found for user with email {} for project {}", emailId,
							t.getProjectName());
				}

				if (Objects.isNull(projectEndpointsVO.getProjectRoleId())) {

					log.error("Skipping project {}, because default project role is not found",
							projectEndpointsVO.getProjectName());

					return;
				}

				projectEndpointsVO.setEndpointsMap(
						getAllEndpointsByProjectRoleId(projectEndpointsVO.getProjectRoleId(), true).getEndpointsMap());
				projectEndpointsVOS.add(projectEndpointsVO);
			});

			response.setProjectEndpoints(projectEndpointsVOS);
			response.setStatus(SUCCESS);
		}

		return response;
	}

	@Transactional
	public ProjectRoleEndpointsResponse getActiveEndpointsForAllProjectRoles() {

		ProjectRoleEndpointsResponse response = new ProjectRoleEndpointsResponse();
		List<ProjectRoleEntity> projectRoleEntities = projectRoleRepository.getAllProjectRoles(
				DateTimeProvider.get().timeNow().toLocalDate());

		if (CollectionUtils.isNotEmpty(projectRoleEntities)) {

			Map<Long, Map<String, List<EndpointPermission>>> projectRoleEndpointsMap = new HashMap<>();
			// TODO: why is this being called with the response not used??
			endpointRepository.getAllEndpoints();
			response.setProjectRoleEndpointsMap(projectRoleEndpointsMap);
		}

		response.setStatus(SUCCESS);
		return response;
	}

	@Transactional
	public BaseResponse hasAccessToEndpoint(EndpointPermission endpointPermission) {

		BaseResponse response = new BaseResponse();
		response.setStatus(FAIL);
		log.debug("AccessCheck if endpoint {} of type {} has access to role id {} for the micro service {}",
				endpointPermission.getEndpoint(), endpointPermission.getEndpointType(), endpointPermission.getRoleId(),
				endpointPermission.getMicroserviceName());
		MicroServiceEndpointEntity matchingEndpoint = getMatchingMicroServiceEndpointEntity(endpointPermission);

		if (Objects.nonNull(matchingEndpoint)) {

			ProjectRoleEndpointEntity projectRoleEndpointEntity;

			// TODO: why is the entire class being locked?
			synchronized (this) {

				projectRoleEndpointEntity = projectRoleEndpointRepository.getEndpointByProjectRoleIdAndEndpointId(
						endpointPermission.getRoleId(), matchingEndpoint.getEndpointId()).orElse(null);

				if (Objects.isNull(projectRoleEndpointEntity)) {

					// create a row with the project role id and endpoint with no access permission
					projectRoleEndpointEntity = createProjectRoleEndpointEntity(matchingEndpoint, endpointPermission);
				}
			}

			accessStatusResponse(projectRoleEndpointEntity, response);
		}

		return response;
	}

	private void accessStatusResponse(ProjectRoleEndpointEntity projectRoleEndpointEntity, BaseResponse response) {

		if (Boolean.TRUE.equals(projectRoleEndpointEntity.getAccessAllowed())) {

			response.setStatus(SUCCESS);

		} else {

			if ("Y".equalsIgnoreCase(grantAccess)) {

				projectRoleEndpointEntity.setAccessAllowed(Boolean.TRUE);
				projectRoleEndpointRepository.save(projectRoleEndpointEntity);
				response.setStatus(SUCCESS);
			}
		}
	}

	private ProjectRoleEndpointEntity createProjectRoleEndpointEntity(MicroServiceEndpointEntity matchingEndpoint,
			EndpointPermission endpointPermission) {

		ProjectRoleEndpointEntity projectRoleEndpointEntity = new ProjectRoleEndpointEntity();
		projectRoleEndpointEntity.setProjectRoleId(endpointPermission.getRoleId());
		projectRoleEndpointEntity.setEndpointId(matchingEndpoint.getEndpointId());
		projectRoleEndpointEntity.setAccessAllowed(Boolean.FALSE);

		return projectRoleEndpointRepository.save(projectRoleEndpointEntity);
	}

	@Transactional
	public void mapRoleToEndpoint(EndpointPermission endpointPermission) {

		if (endpointPermission.getEndpoint().contains("/mars/common/lookup") && endpointPermission.getMicroserviceName()
				.equalsIgnoreCase("mars-lookup")) {

			log.debug("Ignoring lookup endpoints for role mapping.");

		} else {

			MicroServiceEndpointEntity matchingEndpoint = getMatchingMicroServiceEndpointEntity(endpointPermission);

			// TODO: why is the entire class being locked here?
			synchronized (this) {

				if (matchingEndpoint != null) {

					updateProjectRoleAPIAccessEntity(matchingEndpoint, endpointPermission);

				} else {

					log.warn("Endpoint not found for {}", endpointPermission);
					updateProjectRoleAPIAccessEntity(endpointPermission);
				}
			}
		}
	}

	private MicroServiceEndpointEntity getMatchingMicroServiceEndpointEntity(EndpointPermission endpointPermission) {

		List<MicroServiceEndpointEntity> allEndpoints = endpointRepository.getAllEndpoints();
		Map<String, List<MicroServiceEndpointEntity>> endpointsMap = allEndpoints.stream()
				.collect(Collectors.groupingBy(MicroServiceEndpointEntity::getMicroserviceName));

		return getMatchingEndpoint(endpointPermission, endpointsMap);
	}

	private void updateProjectRoleAPIAccessEntity(EndpointPermission endpointPermission) {

		ProjectRoleAPIAccessEntity entity = projectRoleAPIAccessRepository.findByRoleIdAndEndpointDetails(
				endpointPermission.getRoleId(), endpointPermission.getEndpoint(), endpointPermission.getEndpointType(),
				endpointPermission.getMicroserviceName()).orElse(null);

		if (Objects.isNull(entity)) {

			entity = createProjectRoleAPIAccessEntity(endpointPermission, endpointPermission.getEndpoint(), null);

		} else {

			entity.setHitCount(entity.getHitCount() + 1);
		}

		projectRoleAPIAccessRepository.save(entity);
	}

	private ProjectRoleAPIAccessEntity createProjectRoleAPIAccessEntity(EndpointPermission permission, String endpoint,
			Long endpointId) {

		ProjectRoleAPIAccessEntity entity = new ProjectRoleAPIAccessEntity();
		entity.setEndpoint(endpoint);
		entity.setEndpointId(endpointId);
		entity.setHitCount(1L);
		entity.setMicroserviceName(permission.getMicroserviceName());
		entity.setEndpointType(permission.getEndpointType());
		entity.setProjectRoleId(permission.getRoleId());

		return entity;
	}

	private void updateProjectRoleAPIAccessEntity(MicroServiceEndpointEntity matchingEndpoint,
			EndpointPermission endpointPermission) {

		ProjectRoleAPIAccessEntity entity = projectRoleAPIAccessRepository.findByProjectRoleIdAndEndpointId(
				endpointPermission.getRoleId(), matchingEndpoint.getEndpointId()).orElse(null);

		if (Objects.isNull(entity)) {

			entity = createProjectRoleAPIAccessEntity(endpointPermission, matchingEndpoint.getEndpoint(),
					matchingEndpoint.getEndpointId());

		} else {

			entity.setHitCount(entity.getHitCount() + 1);
		}

		projectRoleAPIAccessRepository.save(entity);
	}

	private MicroServiceEndpointEntity getMatchingEndpoint(EndpointPermission endpointPermission,
			Map<String, List<MicroServiceEndpointEntity>> endpointsMap) {

		String endpoint = getEndpoint(endpointPermission.getEndpoint());
		String[] parts = endpoint.split("/");
		Optional<MicroServiceEndpointEntity> matchingEndpoint = Optional.empty();
		List<MicroServiceEndpointEntity> endpoints = endpointsMap.get(endpointPermission.getMicroserviceName());

		if (CollectionUtils.isNotEmpty(endpoints)) {

			matchingEndpoint = endpoints.stream().filter(p -> {

				String actualEndpoint = getEndpoint(p.getEndpoint());
				String[] actualParts = actualEndpoint.split("/");
				boolean match = false;

				if (p.getEndpointType().equalsIgnoreCase(endpointPermission.getEndpointType())
						&& actualParts.length == parts.length) {

					match = checkEndPoint(actualParts, parts);
				}

				return match;

			}).findAny();

		} else {

			log.warn("Either micro service {} does not exist or it has no endpoints mapped in Tenant Manager!",
					endpointPermission.getMicroserviceName());
		}

		return matchingEndpoint.orElse(null);
	}

	private boolean checkEndPoint(String[] actualParts, String[] parts) {

		boolean match = false;

		for (int i = 0; i < parts.length; i++) {

			match = actualParts[i].contains("{") || actualParts[i].equalsIgnoreCase(parts[i]);

			if (!match) {

				break;
			}
		}

		return match;
	}

	private String getEndpoint(String endpoint) {

		// remove query parameters
		String result = endpoint.contains("?") ? endpoint.substring(0, endpoint.indexOf("?")) : endpoint;
		// remove leading slash
		result = result.startsWith("/") ? result.substring(1) : result;
		// remove trailing slash
		result = result.endsWith("/") ? StringUtils.chop(result) : result;

		return result;
	}

	private boolean isProjectRoleValid(Optional<ProjectRoleEntity> projectRoleEntity) {

		return projectRoleEntity.filter(
				roleEntity -> (Objects.isNull(roleEntity.getEndDate()) || roleEntity.getEndDate()
						.isAfter(DateTimeProvider.get().timeNow().toLocalDate()))).isPresent();
	}

	private void addProjectRoleEndpointVOToEndpointMap(ProjectRoleEndpointEntity entity,
			List<MicroServiceEndpointEntity> allEndpoints, Map<String, List<EndpointPermission>> endpointsMap,
			boolean activeOnly) {

		MicroServiceEndpointEntity endpoint = getEndpoint(entity.getEndpointId(), allEndpoints);
		EndpointPermission projectRoleEndpointVO = new EndpointPermission();
		mapper.map(endpoint, projectRoleEndpointVO);
		mapper.map(entity, projectRoleEndpointVO);

		if (endpoint != null && (!activeOnly || projectRoleEndpointVO.getAccessAllowed())) {

			if (endpointsMap.containsKey(endpoint.getMicroserviceName())) {

				endpointsMap.get(endpoint.getMicroserviceName()).add(projectRoleEndpointVO);

			} else {

				List<EndpointPermission> endpointVOList = new ArrayList<>();
				endpointVOList.add(projectRoleEndpointVO);
				endpointsMap.put(endpoint.getMicroserviceName(), endpointVOList);
			}
		}
	}

	private MicroServiceEndpointEntity getEndpoint(Long endpointId, List<MicroServiceEndpointEntity> allEndpoints) {

		MicroServiceEndpointEntity endpointEntity = null;

		if (CollectionUtils.isNotEmpty(allEndpoints)) {

			Optional<MicroServiceEndpointEntity> entity = allEndpoints.stream()
					.filter(t -> t.getEndpointId().equals(endpointId)).findAny();

			if (entity.isPresent()) {
				endpointEntity = entity.get();
			}
		}

		return endpointEntity;
	}

	private MicroServiceEndpointEntity getEndpoint(EndpointPermissionsVO endpointPermissionsVO,
			List<MicroServiceEndpointEntity> allEndpoints) {

		MicroServiceEndpointEntity endpointEntity = null;

		if (CollectionUtils.isNotEmpty(allEndpoints)) {

			Optional<MicroServiceEndpointEntity> entity = allEndpoints.stream()
					.filter(t -> t.getEndpoint().equals(endpointPermissionsVO.getEndpoint()) && t.getEndpointType()
							.equalsIgnoreCase(endpointPermissionsVO.getEndpointType()) && t.getMicroserviceName()
							.equalsIgnoreCase(endpointPermissionsVO.getMicroserviceName())).findAny();

			if (entity.isPresent()) {

				endpointEntity = entity.get();
			}
		}

		return endpointEntity;
	}

	private MicroServiceEndpointEntity getEndpointEntity(EndpointPermissionsVO endpointPermissionsVO,
			List<MicroServiceEndpointEntity> allEndpoints) {

		MicroServiceEndpointEntity endpointEntity;

		if (Objects.nonNull(endpointPermissionsVO.getEndpointId())) {

			endpointEntity = getEndpoint(endpointPermissionsVO.getEndpointId(), allEndpoints);

		} else {

			endpointEntity = getEndpoint(endpointPermissionsVO, allEndpoints);
		}

		return endpointEntity;
	}

	private void saveEndpointPermissions(EndpointPermissionsVO endpointPermissionsVO, BaseResponse response,
			List<MicroServiceEndpointEntity> allEndpoints) {

		MicroServiceEndpointEntity endpointEntity = getEndpointEntity(endpointPermissionsVO, allEndpoints);

		if (Objects.nonNull(endpointEntity)) {

			if (CollectionUtils.isNotEmpty(endpointPermissionsVO.getProjectRolePermissions())) {

				endpointPermissionsVO.getProjectRolePermissions().forEach(endpointPermissionVO -> {

					Optional<ProjectRoleEntity> projectRoleEntity = projectRoleRepository.findById(
							endpointPermissionVO.getProjectRoleId());

					if (isProjectRoleValid(projectRoleEntity)) {

						assignEndpointToProjectRole(endpointEntity, endpointPermissionVO);

					} else {

						addErrorToResponse("Could not assign endpoint [ " + endpointEntity + "] to Project Role ID [ "
										+ endpointPermissionVO.getProjectRoleId() + " ]. Project Role ID is not valid.",
								response);
					}
				});
			}

		} else {

			addErrorToResponse("No endpoint exists for " + endpointPermissionsVO, response);
		}
	}

	private void assignEndpointToProjectRole(MicroServiceEndpointEntity endpointEntity,
			EndpointPermissionVO endpointPermissionVO) {

		ProjectRoleEndpointEntity projectRoleEndpointEntity = projectRoleEndpointRepository.getEndpointByProjectRoleIdAndEndpointId(
				endpointPermissionVO.getProjectRoleId(), endpointEntity.getEndpointId()).orElse(null);

		if (Objects.isNull(projectRoleEndpointEntity)) {

			projectRoleEndpointEntity = new ProjectRoleEndpointEntity();
			projectRoleEndpointEntity.setAccessAllowed(endpointPermissionVO.getAccessAllowed());
			projectRoleEndpointEntity.setEndpointId(endpointEntity.getEndpointId());
			projectRoleEndpointEntity.setProjectRoleId(endpointPermissionVO.getProjectRoleId());
		}

		if (Objects.isNull(endpointPermissionVO.getAccessAllowed())) {

			projectRoleEndpointEntity.setAccessAllowed(Boolean.FALSE);

		} else {

			projectRoleEndpointEntity.setAccessAllowed(endpointPermissionVO.getAccessAllowed());
		}

		projectRoleEndpointRepository.save(projectRoleEndpointEntity);
	}

	private void saveProjectRoleEndpoint(ProjectRoleEndpointVO projectRoleEndpointVO,
			List<MicroServiceEndpointEntity> allEndpoints, Long projectRoleId) {

		if (isEndpointValid(projectRoleEndpointVO.getEndpointId(), allEndpoints)) {

			ProjectRoleEndpointEntity projectRoleEndpointEntity;

			if (Objects.isNull(projectRoleEndpointVO.getProjectRoleEndpointId())) {

				projectRoleEndpointEntity = projectRoleEndpointRepository.getEndpointByProjectRoleIdAndEndpointId(
						projectRoleId, projectRoleEndpointVO.getEndpointId()).orElse(null);

				if (Objects.isNull(projectRoleEndpointEntity)) {

					projectRoleEndpointEntity = new ProjectRoleEndpointEntity();
					mapper.map(projectRoleEndpointVO, projectRoleEndpointEntity);
				}

			} else {

				Optional<ProjectRoleEndpointEntity> entity = projectRoleEndpointRepository.findById(
						projectRoleEndpointVO.getProjectRoleEndpointId());

				if (entity.isPresent()) {

					projectRoleEndpointEntity = entity.get();

				} else {

					log.error("Could not find projectRoleEndpointEntity with ID {}",
							projectRoleEndpointVO.getProjectRoleEndpointId());

					return;
				}
			}

			setProjectRoleEdnPointEntities(projectRoleEndpointEntity, projectRoleEndpointVO, projectRoleId);

		} else {

			log.error("Could not process projectRoleEndpoint as endpoint is invalid for {}", projectRoleEndpointVO);
		}
	}

	private void setProjectRoleEdnPointEntities(ProjectRoleEndpointEntity projectRoleEndpointEntity,
			ProjectRoleEndpointVO projectRoleEndpointVO, Long projectRoleId) {

		projectRoleEndpointEntity.setProjectRoleId(projectRoleId);

		if (Objects.isNull(projectRoleEndpointVO.getAccessAllowed())) {

			projectRoleEndpointEntity.setAccessAllowed(Boolean.FALSE);

		} else {

			projectRoleEndpointEntity.setAccessAllowed(projectRoleEndpointVO.getAccessAllowed());
		}

		projectRoleEndpointRepository.save(projectRoleEndpointEntity);
	}

	private boolean isEndpointValid(Long endpointId, List<MicroServiceEndpointEntity> allEndpoints) {

		return allEndpoints.stream().anyMatch(t -> t.getEndpointId().equals(endpointId));
	}

	private void generateErrorResponse(String errorMessage, String errorField, ProjectRoleEndpointResponse response) {

		response.setStatus(TRANSACTION_STATUS_FAILED);
		ValidationError error = new ValidationError();
		error.setFieldName(errorField);
		error.setValidationErrorCode(errorMessage);
		response.setValidationList(Collections.singletonList(error));
	}

	private void addErrorToResponse(String errorMessage, BaseResponse response) {

		ValidationError error = new ValidationError();
		error.setValidationErrorCode(errorMessage);

		if (Objects.isNull(response.getValidationList())) {

			response.setValidationList(new ArrayList<>());
		}

		response.getValidationList().add(error);
	}

}
