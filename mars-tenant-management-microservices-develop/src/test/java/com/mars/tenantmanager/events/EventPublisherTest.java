package com.mars.tenantmanager.events;

import com.mars.tenantmanager.contract.BusinessUnitBaseResponse;
import com.mars.tenantmanager.contract.BusinessUnitVO;
import com.mars.tenantmanager.contract.ProjectRequest;
import com.mars.tenantmanager.contract.ProjectResponse;
import com.mars.tenantmanager.contract.ProjectRoleRequest;
import com.mars.tenantmanager.contract.ProjectRolesVO;
import com.mars.tenantmanager.contract.ProjectStandaloneResponse;
import com.mars.tenantmanager.contract.TeamRequest;
import com.mars.tenantmanager.contract.TeamUserVO;
import com.mars.tenantmanager.contract.TenantBaseResponse;
import com.mars.tenantmanager.model.ProjectContactEntity;
import com.mars.tenantmanager.model.ProjectEntity;
import com.mars.tenantmanager.model.ProjectStatusEntity;
import com.mars.tenantmanager.model.StaffEntity;
import com.mars.tenantmanager.model.UserEntity;
import com.mars.tenantmanager.model.UserProjectRoleEntity;
import com.mars.tenantmanager.repository.StaffRepository;
import com.mars.tenantmanager.repository.UserProjectRoleRepository;
import com.mars.tenantmanager.repository.UserRepository;
import com.mars.tenantmanager.services.TMAuditService;
import com.mars.tenantmanager.util.TMDozerMapper;
import com.mars.tenantmanager.util.TenantManagerConstants;
import com.mars.tenantmanager.util.UpdateUtility;
import com.maximus.mars.crm.multitenant.service.DateTimeProvider;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.timeout;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith({ MockitoExtension.class })
@AutoConfigureMockMvc
class EventPublisherTest {

	@InjectMocks
	EventPublisher eventPublisher;

	@Mock
	@SuppressWarnings("unused")
	private TMAuditService auditService;

	@Mock
	@SuppressWarnings("unused")
	private UpdateUtility utility;

	@Mock
	StaffRepository staffRepository;

	@Mock
	@SuppressWarnings("unused")
	UserProjectRoleRepository userProjectRoleRepository;

	@Mock
	UserRepository userRepository;

	@Spy
	@SuppressWarnings("unused")
	private TMDozerMapper mapper;

	@Mock
	PublishEvents publishEvents;

	MockedStatic<DateTimeProvider> mockedApp;

	@BeforeEach
	@SuppressWarnings("ResultOfMethodCallIgnored")
	void init() {

		mockedApp = Mockito.mockStatic(DateTimeProvider.class);
		DateTimeProvider mm = mock(DateTimeProvider.class);
		mockedApp.when(DateTimeProvider::get).thenReturn(mm);
		Mockito.lenient().when(mm.timeNow()).thenReturn(ZonedDateTime.parse("2025-03-03T10:15:30+01:00[Europe/Paris]"));

		ReflectionTestUtils.setField(eventPublisher, "mapper", new TMDozerMapper());
	}

	@AfterEach
	void cleanup() {

		mockedApp.close();
	}

	@Test
	void tenantSaveUpdateEvent_withProjectId_shouldPublishEvent() {

		TenantBaseResponse tenantBaseResponse = new TenantBaseResponse();
		tenantBaseResponse.setStatus(TenantManagerConstants.SUCCESS);

		ProjectRequest projectRequest = new ProjectRequest();
		projectRequest.setProjectId(1L);

		ProjectResponse projectResponse = new ProjectResponse();
		ProjectStandaloneResponse projectStandaloneResponse = new ProjectStandaloneResponse();
		projectStandaloneResponse.setProjectName("Blcrm");
		projectResponse.setProjectRequest(projectStandaloneResponse);

		String traceId = "traceId";

		ProjectEntity projectEntity = getProjectEntity();

		eventPublisher.tenantSaveUpdateEvent(tenantBaseResponse, projectRequest, projectResponse, traceId,
				projectEntity);

		verify(publishEvents, timeout(100)).publishEventsToTopic(any(), eq(1L), anyString(), eq("Blcrm"), eq(traceId));
	}

	@Test
	void tenantSaveUpdateEvent_withoutProjectId_shouldPublishEvent() {

		TenantBaseResponse tenantBaseResponse = new TenantBaseResponse();
		tenantBaseResponse.setStatus(TenantManagerConstants.SUCCESS);

		ProjectRequest projectRequest = new ProjectRequest();
		projectRequest.setProjectId(null);

		ProjectResponse projectResponse = new ProjectResponse();
		ProjectStandaloneResponse projectStandaloneResponse = new ProjectStandaloneResponse();
		projectStandaloneResponse.setProjectName("Blcrm");
		projectResponse.setProjectRequest(projectStandaloneResponse);

		String traceId = "traceId";

		ProjectEntity projectEntity = getProjectEntity();

		eventPublisher.tenantSaveUpdateEvent(tenantBaseResponse, projectRequest, projectResponse, traceId,
				projectEntity);

		verify(publishEvents, timeout(100)).publishEventsToTopic(any(), eq(1L), anyString(), eq("Blcrm"), eq(traceId));
	}

	private static ProjectEntity getProjectEntity() {

		List<ProjectContactEntity> projectContact = new ArrayList<>();
		ProjectContactEntity pc = new ProjectContactEntity();
		pc.setProjectId(1L);
		pc.setProjectContactId(1L);
		projectContact.add(pc);

		ProjectEntity projectEntity = new ProjectEntity();
		projectEntity.setProjectId(1L);
		projectEntity.setProjectName("Blcrm");
		projectEntity.setCorrelationId("232");
		projectEntity.setCreatedBy("414578");
		projectEntity.setContractId("133");
		projectEntity.setProjectContacts(projectContact);

		List<ProjectStatusEntity> projectStatusEntities = new ArrayList<>();
		ProjectStatusEntity projectStatusEntity = new ProjectStatusEntity();
		projectStatusEntity.setProjectId(1L);
		projectStatusEntity.setProjectStatusId(1L);
		projectStatusEntities.add(projectStatusEntity);
		projectEntity.setProvisioningStatus(projectStatusEntities);
		return projectEntity;
	}

	@Test
	void roleSaveUpdateEvent_withProjectRoleId_shouldPublishEvent() {

		ProjectRoleRequest projectRoleRequest = new ProjectRoleRequest();
		ProjectRolesVO projectRoleEventResponse = new ProjectRolesVO();
		String traceId = "testTraceId";

		projectRoleRequest.setProjectRoleId(1L);
		projectRoleRequest.setProjectId(1L);
		projectRoleRequest.setCreatedBy("414578");
		projectRoleRequest.setUpdatedBy("414578");
		projectRoleEventResponse.setProjectId(1L);

		when(utility.getProjectName(1L)).thenReturn("BLCRM");

		eventPublisher.roleSaveUpdateEvent(projectRoleRequest, projectRoleEventResponse, traceId);

		verify(publishEvents, timeout(100)).publishEventsToTopic(any(), eq(1L), anyString(), anyString(), eq(traceId));
	}

	@Test
	void roleSaveUpdateEvent_withoutProjectRoleId_shouldPublishEvent() {

		ProjectRoleRequest projectRoleRequest = new ProjectRoleRequest();
		ProjectRolesVO projectRoleEventResponse = new ProjectRolesVO();
		String traceId = "testTraceId";

		projectRoleRequest.setProjectRoleId(null);
		projectRoleRequest.setProjectId(1L);
		projectRoleRequest.setCreatedBy("414578");
		projectRoleRequest.setUpdatedBy("414578");
		projectRoleEventResponse.setProjectId(1L);

		// Stub project name for projectId=1L
		when(utility.getProjectName(1L)).thenReturn("BLCRM");

		eventPublisher.roleSaveUpdateEvent(projectRoleRequest, projectRoleEventResponse, traceId);

		verify(publishEvents, timeout(100)).publishEventsToTopic(any(ProjectRolesVO.class), eq(1L), anyString(),
				eq("BLCRM"), eq(traceId));
	}

	@Test
	void teamUserSaveUpdateEvent_withTeamUserId_shouldPublishEvent() {

		TeamUserVO teamUserVO = new TeamUserVO();
		teamUserVO.setTeamUserId(1L);
		teamUserVO.setUserId(1L);
		teamUserVO.setCreatedBy("414578");
		teamUserVO.setUpdatedBy("414578");
		String traceId = "testTraceId";
		Long projectId = 1L;

		when(userRepository.getProjectId(any())).thenReturn(projectId);
		when(utility.getProjectName(projectId)).thenReturn("BLCRM");

		eventPublisher.teamUserSaveUpdateEvent(teamUserVO, "TEAM_USER_UPDATE_EVENT", traceId);

		verify(publishEvents, timeout(100)).publishEventsToTopic(eq(teamUserVO), eq(projectId),
				eq("TEAM_USER_UPDATE_EVENT"), anyString(), eq(traceId));
	}

	@Test
	void teamUserSaveUpdateEvent_withoutTeamUserId_shouldPublishEvent() {

		TeamUserVO teamUserVO = new TeamUserVO();
		teamUserVO.setTeamUserId(null);
		teamUserVO.setUserId(1L);
		teamUserVO.setCreatedBy("414578");
		teamUserVO.setUpdatedBy("414578");
		String traceId = "testTraceId";
		Long projectId = 1L;

		when(userRepository.getProjectId(any())).thenReturn(projectId);
		when(utility.getProjectName(projectId)).thenReturn("MAHC");

		eventPublisher.teamUserSaveUpdateEvent(teamUserVO, "TEAM_USER_UPDATE_EVENT", traceId);

		verify(publishEvents, timeout(100)).publishEventsToTopic(eq(teamUserVO), eq(projectId),
				eq("TEAM_USER_UPDATE_EVENT"), anyString(), eq(traceId));
	}

	@Test
	void teamSaveUpdateEvent_withTeamId_shouldPublishEvent() {

		TeamRequest teamRequest = new TeamRequest();
		teamRequest.setTeamId(1L);
		teamRequest.setCreatedBy("414578");
		teamRequest.setUpdatedBy("414578");
		teamRequest.setProjectId(1L);
		String traceId = "testTraceId";

		when(utility.getProjectName(1L)).thenReturn("BLCRM");

		eventPublisher.teamSaveUpdateEvent(teamRequest, teamRequest, traceId);

		verify(publishEvents, timeout(100)).publishEventsToTopic(eq(teamRequest), eq(1L), anyString(), anyString(),
				eq(traceId));
	}

	@Test
	void teamSaveUpdateEvent_withoutTeamId_shouldPublishEvent() {

		TeamRequest teamRequest = new TeamRequest();
		teamRequest.setTeamId(null);
		teamRequest.setCreatedBy("414578");
		teamRequest.setUpdatedBy("414578");
		teamRequest.setProjectId(1L);
		String traceId = "testTraceId";

		when(utility.getProjectName(1L)).thenReturn("BLCRM");

		eventPublisher.teamSaveUpdateEvent(teamRequest, teamRequest, traceId);

		verify(publishEvents, timeout(100)).publishEventsToTopic(eq(teamRequest), eq(1L), anyString(), anyString(),
				eq(traceId));
	}

	@Test
	void businessUnitSaveUpdateEvent_success_test() {

		BusinessUnitBaseResponse baseResponse = new BusinessUnitBaseResponse();
		baseResponse.setStatus(TenantManagerConstants.SUCCESS);
		BusinessUnitVO businessUnitVO = new BusinessUnitVO();
		String traceId = "testTraceId";
		businessUnitVO.setBusinessUnitId(1L);
		businessUnitVO.setCreatedBy("414578");
		businessUnitVO.setUpdatedBy("414578");
		businessUnitVO.setProjectId(1L);
		baseResponse.setData(businessUnitVO);

		eventPublisher.businessUnitSaveUpdateEvent(TenantManagerConstants.BUSINESS_UNIT_SAVE_EVENT, baseResponse,
				businessUnitVO, traceId, "BLCRM");

		verify(publishEvents, Mockito.timeout(100)).publishEventsToTopic(any(), anyLong(), anyString(), anyString(),
				anyString());
	}

	@Test
	void businessUnitSaveUpdateEvent_fail_test() {

		BusinessUnitBaseResponse baseResponse = new BusinessUnitBaseResponse();
		baseResponse.setStatus(TenantManagerConstants.FAIL);
		BusinessUnitVO businessUnitVO = new BusinessUnitVO();
		String traceId = "testTraceId";
		businessUnitVO.setBusinessUnitId(1L);
		businessUnitVO.setCreatedBy("414578");
		businessUnitVO.setUpdatedBy("414578");
		businessUnitVO.setProjectId(1L);

		eventPublisher.businessUnitSaveUpdateEvent(TenantManagerConstants.BUSINESS_UNIT_SAVE_EVENT, baseResponse,
				businessUnitVO, traceId, "BLCRM");

		verify(publishEvents, Mockito.timeout(100).times(0)).publishEventsToTopic(any(), anyLong(), anyString(),
				anyString(), anyString());
	}

	@Test
	void generateUserAndStaffUpdateEventsTest() {

		UserEntity userEntity = new UserEntity();
		List<UserProjectRoleEntity> userProjectRoleEntity = new ArrayList<>();
		boolean staffUpdate = true;
		boolean userUpdate = true;
		userEntity.setProjectId(1L);
		userEntity.setUserId(1L);
		userEntity.setStaffId(1L);
		userEntity.setInactivateReason("testInactiveReason");
		userEntity.setInactivateImmediately(false);
		userEntity.setCreatedBy("testCreatedBy");
		userEntity.setUpdatedBy("testUpdatedBy");
		String traceId = "testTraceId";

		UserProjectRoleEntity userProjectRoleEntity1 = new UserProjectRoleEntity();
		userProjectRoleEntity1.setUserProjectRoleId(1L);
		userProjectRoleEntity1.setUserId(1L);
		userProjectRoleEntity.add(userProjectRoleEntity1);
		userEntity.setUserProjectRoles(userProjectRoleEntity);

		StaffEntity staffEntity = new StaffEntity();
		staffEntity.setStaffId(1L);
		staffEntity.setCreatedBy("testCreatedBy");
		staffEntity.setUpdatedBy("testUpdatedBy");

		when(staffRepository.findById(Mockito.anyLong())).thenReturn(Optional.of(staffEntity));

		eventPublisher.generateUserAndStaffUpdateEvents(userEntity, staffUpdate, userUpdate, traceId, "BLCRM");

		verify(publishEvents, timeout(100).times(2)).publishEventsToTopic(any(), eq(1L), anyString(), eq("BLCRM"),
				eq(traceId));
		verify(auditService, Mockito.times(2)).generateAuditEvent(any(), anyString(), eq("BLCRM"), anyString(),
				anyString());
	}

}
