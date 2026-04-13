package com.mars.tenantmanager.services;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.mars.tenantmanager.contract.BusinessDaysVO;
import com.mars.tenantmanager.contract.BusinessUnitConfigVO;
import com.mars.tenantmanager.contract.ConfigProperties;
import com.mars.tenantmanager.contract.DisplayLabelVO;
import com.mars.tenantmanager.contract.ExportConfigVO;
import com.mars.tenantmanager.contract.FieldNewVO;
import com.mars.tenantmanager.contract.GridColumnPropertiesVO;
import com.mars.tenantmanager.contract.GridVO;
import com.mars.tenantmanager.contract.HolidayVO;
import com.mars.tenantmanager.contract.PageNewVO;
import com.mars.tenantmanager.contract.PermissionGroupVO;
import com.mars.tenantmanager.contract.ProjectRoleVO;
import com.mars.tenantmanager.contract.ProjectStandaloneResponse;
import com.mars.tenantmanager.contract.SectionNewVO;
import com.mars.tenantmanager.contract.TaskTypeResponse;
import com.mars.tenantmanager.contract.TeamVO;
import com.mars.tenantmanager.contract.TenantBaseResponse;
import com.mars.tenantmanager.contract.TransactionSearchResponse;
import com.mars.tenantmanager.contract.TransactionsRequest;
import com.mars.tenantmanager.contract.TransactionsResponse;
import com.mars.tenantmanager.contract.TransactionsVO;
import com.mars.tenantmanager.contract.UiPermissionsVO;
import com.mars.tenantmanager.contract.v2.UIFieldV2VO;
import com.mars.tenantmanager.contract.v2.UIGridColumnV2VO;
import com.mars.tenantmanager.contract.v2.UIGridV2VO;
import com.mars.tenantmanager.contract.v2.UIPageVO;
import com.mars.tenantmanager.contract.v2.UITemplatesVO;
import com.mars.tenantmanager.exception.OperationErrorException;
import com.mars.tenantmanager.model.BusinessDaysEntity;
import com.mars.tenantmanager.model.BusinessUnitEntity;
import com.mars.tenantmanager.model.FieldEntity;
import com.mars.tenantmanager.model.GridEntity;
import com.mars.tenantmanager.model.HolidaysEntity;
import com.mars.tenantmanager.model.Owner;
import com.mars.tenantmanager.model.PageEntity;
import com.mars.tenantmanager.model.PermissionGroupEntity;
import com.mars.tenantmanager.model.ProjectRoleEntity;
import com.mars.tenantmanager.model.RestoreStatus;
import com.mars.tenantmanager.model.S3ObjectSummary;
import com.mars.tenantmanager.model.SectionEntity;
import com.mars.tenantmanager.model.TeamEntity;
import com.mars.tenantmanager.model.TransactionsEntity;
import com.mars.tenantmanager.model.UiPermissionsEntity;
import com.mars.tenantmanager.model.v2.PageEntityV2;
import com.mars.tenantmanager.model.v2.UIFieldEntityV2;
import com.mars.tenantmanager.model.v2.UIGridColumnEntityV2;
import com.mars.tenantmanager.model.v2.UIGridEntityV2;
import com.mars.tenantmanager.model.v2.UITemplatesEntityV2;
import com.mars.tenantmanager.repository.BusinessDaysRepository;
import com.mars.tenantmanager.repository.BusinessUnitRepository;
import com.mars.tenantmanager.repository.FieldRepository;
import com.mars.tenantmanager.repository.GridRepository;
import com.mars.tenantmanager.repository.PageRepository;
import com.mars.tenantmanager.repository.PermissionRepository;
import com.mars.tenantmanager.repository.ProjectHolidaysRepository;
import com.mars.tenantmanager.repository.ProjectRepository;
import com.mars.tenantmanager.repository.ProjectRoleRepository;
import com.mars.tenantmanager.repository.SectionRepository;
import com.mars.tenantmanager.repository.TeamRepository;
import com.mars.tenantmanager.repository.TransactionsRepository;
import com.mars.tenantmanager.repository.UiPermissionRepository;
import com.mars.tenantmanager.repository.v2.PageRepositoryV2;
import com.mars.tenantmanager.repository.v2.UIFieldsRepositoryV2;
import com.mars.tenantmanager.repository.v2.UIGridColumnRepositoryV2;
import com.mars.tenantmanager.repository.v2.UIGridsRepositoryV2;
import com.mars.tenantmanager.repository.v2.UITemplatesRepositoryV2;
import com.mars.tenantmanager.util.TMDozerMapper;
import com.mars.tenantmanager.util.TenantManagerConstants;
import com.maximus.mars.common.credentials.service.AWSS3ManagerService;
import com.maximus.mars.crm.multitenant.service.DateTimeProvider;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.ListObjectsV2Request;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import static com.mars.tenantmanager.util.TenantManagerConstants.EXPORT;
import static com.mars.tenantmanager.util.TenantManagerConstants.EXPORT_IMPORT_BU_DAYS;
import static com.mars.tenantmanager.util.TenantManagerConstants.EXPORT_IMPORT_HOLIDAYS;
import static com.mars.tenantmanager.util.TenantManagerConstants.EXPORT_IMPORT_PERMISSIONS;
import static com.mars.tenantmanager.util.TenantManagerConstants.EXPORT_IMPORT_PROJECT;
import static com.mars.tenantmanager.util.TenantManagerConstants.EXPORT_IMPORT_ROLES;
import static com.mars.tenantmanager.util.TenantManagerConstants.EXPORT_IMPORT_UI_CONFIG;
import static com.mars.tenantmanager.util.TenantManagerConstants.FAIL;
import static com.mars.tenantmanager.util.TenantManagerConstants.IMPORT;
import static com.mars.tenantmanager.util.TenantManagerConstants.PROJECT;
import static com.mars.tenantmanager.util.TenantManagerConstants.SUCCESS;
import static com.mars.tenantmanager.util.TenantManagerConstants.TRANSACTION_TYPE_FIELD;
import static com.mars.tenantmanager.util.TenantManagerConstants.TRANSACTION_TYPE_GRID;
import static com.mars.tenantmanager.util.TenantManagerConstants.TRANSACTION_TYPE_GRID_COLUMN;
import static com.mars.tenantmanager.util.TenantManagerConstants.TRANSACTION_TYPE_SECTION;
import static com.mars.tenantmanager.util.TenantManagerConstants.TRANSACTION_STATUS_COMPLETED;
import static com.mars.tenantmanager.util.TenantManagerConstants.TRANSACTION_STATUS_FAILED;

@Configuration
@Slf4j
@RequiredArgsConstructor
@Service
public class ExportConfigService {

	private final ConfigProperties configProperties;

	private final AWSS3ManagerService awsS3ManagerService;

	private final PageRepository pageRepository;

	private final SectionRepository sectionRepository;

	private final FieldRepository fieldRepository;

	private final GridRepository gridRepository;

	private final ProjectRoleRepository projectRoleRepository;

	private final PermissionRepository permissionRepository;

	private final UiPermissionRepository uiPermissionRepository;

	private final BusinessUnitRepository businessUnitRepository;

	private final ProjectHolidaysRepository projectHolidaysRepository;

	private final BusinessDaysRepository businessDaysRepository;

	private final TenantManagerService tenantManagerService;

	private final TeamRepository teamRepository;

	private final ProjectRepository projectRepository;

	private final TMDozerMapper mapper;

	private final RestTemplate restTemplate;

	private final TransactionsRepository transactionsRepository;

	// TM enhancement dependencies
	private final PageRepositoryV2 pageRepositoryV2;

	private final UITemplatesRepositoryV2 templatesRepositoryV2;

	private final UIFieldsRepositoryV2 uiFieldsRepositoryV2;

	private final UIGridsRepositoryV2 uiGridsRepositoryV2;

	private final UIGridColumnRepositoryV2 uiGridColumnRepositoryV2;

	@Transactional
	public void exportConfiguration(ExportConfigVO config) {

		Map<String, Object> generatedConfig = null;

		try {

			switch (config.getModuleName()) {

				case EXPORT_IMPORT_PROJECT:
					generatedConfig = createCPProjectConfigurationPatch(config);
					break;
				case EXPORT_IMPORT_UI_CONFIG:
					generatedConfig = createCPUIConfigurationPatch(config);
					break;
				default:
					break;
			}

			publishConfig(config, generatedConfig);

		} catch (OperationErrorException ex) {

			log.error("OperationErrorException error in exportConfiguration: {}", ex.getLocalizedMessage());
			updateTransactionStatus(config, TRANSACTION_STATUS_FAILED, ex.getLocalizedMessage(), "", EXPORT);

		} catch (Exception ex) {

			log.error("Exception Export error in exportConfiguration: {}", ex.getLocalizedMessage());
			updateTransactionStatus(config, TRANSACTION_STATUS_FAILED, ex.getLocalizedMessage(), "", EXPORT);
		}
	}

	protected void publishConfig(ExportConfigVO config, Map<String, Object> generatedConfig)
			throws JsonProcessingException {

		ObjectMapper objectMapper = new ObjectMapper();
		objectMapper.registerModule(new JavaTimeModule());
		objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
		String json = objectMapper.writeValueAsString(generatedConfig);
		String fileName = generateFileName(config, generatedConfig);

		try (S3Client s3 = awsS3ManagerService.awsS3ClientWithAssumedRole(configProperties.getAssumeRole(),
				configProperties.getAssumeRoleSessionName(), configProperties.getAssumeRoleSessionDuration(),
				configProperties.getRegion(), configProperties.getExternalId())) {

			PutObjectRequest putObjectRequest = PutObjectRequest.builder().bucket(configProperties.getBucket())
					.key(fileName).contentType("application/json").build();

			s3.putObject(putObjectRequest, software.amazon.awssdk.core.sync.RequestBody.fromString(json));
			log.debug("File uploaded in s3 {}", fileName);
			log.debug("config {}", json);

			updateTransactionStatus(config, TRANSACTION_STATUS_COMPLETED, SUCCESS, fileName, EXPORT);
		}
	}

	public void processTaskTemplateConfig(Map<String, Object> receivedConfig) {

		final String configKey = "config";
		final String errorKey = "error";
		final String dataKey = "data";

		try {

			log.debug("receivedConfig.get(config) {}", receivedConfig.get(configKey));
			log.debug("receivedConfig.get(data) {}", receivedConfig.get(dataKey));
			ExportConfigVO config = new ExportConfigVO();

			@SuppressWarnings("unchecked")
			Map<String, Object> tempConfig = (Map<String, Object>) receivedConfig.get(configKey);
			config.setModuleName(String.valueOf(tempConfig.get("moduleName")));
			config.setProjectId(Long.parseLong(tempConfig.get("projectId").toString()));
			config.setTransactionId(String.valueOf(tempConfig.get("transactionId")));
			String threadName = Thread.currentThread().getName();
			Thread.currentThread().setName(config.getTransactionId());
			config.setUserId(String.valueOf(tempConfig.get("userId")));
			config.setTransactionType(String.valueOf(tempConfig.get("transactionType")));

			if (receivedConfig.get(errorKey) != null) {

				log.error("Error on task template generation {}", receivedConfig.get("error"));
				String error = (String) receivedConfig.get(errorKey);
				updateTransactionStatus(config, TRANSACTION_STATUS_FAILED, error, "", config.getTransactionType());

			} else if (receivedConfig.get("data") != null && receivedConfig.get("config") != null) {

				ProjectStandaloneResponse project = createProjectConfig(config);

				@SuppressWarnings("unchecked")
				Map<String, Object> generatedConfig = (Map<String, Object>) receivedConfig.get("data");
				generatedConfig.put(PROJECT, project);
				publishConfig(config, generatedConfig);

			} else if (IMPORT.equals(config.getTransactionType())) {

				updateTransactionStatus(config, TRANSACTION_STATUS_COMPLETED, "", "", config.getTransactionType());
			}

			Thread.currentThread().setName(threadName);

		} catch (Exception ex) {

			throw new OperationErrorException(ex.getLocalizedMessage());
		}
	}

	private String generateFileName(ExportConfigVO config, Map<String, Object> generatedConfig) {

		String moduleName = config.getModuleName().toLowerCase();
		log.debug("in - generateFileName {}", moduleName);
		String env = configProperties.getEnvironment().replace("/", "");
		Object projectObject = generatedConfig.get(PROJECT);
		ProjectStandaloneResponse project = new ProjectStandaloneResponse();
		mapper.map(projectObject, project);
		String projectName = project.getProjectName().toLowerCase();

		LocalDate date = DateTimeProvider.get().timeNow().toLocalDate();
		String timestamp = date.getMonthValue() + "" + date.getDayOfMonth() + date.getYear();
		List<S3ObjectSummary> files = getFiles(configProperties.getEnvironment());
		List<Integer> versions = new ArrayList<>();
		String fileName;

		files.forEach(file -> {

			CharSequence seq = configProperties.getEnvironment().toUpperCase() + projectName + "-" + moduleName + "-"
					+ env.toLowerCase() + "-" + timestamp;
			boolean status = file.getKey().contains(seq);

			if (status) {

				versions.add(getVersionNumber(file));
			}
		});

		log.debug("versions {}", versions.size());

		if (!versions.isEmpty()) {

			Collections.sort(versions);
			fileName = configProperties.getEnvironment().toUpperCase() + projectName + "-" + moduleName + "-"
					+ env.toLowerCase() + "-" + timestamp + "-v" + versions.getLast() + ".json";

		} else {

			fileName = configProperties.getEnvironment().toUpperCase() + projectName + "-" + moduleName + "-"
					+ env.toLowerCase() + "-" + timestamp + "-v1.json";
		}

		log.debug("filename {}", fileName);

		return fileName;
	}

	private int getVersionNumber(S3ObjectSummary fileName) {

		String fileKey = fileName.getKey().replaceFirst("[.][^.]+$", "");
		log.debug("file key {} {}", fileKey, fileKey.length());
		String currentVersion = fileKey.substring(fileKey.length() - 1);
		log.debug("currentVersion {}", currentVersion);
		int v = Integer.parseInt(currentVersion);
		log.debug("desired version {}", "v".concat(String.valueOf(v + 1)));

		return v + 1;
	}

	public List<S3ObjectSummary> getFiles(String environment) {

		List<S3ObjectSummary> summaries = new ArrayList<>();

		try (S3Client s3 = awsS3ManagerService.awsS3ClientWithAssumedRole(configProperties.getAssumeRole(),
				configProperties.getAssumeRoleSessionName(), configProperties.getAssumeRoleSessionDuration(),
				configProperties.getRegion(), configProperties.getExternalId())) {

			ListObjectsV2Request request = ListObjectsV2Request.builder().bucket(configProperties.getBucket())
					.prefix(environment).build();

			// Use paginator to handle all pages
			s3.listObjectsV2Paginator(request).stream().flatMap(resp -> resp.contents().stream()).forEach(obj -> {
				S3ObjectSummary summary = new S3ObjectSummary();
				summary.setKey(obj.key());
				summary.setSize(obj.size());
				summary.setETag(obj.eTag());
				summary.setStorageClass(obj.storageClassAsString());
				summary.setOwner(createOwner(obj.owner()));
				summary.setRestoreStatus(createRestoreStatus(obj.restoreStatus()));
				summaries.add(summary);
			});

		} catch (Exception ex) {
			log.error("error on get files {}", ex.getLocalizedMessage());
		}

		return summaries;
	}

	private RestoreStatus createRestoreStatus(software.amazon.awssdk.services.s3.model.RestoreStatus restoreStatus) {

		if (null == restoreStatus) {

			return null;
		}

		RestoreStatus restoreStatus1 = new RestoreStatus();
		restoreStatus1.setIsRestoreInProgress(restoreStatus.isRestoreInProgress());
		restoreStatus1.setRestoreExpiryDate(restoreStatus.restoreExpiryDate());

		return restoreStatus1;
	}

	private Owner createOwner(software.amazon.awssdk.services.s3.model.Owner owner) {

		if (null == owner) {

			return null;
		}

		Owner owner1 = new Owner();
		owner1.setId(owner.id());
		owner1.setDisplayName(owner.displayName());

		return owner1;
	}

	protected Map<String, Object> createCPProjectConfigurationPatch(ExportConfigVO config) {

		Map<String, Object> projectConfig = new HashMap<>();
		projectConfig.put(config.getModuleName().toLowerCase(), createProjectConfig(config));
		projectConfig.put("businessUnits", getBusinessUnitsAndTeamsConfigurationPatch(config));
		Map<String, Object> object = getCPRolesAndPermissionsConfigurationPatch(config);
		projectConfig.put(EXPORT_IMPORT_ROLES, object.get(EXPORT_IMPORT_ROLES));
		projectConfig.put(EXPORT_IMPORT_PERMISSIONS, object.get(EXPORT_IMPORT_PERMISSIONS));
		Map<String, Object> holidays = getCPHolidaysAndBusinessDaysConfigurationPatch(config);
		projectConfig.put(EXPORT_IMPORT_HOLIDAYS, holidays.get(EXPORT_IMPORT_HOLIDAYS));
		projectConfig.put(EXPORT_IMPORT_BU_DAYS, holidays.get(EXPORT_IMPORT_BU_DAYS));
		log.info("export {}", projectConfig);

		return projectConfig;
	}

	protected Map<String, Object> getCPHolidaysAndBusinessDaysConfigurationPatch(ExportConfigVO config) {

		Map<String, Object> object = new HashMap<>();

		try {

			List<HolidaysEntity> holidayEntities = projectHolidaysRepository.fetchByProject(config.getProjectId());
			List<HolidayVO> holidays = new ArrayList<>();
			holidayEntities.forEach(holiday -> {

				HolidayVO holidayVO = new HolidayVO();
				mapper.map(holiday, holidayVO);
				holidayVO.setProjectId(null);
				holidayVO.setHolidayId(null);
				holidayVO.setCreatedBy(null);
				holidayVO.setUpdatedBy(null);
				holidays.add(holidayVO);
			});

			List<BusinessDaysEntity> days = businessDaysRepository.findByProjectId(config.getProjectId());
			List<BusinessDaysVO> businessDays = new ArrayList<>();

			days.forEach(day -> {

				BusinessDaysVO businessDaysVO = new BusinessDaysVO();
				mapper.map(day, businessDaysVO);
				businessDaysVO.setProjectId(null);
				businessDaysVO.setBusinessDaysId(null);
				businessDaysVO.setCreatedBy(null);
				businessDaysVO.setUpdatedBy(null);
				businessDays.add(businessDaysVO);
			});

			object.put(EXPORT_IMPORT_HOLIDAYS, holidays);
			object.put(EXPORT_IMPORT_BU_DAYS, businessDays);

		} catch (Exception ex) {

			throw new OperationErrorException(ex.getLocalizedMessage());
		}

		return object;
	}

	protected Map<String, Object> getCPRolesAndPermissionsConfigurationPatch(ExportConfigVO config) {

		Map<String, Object> object = new HashMap<>();

		try {

			List<ProjectRoleEntity> projectRoleEntities = projectRoleRepository.findByProjectIds(config.getProjectId());
			List<PermissionGroupVO> permissions = new ArrayList<>();
			List<ProjectRoleVO> roles = new ArrayList<>();

			projectRoleEntities.forEach(role -> {

				ProjectRoleVO projectRoleVO = new ProjectRoleVO();
				mapper.map(role, projectRoleVO);
				List<PermissionGroupEntity> permissionGroupList = permissionRepository.getPermissionsByProjectRoleId(
						role.getProjectRoleId());

				permissionGroupList.forEach(permission -> {

					PermissionGroupVO permissionGroupVO = new PermissionGroupVO();
					mapper.map(permission, permissionGroupVO);
					permissionGroupVO.setPermissionGroupId(null);
					permissionGroupVO.setPermissions(null);
					permissionGroupVO.setProjectRolePermissions(null);
					permissionGroupVO.setCreatedBy(null);
					permissionGroupVO.setUpdatedBy(null);
					permissions.add(permissionGroupVO);
				});

				projectRoleVO.setProjectId(null);
				projectRoleVO.setProjectRoleId(null);
				projectRoleVO.setProjectRolePermission(null);
				projectRoleVO.setCreatedBy(null);
				projectRoleVO.setUpdatedBy(null);
				projectRoleVO.setUserProjectRoles(null);
				roles.add(projectRoleVO);
			});

			object.put(EXPORT_IMPORT_ROLES, roles);
			object.put(EXPORT_IMPORT_PERMISSIONS, permissions);

		} catch (Exception ex) {

			throw new OperationErrorException(ex.getLocalizedMessage());
		}

		return object;
	}

	protected List<BusinessUnitConfigVO> getBusinessUnitsAndTeamsConfigurationPatch(ExportConfigVO config) {

		List<BusinessUnitEntity> businessUnitEntities;
		List<BusinessUnitConfigVO> businessUnits = new ArrayList<>();

		try {

			businessUnitEntities = businessUnitRepository.fetchByProject(config.getProjectId());

			businessUnitEntities.forEach(businessUnitEntity -> {

				BusinessUnitConfigVO businessUnitConfigVO = new BusinessUnitConfigVO();
				mapper.map(businessUnitEntity, businessUnitConfigVO);
				TaskTypeResponse taskTypeResponse = getTaskTypes(businessUnitEntity.getBusinessUnitId());
				List<Map<String, String>> taskTypes = new ArrayList<>();

				taskTypeResponse.getTaskTypeList().forEach(object -> {

					Map<String, String> taskType = new HashMap<>();
					taskType.put("taskTypeName", (String) object.get("taskTypeName"));
					taskType.put("taskTypeDesc", (String) object.get("taskTypeDesc"));
					taskTypes.add(taskType);
				});

				businessUnitConfigVO.setTaskTypes(taskTypes);
				List<TeamEntity> teamList = teamRepository.fetchByBusinessUnitId(
						businessUnitConfigVO.getBusinessUnitId());
				businessUnitConfigVO.setBusinessUnitId(null);
				businessUnitConfigVO.setProjectId(null);
				businessUnitConfigVO.setCreatedBy(null);
				businessUnitConfigVO.setUpdatedBy(null);
				List<TeamVO> teams = new ArrayList<>();

				teamList.forEach(team -> {

					TeamVO teamVo = new TeamVO();
					mapper.map(team, teamVo);
					teamVo.setBusinessUnitId(null);
					teamVo.setTeamId(null);
					teamVo.setProjectId(null);
					teamVo.setCreatedBy(null);
					teamVo.setUpdatedBy(null);
					teams.add(teamVo);
				});

				businessUnitConfigVO.setTeams(teams);
				businessUnits.add(businessUnitConfigVO);
			});

		} catch (Exception ex) {

			throw new OperationErrorException(ex.getLocalizedMessage());
		}

		return businessUnits;
	}

	protected HttpHeaders getHeaders() {

		HttpHeaders requestHeaders = new HttpHeaders();
		requestHeaders.set("Content-Type", "application/json");
		requestHeaders.set("Project-Name", "BLCRM");

		return requestHeaders;
	}

	protected TaskTypeResponse getTaskTypes(Long businessUnitId) {

		TaskTypeResponse taskTypeResponse = null;

		try {

			String suffix = "/refType/BUSINESS_UNIT";
			String prefix = "/mars/tm/tasktype/link/refId/";
			String url = configProperties.getTaskTemplateUrl() + prefix + businessUnitId + suffix;
			HttpEntity<Object> requestEntity = new HttpEntity<>(getHeaders());

			ResponseEntity<TaskTypeResponse> responseEntity = restTemplate.exchange(url, HttpMethod.GET, requestEntity,
					TaskTypeResponse.class);

			if (HttpStatus.OK.equals(responseEntity.getStatusCode())) {

				log.debug("received data from task template {}", responseEntity.getBody());
				taskTypeResponse = responseEntity.getBody();

			} else {

				log.debug("error in saving the data in getTaskTypes: {}", responseEntity.getBody());
			}

		} catch (Exception ex) {

			log.error("Exception in getTaskTypes: {}", ex.getLocalizedMessage());

			throw new OperationErrorException(ex.getLocalizedMessage());
		}

		return taskTypeResponse;
	}

	protected ProjectStandaloneResponse createProjectConfig(ExportConfigVO config) {

		TenantBaseResponse response = tenantManagerService.getTenant(config.getProjectId());
		ProjectStandaloneResponse project = response.getProjectResponse().getProjectRequest();
		project.setProjectId(null);
		project.setProductId(null);

		if (TenantManagerConstants.EXPORT_IMPORT_UI_CONFIG_TEMPLATES.equalsIgnoreCase(config.getModuleName())) {

			project.setProvisioningStatus(null);
			project.setProjectContacts(null);

		} else {

			project.getProvisioningStatus().forEach(status -> {

				status.setProjectId(null);
				status.setProjectStatusId(null);
				status.setCreatedOn(null);
				status.setUpdatedOn(null);
				status.setCreatedBy(null);
				status.setUpdatedBy(null);
			});

			project.getProjectContacts().forEach(contact -> {

				contact.setProjectId(null);
				contact.setProjectContactId(null);
				contact.setCreatedOn(null);
				contact.setUpdatedOn(null);
				contact.setCreatedBy(null);
				contact.setUpdatedBy(null);
			});
		}

		project.setProjectStatus(null);
		project.setProjectContact(null);
		project.setCreatedOn(null);
		project.setUpdatedOn(null);
		project.setCreatedBy(null);
		project.setUpdatedBy(null);

		return project;
	}

	protected Map<String, Object> createCPUIConfigurationPatch(ExportConfigVO config) {

		Map<String, Object> generatedConfig = new HashMap<>();

		try {

			ProjectStandaloneResponse response = createProjectConfig(config);
			generatedConfig.put(PROJECT, response);
			List<PageEntity> pages = pageRepository.getPageByProjectId(config.getProjectId());
			Map<Long, String> permissionIDToNameMap = getPermissionsMap(config.getProjectId());
			List<PageNewVO> pageList = new ArrayList<>();

			pages.forEach(pageEntity -> {

				PageNewVO page = new PageNewVO();
				log.debug("Exporting page details for {}", pageEntity.getKey());
				mapper.map(pageEntity, page);
				page.setPermissions(
						preparePermissions(pageEntity.getPageId(), TenantManagerConstants.TRANSACTION_TYPE_PAGE,
								permissionIDToNameMap));
				prepareSections(page, permissionIDToNameMap);
				page.setPageId(null);
				page.setProjectId(null);
				pageList.add(page);
			});

			generatedConfig.put("pages", pageList);

		} catch (Exception ex) {

			log.error("Error exporting page details {}", ex.getLocalizedMessage(), ex);

			throw new OperationErrorException(ex.getLocalizedMessage());
		}

		return generatedConfig;
	}

	private Map<Long, String> getPermissionsMap(Long projectId) {

		Map<Long, String> permissionsIdToNameMap = new HashMap<>();
		List<PermissionGroupEntity> permissionGroups = permissionRepository.findPermissionGroupByProjectId(projectId,
				DateTimeProvider.get().timeNow().toLocalDate());

		if (CollectionUtils.isNotEmpty(permissionGroups)) {

			permissionGroups.forEach(
					p -> permissionsIdToNameMap.put(p.getPermissionGroupId(), p.getPermissionGroupName()));
		}

		return permissionsIdToNameMap;
	}

	private List<UiPermissionsVO> preparePermissions(Long objectId, String objectType,
			Map<Long, String> permissionIDToNameMap) {

		List<UiPermissionsEntity> permissionsEntities = uiPermissionRepository.getUiPermissionByObjectByTypeAndId(
				objectType, objectId);
		removeDuplicatePermissionsIfExists(permissionsEntities);
		List<UiPermissionsVO> permissionsVOS = new ArrayList<>();

		if (CollectionUtils.isNotEmpty(permissionsEntities)) {

			permissionsEntities.forEach(p -> {

				if (Objects.nonNull(p.getPermissionGroupId())) {

					preparePermission(p, permissionIDToNameMap, permissionsVOS);
				}
			});
		}

		return permissionsVOS;
	}

	private void removeDuplicatePermissionsIfExists(List<UiPermissionsEntity> permissionsEntities) {

		if (CollectionUtils.isNotEmpty(permissionsEntities)) {

			List<String> permissionKeys = new ArrayList<>();
			Iterator<UiPermissionsEntity> it = permissionsEntities.iterator();

			while ((it.hasNext())) {

				UiPermissionsEntity permissionsEntity = it.next();

				if (Objects.nonNull(permissionsEntity.getPermissionGroupId()) && Objects.nonNull(
						permissionsEntity.getObjectId())) {

					String key = permissionsEntity.getPermissionGroupId() + permissionsEntity.getObjectId()
							+ permissionsEntity.getObjectType();

					if (permissionKeys.contains(key)) {

						log.warn("Removing duplicate permission for permissionGroupId={}, objectId={}, objectType={}",
								permissionsEntity.getPermissionGroupId(), permissionsEntity.getObjectId(),
								permissionsEntity.getObjectType());
						it.remove();

					} else {

						permissionKeys.add(key);
					}

				} else {

					log.warn("Removing invalid permission entity {}", permissionsEntity);
					it.remove();
				}
			}
		}
	}

	protected void preparePermission(UiPermissionsEntity p, Map<Long, String> permissionIDToNameMap,
			List<UiPermissionsVO> permissionsVOS) {

		UiPermissionsVO permissionsVO = new UiPermissionsVO();
		mapper.map(p, permissionsVO);
		permissionsVO.setObjectId(null);
		permissionsVO.setPermissionGroupId(null);
		permissionsVO.setUiPermissionId(null);

		if (permissionIDToNameMap.containsKey(p.getPermissionGroupId())) {

			permissionsVO.setPermissionGroupName(permissionIDToNameMap.get(p.getPermissionGroupId()));
			permissionsVOS.add(permissionsVO);

		} else {

			if (p.getPermissionGroupId() == null) {

				log.info("Invalid permission group entity {}", p);
			}

			log.info(
					"Ignoring invalid permission group {} mapped to object id {}, object type {}. Permission group id has to be in {}",
					p.getPermissionGroupId(), p.getObjectId(), p.getObjectType(), permissionIDToNameMap.keySet());
		}
	}

	private void prepareSections(PageNewVO page, Map<Long, String> permissionIDToNameMap) {

		List<SectionNewVO> sectionList = new ArrayList<>();
		List<SectionEntity> sections = sectionRepository.getSectionsByPage(page.getPageId());

		for (SectionEntity sectionEntity : sections) {

			log.debug("Exporting section details for {}", sectionEntity.getKey());
			SectionNewVO sectionNewVO = new SectionNewVO();
			mapper.map(sectionEntity, sectionNewVO);
			List<FieldNewVO> fieldList = new ArrayList<>();
			List<FieldEntity> fieldSet = fieldRepository.getFieldsBySection(sectionNewVO.getSectionId());

			for (FieldEntity fieldEntity : fieldSet) {

				log.debug("Exporting field details for {}", fieldEntity.getKey());
				FieldNewVO fieldNewVO = new FieldNewVO();
				mapper.map(fieldEntity, fieldNewVO);
				fieldNewVO.setFieldId(null);
				fieldNewVO.setSectionId(null);
				fieldNewVO.setPermissions(
						preparePermissions(fieldEntity.getFieldId(), TRANSACTION_TYPE_FIELD, permissionIDToNameMap));
				prepareLabel(fieldNewVO.getLabels());
				prepareDateConfig(fieldNewVO);
				fieldList.add(fieldNewVO);
			}

			prepareGrid(sectionNewVO, permissionIDToNameMap);
			prepareLabel(sectionNewVO.getLabels());

			sectionNewVO.setFields(fieldList);
			sectionNewVO.setPageId(null);
			sectionNewVO.setPermissions(
					preparePermissions(sectionEntity.getSectionId(), TRANSACTION_TYPE_SECTION, permissionIDToNameMap));
			sectionNewVO.setSectionId(null);
			sectionList.add(sectionNewVO);
		}

		page.setSections(sectionList);
	}

	private void prepareDateConfig(FieldNewVO fieldNewVO) {

		fieldNewVO.getDateConfig().forEach(dateConfig -> {

			dateConfig.setDateFieldId(null);
			dateConfig.setFieldId(null);
		});
	}

	private void prepareGrid(SectionNewVO sectionNewVO, Map<Long, String> permissionIDToNameMap) {

		List<GridVO> gridList = new ArrayList<>();
		List<GridEntity> gridSet = gridRepository.getGridsBySection(sectionNewVO.getSectionId());

		for (GridEntity gridEntity : gridSet) {

			GridVO gridVO = new GridVO();
			mapper.map(gridEntity, gridVO);
			gridVO.setGridId(null);
			gridVO.setSectionId(null);
			gridVO.setPermissions(
					preparePermissions(gridEntity.getGridId(), TRANSACTION_TYPE_GRID, permissionIDToNameMap));

			gridVO.getColumns().forEach(gridColumnVO -> {

				gridColumnVO.setPermissions(
						preparePermissions(gridColumnVO.getGridColumnId(), TRANSACTION_TYPE_GRID_COLUMN,
								permissionIDToNameMap));
				gridColumnVO.setGridId(null);
				gridColumnVO.setGridColumnId(null);

				Iterator<GridColumnPropertiesVO> voIterator = gridColumnVO.getProperties().iterator();

				while (voIterator.hasNext()) {

					GridColumnPropertiesVO propertiesVO = voIterator.next();

					if (StringUtils.isNotBlank(propertiesVO.getValue())) {

						propertiesVO.setGridColumnId(null);
						propertiesVO.setGridColumnPropertyId(null);
					} else {

						voIterator.remove(); // ignore GridColumnProperties Object with null or empty value
					}
				}
			});

			gridList.add(gridVO);
		}

		sectionNewVO.setGrids(gridList);
	}

	private void prepareLabel(List<DisplayLabelVO> labels) {

		labels.forEach(label -> {

			label.setDisplayLabelId(null);
			label.setFieldId(null);
			label.setSectionId(null);
		});
	}

	private void updateTransactionStatus(ExportConfigVO config, String status, String message, String fileName,
			String transactionType) {

		TransactionsEntity transactionsEntity = transactionsRepository.getTransactionDetailById(
				config.getTransactionId()).orElse(null);

		if (Objects.nonNull(transactionsEntity)) {

			log.debug("updateTransactionStatus message {} ", message);

		} else {

			log.debug("inserting transaction record message {} ", message);
			transactionsEntity = new TransactionsEntity();
			transactionsEntity.setCorelationId(config.getTransactionId());
			transactionsEntity.setModuleName(config.getModuleName());
			transactionsEntity.setTransactionType(config.getTransactionType());
			transactionsEntity.setProjectId(config.getProjectId());
		}

		transactionsEntity.setTransactionType(transactionType);
		transactionsEntity.setFileName(fileName);
		transactionsEntity.setStatus(status);
		transactionsEntity.setMessage(message);
		transactionsEntity = transactionsRepository.save(transactionsEntity);
		log.debug("file name in transaction -- {} , {}", fileName, transactionsEntity);
	}

	public TransactionsResponse getTransaction(String transactionId) {

		TransactionsResponse transactionsResponse = new TransactionsResponse();

		try {

			TransactionsEntity transactionEntity = transactionsRepository.getTransactionDetailById(transactionId).orElse(null);
			TransactionsVO transaction = new TransactionsVO();
			mapper.map(transactionEntity, transaction);
			transactionsResponse.setTransaction(transaction);
			transactionsResponse.setStatus(SUCCESS);

		} catch (Exception ex) {

			transactionsResponse.setStatus(FAIL);
		}

		return transactionsResponse;
	}

	public TransactionSearchResponse sortedTransactions(TransactionsRequest transactionVO, String projectName,
			Pageable pageable) {

		TransactionSearchResponse transactionsResponse = new TransactionSearchResponse();
		List<TransactionsVO> trans = new ArrayList<>();
		List<TransactionsEntity> transEntity;
		List<TransactionsEntity> allTransEntity;
		log.debug("moduleName {}", transactionVO.getModuleName());

		Long projectId = projectRepository.fetchIdByProjectName(projectName);

		if (transactionVO.getModuleName() != null) {

			log.debug("inside if block");
			transEntity = transactionsRepository.getDescendingTransactionsByModule(transactionVO.getTransactionType(),
					transactionVO.getModuleName(), projectId, pageable);
			allTransEntity = transactionsRepository.getAllTransactionsByModule(transactionVO.getTransactionType(),
					transactionVO.getModuleName(), projectId);

		} else {

			log.debug("inside else block");
			transEntity = transactionsRepository.getDescendingTransactions(transactionVO.getTransactionType(),
					projectId, pageable);
			allTransEntity = transactionsRepository.getAllTransactions(transactionVO.getTransactionType(), projectId);
		}

		int transactionSize = allTransEntity.size();
		mapper.map(transEntity, trans);
		log.debug("page {}", trans);
		transactionsResponse.setStatus(SUCCESS);
		transactionsResponse.setTransactions(transactionSize);
		transactionsResponse.setTransactionsList(trans);

		return transactionsResponse;
	}

	@Transactional
	public void exportUIConfigurationTemplates(ExportConfigVO config) {

		Map<String, Object> generatedConfig;

		try {

			if (TenantManagerConstants.EXPORT_IMPORT_UI_CONFIG_TEMPLATES.equalsIgnoreCase(config.getModuleName())) {

				generatedConfig = createUIConfigurationTemplatesPatch(config);

			} else {

				throw new OperationErrorException(
						"Invalid module for export of UI config of project " + config.getProjectId());
			}

			publishConfig(config, generatedConfig);

		} catch (OperationErrorException ex) {

			log.error("OperationErrorException error in exportUIConfigurationTemplates: {}", ex.getLocalizedMessage());
			updateTransactionStatus(config, TRANSACTION_STATUS_FAILED, ex.getLocalizedMessage(), "", EXPORT);

		} catch (Exception ex) {

			log.error("Exception Export error in exportUIConfigurationTemplates: {}", ex.getLocalizedMessage());
			updateTransactionStatus(config, TRANSACTION_STATUS_FAILED, ex.getLocalizedMessage(), "", EXPORT);
		}
	}

	private Map<String, Object> createUIConfigurationTemplatesPatch(ExportConfigVO config) {

		Map<String, Object> generatedConfig = new HashMap<>();

		try {

			ProjectStandaloneResponse response = createProjectConfig(config);
			generatedConfig.put(PROJECT, response);
			List<PageEntityV2> pages = pageRepositoryV2.findByProjectId(config.getProjectId());
			List<UIPageVO> pageList = new ArrayList<>();

			pages.forEach(pageEntity -> {

				UIPageVO page = new UIPageVO();
				log.debug("Exporting UI page details for {}", pageEntity.getKey());
				mapper.map(pageEntity, page);
				prepareTemplates(page);
				page.setPageId(null);
				page.setProjectId(null);
				page.setCreatedBy(null);
				page.setUpdatedBy(null);
				page.setPermissions(null);
				pageList.add(page);
			});

			generatedConfig.put("pageV2", pageList);

		} catch (Exception ex) {

			log.error("Error exporting page details {}", ex.getLocalizedMessage(), ex);

			throw new OperationErrorException(ex.getLocalizedMessage());
		}

		return generatedConfig;
	}

	private void prepareTemplates(UIPageVO page) {

		List<UITemplatesVO> templateList = new ArrayList<>();
		List<UITemplatesEntityV2> templatesEntity = templatesRepositoryV2.findByPageId(page.getPageId());

		for (UITemplatesEntityV2 templateEntity : templatesEntity) {

			log.debug("Exporting template details for {}", templateEntity.getKey());
			UITemplatesVO templatesVO = new UITemplatesVO();
			mapper.map(templateEntity, templatesVO);
			String templateType = templatesVO.getTemplateType();

			if (("FORM").equalsIgnoreCase(templateType)) {

				templatesVO.setFields(new ArrayList<>());
				getFields(templateEntity.getTemplateId(), templatesVO);

			} else if (("GRID").equalsIgnoreCase(templateType)) {

				getGridsAndGridColumns(templateEntity.getTemplateId(), templatesVO);
			}

			templatesVO.setTemplateId(null);
			templatesVO.setPageId(null);
			templatesVO.setPermissions(null);
			templatesVO.setCreatedBy(null);
			templatesVO.setUpdatedBy(null);
			templateList.add(templatesVO);
		}

		page.setTemplates(templateList);
	}

	private void getFields(Long templateId, UITemplatesVO templatesVO) {

		List<UIFieldEntityV2> uiFieldEntityV2s = uiFieldsRepositoryV2.findByTemplateId(templateId);

		if (!uiFieldEntityV2s.isEmpty()) {

			uiFieldEntityV2s.forEach(fieldEntityV2 -> {

				UIFieldV2VO uiFieldV2VO = new UIFieldV2VO();
				mapper.map(fieldEntityV2, uiFieldV2VO);
				uiFieldV2VO.setFieldId(null);
				uiFieldV2VO.setTemplateId(null);
				uiFieldV2VO.setPermissions(null);
				uiFieldV2VO.setCreatedOn(null);
				uiFieldV2VO.setCreatedBy(null);
				uiFieldV2VO.setUpdatedBy(null);
				uiFieldV2VO.setUpdatedOn(null);
				templatesVO.getFields().add(uiFieldV2VO);
			});
		}
	}

	private void getGridsAndGridColumns(Long templateId, UITemplatesVO templatesVO) {

		UIGridEntityV2 gridV2 = uiGridsRepositoryV2.findByTemplateId(templateId).orElse(null);

		if (gridV2 != null) {

			UIGridV2VO gridVO = new UIGridV2VO();
			mapper.map(gridV2, gridVO);
			List<UIGridColumnEntityV2> gridColumnEntity = uiGridColumnRepositoryV2.findByGridId(gridVO.getGridId());

			if (!gridColumnEntity.isEmpty()) {

				ArrayList<UIGridColumnV2VO> gridColumns = new ArrayList<>();

				gridColumnEntity.forEach(columnEntity -> {

					UIGridColumnV2VO gridColumn = new UIGridColumnV2VO();
					mapper.map(columnEntity, gridColumn);
					gridColumn.setGridColumnId(null);
					gridColumn.setGridId(null);
					gridColumn.setCreatedBy(null);
					gridColumn.setCreatedOn(null);
					gridColumn.setUpdatedBy(null);
					gridColumn.setUpdatedOn(null);
					gridColumn.setPermissions(null);
					gridColumns.add(gridColumn);
				});

				gridColumns.sort(Comparator.comparing(UIGridColumnV2VO::getKey));
				gridVO.setGridColumns(gridColumns);
			}

			gridVO.setGridId(null);
			gridVO.setTemplateId(null);
			gridVO.setCreatedBy(null);
			gridVO.setCreatedOn(null);
			gridVO.setUpdatedBy(null);
			gridVO.setUpdatedOn(null);
			gridVO.setPermissions(null);
			templatesVO.setGrid(gridVO);
		}
	}

}
