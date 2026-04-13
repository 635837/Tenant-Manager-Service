package com.mars.tenantmanager.services;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.mars.tenantmanager.contract.BusinessDaysVO;
import com.mars.tenantmanager.contract.BusinessUnitConfigVO;
import com.mars.tenantmanager.contract.ConfigProperties;
import com.mars.tenantmanager.contract.ExportConfigVO;
import com.mars.tenantmanager.contract.HolidayVO;
import com.mars.tenantmanager.contract.LinkLibraryPayloadVo;
import com.mars.tenantmanager.contract.PermissionGroupVO;
import com.mars.tenantmanager.contract.ProjectConfig;
import com.mars.tenantmanager.contract.ProjectRoleVO;
import com.mars.tenantmanager.contract.ProjectStandaloneResponse;
import com.mars.tenantmanager.contract.TaskTemplateConfig;
import com.mars.tenantmanager.contract.TeamVO;
import com.mars.tenantmanager.contract.v2.ProjectConfigV2;
import com.mars.tenantmanager.exception.OperationErrorException;
import com.mars.tenantmanager.model.BusinessDaysEntity;
import com.mars.tenantmanager.model.BusinessUnitEntity;
import com.mars.tenantmanager.model.HolidaysEntity;
import com.mars.tenantmanager.model.PermissionGroupEntity;
import com.mars.tenantmanager.model.ProjectContactEntity;
import com.mars.tenantmanager.model.ProjectEntity;
import com.mars.tenantmanager.model.ProjectRoleEntity;
import com.mars.tenantmanager.model.ProjectRolePermissionEntity;
import com.mars.tenantmanager.model.ProjectStatusEntity;
import com.mars.tenantmanager.model.TeamEntity;
import com.mars.tenantmanager.model.TransactionsEntity;
import com.mars.tenantmanager.repository.BusinessDaysRepository;
import com.mars.tenantmanager.repository.BusinessUnitRepository;
import com.mars.tenantmanager.repository.ExternalLinksRepository;
import com.mars.tenantmanager.repository.PermissionRepository;
import com.mars.tenantmanager.repository.ProjectContactEntityRepository;
import com.mars.tenantmanager.repository.ProjectHolidaysRepository;
import com.mars.tenantmanager.repository.ProjectRepository;
import com.mars.tenantmanager.repository.ProjectRoleRepository;
import com.mars.tenantmanager.repository.ProjectStatusRepository;
import com.mars.tenantmanager.repository.TeamRepository;
import com.mars.tenantmanager.repository.TransactionsRepository;
import com.mars.tenantmanager.util.TMDozerMapper;
import com.mars.tenantmanager.util.TenantManagerConstants;
import com.maximus.mars.common.credentials.service.AWSS3ManagerService;
import com.maximus.mars.crm.multitenant.service.DateTimeProvider;
import com.maximus.mars.link.management.model.ExternalLinksEntity;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Configuration;
import org.springframework.stereotype.Service;
import org.springframework.util.StreamUtils;
import software.amazon.awssdk.core.ResponseInputStream;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.GetObjectResponse;

import java.nio.charset.StandardCharsets;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Configuration
@Service
@Slf4j
@RequiredArgsConstructor
public class ImportConfigService {

	private final ConfigProperties configProperties;

	private final AWSS3ManagerService awsS3ManagerService;

	private final TMDozerMapper mapper;

	private final ProjectRepository projectRepository;

	private final ProjectStatusRepository projectStatusRepository;

	private final ProjectContactEntityRepository projectContactEntityRepository;

	private final ProjectRoleRepository projectRoleRepository;

	private final PermissionRepository permissionRepository;

	private final ProjectHolidaysRepository holidaysRepository;

	private final BusinessUnitRepository businessUnitRepository;

	private final TeamRepository teamRepository;

	private final ExternalLinksRepository externalLinksRepository;

	private final BusinessDaysRepository businessDaysRepository;

	private final TransactionsRepository transactionsRepository;

	private final ImportUIConfigService importUIConfigService;

	public void importConfiguration(ExportConfigVO config) {

		try {

			String content = downloadFile(config.getFileName());
			ObjectMapper objectMapper = new ObjectMapper().configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES,
					false);
			objectMapper.registerModule(new JavaTimeModule());
			objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
			ProjectConfig projectConfig = objectMapper.readValue(content, ProjectConfig.class);
			ProjectStandaloneResponse response = validateProjectInformation(projectConfig, config);

			if (response != null) {

				if (TenantManagerConstants.EXPORT_IMPORT_UI_CONFIG.equals(config.getModuleName())) {

					importUIConfigService.importUIConfig(projectConfig.getPages(), config);
					updateTransactionStatus(config, TenantManagerConstants.TRANSACTION_STATUS_COMPLETED,
							"UI config import is completed");

				} else {

					initiateDataImport(projectConfig, config);
				}

			} else {

				log.debug(TenantManagerConstants.TENANT_NOT_MATCHED);

				throw new OperationErrorException(TenantManagerConstants.TENANT_NOT_MATCHED);
			}

		} catch (OperationErrorException ex) {

			log.error(ex.getErrorMsg());
			updateTransactionStatus(config, TenantManagerConstants.TRANSACTION_STATUS_FAILED, ex.getLocalizedMessage());

		} catch (Exception ex) {

			log.error("Exception occurred during importConfiguration {}", ex.getLocalizedMessage());
			updateTransactionStatus(config, TenantManagerConstants.TRANSACTION_STATUS_FAILED, ex.getLocalizedMessage());
		}
	}

	public TaskTemplateConfig validateTenant(ExportConfigVO config) {

		TaskTemplateConfig response = new TaskTemplateConfig();

		try {

			ObjectMapper objectMapper = new ObjectMapper().configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES,
					false);
			objectMapper.registerModule(new JavaTimeModule());
			objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
			String content = downloadFile(config.getFileName());
			ProjectConfig projectConfig = objectMapper.readValue(content, ProjectConfig.class);
			ProjectStandaloneResponse project = validateProjectInformation(projectConfig, config);

			if (project != null) {

				response.setStatus(true);
				response.setContent(content);

			} else {

				response.setStatus(false);
				response.setErrorMessage("Config not matched with your tenant");
			}

		} catch (Exception ex) {

			response.setStatus(false);
			response.setErrorMessage("Config not matched with your tenant");
		}

		return response;
	}

	protected void initiateDataImport(ProjectConfig projectConfig, ExportConfigVO config) {

		try {

			importProjectInformation(projectConfig.getProject());
			importRolesInformation(projectConfig.getRoles(), config);
			importPermissionsInformation(projectConfig.getPermissions(), config);
			// InitiateTaskTemplate
			importHolidaysInformation(projectConfig.getHolidays(), config);
			importBusinessDaysInformation(projectConfig.getBusinessDays(), config);
			importBusinessUnitAndTeamsInformation(projectConfig.getBusinessUnits(), config);

			updateTransactionStatus(config, TenantManagerConstants.TRANSACTION_STATUS_COMPLETED,
					"Project import is completed");

		} catch (Exception ex) {

			throw new OperationErrorException(ex.getLocalizedMessage());
		}
	}

	void importProjectInformation(ProjectStandaloneResponse project) {

		try {

			log.debug("begin import Project Information contact  {}", project.getProjectContacts());
			log.debug("begin import Project Information status array {}", project.getProvisioningStatus());

			if (project.getProjectName() != null) {

				ProjectEntity projectEntity = projectRepository.findByProjectName(project.getProjectName()).orElse(null);

				if (projectEntity != null) {

					projectEntity.setContractEndDate(project.getContractEndDate());
					projectEntity.setContractId(project.getContractId());
					projectEntity.setContractStartDate(project.getContractStartDate());
					projectEntity.setCountry(project.getCountry());
					projectEntity.setGoLiveDate(project.getGoLiveDate());
					projectEntity.setProgramName(project.getProgramName());
					projectEntity.setState(project.getState());
					projectEntity.setStateAgencyName(project.getStateAgencyName());
					projectEntity.setTimeZone(project.getTimeZone());
					log.debug("inside update project");
					processProjectContacts(projectEntity, project.getProjectContacts());
					processProjectStatus(projectEntity, project.getProvisioningStatus());

				} else {

					projectEntity = new ProjectEntity();
					mapper.map(project, projectEntity);
					log.debug("inside new project creation");
				}

				projectRepository.save(projectEntity);
				log.debug("saved project");
			}

		} catch (Exception ex) {

			log.error("import Project Information {}", ex.getLocalizedMessage());

			throw new OperationErrorException(ex.getLocalizedMessage());
		}
	}

	private void processProjectContacts(ProjectEntity projectEntity, List<ProjectContactEntity> projectContacts) {

		try {

			for (ProjectContactEntity incomingProjectContact : projectContacts) {

				ProjectContactEntity projectContactEntityDb = projectContactEntityRepository.findByProjectIdAndEmail(
						projectEntity.getProjectId(), incomingProjectContact.getContactEmail()).orElse(null);

				if (projectContactEntityDb != null) {

					projectContactEntityDb.setProjectRole(incomingProjectContact.getProjectRole());
					projectContactEntityDb.setContactMiddleName(incomingProjectContact.getContactMiddleName());
					projectContactEntityDb.setContactPhoneNumber(incomingProjectContact.getContactPhoneNumber());
					projectContactEntityDb.setContactLastName(incomingProjectContact.getContactLastName());
					projectContactEntityDb.setContactFirstName(incomingProjectContact.getContactFirstName());
					projectContactEntityRepository.save(projectContactEntityDb);

				} else {

					incomingProjectContact.setProjectId(projectEntity.getProjectId());
					projectContactEntityRepository.save(incomingProjectContact);
				}
			}

		} catch (Exception ex) {

			log.error("processProjectContacts {}", ex.getLocalizedMessage());

			throw new OperationErrorException(ex.getLocalizedMessage());
		}
	}

	private void processProjectStatus(ProjectEntity projectEntity, List<ProjectStatusEntity> projectStatus) {

		try {

			ProjectStatusEntity statusEntity = projectStatusRepository.getByProjectId(projectEntity.getProjectId()).orElse(null);

			if (statusEntity != null) {

				for (ProjectStatusEntity status : projectStatus) {

					statusEntity.setProvisioningStatus(status.getProvisioningStatus());
					statusEntity.setEffectiveStartDate(status.getEffectiveStartDate());
					statusEntity.setEffectiveEndDate(status.getEffectiveEndDate());
				}

				projectStatusRepository.save(statusEntity);
			}

		} catch (Exception ex) {

			log.error("processProjectStatus {}", ex.getLocalizedMessage());

			throw new OperationErrorException(ex.getLocalizedMessage());
		}
	}

	void importPermissionsInformation(List<PermissionGroupVO> permissions, ExportConfigVO config) {

		try {

			log.debug("begin importPermissionsInformation {}", permissions.size());
			List<PermissionGroupEntity> permissionEntities = new ArrayList<>();

			permissions.forEach(permission -> {

				List<PermissionGroupEntity> permissionGroupEntities = permissionRepository.findByPermissionNameAndProjectId(
						config.getProjectId(), permission.getPermissionGroupName());
				PermissionGroupEntity permissionGroupEntity;

				if (permissionGroupEntities != null && permissionGroupEntities.size() == 1) {

					permissionGroupEntity = permissionGroupEntities.getFirst();
					permissionGroupEntity.setEffectiveEndDate(permission.getEffectiveEndDate());
					permissionGroupEntity.setEffectiveStartDate(permission.getEffectiveStartDate());
					permissionGroupEntity.setPermissionGroupDescription(permission.getPermissionGroupDescription());
					permissionGroupEntity.setPermissionGroupName(permission.getPermissionGroupName());

				} else if (permissionGroupEntities != null && permissionGroupEntities.size() > 1) {

					throw new OperationErrorException(
							"Duplicate permission group name found " + permission.getPermissionGroupName());

				} else {

					permissionGroupEntity = new PermissionGroupEntity();
					mapper.map(permission, permissionGroupEntity);

					List<ProjectRolePermissionEntity> projectRolePermissions = new ArrayList<>();
					ProjectRolePermissionEntity permRoleEntity = new ProjectRolePermissionEntity();
					ProjectRoleEntity roleEntity = projectRoleRepository.findActiveRoleByProjectIdAndRoleName(
							config.getProjectId(), permission.getPermissionGroupName(),
							DateTimeProvider.get().timeNow().toLocalDate()).orElse(null);

					if (roleEntity != null) {

						permRoleEntity.setProjectRoleId(roleEntity.getProjectRoleId());
					}

					projectRolePermissions.add(permRoleEntity);
					permissionGroupEntity.setProjectRolePermissions(projectRolePermissions);
				}

				permissionEntities.add(permissionGroupEntity);
				log.debug("Permissions count {}", permissionEntities.size());
			});

			permissionRepository.saveAll(permissionEntities);
			log.debug("saved the permissions {}", permissionEntities.size());

		} catch (Exception ex) {

			log.error("processing permissions error {}", ex.getLocalizedMessage());

			throw new OperationErrorException(ex.getLocalizedMessage());
		}
	}

	void importRolesInformation(List<ProjectRoleVO> roles, ExportConfigVO config) {

		try {

			log.debug("begin importRolesInformation {}", roles.size());
			List<ProjectRoleEntity> roleEntities = new ArrayList<>();

			roles.forEach(role -> {

				ProjectRoleEntity roleEntity = projectRoleRepository.findActiveRoleByProjectIdAndRoleName(
						config.getProjectId(), role.getRoleName(), DateTimeProvider.get().timeNow().toLocalDate()).orElse(null);

				if (roleEntity != null) {

					roleEntity.setRoleDesc(role.getRoleDesc());
					roleEntity.setRoleName(role.getRoleName());
					roleEntity.setCorrelationId(role.getCorrelationId());
					roleEntity.setEndDate(role.getEndDate());
					roleEntity.setStartDate(role.getStartDate());
					roleEntity.setRoleStatus(role.getRoleStatus());

				} else {

					roleEntity = new ProjectRoleEntity();
					mapper.map(role, roleEntity);
					roleEntity.setProjectId(config.getProjectId());
					roleEntity.setUserProjectRoles(null);
					roleEntity.setProjectRolePermission(null);
				}

				roleEntities.add(roleEntity);
				log.debug("roles count {}", roleEntities.size());
			});

			projectRoleRepository.saveAll(roleEntities);
			log.info("saved the roles {}", roleEntities.size());

		} catch (Exception ex) {

			log.error("processing roles error {}", ex.getLocalizedMessage());

			throw new OperationErrorException(ex.getLocalizedMessage());
		}
	}

	void importHolidaysInformation(List<HolidayVO> holidays, ExportConfigVO config) {

		try {

			log.debug("begin importHolidaysInformation {}", holidays.size());
			List<HolidaysEntity> holidayEntities = new ArrayList<>();

			holidays.forEach(holiday -> {

				HolidaysEntity holidaysEntity = holidaysRepository.fetchByProjectIdNameYear(config.getProjectId(),
						holiday.getHolidayName(), holiday.getHolidayYear()).orElse(null);

				if (holidaysEntity != null) {

					holidaysEntity.setHolidayName(holiday.getHolidayName());
					holidaysEntity.setHolidayDate(holiday.getHolidayDate());
					holidaysEntity.setExcludeForSrInd(holiday.getExcludeForSrInd());
					holidaysEntity.setExcludeForTasksInd(holiday.getExcludeForTasksInd());
					holidaysEntity.setHolidayYear(holiday.getHolidayYear());
					holidaysEntity.setYearEndDate(holiday.getYearEndDate());
					holidaysEntity.setYearStartDate(holiday.getYearStartDate());

				} else {

					holidaysEntity = new HolidaysEntity();
					mapper.map(holiday, holidaysEntity);
					holidaysEntity.setProjectId(config.getProjectId());
				}

				holidayEntities.add(holidaysEntity);
				log.debug("holiday count {}", holidayEntities.size());
			});

			holidaysRepository.saveAll(holidayEntities);
			log.debug("saved the holidays {}", holidayEntities.size());

		} catch (Exception ex) {

			log.error("processing holidays error {}", ex.getLocalizedMessage());

			throw new OperationErrorException(ex.getLocalizedMessage());
		}
	}

	void importBusinessDaysInformation(List<BusinessDaysVO> businessDays, ExportConfigVO config) {

		try {

			log.debug("begin importBusinessDaysInformation {}", businessDays.size());
			List<BusinessDaysEntity> businessDaysEntities = new ArrayList<>();

			for (BusinessDaysVO businessDaysVO : businessDays) {

				BusinessDaysEntity businessDaysEntity = businessDaysRepository.findByProjectIdAndName(
						config.getProjectId(), businessDaysVO.getBusinessDayName()).orElse(null);

				if (businessDaysEntity != null) {

					businessDaysEntity.setBusinessDayName(businessDaysVO.getBusinessDayName());
					businessDaysEntity.setBusinessDays(businessDaysVO.getBusinessDays());
					businessDaysEntity.setSrIndicator(businessDaysVO.isSrIndicator());
					businessDaysEntity.setTaskIndicator(businessDaysVO.isTaskIndicator());
					businessDaysEntity.setStartDate(businessDaysVO.getStartDate());
					businessDaysEntity.setEndDate(businessDaysVO.getEndDate());

				} else {

					businessDaysEntity = new BusinessDaysEntity();
					mapper.map(businessDaysVO, businessDaysEntity);
					businessDaysEntity.setProjectId(config.getProjectId());
				}

				businessDaysEntities.add(businessDaysEntity);
			}

			businessDaysRepository.saveAll(businessDaysEntities);

		} catch (Exception ex) {

			log.error("importBusinessDaysInformation {}", ex.getLocalizedMessage());

			throw new OperationErrorException(ex.getLocalizedMessage());
		}
	}

	void importBusinessUnitAndTeamsInformation(List<BusinessUnitConfigVO> businessUnits, ExportConfigVO config) {

		try {

			log.debug("begin importBusinessUnitInformation {}", businessUnits.size());
			businessUnits.forEach(businessUnitConfigVo -> {

				BusinessUnitEntity businessUnitEntity = businessUnitRepository.fetchByProjectAndName(
						config.getProjectId(), businessUnitConfigVo.getBusinessUnitName()).orElse(null);

				if (Objects.isNull(businessUnitEntity)) {

					businessUnitEntity = new BusinessUnitEntity();
					businessUnitEntity.setProjectId(config.getProjectId());
					businessUnitEntity.setBusinessUnitName(businessUnitConfigVo.getBusinessUnitName());
				}

				businessUnitEntity.setDescription(businessUnitConfigVo.getDescription());
				businessUnitEntity.setBusinessUnitStatus(businessUnitConfigVo.getBusinessUnitStatus());
				businessUnitEntity.setEffectiveEndDate(businessUnitConfigVo.getEffectiveEndDate());
				businessUnitEntity.setEffectiveStartDate(businessUnitConfigVo.getEffectiveStartDate());
				businessUnitEntity = businessUnitRepository.save(businessUnitEntity);

				log.debug("businessUnitEntity {}", businessUnitEntity);
				log.debug("teams {}", businessUnitConfigVo.getTeams());

				if (businessUnitConfigVo.getTeams() != null && !businessUnitConfigVo.getTeams().isEmpty()) {

					processTeams(config, businessUnitEntity, businessUnitConfigVo.getTeams());
				}
			});

		} catch (Exception ex) {

			log.error("importBusinessUnitInformation {}", ex.getLocalizedMessage(), ex);

			throw new OperationErrorException(ex.getLocalizedMessage());
		}
	}

	private void processTeams(ExportConfigVO config, BusinessUnitEntity businessUnitEntity, List<TeamVO> teams) {

		try {

			List<TeamEntity> teamEntities = new ArrayList<>();

			teams.forEach(teamVo -> {

				log.debug("inside processTeams {}", teamVo.getTeamName());
				TeamEntity teamEntity = teamRepository.fetchTeamByNameAndBusinessUnit(teamVo.getTeamName(),
						businessUnitEntity.getBusinessUnitId()).orElse(null);

				if (Objects.isNull(teamEntity)) {

					teamEntity = new TeamEntity();
					teamEntity.setTeamName(teamVo.getTeamName());
				}

				teamEntity.setDescription(teamVo.getDescription());
				teamEntity.setTeamStatus(teamVo.getTeamStatus());
				teamEntity.setEffectiveEndDate(teamVo.getEffectiveEndDate());
				teamEntity.setEffectiveStartDate(teamVo.getEffectiveStartDate());
				teamEntity.setBusinessUnitId(businessUnitEntity.getBusinessUnitId());
				teamEntity.setProjectId(config.getProjectId());
				teamEntities.add(teamEntity);
			});

			teamRepository.saveAll(teamEntities);

		} catch (Exception ex) {

			log.error("processTeams {}", ex.getLocalizedMessage());

			throw new OperationErrorException(ex.getLocalizedMessage());
		}
	}

	public void saveLinks(LinkLibraryPayloadVo linkLibraryPayloadVo) {

		try {

			ExternalLinksEntity externalLinksEntity = externalLinksRepository.findExternalLink(
					linkLibraryPayloadVo.getExternalId(), TenantManagerConstants.EXTERNAL_REF_TYPE_TASK_TYPE,
					linkLibraryPayloadVo.getInternalId(), TenantManagerConstants.INTERNAL_REF_TYPE_BU).orElse(null);

			if (externalLinksEntity == null) {

				externalLinksEntity = new ExternalLinksEntity();
				mapper.map(linkLibraryPayloadVo, externalLinksEntity);
				externalLinksEntity.setCreatedOn(DateTimeProvider.get().timeNow().withZoneSameInstant(ZoneOffset.UTC));
			}

			externalLinksEntity.setUpdatedOn(DateTimeProvider.get().timeNow().withZoneSameInstant(ZoneOffset.UTC));
			externalLinksRepository.save(externalLinksEntity);

		} catch (Exception ex) {

			String msg = "saveLinks from task template " + ex.getLocalizedMessage();

			throw new OperationErrorException(msg);
		}
	}

	public ProjectStandaloneResponse validateProjectInformation(ProjectConfig projectConfig, ExportConfigVO config) {

		ProjectStandaloneResponse projectResponse;
		log.debug("projectConfig content in validateProjectInformation: {}, {}", projectConfig.getProject().getProjectName(),
				projectConfig.getProject());

		try {

			projectResponse = projectConfig.getProject();

			if (projectResponse.getProjectName() != null) {

				Optional<ProjectEntity> projectEntity = projectRepository.findById(config.getProjectId());

				if (projectEntity.isPresent() && projectEntity.get().getProjectName()
						.equals(projectResponse.getProjectName())) {

					projectResponse.setProjectName(projectEntity.get().getProjectName());
				}
			}

		} catch (Exception ex) {

			throw new OperationErrorException(ex.getLocalizedMessage());
		}

		return projectResponse;
	}

	public ProjectStandaloneResponse validateProjectInformationForV2(ProjectConfigV2 projectConfigV2,
			ExportConfigVO configV2) {

		ProjectStandaloneResponse projectResponseV2;
		log.debug("projectConfig content in validateProjectInformationForV2: {}, {}", projectConfigV2.getProject().getProjectName(),
				projectConfigV2.getProject());

		try {

			projectResponseV2 = projectConfigV2.getProject();

			if (projectResponseV2.getProjectName() != null) {

				Optional<ProjectEntity> projectEntity = projectRepository.findById(configV2.getProjectId());

				if (projectEntity.isPresent() && projectEntity.get().getProjectName()
						.equals(projectResponseV2.getProjectName())) {

					projectResponseV2.setProjectName(projectEntity.get().getProjectName());
				}
			}

		} catch (Exception ex) {

			throw new OperationErrorException(ex.getLocalizedMessage());
		}

		return projectResponseV2;
	}

	public String downloadFile(String filename) {

		try (S3Client s3 = awsS3ManagerService.awsS3ClientWithAssumedRole(configProperties.getAssumeRole(),
				configProperties.getAssumeRoleSessionName(), configProperties.getAssumeRoleSessionDuration(),
				configProperties.getRegion(), configProperties.getExternalId())) {

			String content = null;

			try (ResponseInputStream<GetObjectResponse> is = s3.getObject(
					GetObjectRequest.builder().bucket(configProperties.getBucket()).key(filename).build())) {

				content = StreamUtils.copyToString(is, StandardCharsets.UTF_8);

			} catch (Exception e) {
				log.error(e.getLocalizedMessage());
			}

			log.debug("Downloaded file {}", content);

			return content;
		}
	}

	public void updateTransactionStatus(ExportConfigVO config, String status, String message) {

		TransactionsEntity transactionsEntity = transactionsRepository.getTransactionDetailById(
				config.getTransactionId()).orElse(null);

		if (transactionsEntity != null) {

			log.debug("updateTransactionStatus message {} ", message);

			transactionsEntity.setStatus(status);
			transactionsEntity.setMessage(message);
			transactionsEntity = transactionsRepository.save(transactionsEntity);
			log.debug("file name in transaction -- {} ", transactionsEntity);
		}
	}

	public void importUIConfigurationV2(ExportConfigVO config) {

		try {

			String content = downloadFile(config.getFileName());
			ObjectMapper objectMapper = new ObjectMapper().configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES,
					false);
			objectMapper.registerModule(new JavaTimeModule());
			objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
			ProjectConfigV2 projectConfigV2 = objectMapper.readValue(content, ProjectConfigV2.class);
			ProjectStandaloneResponse response = validateProjectInformationForV2(projectConfigV2, config);

			if (response != null) {

				if (TenantManagerConstants.EXPORT_IMPORT_UI_CONFIG_TEMPLATES.equals(config.getModuleName())) {

					importUIConfigService.importUIConfigTemplates(projectConfigV2.getPageV2(), config);
					updateTransactionStatus(config, TenantManagerConstants.TRANSACTION_STATUS_COMPLETED,
							"UI config import is completed");

				} else {

					throw new OperationErrorException(
							"Invalid module for import of UI config of project " + config.getProjectId());
				}

			} else {

				log.debug(TenantManagerConstants.TENANT_NOT_MATCHED);

				throw new OperationErrorException(TenantManagerConstants.TENANT_NOT_MATCHED);
			}

		} catch (OperationErrorException ex) {

			log.error(ex.getErrorMsg());
			updateTransactionStatus(config, TenantManagerConstants.TRANSACTION_STATUS_FAILED, ex.getLocalizedMessage());

		} catch (Exception ex) {

			log.error("Exception occurred during importUIConfigurationV2 {}", ex.getLocalizedMessage());
			updateTransactionStatus(config, TenantManagerConstants.TRANSACTION_STATUS_FAILED, ex.getLocalizedMessage());
		}
	}

}
