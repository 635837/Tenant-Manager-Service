package com.mars.tenantmanager.services;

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
import com.mars.tenantmanager.model.UserProjectRoleEntity;
import com.mars.tenantmanager.repository.StaffRepository;
import com.mars.tenantmanager.repository.TeamUserRepository;
import com.mars.tenantmanager.repository.UserHistoryRepository;
import com.mars.tenantmanager.repository.UserProjectRoleRepository;
import com.mars.tenantmanager.repository.UserRepository;
import com.mars.tenantmanager.util.ADAuthentication;
import com.mars.tenantmanager.util.TMDozerMapper;
import com.mars.tenantmanager.util.TenantManagerConstants;
import com.mars.tenantmanager.util.UpdateUtility;
import com.maximus.mars.crm.multitenant.service.DateTimeProvider;
import jakarta.persistence.EntityManager;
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
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static com.mars.tenantmanager.util.TenantManagerConstants.APPLICATION_TYPE_TM;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith({ MockitoExtension.class })
@EnableAutoConfiguration(exclude = { FlywayAutoConfiguration.class, DataSourceAutoConfiguration.class })
@ActiveProfiles("test")
@TestPropertySource(properties = { "spring.jpa.database=mysql",
		"spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver", "spring.jpa.hibernate.ddl-auto=none",
		"spring.jmx.default-domain= test5" })
class UserServiceImplTest {

	@InjectMocks
	UserServicesImpl userServices;

	@Mock
	@SuppressWarnings("unused")
	private EntityManager em;

	@Spy
	@SuppressWarnings("unused")
	private TMDozerMapper dozerMapperJava8;

	@Mock
	@SuppressWarnings("unused")
	private ADAuthentication authentication;

	@Mock
	@SuppressWarnings("unused")
	private StaffRepository staffRepository;

	@Mock
	@SuppressWarnings("unused")
	private UserProjectRoleRepository userProjectRoleRepository;

	@Mock
	@SuppressWarnings("unused")
	private UserRepository userRepository;

	@Mock
	@SuppressWarnings("unused")
	private TeamUserRepository teamUserRepository;

	@Mock
	@SuppressWarnings("unused")
	private UserHistoryRepository userHistoryRepository;

	@Mock
	@SuppressWarnings("unused")
	private EventPublisher eventPublisher;

	MockedStatic<DateTimeProvider> mockedApp;

	@BeforeEach
	@SuppressWarnings("ResultOfMethodCallIgnored")
	void init() {

		mockedApp = Mockito.mockStatic(DateTimeProvider.class);
		DateTimeProvider mm = mock(DateTimeProvider.class);
		mockedApp.when(DateTimeProvider::get).thenReturn(mm);
		Mockito.lenient().when(mm.timeNow()).thenReturn(ZonedDateTime.parse("2025-03-03T10:15:30+01:00[Europe/Paris]"));

		ReflectionTestUtils.setField(userServices, "dozerMapperJava8", new TMDozerMapper());
	}

	@AfterEach
	void cleanup() {

		mockedApp.close();
	}

	@Test
	void saveStaffTest() {

		StaffVO staffRequest = new StaffVO();
		staffRequest.setFirstName("Pragati");
		staffRequest.setIsMaximusInternalEmployee("Yes");
		User user = new User();
		user.setUserId(1L);
		user.setProjectId(1L);
		user.setAccountType(TenantManagerConstants.USER_ACCOUNT_TYPE_SYSTEM);
		user.setApplicationType(APPLICATION_TYPE_TM);
		staffRequest.setUser(user);

		when(staffRepository.getStaffByFirstName(Mockito.anyString())).thenReturn(Optional.empty());
		StaffEntity staffEntity = new StaffEntity();
		staffEntity.setStaffId(1L);
		staffEntity.setEmail("Pragati@maximus.com");
		List<UserEntity> userList = new ArrayList<>();
		UserEntity userEntity = new UserEntity();
		userEntity.setUserId(1L);
		userEntity.setProjectId(1L);
		userEntity.setInactivateImmediately(Boolean.TRUE);
		userEntity.setInactivateReason("xssjbhxkj");
		userEntity.setStartDate(LocalDate.parse("2020-01-01"));
		userList.add(userEntity);
		staffEntity.setUsersList(userList);
		user.setStartDate(LocalDate.now());
		staffRequest.setUser(user);

		when(staffRepository.save(Mockito.any())).thenReturn(staffEntity);

		StaffSaveResponse staffSaveResponse = userServices.saveStaff(staffRequest, "projectName", "traceId");

		System.out.println("staffSaveResponse " + staffSaveResponse);

		assertEquals(TenantManagerConstants.SUCCESS, staffSaveResponse.getStatus());
	}

	@Test
	void saveStaffWithstaffID() {

		StaffVO staffRequest = new StaffVO();
		staffRequest.setStaffId(1L);
		staffRequest.setEmail("pragati@maximus.com");
		staffRequest.setFirstName("Pragati");
		staffRequest.setLastName("Dixit");
		staffRequest.setMaxId("340369");
		List<UserProjectRole> userProjectRoles = new ArrayList<>();
		UserProjectRole userProjectRole = new UserProjectRole();
		userProjectRole.setUserProjectRoleId(1L);
		userProjectRole.setProjectRoleId(1L);
		userProjectRoles.add(userProjectRole);
		staffRequest.setUserProjectRole(userProjectRoles);
		User user = new User();
		user.setUserId(1L);
		user.setStaffId(1L);
		user.setProjectId(1L);
		user.setApplicationType(TenantManagerConstants.APPLICATION_TYPE_CP);
		user.setInactivateImmediately(false);
		user.setInactivateReason("Inactive");
		user.setReactivateReason("reactive");
		user.setStartDate(LocalDate.now());
		staffRequest.setUser(user);
		StaffEntity staffEntity = new StaffEntity();
		staffEntity.setStaffId(1L);
		staffEntity.setEmail("pragati@maximus.com");
		staffEntity.setCorrelationId("correlationId");
		staffEntity.setFirstName("Pragati");
		staffEntity.setLastName("Dixit");
		staffEntity.setMaxId("340369");
		List<UserEntity> userList = new ArrayList<>();
		UserEntity userEntity = new UserEntity();
		userEntity.setUserId(1L);
		userEntity.setStartDate(LocalDate.now());
		userEntity.setAccountType(TenantManagerConstants.USER_ACCOUNT_TYPE_INDIVIDUAL_MAXIMUS);
		userEntity.setApplicationType(TenantManagerConstants.APPLICATION_TYPE_CP);
		userEntity.setInactivateImmediately(Boolean.TRUE);
		userEntity.setInactivateReason("xssjbhxkj");
		userEntity.setStartDate(LocalDate.now());
		userEntity.setEndDate(LocalDate.now().plusDays(10));
		userList.add(userEntity);
		staffEntity.setUsersList(userList);
		when(staffRepository.findById(Mockito.any())).thenReturn(Optional.of(staffEntity));

		when(staffRepository.save(Mockito.any())).thenReturn(staffEntity);
		when(userRepository.getUserId(Mockito.any(), Mockito.anyLong(), Mockito.anyString())).thenReturn(1L);

		UserProjectRoleEntity userProjectRoleEntity = new UserProjectRoleEntity();
		userProjectRoleEntity.setUserId(1L);
		userProjectRoleEntity.setUserProjectRoleId(1L);
		userProjectRoleEntity.setProjectRoleId(1L);

		when(userProjectRoleRepository.save(Mockito.any())).thenReturn(userProjectRoleEntity);

		StaffSaveResponse staffSaveResponse = userServices.saveStaff(staffRequest, "projectName", "12jdhjdn");

		assertEquals(TenantManagerConstants.SUCCESS, staffSaveResponse.getStatus());

		userServices.saveStaff(staffRequest, "projectName", "12jdhjdn");
	}

	@Test
	void saveStaffWithStaffIDAndUserID() {

		StaffVO staffRequest = new StaffVO();
		staffRequest.setStaffId(1L);
		staffRequest.setEmail("pragati@maximus.com");
		staffRequest.setFirstName("Pragati");
		staffRequest.setLastName("Dixit");
		staffRequest.setMaxId("340369");
		List<UserProjectRole> userProjectRoles = new ArrayList<>();
		UserProjectRole userProjectRole = new UserProjectRole();
		userProjectRole.setUserProjectRoleId(1L);
		userProjectRole.setProjectRoleId(1L);
		userProjectRoles.add(userProjectRole);
		staffRequest.setUserProjectRole(userProjectRoles);
		User user = new User();
		user.setUserId(1L);
		user.setStaffId(1L);
		user.setProjectId(1L);
		user.setApplicationType(TenantManagerConstants.APPLICATION_TYPE_CP);
		user.setInactivateImmediately(false);
		user.setInactivateReason("Inactive");
		user.setReactivateReason("reactive");
		user.setStartDate(LocalDate.now());
		staffRequest.setUser(user);
		StaffEntity staffEntity = new StaffEntity();
		staffEntity.setStaffId(1L);
		staffEntity.setEmail("pragati@maximus.com");
		staffEntity.setCorrelationId("correlationId");
		staffEntity.setFirstName("Pragati");
		staffEntity.setLastName("Dixit");
		staffEntity.setMaxId("340369");
		List<UserEntity> userList = new ArrayList<>();
		UserEntity userEntity = new UserEntity();
		userEntity.setUserId(1L);
		userEntity.setStartDate(LocalDate.now());
		userEntity.setAccountType(TenantManagerConstants.USER_ACCOUNT_TYPE_INDIVIDUAL_MAXIMUS);
		userEntity.setApplicationType(TenantManagerConstants.APPLICATION_TYPE_CP);
		userEntity.setInactivateImmediately(Boolean.TRUE);
		userEntity.setInactivateReason("xssjbhxkj");
		userEntity.setStartDate(LocalDate.now());
		userEntity.setEndDate(LocalDate.now().plusDays(10));
		userList.add(userEntity);
		staffEntity.setUsersList(userList);

		when(staffRepository.findById(Mockito.any())).thenReturn(Optional.of(staffEntity));
		when(staffRepository.findByEmail(Mockito.any())).thenReturn(Optional.of(staffEntity));
		when(staffRepository.save(Mockito.any())).thenReturn(staffEntity);
		when(userRepository.getUserId(Mockito.any(), Mockito.anyLong(), Mockito.anyString())).thenReturn(1L);
		when(userRepository.findByStaffIdAndProjectIdAndApplicationType(Mockito.anyLong(), Mockito.anyLong(),
				Mockito.anyString())).thenReturn(Optional.of(userEntity));

		UserProjectRoleEntity userProjectRoleEntity = new UserProjectRoleEntity();
		userProjectRoleEntity.setUserId(1L);
		userProjectRoleEntity.setUserProjectRoleId(1L);
		userProjectRoleEntity.setProjectRoleId(1L);

		when(userProjectRoleRepository.save(Mockito.any())).thenReturn(userProjectRoleEntity);

		StaffSaveResponse staffSaveResponse = userServices.saveStaff(staffRequest, "projectName", "12jdhjdn");

		assertEquals(TenantManagerConstants.SUCCESS, staffSaveResponse.getStatus());

		userServices.saveStaff(staffRequest, "projectName", "12jdhjdn");
	}

	@Test
	void saveStaffForInActivating() {

		StaffVO staffRequest = new StaffVO();
		staffRequest.setEmail("pragati@maximus.com");

		User user = new User();
		user.setApplicationType(APPLICATION_TYPE_TM);
		user.setStartDate(LocalDate.now());

		staffRequest.setUser(user);
		StaffEntity staffEntity = new StaffEntity();
		staffEntity.setStaffId(1L);
		staffEntity.setEmail("pragati@maximus.com");
		staffEntity.setMaxId("340369");
		staffEntity.setFirstName("pragati");
		staffEntity.setLastName("dixit");
		staffEntity.setUsersList(new ArrayList<>());

		when(staffRepository.findByEmail(Mockito.anyString())).thenReturn(Optional.of(staffEntity));

		UserEntity existingUser = new UserEntity();
		existingUser.setUserId(1L);
		existingUser.setApplicationType(APPLICATION_TYPE_TM);
		existingUser.setUserStatus(TenantManagerConstants.STAFF_INACTIVE_STATUS);
		existingUser.setInactivateImmediately(true);
		existingUser.setInactivateReason("sjhjkx");
		when(userRepository.getUserByStaffAndAppTYpe(Mockito.any(), Mockito.anyString())).thenReturn(Optional.of(existingUser));

		List<TeamUserEntity> teamUserEntities = new ArrayList<>();
		TeamUserEntity teamUserEntity = new TeamUserEntity();
		teamUserEntity.setTeamUserId(1L);
		teamUserEntities.add(teamUserEntity);

		when(teamUserRepository.findByUserId(Mockito.anyLong())).thenReturn(teamUserEntities);

		List<UserProjectRoleEntity> userProjectRoleEntities = new ArrayList<>();
		UserProjectRoleEntity userProjectRoleEntity = new UserProjectRoleEntity();
		userProjectRoleEntity.setProjectRoleId(1L);
		userProjectRoleEntity.setUserId(1L);
		userProjectRoleEntities.add(userProjectRoleEntity);

		when(userProjectRoleRepository.findUserProjectByUserId(Mockito.any())).thenReturn(userProjectRoleEntities);
		UserEntity userEntity = new UserEntity();
		UpdateUtility.copyNonNullProperties(staffRequest.getUser(), userEntity);
		when(staffRepository.save(Mockito.any())).thenReturn(staffEntity);

		StaffSaveResponse staffSaveResponse = userServices.saveStaff(staffRequest);

		assertEquals(TenantManagerConstants.SUCCESS, staffSaveResponse.getStatus());
	}

	@Test
	void getTeamUserInfoBySupervisorSuccessTest() {

		TeamUser teamUser = new TeamUser(1L, "test");
		teamUser.addUser(new UserModel());

		List<TeamUserDetails> teamUserDetailsList = getTeamUserDetails();

		when(teamUserRepository.findAllReportingTeamMemberDetails(1L)).thenReturn(teamUserDetailsList);

		TeamUserResponse teamUsers = userServices.getTeamUserInfoBySupervisor(1L);

		assertEquals(TenantManagerConstants.SUCCESS, teamUsers.getStatus());
		assertNotNull(teamUsers);
		assertEquals(2, teamUsers.getTeamUsers().size());
		assertEquals(1, teamUsers.getTeamUsers().getFirst().getTeamMembers().size());
		assertEquals(1, teamUsers.getTeamUsers().get(1).getTeamMembers().size());
	}

	private static List<TeamUserDetails> getTeamUserDetails() {

		List<TeamUserDetails> teamUserDetailsList = new ArrayList<>();
		TeamUserDetails teamUserDetails = new TeamUserDetails();
		teamUserDetails.setTeamId(1L);
		teamUserDetails.setUserId(1L);
		teamUserDetails.setTeamName("team1");
		teamUserDetails.setStaffId(1L);
		teamUserDetails.setFirstName("pragati");
		teamUserDetails.setLastName("dixit");
		teamUserDetails.setEmail("pragati@maximus.com");
		TeamUserDetails teamUserDetails2 = new TeamUserDetails();
		teamUserDetails2.setTeamId(2L);
		teamUserDetails2.setUserId(2L);
		teamUserDetails2.setTeamName("team2");
		teamUserDetails2.setStaffId(2L);
		teamUserDetails2.setFirstName("pragati2");
		teamUserDetails2.setLastName("dixit2");
		teamUserDetails2.setEmail("pragati2@maximus.com");
		teamUserDetailsList.add(teamUserDetails2);
		teamUserDetailsList.add(teamUserDetails);
		return teamUserDetailsList;
	}

	@Test
	void getTeamuserInfoBySupervisorFailTest() {

		when(teamUserRepository.findAllReportingTeamMemberDetails(1L)).thenThrow(new RuntimeException("test"));

		TeamUserResponse teamUsers = userServices.getTeamUserInfoBySupervisor(1L);

		assertEquals("fail", teamUsers.getStatus());
		assertNotNull(teamUsers);
	}

}
