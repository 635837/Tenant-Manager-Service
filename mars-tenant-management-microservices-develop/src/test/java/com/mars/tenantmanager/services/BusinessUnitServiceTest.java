package com.mars.tenantmanager.services;

import com.mars.tenantmanager.contract.ActiveUserResponse;
import com.mars.tenantmanager.contract.BusinessDaysResponse;
import com.mars.tenantmanager.contract.BusinessDaysVO;
import com.mars.tenantmanager.contract.BusinessUnitBaseResponse;
import com.mars.tenantmanager.contract.BusinessUnitUserResponse;
import com.mars.tenantmanager.contract.BusinessUnitVO;
import com.mars.tenantmanager.contract.UserListResponse;
import com.mars.tenantmanager.contract.UserPermissionGroupRequest;
import com.mars.tenantmanager.events.EventPublisher;
import com.mars.tenantmanager.events.PublishEvents;
import com.mars.tenantmanager.model.BusinessDaysEntity;
import com.mars.tenantmanager.model.BusinessDaysHistoryEntity;
import com.mars.tenantmanager.model.BusinessUnitEntity;
import com.mars.tenantmanager.model.TeamEntity;
import com.mars.tenantmanager.model.UserEntity;
import com.mars.tenantmanager.repository.BusinessDaysHistoryRepository;
import com.mars.tenantmanager.repository.BusinessDaysRepository;
import com.mars.tenantmanager.repository.BusinessUnitRepository;
import com.mars.tenantmanager.repository.TeamRepository;
import com.mars.tenantmanager.repository.UserRepository;
import com.mars.tenantmanager.util.TMDozerMapper;
import com.mars.tenantmanager.util.TenantManagerConstants;
import com.mars.tenantmanager.util.UpdateUtility;
import com.maximus.mars.api.contract.link.LinkPayload;
import com.maximus.mars.api.contract.link.LinkRequest;
import com.maximus.mars.contract.ErrorResponse;
import com.maximus.mars.contract.MarsContext;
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
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.flyway.FlywayAutoConfiguration;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.client.RestTemplate;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith({ MockitoExtension.class })
@EnableAutoConfiguration(exclude = { FlywayAutoConfiguration.class, DataSourceAutoConfiguration.class })
@ActiveProfiles("test")
@TestPropertySource(properties = { "spring.jpa.database=mysql",
		"spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver", "spring.jpa.hibernate.ddl-auto=none",
		"spring.jmx.default-domain= test1" })
class BusinessUnitServiceTest {

	@Spy
	@InjectMocks
	private BusinessUnitServiceImpl businessUnitServiceImpl;

	@Mock
	private BusinessUnitRepository businessUnitRepository;

	@Mock
	private TeamRepository teamRepository;

	@Spy
	private TMDozerMapper mapper;

	@Mock
	@SuppressWarnings("unused")
	private UpdateUtility utility;

	@Mock
	@SuppressWarnings("unused")
	private RestTemplate restTemplate;

	@Mock
	private BusinessDaysRepository businessDaysRepository;

	@Mock
	private BusinessDaysHistoryRepository businessDaysHistoryRepository;

	@Mock
	private EventPublisher eventPublisher;

	@Mock
	@SuppressWarnings("unused")
	private PublishEvents publishEvents;

	@Mock
	private UserRepository userRepository;

	private MockedStatic<DateTimeProvider> mockedApp;

	private final String maxId = "202235";

	@BeforeEach
	@SuppressWarnings("ResultOfMethodCallIgnored")
	void init() {

		mockedApp = Mockito.mockStatic(DateTimeProvider.class);
		DateTimeProvider mm = mock(DateTimeProvider.class);
		mockedApp.when(DateTimeProvider::get).thenReturn(mm);
		Mockito.lenient().when(mm.timeNow()).thenReturn(ZonedDateTime.parse("2025-03-03T10:15:30+01:00[Europe/Paris]"));

		mapper = new TMDozerMapper();
		ReflectionTestUtils.setField(businessUnitServiceImpl, "mapper", mapper);
	}

	@AfterEach
	void cleanup() {

		mockedApp.close();
	}

	@Test
	void createOrUpdateBusinessUnit_validUpdate_test() {

		BusinessUnitVO businessUnitVO = getBusinessUnitVO();
		BusinessUnitEntity businessUnitEntity = getBusinessUnitEntity();
		UserEntity userEntity = new UserEntity();
		userEntity.setUserId(1L);

		BusinessUnitBaseResponse expectedBaseResponse = new BusinessUnitBaseResponse();
		expectedBaseResponse.setData(businessUnitVO);

		when(userRepository.findById(anyLong())).thenReturn(Optional.of(userEntity));
		when(businessUnitRepository.findById(anyLong())).thenReturn(Optional.of(businessUnitEntity));
		doNothing().when(eventPublisher).businessUnitSaveUpdateEvent(anyString(), any(), any(), any(), anyString());

		BusinessUnitBaseResponse actualBaseResponse = businessUnitServiceImpl.createOrUpdateBusinessUnit(businessUnitVO,
				44L, "traceId");

		assertEquals(expectedBaseResponse, actualBaseResponse);
		assertEquals(1L, actualBaseResponse.getData().getManagerId());
	}

	@Test
	void createOrUpdateBusinessUnit_BUToUpdateNotFound_test() {

		BusinessUnitVO businessUnitVO = getBusinessUnitVO();

		BusinessUnitBaseResponse expectedBaseResponse = new BusinessUnitBaseResponse();
		expectedBaseResponse.setStatus(TenantManagerConstants.FAIL);
		ErrorResponse errResponse = new ErrorResponse();
		errResponse.setErrorCode(TenantManagerConstants.BUSINESS_UNIT_NOT_FOUND);
		expectedBaseResponse.setErrorResponse(errResponse);
		expectedBaseResponse.setData(businessUnitVO);

		when(businessUnitRepository.findById(anyLong())).thenReturn(Optional.empty());
		doNothing().when(eventPublisher).businessUnitSaveUpdateEvent(anyString(), any(), any(), any(), anyString());

		BusinessUnitBaseResponse actualBaseResponse = businessUnitServiceImpl.createOrUpdateBusinessUnit(businessUnitVO,
				44L, "traceId");

		assertEquals(expectedBaseResponse, actualBaseResponse);
	}

	@Test
	void createOrUpdateBusinessUnit_exception_test() {

		BusinessUnitVO businessUnitVO = getBusinessUnitVO();
		BusinessUnitEntity businessUnitEntity = getBusinessUnitEntity();
		UserEntity userEntity = new UserEntity();
		userEntity.setUserId(1L);

		BusinessUnitBaseResponse expectedBaseResponse = new BusinessUnitBaseResponse();
		ErrorResponse errResponse = new ErrorResponse();
		errResponse.setErrorCode(TenantManagerConstants.ERROR_CODE_DATABASE);
		expectedBaseResponse.setErrorResponse(errResponse);
		expectedBaseResponse.setStatus(TenantManagerConstants.FAIL);

		when(userRepository.findById(anyLong())).thenReturn(Optional.of(userEntity));
		when(businessUnitRepository.findById(anyLong())).thenReturn(Optional.of(businessUnitEntity));
		when(businessUnitRepository.save(any())).thenThrow(RuntimeException.class);

		BusinessUnitBaseResponse actualBaseResponse = businessUnitServiceImpl.createOrUpdateBusinessUnit(businessUnitVO,
				44L, "traceId");

		assertEquals(expectedBaseResponse, actualBaseResponse);
	}

	@Test
	void createOrUpdateBusinessUnit_validCreate_test() {

		BusinessUnitVO businessUnitVO = getBusinessUnitVO();
		businessUnitVO.setBusinessUnitId(null);
		businessUnitVO.setBusinessUnitName("new BU");

		List<BusinessUnitEntity> businessUnitList = getBusinessUnitList();

		BusinessUnitVO expectedBusinessUnitVO = getBusinessUnitVO();
		expectedBusinessUnitVO.setBusinessUnitName("new BU");
		BusinessUnitBaseResponse expectedBaseResponse = new BusinessUnitBaseResponse();
		expectedBaseResponse.setData(expectedBusinessUnitVO);

		when(businessUnitRepository.fetchByProject(any())).thenReturn(businessUnitList);
		when(businessUnitRepository.save(any())).thenReturn(getBusinessUnitEntity());
		doNothing().when(eventPublisher).businessUnitSaveUpdateEvent(anyString(), any(), any(), any(), anyString());

		BusinessUnitBaseResponse actualBaseResponse = businessUnitServiceImpl.createOrUpdateBusinessUnit(businessUnitVO,
				44L, "traceId");

		assertEquals(expectedBaseResponse, actualBaseResponse);
	}

	@Test
	void createOrUpdateBusinessUnit_duplicateCreate_test() {

		BusinessUnitVO businessUnitVO = getBusinessUnitVO();
		businessUnitVO.setBusinessUnitId(null);
		UserEntity userEntity = new UserEntity();
		userEntity.setUserId(1L);

		List<BusinessUnitEntity> businessUnitList = getBusinessUnitList();

		BusinessUnitBaseResponse expectedBaseResponse = new BusinessUnitBaseResponse();
		expectedBaseResponse.setStatus(TenantManagerConstants.FAIL);
		ErrorResponse errResponse = new ErrorResponse();
		errResponse.setErrorCode(TenantManagerConstants.BUSINESS_RECORD_EXISTED);
		expectedBaseResponse.setErrorResponse(errResponse);

		when(userRepository.findById(anyLong())).thenReturn(Optional.of(userEntity));
		when(businessUnitRepository.fetchByProject(any())).thenReturn(businessUnitList);
		doNothing().when(eventPublisher).businessUnitSaveUpdateEvent(anyString(), any(), any(), any(), anyString());

		BusinessUnitBaseResponse actualBaseResponse = businessUnitServiceImpl.createOrUpdateBusinessUnit(businessUnitVO,
				44L, "traceId");

		assertEquals(expectedBaseResponse, actualBaseResponse);
	}

	@Test
	void getBusinessUnitByProjectTest() {

		String instantExpected = "2014-12-21T10:15:30Z";
		Clock clock = Clock.fixed(Instant.parse(instantExpected), ZoneId.of("UTC"));

		LocalDate expectedLocalDate = LocalDate.now(clock);

		BusinessUnitEntity businessUnitEntity = new BusinessUnitEntity();
		businessUnitEntity.setProjectId(44L);
		businessUnitEntity.setBusinessUnitId(40L);
		businessUnitEntity.setBusinessUnitName("Unit test");
		businessUnitEntity.setEffectiveStartDate(LocalDate.now());
		businessUnitEntity.setEffectiveEndDate(null);

		TeamEntity teamEntity = new TeamEntity();
		teamEntity.setTeamId(39L);
		teamEntity.setBusinessUnitId(40L);
		teamEntity.setTeamName("Test Team");
		teamEntity.setEffectiveStartDate(expectedLocalDate);
		teamEntity.setEffectiveEndDate(null);

		List<TeamEntity> teamSet = new ArrayList<>();
		teamSet.add(teamEntity);
		businessUnitEntity.setTeams(teamSet);
		List<BusinessUnitEntity> businessEntityList = new ArrayList<>();
		businessEntityList.add(businessUnitEntity);

		Mockito.when(businessUnitRepository.fetchByProject(Mockito.anyLong())).thenReturn(businessEntityList);
		BusinessUnitBaseResponse businessUnitResponse = businessUnitServiceImpl.getBusinessUnitByProject(44L);
		assertEquals("success", businessUnitResponse.getStatus());

		Mockito.when(businessUnitRepository.fetchByProject(Mockito.anyLong())).thenThrow(NullPointerException.class);

		BusinessUnitBaseResponse businessUnitResponse1 = businessUnitServiceImpl.getBusinessUnitByProject(44L);

		assertEquals("fail", businessUnitResponse1.getStatus());
	}

	@Test
	void getBusinessUnitByProjectTest1() {

		BusinessUnitEntity businessUnitEntity = new BusinessUnitEntity();
		businessUnitEntity.setProjectId(44L);
		businessUnitEntity.setBusinessUnitId(40L);
		businessUnitEntity.setBusinessUnitName("Unit test");
		businessUnitEntity.setEffectiveStartDate(LocalDate.now().plusDays(5));
		businessUnitEntity.setEffectiveEndDate(null);

		TeamEntity teamEntity = new TeamEntity();
		teamEntity.setTeamId(39L);
		teamEntity.setBusinessUnitId(40L);
		teamEntity.setTeamName("Test Team");
		teamEntity.setEffectiveStartDate(LocalDate.now());
		teamEntity.setEffectiveEndDate(null);

		List<TeamEntity> teamSet = new ArrayList<>();
		teamSet.add(teamEntity);
		businessUnitEntity.setTeams(teamSet);
		List<BusinessUnitEntity> businessEntityList = new ArrayList<>();
		businessEntityList.add(businessUnitEntity);

		Mockito.when(businessUnitRepository.fetchByProject(44L)).thenReturn(businessEntityList);
		BusinessUnitBaseResponse businessUnitResponse = businessUnitServiceImpl.getBusinessUnitByProject(44L);
		assertEquals("success", businessUnitResponse.getStatus());

		Mockito.when(businessUnitRepository.fetchByProject(44L)).thenThrow(NullPointerException.class);
		BusinessUnitBaseResponse businessUnitResponse1 = businessUnitServiceImpl.getBusinessUnitByProject(44L);

		assertEquals("fail", businessUnitResponse1.getStatus());
	}

	@Test
	void getBusinessUnitByProjectTest2() {

		BusinessUnitEntity businessUnitEntity = new BusinessUnitEntity();
		businessUnitEntity.setProjectId(44L);
		businessUnitEntity.setBusinessUnitId(40L);
		businessUnitEntity.setBusinessUnitName("Unit test");
		businessUnitEntity.setEffectiveStartDate(LocalDate.now().minusDays(5));
		businessUnitEntity.setEffectiveEndDate(LocalDate.now().minusDays(1));

		TeamEntity teamEntity = new TeamEntity();
		teamEntity.setTeamId(39L);
		teamEntity.setBusinessUnitId(40L);
		teamEntity.setTeamName("Test Team");
		teamEntity.setEffectiveStartDate(LocalDate.now());
		teamEntity.setEffectiveEndDate(null);

		List<TeamEntity> teamSet = new ArrayList<>();
		teamSet.add(teamEntity);
		businessUnitEntity.setTeams(teamSet);
		List<BusinessUnitEntity> businessEntityList = new ArrayList<>();
		businessEntityList.add(businessUnitEntity);

		Mockito.when(businessUnitRepository.fetchByProject(44L)).thenReturn(businessEntityList);
		BusinessUnitBaseResponse businessUnitResponse = businessUnitServiceImpl.getBusinessUnitByProject(44L);

		assertEquals("success", businessUnitResponse.getStatus());

		Mockito.when(businessUnitRepository.fetchByProject(44L)).thenThrow(NullPointerException.class);
		BusinessUnitBaseResponse businessUnitResponse1 = businessUnitServiceImpl.getBusinessUnitByProject(44L);

		assertEquals("fail", businessUnitResponse1.getStatus());
	}

	@Test
	void getActiveBusinessNamesTest() {

		List<String> businessNames = new ArrayList<>();
		businessNames.add("Test");

		when(businessUnitRepository.getActiveBusinessNames(12L)).thenReturn(businessNames);

		UserPermissionGroupRequest request = new UserPermissionGroupRequest();
		request.setProjectId(12L);
		UserListResponse response = businessUnitServiceImpl.getActiveBusinessNames(request);

		assertEquals(TenantManagerConstants.SUCCESS, response.getStatus());

		when(businessUnitRepository.getActiveBusinessNames(12L)).thenThrow(NullPointerException.class);

		UserListResponse response1 = businessUnitServiceImpl.getActiveBusinessNames(request);

		assertEquals("fail", response1.getStatus());
	}

	@Test
	void getBusinessUnitForTeamByProjectTest() {

		BusinessUnitEntity businessUnitEntity = new BusinessUnitEntity();
		businessUnitEntity.setProjectId(44L);
		businessUnitEntity.setBusinessUnitId(40L);
		businessUnitEntity.setBusinessUnitName("Unit test");
		businessUnitEntity.setEffectiveEndDate(null);

		List<BusinessUnitEntity> businessEntityList = new ArrayList<>();
		businessEntityList.add(businessUnitEntity);

		when(businessUnitRepository.getBusinessUnitByProjectId(44L,
				DateTimeProvider.get().timeNow().toLocalDate())).thenReturn(businessEntityList);

		BusinessUnitBaseResponse businessUnitResponse = businessUnitServiceImpl.getBusinessUnitForTeamByProject(44L);

		assertEquals("success", businessUnitResponse.getStatus());

		businessUnitEntity.setBusinessUnitName(null);

		when(businessUnitRepository.getBusinessUnitByProjectId(44L,
				DateTimeProvider.get().timeNow().toLocalDate())).thenThrow(NullPointerException.class);

		BusinessUnitBaseResponse businessUnitResponse1 = businessUnitServiceImpl.getBusinessUnitForTeamByProject(44L);

		assertEquals("fail", businessUnitResponse1.getStatus());
	}

	@Test
	void saveTaskTypeAssociations_emptyMap_test() {

		BusinessUnitVO businessUnitVO = getBusinessUnitVO();

		businessUnitServiceImpl.saveTaskTypeAssociations(businessUnitVO, "BLCRM", "trace-id");

		verify(businessUnitServiceImpl, Mockito.timeout(1000).times(0)).saveTaskTypeAssociationUsingLinkService(any(),
				anyString(), anyString());
	}

	@Test
	void saveTaskTypeAssociations_filledMap_test() {

		BusinessUnitVO businessUnitVO = getBusinessUnitVO();
		Map<String, List<Long>> tasks = new HashMap<>();
		List<Long> taskIds = List.of(1L);
		tasks.put("create", taskIds);
		tasks.put("delete", taskIds);
		businessUnitVO.setTasks(tasks);

		businessUnitServiceImpl.saveTaskTypeAssociations(businessUnitVO, "BLCRM", "trace-id");

		verify(businessUnitServiceImpl, Mockito.timeout(1000)).saveTaskTypeAssociationUsingLinkService(any(),
				anyString(), anyString());
	}

	@Test
	void createLinkRequest_createAction_test() {

		MarsContext.initializeContext("testUser", "testProjectId", "testRoleId", "testProjectName", "1234", "1234",
				null);

		BusinessUnitVO businessUnitVO = getBusinessUnitVO();
		businessUnitVO.setBusinessUnitId(2L);
		Map<String, List<Long>> tasks = new HashMap<>();
		List<Long> taskIds = List.of(1L);
		tasks.put("create", taskIds);
		tasks.put("delete", taskIds);
		businessUnitVO.setTasks(tasks);

		ZonedDateTime date = ZonedDateTime.now(ZoneOffset.UTC);
		businessUnitVO.setUpdatedOn(date);

		LocalDate effectiveStartDate = LocalDate.of(2023, 1, 1);
		businessUnitVO.setEffectiveStartDate(effectiveStartDate);

		LinkRequest actualLinkRequest = businessUnitServiceImpl.createLinkRequest(businessUnitVO, 1L, "create",
				"trace-id");

		LinkPayload linkPayload = actualLinkRequest.getLinkPayload();
		assertEquals("trace-id", actualLinkRequest.getCorrelationId());
		assertEquals(2L, actualLinkRequest.getLinkPayload().getInternalRefId());
		assertEquals(TenantManagerConstants.INTERNAL_REF_TYPE_BU, linkPayload.getInternalRefType());
		assertEquals(1L, linkPayload.getExternalRefId());
		assertEquals(TenantManagerConstants.EXTERNAL_REF_TYPE_TASK_TYPE, linkPayload.getExternalRefType());
		assertEquals("testUser", linkPayload.getCreatedBy());
		assertEquals(date, linkPayload.getCreatedOn());
		assertEquals("testUser", linkPayload.getUpdatedBy());
		assertEquals(date, linkPayload.getUpdatedOn());
		assertNotNull(linkPayload.getEffectiveStartDate());
		assertNull(linkPayload.getEffectiveEndDate());
	}

	@Test
	void createLinkRequest_deleteAction_test() {

		MarsContext.initializeContext("testUser", "testProjectId", "testRoleId", "testProjectName", "1234", "1234",
				null);

		BusinessUnitVO businessUnitVO = getBusinessUnitVO();
		businessUnitVO.setBusinessUnitId(2L);
		Map<String, List<Long>> tasks = new HashMap<>();
		List<Long> taskIds = List.of(1L);
		tasks.put("create", taskIds);
		tasks.put("delete", taskIds);
		businessUnitVO.setTasks(tasks);

		ZonedDateTime date = ZonedDateTime.now(ZoneOffset.UTC);
		businessUnitVO.setUpdatedOn(date);

		LocalDate effectiveStartDate = LocalDate.of(2023, 1, 1);
		businessUnitVO.setEffectiveStartDate(effectiveStartDate);

		LinkRequest actualLinkRequest = businessUnitServiceImpl.createLinkRequest(businessUnitVO, 1L, "delete",
				"trace-id");

		LinkPayload linkPayload = actualLinkRequest.getLinkPayload();
		assertEquals("trace-id", actualLinkRequest.getCorrelationId());
		assertEquals(2L, linkPayload.getInternalRefId());
		assertEquals(TenantManagerConstants.INTERNAL_REF_TYPE_BU, linkPayload.getInternalRefType());
		assertEquals(1L, linkPayload.getExternalRefId());
		assertEquals(TenantManagerConstants.EXTERNAL_REF_TYPE_TASK_TYPE, linkPayload.getExternalRefType());
		assertEquals("testUser", linkPayload.getCreatedBy());
		assertEquals(date, linkPayload.getCreatedOn());
		assertEquals("testUser", linkPayload.getUpdatedBy());
		assertEquals(date, linkPayload.getUpdatedOn());
		assertNotNull(linkPayload.getEffectiveStartDate());
		assertNotNull(linkPayload.getEffectiveEndDate());
	}

	@Test
	void getActiveBusinessUnitsAndTeamsTest() {

		BusinessUnitEntity businessEntity1 = new BusinessUnitEntity();
		businessEntity1.setProjectId(44L);
		businessEntity1.setBusinessUnitId(1L);
		businessEntity1.setBusinessUnitName("unit test");
		businessEntity1.setEffectiveStartDate(LocalDate.now());
		businessEntity1.setEffectiveEndDate(null);
		List<BusinessUnitEntity> businessEntity1List = new ArrayList<>();
		businessEntity1List.add(businessEntity1);

		when(businessUnitRepository.fetchActiveBusinessNames(any(), Mockito.any(ZonedDateTime.class))).thenReturn(
				businessEntity1List);

		TeamEntity teamEntity = new TeamEntity();
		teamEntity.setTeamId(39L);
		teamEntity.setBusinessUnitId(40L);
		teamEntity.setTeamName("Test Team");
		teamEntity.setEffectiveStartDate(LocalDate.now());
		teamEntity.setEffectiveEndDate(null);

		List<TeamEntity> activeTeams = new ArrayList<>();
		activeTeams.add(teamEntity);

		when(teamRepository.fetchActiveTeamNames(any(), Mockito.any(LocalDate.class))).thenReturn(activeTeams);

		List<Long> taskTypeIds = new ArrayList<>();
		taskTypeIds.add(1L);

		ActiveUserResponse activeUserResponse = businessUnitServiceImpl.getActiveBusinessUnitsAndTeams(taskTypeIds);

		assertEquals(TenantManagerConstants.SUCCESS, activeUserResponse.getStatus());
	}

	@Test
	void getActiveBusinessUnitsAndTeamsTestWithStatusFail() {

		when(businessUnitRepository.fetchActiveBusinessNames(any(), Mockito.any(ZonedDateTime.class))).thenReturn(null);

		List<Long> taskTypeIds = new ArrayList<>();
		taskTypeIds.add(1L);

		ActiveUserResponse activeUserResponse = businessUnitServiceImpl.getActiveBusinessUnitsAndTeams(taskTypeIds);

		assertEquals(TenantManagerConstants.FAIL, activeUserResponse.getStatus());
	}

	@Test
	void getBusinessUnitUserId() {

		ZonedDateTime zdtNow = ZonedDateTime.now(ZoneOffset.UTC);

		BusinessUnitEntity businessEntity1 = new BusinessUnitEntity();
		businessEntity1.setProjectId(44L);
		businessEntity1.setBusinessUnitId(1L);
		businessEntity1.setBusinessUnitName("unit test");
		businessEntity1.setEffectiveStartDate(LocalDate.now());
		businessEntity1.setEffectiveEndDate(null);
		List<BusinessUnitEntity> businessEntity1List = new ArrayList<>();
		businessEntity1List.add(businessEntity1);

		BusinessUnitVO businessUnitVO = new BusinessUnitVO();
		businessUnitVO.setBusinessUnitId(null);
		businessUnitVO.setProjectId(44L);
		businessUnitVO.setBusinessUnitName(" ");
		businessUnitVO.setDescription(null);
		businessUnitVO.setCreatedOn(zdtNow);
		businessUnitVO.setCreatedBy("admin");
		businessUnitVO.setUpdatedBy(maxId);
		businessUnitVO.setUpdatedOn(zdtNow);

		when(businessUnitRepository.getUnitsByUserId(123L)).thenReturn(businessEntity1List);

		BusinessUnitUserResponse response = businessUnitServiceImpl.getBusinessUnitByUserId(123L);

		assertEquals(TenantManagerConstants.SUCCESS, response.getStatus());
	}

	@Test
	void saveBusinessDaysTest() {

		ZonedDateTime zdtNow = ZonedDateTime.now(ZoneOffset.UTC);
		Date now = Date.from(zdtNow.toInstant());

		BusinessDaysVO businessDaysVO = new BusinessDaysVO();
		BusinessDaysResponse response;
		BusinessDaysEntity businessEntity = new BusinessDaysEntity();
		BusinessDaysHistoryEntity businessDaysHistory = new BusinessDaysHistoryEntity();
		List<BusinessDaysVO> businessDaysVOList = new ArrayList<>();

		businessDaysVO.setBusinessDayName("xyz");
		businessDaysVO.setBusinessDays("MON");
		businessDaysVO.setCreatedBy(maxId);
		businessDaysVO.setCreatedOn(zdtNow);
		businessDaysVO.setProjectId(12L);
		businessDaysVO.setSrIndicator(true);
		businessDaysVO.setTaskIndicator(false);
		businessDaysVOList.add(businessDaysVO);

		businessEntity.setBusinessDayName("xyz");
		businessEntity.setBusinessDays("MON");
		businessEntity.setBusinessDaysId(12L);
		businessEntity.setCreatedBy(maxId);
		businessEntity.setCreatedOn(now);
		businessEntity.setProjectId(12L);
		businessEntity.setSrIndicator(true);
		businessEntity.setTaskIndicator(false);

		businessDaysHistory.setBusinessDayName("xyz");
		businessDaysHistory.setBusinessDays("MON");
		businessDaysHistory.setBusinessDaysId(12L);
		businessDaysHistory.setCreatedBy(maxId);
		businessDaysHistory.setCreatedOn(now);
		businessDaysHistory.setProjectId(12L);
		businessDaysHistory.setSrIndicator(true);
		businessDaysHistory.setTaskIndicator(false);
		businessDaysHistory.setUpdatedOn(now);
		businessDaysHistory.setUpdatedBy("abc");
		businessDaysHistory.setBusinessDaysHistoryId(1L);

		when(businessDaysRepository.save(any(BusinessDaysEntity.class))).thenReturn(businessEntity);
		when(businessDaysHistoryRepository.save(any(BusinessDaysHistoryEntity.class))).thenReturn(businessDaysHistory);
		when(businessDaysRepository.findByProjectId(12L)).thenReturn(getBusinessDays());

		response = businessUnitServiceImpl.saveBusinessDays(businessDaysVOList, "123456");

		assertEquals(TenantManagerConstants.SUCCESS, response.getStatus());
	}

	@Test
	void saveBusinessDaysFailTest() {

		ZonedDateTime zdtNow = ZonedDateTime.now(ZoneOffset.UTC);

		BusinessDaysVO businessDaysVO = new BusinessDaysVO();
		BusinessDaysResponse response;
		List<BusinessDaysVO> businessDaysVOList = new ArrayList<>();

		businessDaysVO.setBusinessDayName("abc");
		businessDaysVO.setBusinessDays("MON");
		businessDaysVO.setBusinessDaysId(12L);
		businessDaysVO.setCreatedBy(maxId);
		businessDaysVO.setCreatedOn(zdtNow);
		businessDaysVO.setProjectId(12L);
		businessDaysVO.setSrIndicator(true);
		businessDaysVO.setStartDate(LocalDate.now());
		businessDaysVO.setTaskIndicator(false);
		businessDaysVOList.add(businessDaysVO);

		response = businessUnitServiceImpl.saveBusinessDays(businessDaysVOList, "123456");

		assertEquals(TenantManagerConstants.FAIL, response.getStatus());
	}

	@Test
	void getBusinessDaysTest() {

		BusinessDaysResponse response;
		List<BusinessDaysEntity> businessDays = getBusinessDays();

		when(businessDaysRepository.findByProjectId(12L)).thenReturn(businessDays);

		response = businessUnitServiceImpl.getBusinessDays(12L);

		assertEquals("success", response.getStatus());
	}

	@Test
	void getBusinessDaysTestThrowsException() {

		when(businessDaysRepository.findByProjectId(12L)).thenThrow(NullPointerException.class);

		BusinessDaysResponse response = businessUnitServiceImpl.getBusinessDays(12L);

		assertEquals("fail", response.getStatus());
	}

	@Test
	void saveBusinessDaysBlockDuplicateTest() {

		ZonedDateTime zdtNow = ZonedDateTime.now(ZoneOffset.UTC);

		BusinessDaysVO businessDaysVO = new BusinessDaysVO();
		BusinessDaysResponse response;
		List<BusinessDaysVO> businessDaysVOList = new ArrayList<>();

		businessDaysVO.setBusinessDayName("abc");
		businessDaysVO.setBusinessDays("MON");
		businessDaysVO.setCreatedBy(maxId);
		businessDaysVO.setCreatedOn(zdtNow);
		businessDaysVO.setProjectId(12L);
		businessDaysVO.setSrIndicator(true);
		businessDaysVO.setStartDate(LocalDate.now());
		businessDaysVO.setTaskIndicator(false);
		businessDaysVOList.add(businessDaysVO);

		when(businessDaysRepository.findByProjectId(12L)).thenReturn(getBusinessDays());

		response = businessUnitServiceImpl.saveBusinessDays(businessDaysVOList, "123456");

		assertEquals(TenantManagerConstants.FAIL, response.getStatus());
	}

	@Test
	void updateBusinessDaysBlockDuplicateTest() {

		ZonedDateTime zdtNow = ZonedDateTime.now(ZoneOffset.UTC);

		BusinessDaysVO businessDaysVO = new BusinessDaysVO();
		BusinessDaysResponse response;
		List<BusinessDaysVO> businessDaysVOList = new ArrayList<>();

		businessDaysVO.setBusinessDayName("abc");
		businessDaysVO.setBusinessDaysId(10L);
		businessDaysVO.setBusinessDays("MON");
		businessDaysVO.setCreatedBy(maxId);
		businessDaysVO.setCreatedOn(zdtNow);
		businessDaysVO.setProjectId(12L);
		businessDaysVO.setSrIndicator(true);
		businessDaysVO.setStartDate(LocalDate.now());
		businessDaysVO.setTaskIndicator(false);
		businessDaysVOList.add(businessDaysVO);

		when(businessDaysRepository.findByProjectId(12L)).thenReturn(getBusinessDays());

		response = businessUnitServiceImpl.saveBusinessDays(businessDaysVOList, "123456");

		assertEquals(TenantManagerConstants.FAIL, response.getStatus());
	}

	@Test
	void shutdown_test() {

		businessUnitServiceImpl.shutdown();

		assertTrue(businessUnitServiceImpl.executor.isShutdown());
	}

	private List<BusinessDaysEntity> getBusinessDays() {

		List<BusinessDaysEntity> businessDays = new ArrayList<>();
		BusinessDaysEntity businessDay = new BusinessDaysEntity();
		businessDay.setBusinessDayName("abc");
		businessDay.setBusinessDaysId(12L);
		businessDay.setProjectId(12L);
		businessDays.add(businessDay);

		return businessDays;
	}

	private BusinessUnitVO getBusinessUnitVO() {

		LocalDate ldNow = LocalDate.now(ZoneOffset.UTC);
		ZonedDateTime zdtNow = ldNow.atStartOfDay(ZoneOffset.UTC);

		BusinessUnitVO businessUnitVO = new BusinessUnitVO();
		businessUnitVO.setBusinessUnitId(1L);
		businessUnitVO.setProjectId(44L);
		businessUnitVO.setBusinessUnitName("unit test");
		businessUnitVO.setDescription("unit test");
		businessUnitVO.setEffectiveStartDate(ldNow);
		businessUnitVO.setEffectiveEndDate(ldNow.plusDays(2));
		businessUnitVO.setCreatedBy("user");
		businessUnitVO.setCreatedOn(zdtNow);
		businessUnitVO.setUpdatedBy(null);
		businessUnitVO.setUpdatedOn(null);
		businessUnitVO.setTasks(null);
		businessUnitVO.setManagerId(1L);

		return businessUnitVO;
	}

	private List<BusinessUnitEntity> getBusinessUnitList() {

		BusinessUnitEntity businessUnitEntity = getBusinessUnitEntity();

		return List.of(businessUnitEntity);
	}

	private BusinessUnitEntity getBusinessUnitEntity() {

		LocalDate ldNow = LocalDate.now(ZoneOffset.UTC);
		ZonedDateTime zdtNow = ldNow.atStartOfDay(ZoneOffset.UTC);
		Date now = Date.from(zdtNow.toInstant());

		BusinessUnitEntity businessUnitEntity = new BusinessUnitEntity();
		businessUnitEntity.setBusinessUnitId(1L);
		businessUnitEntity.setProjectId(44L);
		businessUnitEntity.setBusinessUnitName("unit test");
		businessUnitEntity.setDescription("unit test");
		businessUnitEntity.setEffectiveStartDate(ldNow);
		businessUnitEntity.setEffectiveEndDate(ldNow.plusDays(2));
		businessUnitEntity.setCreatedBy("user");
		businessUnitEntity.setCreatedOn(now);
		businessUnitEntity.setUpdatedBy(null);
		businessUnitEntity.setUpdatedOn(null);
		businessUnitEntity.setBusinessUnitStatus(null);
		businessUnitEntity.setManagerId(1L);

		TeamEntity teamEntity = getTeamEntity();
		List<TeamEntity> teams = new ArrayList<>();
		teams.add(teamEntity);
		businessUnitEntity.setTeams(teams);

		return businessUnitEntity;
	}

	private TeamEntity getTeamEntity() {

		LocalDate ldNow = LocalDate.now(ZoneOffset.UTC);
		ZonedDateTime zdtNow = ldNow.atStartOfDay(ZoneOffset.UTC);
		Date now = Date.from(zdtNow.toInstant());

		TeamEntity teamEntity = new TeamEntity();
		teamEntity.setTeamId(1L);
		teamEntity.setProjectId(1L);
		teamEntity.setTeamName("back office");
		teamEntity.setDescription("back office");
		teamEntity.setEffectiveStartDate(ldNow);
		teamEntity.setEffectiveEndDate(ldNow.plusDays(15));
		teamEntity.setCreatedBy("user");
		teamEntity.setCreatedOn(now);
		teamEntity.setUpdatedBy(null);
		teamEntity.setUpdatedOn(null);
		teamEntity.setTeamStatus("success");
		teamEntity.setBusinessUnitId(1L);

		return teamEntity;
	}

}
