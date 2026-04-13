package com.mars.tenantmanager.services;

import com.mars.tenantmanager.contract.TeamCombinedVO;
import com.mars.tenantmanager.contract.TeamRequest;
import com.mars.tenantmanager.contract.TeamResponse;
import com.mars.tenantmanager.contract.TeamVO;
import com.mars.tenantmanager.contract.TeamsIdNamesResponse;
import com.mars.tenantmanager.contract.UserStaffCombinedVO;
import com.mars.tenantmanager.events.EventPublisher;
import com.mars.tenantmanager.model.TeamEntity;
import com.mars.tenantmanager.model.TeamUserEntity;
import com.mars.tenantmanager.repository.BusinessUnitRepository;
import com.mars.tenantmanager.repository.TeamRepository;
import com.mars.tenantmanager.repository.TeamUserRepository;
import com.mars.tenantmanager.repository.UserRepository;
import com.mars.tenantmanager.util.TMDozerMapper;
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

import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith({ MockitoExtension.class })
@EnableAutoConfiguration(exclude = { FlywayAutoConfiguration.class, DataSourceAutoConfiguration.class })
@ActiveProfiles("test")
@TestPropertySource(properties = { "spring.jpa.database=mysql",
		"spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver", "spring.jpa.hibernate.ddl-auto=none",
		"spring.jmx.default-domain= test6" })
class TeamServiceTest {

	@InjectMocks
	private TeamServiceImpl teamService;

	@Mock
	private TeamRepository teamRepository;

	@Mock
	private TeamUserRepository teamUserRepository;

	@Mock
	private UserRepository userRepository;

	@Mock
	private BusinessUnitRepository businessUnitRepository;

	@Spy
	@SuppressWarnings("unused")
	private TMDozerMapper mapper;

	@Mock
	@SuppressWarnings("unused")
	private EventPublisher eventPublisher;

	MockedStatic<DateTimeProvider> mockedApp;

	@BeforeEach
	@SuppressWarnings("ResultOfMethodCallIgnored")
	void setUp() {

		mockedApp = Mockito.mockStatic(DateTimeProvider.class);
		DateTimeProvider mm = mock(DateTimeProvider.class);
		mockedApp.when(DateTimeProvider::get).thenReturn(mm);
		Mockito.lenient().when(mm.timeNow()).thenReturn(ZonedDateTime.parse("2025-03-03T10:15:30+01:00[Europe/Paris]"));

		ReflectionTestUtils.setField(teamService, "mapper", new TMDozerMapper());
	}

	@AfterEach
	void cleanup() {

		mockedApp.close();
	}

	@Test
	void createTeamSuccessTest() {

		LocalDate ldNow = LocalDate.now(ZoneOffset.UTC);
		ZonedDateTime zdtNow = ldNow.atStartOfDay(ZoneOffset.UTC);
		Date now = Date.from(zdtNow.toInstant());

		TeamRequest teamRequest = new TeamRequest();
		teamRequest.setBusinessUnitId(1L);
		teamRequest.setTeamId(1L);
		teamRequest.setProjectId(2L);
		teamRequest.setTeamName("abc");

		TeamEntity teamEntity = new TeamEntity();
		teamEntity.setBusinessUnitId(1L);
		teamEntity.setTeamId(1L);
		teamEntity.setProjectId(2L);
		teamEntity.setTeamName("abc");
		teamEntity.setUpdatedOn(now);
		teamEntity.setUpdatedBy("abc");
		teamEntity.setTeamStatus("active");
		teamEntity.setEffectiveStartDate(LocalDate.now());
		teamEntity.setEffectiveEndDate(LocalDate.now());
		teamEntity.setDescription("abc");
		teamEntity.setCreatedBy("abc");
		teamEntity.setCreatedOn(now);

		List<TeamEntity> teamEntityList = new ArrayList<>();
		teamEntityList.add(teamEntity);
		when(teamRepository.fetchByBusinessUnitId(1L)).thenReturn(teamEntityList);

		// Mock save to return a valid teamEntity
		when(teamRepository.save(Mockito.any(TeamEntity.class))).thenReturn(teamEntity);

		TeamResponse teamResponse = teamService.createTeam(teamRequest, "traceId");
		assertEquals("success", teamResponse.getStatus());
	}

	@Test
	void createTeamIfTest() {

		LocalDate ldNow = LocalDate.now(ZoneOffset.UTC);
		ZonedDateTime zdtNow = ldNow.atStartOfDay(ZoneOffset.UTC);
		Date now = Date.from(zdtNow.toInstant());

		TeamRequest teamRequest = new TeamRequest();
		teamRequest.setBusinessUnitId(1L);
		teamRequest.setTeamId(1L);
		teamRequest.setProjectId(2L);
		teamRequest.setTeamName("abc");

		TeamEntity teamEntity = new TeamEntity();
		teamEntity.setBusinessUnitId(1L);
		teamEntity.setTeamId(1L);
		teamEntity.setProjectId(2L);
		teamEntity.setTeamName("abc");
		teamEntity.setUpdatedOn(now);
		teamEntity.setUpdatedBy("abc");
		teamEntity.setTeamStatus("active");
		teamEntity.setEffectiveStartDate(LocalDate.now());
		teamEntity.setEffectiveEndDate(LocalDate.now());
		teamEntity.setDescription("abc");
		teamEntity.setCreatedBy("abc");
		teamEntity.setCreatedOn(now);

		// Mock repository behavior if needed
		List<TeamEntity> teamEntityList = new ArrayList<>();
		teamEntityList.add(teamEntity);
		when(teamRepository.fetchByBusinessUnitId(1L)).thenReturn(teamEntityList);

		TeamResponse teamResponse = teamService.createTeam(teamRequest, "traceId");
		assertEquals("fail", teamResponse.getStatus());
	}

	@Test
	void createTeamFailTest() {

		TeamRequest teamRequest = new TeamRequest();
		TeamEntity teamEntity = new TeamEntity();
		TeamResponse teamResponse;
		List<TeamEntity> teamEntityList = new ArrayList<>();

		teamRequest.setBusinessUnitId(1L);
		teamRequest.setTeamId(1L);
		teamRequest.setProjectId(2L);

		teamEntity.setBusinessUnitId(1L);
		teamEntity.setTeamId(1L);
		teamEntity.setProjectId(2L);

		teamEntityList.add(teamEntity);
		when(teamRepository.fetchByBusinessUnitId(1L)).thenReturn(teamEntityList);

		teamResponse = teamService.createTeam(teamRequest, "ahb");

		assertEquals("fail", teamResponse.getStatus());
	}

	@Test
	void createTeamFlagFail() {

		TeamRequest teamRequest = new TeamRequest();
		TeamEntity teamEntity = new TeamEntity();
		TeamResponse teamResponse;
		List<TeamEntity> teamEntityList = new ArrayList<>();

		teamRequest.setBusinessUnitId(1L);
		teamRequest.setTeamId(1L);
		teamRequest.setProjectId(3L);
		teamRequest.setTeamName("abc");

		teamEntity.setBusinessUnitId(1L);
		teamEntity.setTeamId(2L);
		teamEntity.setProjectId(2L);
		teamEntity.setTeamName("abc");

		teamEntityList.add(teamEntity);
		when(teamRepository.fetchByBusinessUnitId(1L)).thenReturn(teamEntityList);
		teamResponse = teamService.createTeam(teamRequest, "traceId");
		assertEquals("fail", teamResponse.getStatus());
	}

	@Test
	void getTeamByBusinessUnitTest() {

		LocalDate ldNow = LocalDate.now(ZoneOffset.UTC);
		ZonedDateTime zdtNow = ldNow.atStartOfDay(ZoneOffset.UTC);
		Date now = Date.from(zdtNow.toInstant());

		TeamResponse teamResponse;
		List<TeamEntity> teamEntityList1 = new ArrayList<>();

		TeamVO teamVO = new TeamVO();
		TeamEntity teamEnt = new TeamEntity();

		teamVO.setBusinessUnitId(1L);
		teamVO.setTeamId(1L);
		teamVO.setEffectiveStartDate(LocalDate.now());
		teamVO.setEffectiveEndDate(LocalDate.now());
		teamVO.setCreatedBy("abc");
		teamVO.setCreatedOn(zdtNow);

		teamEnt.setBusinessUnitId(1L);
		teamEnt.setTeamId(1L);
		teamEnt.setEffectiveStartDate(LocalDate.now());
		teamEnt.setEffectiveEndDate(LocalDate.now());
		teamEnt.setCreatedBy("abc");
		teamEnt.setCreatedOn(now);

		teamEntityList1.add(teamEnt);
		when(teamRepository.fetchByBusinessUnitId(1L)).thenReturn(teamEntityList1);
		teamResponse = teamService.getTeamByBusinessUnit(1L);
		assertEquals("success", teamResponse.getStatus());

		teamEnt.setEffectiveStartDate(LocalDate.now().plusDays(1));

		teamResponse = teamService.getTeamByBusinessUnit(1L);
		assertEquals("success", teamResponse.getStatus());

		teamResponse = teamService.getTeamByBusinessUnit(1L);
		teamEnt.setEffectiveEndDate(LocalDate.now().plusDays(2));

		assertEquals("success", teamResponse.getStatus());
	}

	@Test
	void getTeamByBusinessUnitTestWithBusinessStatusAsFuture() {

		LocalDate ldNow = LocalDate.now(ZoneOffset.UTC);
		ZonedDateTime zdtNow = ldNow.atStartOfDay(ZoneOffset.UTC);
		Date now = Date.from(zdtNow.toInstant());

		TeamResponse teamResponse;
		List<TeamEntity> teamEntityList1 = new ArrayList<>();

		TeamVO teamVO = new TeamVO();
		TeamEntity teamEnt = new TeamEntity();

		teamVO.setBusinessUnitId(1L);
		teamVO.setTeamId(1L);
		teamVO.setEffectiveStartDate(LocalDate.now());
		teamVO.setEffectiveEndDate(LocalDate.now());
		teamVO.setCreatedBy("abc");
		teamVO.setCreatedOn(zdtNow);

		teamEnt.setBusinessUnitId(1L);
		teamEnt.setTeamId(1L);
		teamEnt.setEffectiveStartDate(LocalDate.now().plusDays(5));
		teamEnt.setEffectiveEndDate(LocalDate.now().plusDays(20));
		teamEnt.setCreatedBy("abc");
		teamEnt.setCreatedOn(now);

		teamEntityList1.add(teamEnt);
		when(teamRepository.fetchByBusinessUnitId(1L)).thenReturn(teamEntityList1);

		teamResponse = teamService.getTeamByBusinessUnit(1L);

		assertEquals("success", teamResponse.getStatus());
	}

	@Test
	void getTeamByBusinessUnitTestFail() {

		LocalDate ldNow = LocalDate.now(ZoneOffset.UTC);
		ZonedDateTime zdtNow = ldNow.atStartOfDay(ZoneOffset.UTC);
		Date now = Date.from(zdtNow.toInstant());

		TeamResponse teamResponse;

		List<TeamEntity> teamEntityList1 = new ArrayList<>();

		TeamEntity teamEnt = new TeamEntity();

		teamEnt.setBusinessUnitId(1L);
		teamEnt.setTeamId(1L);
		teamEnt.setEffectiveStartDate(null);
		teamEnt.setEffectiveEndDate(null);
		teamEnt.setCreatedBy("abc");
		teamEnt.setCreatedOn(now);

		teamEntityList1.add(teamEnt);
		when(teamRepository.fetchByBusinessUnitId(1L)).thenReturn(teamEntityList1);

		teamResponse = teamService.getTeamByBusinessUnit(1L);

		assertEquals("fail", teamResponse.getStatus());
	}

	@Test
	void getTeamsByProjectAndBusinessUnit_NullBusinessUnitId_Success() {

		Date date = new Date();

		List<TeamCombinedVO> teamCombinedListFromDB = new ArrayList<>();
		teamCombinedListFromDB.add(
				new TeamCombinedVO(1L, 1L, 1L, "abc", "abc", LocalDate.of(2020, 1, 8), null, date, "abc", date, "abc",
						"abc"));
		teamCombinedListFromDB.add(
				new TeamCombinedVO(2L, 1L, 1L, "abc", null, LocalDate.now().plusDays(4), LocalDate.now().plusDays(10),
						date, "admin", null, null, "test"));
		teamCombinedListFromDB.add(
				new TeamCombinedVO(3L, 1L, 1L, "abc", null, LocalDate.now().minusDays(10), LocalDate.now().minusDays(2),
						date, "admin", null, null, "test"));
		when(businessUnitRepository.fetchByProjectId(1L)).thenReturn(teamCombinedListFromDB);

		List<TeamUserEntity> teamUserEntities = new ArrayList<>();
		teamUserEntities.add(createTeamUserEntity(1L, LocalDate.of(2020, 1, 8), LocalDate.now().plusDays(5)));
		teamUserEntities.add(createTeamUserEntity(2L, LocalDate.now().plusDays(1), LocalDate.now().plusDays(5)));
		teamUserEntities.add(createTeamUserEntity(3L, LocalDate.now().minusDays(10), LocalDate.now().minusDays(5)));
		when(teamUserRepository.fetchByTeamId(Mockito.anyLong())).thenReturn(teamUserEntities);

		UserStaffCombinedVO userStaffCombinedVO = new UserStaffCombinedVO(1L, 1L, 1L, "serviceOne", "active", "Emma",
				"v", null, "emmav@gmail.com", "212121");
		when(userRepository.fetchUserAndStaffByIds(Mockito.anyLong(), Mockito.anyLong())).thenReturn(
				userStaffCombinedVO);

		TeamResponse teamResponse = teamService.getTeamsByProjectAndBusinessUnit(1L, null);

		assertEquals("success", teamResponse.getStatus());
	}

	@Test
	void getTeamsByProjectAndBusinessUnit_WithBusinessUnitId_Success() {

		Date date = new Date();

		List<TeamCombinedVO> teamCombinedListFromDB = new ArrayList<>();
		teamCombinedListFromDB.add(
				new TeamCombinedVO(1L, 1L, 1L, "abc", "abc", LocalDate.of(2020, 1, 8), null, date, "abc", date, "abc",
						"abc"));
		teamCombinedListFromDB.add(
				new TeamCombinedVO(2L, 1L, 1L, "abc", null, LocalDate.now().plusDays(4), LocalDate.now().plusDays(10),
						date, "admin", null, null, "test"));
		teamCombinedListFromDB.add(
				new TeamCombinedVO(3L, 1L, 1L, "abc", null, LocalDate.now().minusDays(10), LocalDate.now().minusDays(2),
						date, "admin", null, null, "test"));
		when(businessUnitRepository.fetchByBusinessUnitAndProjectId(1L, 1L)).thenReturn(teamCombinedListFromDB);

		List<TeamUserEntity> teamUserEntities = new ArrayList<>();
		teamUserEntities.add(createTeamUserEntity(1L, LocalDate.of(2020, 1, 8), LocalDate.now().plusDays(5)));
		teamUserEntities.add(createTeamUserEntity(2L, LocalDate.now().plusDays(1), LocalDate.now().plusDays(5)));
		teamUserEntities.add(createTeamUserEntity(3L, LocalDate.now().minusDays(10), LocalDate.now().minusDays(5)));
		when(teamUserRepository.fetchByTeamId(Mockito.anyLong())).thenReturn(teamUserEntities);

		UserStaffCombinedVO userStaffCombinedVO = new UserStaffCombinedVO(1L, 1L, 1L, "serviceOne", "active", "Emma",
				"v", null, "emmav@gmail.com", "212121");
		when(userRepository.fetchUserAndStaffByIds(Mockito.anyLong(), Mockito.anyLong())).thenReturn(
				userStaffCombinedVO);

		TeamResponse teamResponse = teamService.getTeamsByProjectAndBusinessUnit(1L, 1L);

		assertEquals("success", teamResponse.getStatus());
	}

	// Helper method for creating TeamUserEntity
	private TeamUserEntity createTeamUserEntity(Long teamUserId, LocalDate start, LocalDate end) {

		TeamUserEntity entity = new TeamUserEntity();
		entity.setTeamUserId(teamUserId);
		entity.setTeamId(1L);
		entity.setUserId(1L);
		entity.setSupervisorFlag(true);
		entity.setEffectiveStartDate(start);
		entity.setEffectiveEndDate(end);

		return entity;
	}

	@Test
	void getTeamsByProjectAndBusinessUnitFailTest() {

		when(businessUnitRepository.fetchByBusinessUnitAndProjectId(1L, 1L)).thenThrow(NullPointerException.class);

		TeamResponse teamResponse = teamService.getTeamsByProjectAndBusinessUnit(1L, 1L);

		assertEquals("fail", teamResponse.getStatus());
	}

	@Test
	void getTeamIdsByUserIdTest() {

		LocalDate ldNow = LocalDate.now(ZoneOffset.UTC);
		ZonedDateTime zdtNow = ldNow.atStartOfDay(ZoneOffset.UTC);

		TeamRequest teamRequest = new TeamRequest();

		teamRequest.setBusinessUnitId(1L);
		teamRequest.setTeamId(1L);
		teamRequest.setProjectId(2L);
		teamRequest.setTeamName("abc");
		teamRequest.setDescription(null);
		teamRequest.setEffectiveEndDate(LocalDate.now());
		teamRequest.setEffectiveEndDate(null);
		teamRequest.setCreatedBy("admin");
		teamRequest.setCreatedOn(zdtNow);
		teamRequest.setUpdatedBy(null);
		teamRequest.setUpdatedOn(null);

		List<TeamRequest> teamData = new ArrayList<>();
		teamData.add(teamRequest);

		when(teamUserRepository.getTeamIdAndNames(Mockito.anyLong())).thenReturn(teamData);

		TeamsIdNamesResponse teamsIdNamesResponse = teamService.getTeamIdsByUserId(1L);

		assertEquals("success", teamsIdNamesResponse.getStatus());
	}

}
