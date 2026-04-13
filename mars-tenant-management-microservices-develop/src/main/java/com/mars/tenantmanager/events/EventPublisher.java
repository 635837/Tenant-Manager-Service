package com.mars.tenantmanager.events;

import com.mars.tenantmanager.contract.BusinessUnitBaseResponse;
import com.mars.tenantmanager.contract.BusinessUnitVO;
import com.mars.tenantmanager.contract.ProjectContactEventVO;
import com.mars.tenantmanager.contract.ProjectEventVO;
import com.mars.tenantmanager.contract.ProjectRequest;
import com.mars.tenantmanager.contract.ProjectResponse;
import com.mars.tenantmanager.contract.ProjectRoleRequest;
import com.mars.tenantmanager.contract.ProjectRolesVO;
import com.mars.tenantmanager.contract.ProjectStatusEventVO;
import com.mars.tenantmanager.contract.StaffEventVO;
import com.mars.tenantmanager.contract.TeamRequest;
import com.mars.tenantmanager.contract.TeamUserVO;
import com.mars.tenantmanager.contract.TenantBaseResponse;
import com.mars.tenantmanager.contract.UserEventVO;
import com.mars.tenantmanager.contract.UserProjectRoleVO;
import com.mars.tenantmanager.model.ProjectEntity;
import com.mars.tenantmanager.model.ProjectStatusEntity;
import com.mars.tenantmanager.model.StaffEntity;
import com.mars.tenantmanager.model.UserEntity;
import com.mars.tenantmanager.model.UserProjectRoleEntity;
import com.mars.tenantmanager.repository.StaffRepository;
import com.mars.tenantmanager.repository.UserRepository;
import com.mars.tenantmanager.services.TMAuditService;
import com.mars.tenantmanager.util.TMDozerMapper;
import com.mars.tenantmanager.util.TenantManagerConstants;
import com.mars.tenantmanager.util.UpdateUtility;
import com.maximus.mars.contract.MarsContext;
import com.maximus.mars.crm.multitenant.service.DateTimeProvider;
import jakarta.annotation.PreDestroy;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.Collectors;

import static com.mars.tenantmanager.util.ConversionUtility.dateToZonedDateTime;

@Service
@Slf4j
@RequiredArgsConstructor
public class EventPublisher {

	private final StaffRepository staffRepository;

	private final UserRepository userRepository;

	private final TMAuditService auditService;

	private final UpdateUtility utility;

	private final TMDozerMapper mapper;

	private final PublishEvents publishEvents;

	@Value("${mars.multitenant.defaultTenant}")
	private String defaultTenant;

	private final ExecutorService executor = Executors.newSingleThreadExecutor();

	public void tenantSaveUpdateEvent(TenantBaseResponse tenantBaseResponse, ProjectRequest projectRequest,
			ProjectResponse projectResponse, String traceId, ProjectEntity projectEntity) {

		String eventName = null != projectRequest.getProjectId()
				? TenantManagerConstants.PROJECT_UPDATE_EVENT
				: TenantManagerConstants.PROJECT_SAVE_EVENT;
		ProjectEventVO projectEventVO = new ProjectEventVO();
		setProjectEventVO(projectEntity, projectEventVO, eventName);
		projectEventVO.setCorrelationId(traceId);
		log.info("projectEventVO {}", projectEventVO);

		if (tenantBaseResponse.getStatus().equalsIgnoreCase(TenantManagerConstants.SUCCESS)) {

			executor.submit(() -> {

				utility.resetMultiTenantRequestContext();
				String threadName = Thread.currentThread().getName();
				Thread.currentThread()
						.setName(projectResponse.getProjectRequest().getProjectName() + projectEntity.getProjectId());
				publishEvents.publishEventsToTopic(projectEventVO, projectEntity.getProjectId(), eventName,
						projectResponse.getProjectRequest().getProjectName(), traceId);
				Thread.currentThread().setName(threadName);
			});
		}
	}

	private void setProjectEventVO(ProjectEntity projectEntity, ProjectEventVO projectEventVO, String eventName) {

		projectEventVO.setProjectId(projectEntity.getProjectId());
		projectEventVO.setProjectName(projectEntity.getProjectName());
		projectEventVO.setProgramName(projectEntity.getProgramName());
		projectEventVO.setContractId(projectEntity.getContractId());
		projectEventVO.setCorrelationId(projectEntity.getCorrelationId());
		projectEventVO.setCreatedBy(projectEntity.getCreatedBy());
		projectEventVO.setCreatedOn(DateTimeProvider.get().timeNow());
		projectEventVO.setUpdatedBy(projectEntity.getUpdatedBy());
		projectEventVO.setUpdatedOn(DateTimeProvider.get().timeNow());
		projectEventVO.setStateAgencyName(projectEntity.getStateAgencyName());
		projectEventVO.setCountry(projectEntity.getCountry());
		projectEventVO.setContractEndDate(projectEntity.getContractEndDate());
		projectEventVO.setGoLiveDate(projectEntity.getGoLiveDate());
		projectEventVO.setContractStartDate(projectEntity.getContractStartDate());
		projectEventVO.setProductId(projectEntity.getProductId());
		projectEventVO.setState(projectEntity.getState());
		projectEventVO.setStateAgencyName(projectEntity.getStateAgencyName());
		projectEventVO.setTimeZone(projectEntity.getTimeZone());
		projectEventVO.setUiid(projectEntity.getUiid());
		List<ProjectContactEventVO> projectContactEventVOS = new ArrayList<>();
		List<ProjectStatusEventVO> projectStatusEventVOS = new ArrayList<>();
		mapper.map(projectEntity.getProjectContacts(), projectContactEventVOS, true);
		mapProjectStatus(projectEntity.getProvisioningStatus(), projectStatusEventVOS);
		log.info("projectStatusEventVOS -> {} ", projectStatusEventVOS);
		projectEventVO.setProjectContact(projectContactEventVOS);
		projectEventVO.setProjectStatus(projectStatusEventVOS);

		if (eventName.equals(TenantManagerConstants.PROJECT_SAVE_EVENT)) {

			projectEventVO.setProjectContact(null);
		}
	}

	private void mapProjectStatus(List<ProjectStatusEntity> projectStatusEntity,
			List<ProjectStatusEventVO> projectStatusEventVO) {

		Set<ProjectStatusEventVO> projectStatusEventVos = projectStatusEntity.stream().map(projectStatus -> {

			ProjectStatusEventVO projectStatusEvent = new ProjectStatusEventVO();
			projectStatusEvent.setProjectStatusId(projectStatus.getProjectStatusId());
			projectStatusEvent.setProjectId(projectStatus.getProjectId());
			projectStatusEvent.setProvisioningStatus(projectStatus.getProvisioningStatus());
			projectStatusEvent.setCreatedBy(projectStatus.getCreatedBy());
			projectStatusEvent.setCreatedOn(dateToZonedDateTime(projectStatus.getCreatedOn()));
			projectStatusEvent.setUpdatedBy(projectStatus.getUpdatedBy());
			projectStatusEvent.setUpdatedOn(dateToZonedDateTime(projectStatus.getUpdatedOn()));
			projectStatusEvent.setEffectiveStartDate(projectStatus.getEffectiveStartDate());
			projectStatusEvent.setEffectiveEndDate(projectStatus.getEffectiveEndDate());
			projectStatusEvent.setCorrelationId(projectStatus.getCorrelationId());
			projectStatusEvent.setUiid(projectStatus.getUiid());
			return projectStatusEvent;
		}).collect(Collectors.toSet());

		projectStatusEventVO.addAll(projectStatusEventVos);
	}

	public void roleSaveUpdateEvent(ProjectRoleRequest projectRoleRequest, ProjectRolesVO projectRoleEventResponse,
			String traceId) {

		String eventName = null != projectRoleRequest.getProjectRoleId()
				? TenantManagerConstants.PROJECT_ROLE_UPDATE_EVENT
				: TenantManagerConstants.PROJECT_ROLE_SAVE_EVENT;
		String projectName = utility.getProjectName(projectRoleRequest.getProjectId());

		executor.submit(() -> {

			utility.resetMultiTenantRequestContext();
			String threadName = Thread.currentThread().getName();
			Thread.currentThread().setName(projectRoleEventResponse.getRoleName() + projectRoleRequest.getProjectId());
			publishEvents.publishEventsToTopic(projectRoleEventResponse, projectRoleRequest.getProjectId(), eventName,
					projectName, traceId);
			Thread.currentThread().setName(threadName);
		});

		auditService.generateAuditEvent(projectRoleEventResponse, eventName, projectName,
				projectRoleRequest.getCreatedBy(), projectRoleRequest.getUpdatedBy());
	}

	public void generateUserAndStaffUpdateEvents(UserEntity userEntity, boolean staffUpdate, boolean userUpdate,
			String traceId, String requestTenant) {

		try {

			log.debug("event started");
			UserEventVO userEventVO = getUserEventVO(userEntity, userEntity.getUserProjectRoles());
			StaffEventVO staffEventVO = getStaffEventVO(userEntity.getStaffId());
			staffEventVO.setCorrelationId(traceId);
			Long projectId = userEntity.getProjectId();
			final String projectName = resolveTenant(userEntity, requestTenant);
			String userEvent = userUpdate
					? TenantManagerConstants.USER_UPDATE_EVENT
					: TenantManagerConstants.USER_SAVE_EVENT;
			String staffEvent = staffUpdate
					? TenantManagerConstants.STAFF_UPDATE_EVENT
					: TenantManagerConstants.STAFF_SAVE_EVENT;
			String userId = MarsContext.getUserId();

			executor.submit(() -> {

				utility.resetMultiTenantRequestContext();
				log.info("User ID from MarsContext in new thread is {} and user id variable is {}",
						MarsContext.getUserId(), userId);
				String threadName = Thread.currentThread().getName();
				Thread.currentThread().setName(staffEventVO.getFirstName() + projectId);
				publishEvents.publishEventsToTopic(userEventVO, projectId, userEvent, projectName, traceId);
				publishEvents.publishEventsToTopic(staffEventVO, projectId, staffEvent, projectName, traceId);
				Thread.currentThread().setName(threadName);
			});

			auditService.generateAuditEvent(userEventVO, userEvent, projectName, userEventVO.getCreatedBy(),
					userEventVO.getUpdatedBy());
			auditService.generateAuditEvent(staffEventVO, staffEvent, projectName, staffEventVO.getCreatedBy(),
					staffEventVO.getUpdatedBy());
			log.debug("createdBy {}", userEventVO.getUpdatedBy());
			log.debug("createdBy {}", staffEventVO.getUpdatedBy());

		} catch (Exception e) {

			log.error("Exception occurred while generating user and staff update events", e);
		}
	}

	private String resolveTenant(UserEntity userEntity, String requestTenant) {

		String projectName = utility.getProjectName(userEntity.getProjectId());

		if (StringUtils.isBlank(projectName)) {

			log.info(
					"projectName missing for User/Staff Update event so resolving to requestTenant, staffId: {}, projectId: {}",
					userEntity.getStaffId(), userEntity.getProjectId());
			projectName = requestTenant;
		}

		if (StringUtils.isBlank(projectName)) {

			log.info("projectName also missing from request, so resolving to default tenant: {}", defaultTenant);
			projectName = defaultTenant;
		}

		return projectName;
	}

	private UserEventVO getUserEventVO(UserEntity userEntity, List<UserProjectRoleEntity> userProjectRoleEntity1) {

		UserEventVO userEventVO = new UserEventVO();
		userEventVO.setUserId(userEntity.getUserId());
		userEventVO.setAccountAuthorization(userEntity.getAccountAuthorization());
		userEventVO.setAccountType(userEntity.getAccountType());
		userEventVO.setUserStatus(userEntity.getUserStatus());
		userEventVO.setAccountAuthorizationdate(userEntity.getAccountAuthorizationDate());
		userEventVO.setApplicationType(userEntity.getApplicationType());
		userEventVO.setCreatedBy(userEntity.getCreatedBy());
		userEventVO.setCreatedOn(DateTimeProvider.get().timeNow());
		userEventVO.setUpdatedOn(DateTimeProvider.get().timeNow());
		userEventVO.setUpdatedBy(userEntity.getUpdatedBy());
		userEventVO.setCiscoAgentId(userEntity.getCiscoAgentId());
		userEventVO.setStartDate(userEntity.getStartDate());
		userEventVO.setEndDate(userEntity.getEndDate());
		userEventVO.setLoginExpiryDate(userEntity.getLoginExpiryDate());
		userEventVO.setInactivateImmediately(userEntity.getInactivateImmediately());
		userEventVO.setInactivateReason(userEntity.getInactivateReason());
		userEventVO.setOverrideAuthorization(userEntity.getOverrideAuthorization());
		userEventVO.setOverrideAuthorizationReason(userEntity.getOverrideAuthorizationReason());
		userEventVO.setStaffId(userEntity.getStaffId());
		userEventVO.setProjectId(userEntity.getProjectId());
		userEventVO.setReactivateReason(userEntity.getReactivateReason());
		userEventVO.setReasonPHIAccess(userEntity.getReasonPHIAccess());
		userEventVO.setReasonPIIAccess(userEntity.getReasonPIIAccess());
		userEventVO.setRequirePHIAccess(userEntity.getRequirePHIAccess());
		userEventVO.setRequirePIIAccess(userEntity.getRequirePIIAccess());

		if (userEntity.getUserProjectRoles() != null) {

			List<UserProjectRoleVO> userProjectRoleSet = new ArrayList<>();

			for (UserProjectRoleEntity userProjectRoleEntity : userProjectRoleEntity1) {

				UserProjectRoleVO userProjectRoleVO = new UserProjectRoleVO();
				mapper.map(userProjectRoleEntity, userProjectRoleVO, true);
				userProjectRoleSet.add(userProjectRoleVO);
			}

			userEventVO.setUserProjectRole(userProjectRoleSet);
		}

		return userEventVO;
	}

	private StaffEventVO getStaffEventVO(Long staffId) {

		StaffEventVO staffEventVO = new StaffEventVO();
		Optional<StaffEntity> staffEntity = staffRepository.findById(staffId);
		log.info("staff {} ", staffId);
		log.info("staffEntity found: {}", staffEntity.isPresent());

		if (staffEntity.isPresent()) {

			mapper.map(staffEntity.get(), staffEventVO, true);
			log.info("staffEventVO {} ", staffEventVO);
		}
		staffEventVO.setCreatedOn(DateTimeProvider.get().timeNow());
		staffEventVO.setUpdatedOn(DateTimeProvider.get().timeNow());
		return staffEventVO;
	}

	public void businessUnitSaveUpdateEvent(String eventName, BusinessUnitBaseResponse response,
			BusinessUnitVO businessUnitVO, String traceId, String projectName) {

		if (response.getStatus().equalsIgnoreCase(TenantManagerConstants.SUCCESS)) {

			executor.submit(() -> {

				utility.resetMultiTenantRequestContext();
				String threadName = Thread.currentThread().getName();
				Thread.currentThread().setName(businessUnitVO.getBusinessUnitName() + businessUnitVO.getProjectId());
				publishEvents.publishEventsToTopic(response.getData(), businessUnitVO.getProjectId(), eventName,
						projectName, traceId);
				Thread.currentThread().setName(threadName);
			});
		}
	}

	public void teamSaveUpdateEvent(TeamRequest teamRequest, TeamRequest teamEntity, String traceId) {

		String eventName = null != teamRequest.getTeamId()
				? TenantManagerConstants.TEAM_UPDATE_EVENT
				: TenantManagerConstants.TEAM_SAVE_EVENT;

		executor.submit(() -> {

			utility.resetMultiTenantRequestContext();
			String threadName = Thread.currentThread().getName();
			Thread.currentThread().setName(teamEntity.getTeamName() + teamRequest.getProjectId());
			publishEvents.publishEventsToTopic(teamEntity, teamRequest.getProjectId(), eventName,
					utility.getProjectName(teamRequest.getProjectId()), traceId);
			Thread.currentThread().setName(threadName);
		});
	}

	public void teamUserSaveUpdateEvent(TeamUserVO teamUserVO, String eventName, String traceId) {

		Long projectId = userRepository.getProjectId(teamUserVO.getUserId());

		executor.submit(() -> {

			utility.resetMultiTenantRequestContext();
			String threadName = Thread.currentThread().getName();
			Thread.currentThread().setName(teamUserVO.getTeamUserId() + projectId.toString());
			publishEvents.publishEventsToTopic(teamUserVO, projectId, eventName, utility.getProjectName(projectId),
					traceId);
			Thread.currentThread().setName(threadName);
		});
	}

	@PreDestroy
	public void shutdown() {

		// needed to avoid resource leak
		executor.shutdown();
	}

}
