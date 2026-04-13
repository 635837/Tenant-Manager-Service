package com.mars.tenantmanager.util;

import com.mars.tenantmanager.contract.ProjectRoleResponse;
import com.mars.tenantmanager.contract.User;
import com.mars.tenantmanager.contract.UserActivityDetailsVO;
import com.mars.tenantmanager.contract.UserProjectRoleVO;
import com.mars.tenantmanager.contract.UserVO;
import com.mars.tenantmanager.model.ProjectRoleEntity;
import com.mars.tenantmanager.model.StaffEntity;
import com.mars.tenantmanager.model.UserActivityDetailsEntity;
import com.mars.tenantmanager.model.UserEntity;
import com.mars.tenantmanager.model.UserProjectRoleEntity;
import com.mars.tenantmanager.repository.UserProjectRoleRepository;
import com.mars.tenantmanager.repository.UserRepository;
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
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.List;

import static com.mars.tenantmanager.util.TenantManagerConstants.APPLICATION_TYPE_CP;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.mock;

@ExtendWith({ MockitoExtension.class })
class ConversionUtilityTest {

	@InjectMocks
	ConversionUtility conversionUtility;

	@Spy
	@SuppressWarnings("unused")
	private TMDozerMapper dozerMapperJava8;

	@Mock
	@SuppressWarnings("unused")
	private UserRepository userRepository;

	@Mock
	@SuppressWarnings("unused")
	private UserProjectRoleRepository userProjectRoleRepository;

	MockedStatic<DateTimeProvider> mockedApp;

	@BeforeEach
	@SuppressWarnings("ResultOfMethodCallIgnored")
	void init() {

		mockedApp = Mockito.mockStatic(DateTimeProvider.class);
		DateTimeProvider mm = mock(DateTimeProvider.class);
		mockedApp.when(DateTimeProvider::get).thenReturn(mm);
		Mockito.lenient().when(mm.timeNow()).thenReturn(ZonedDateTime.parse("2025-03-03T10:15:30+01:00[Europe/Paris]"));

		ReflectionTestUtils.setField(conversionUtility, "dozerMapperJava8", new TMDozerMapper());
	}

	@AfterEach
	void cleanup() {

		mockedApp.close();
	}

	@Test
	void pagedEntityToViewPageTest() {

		Page<ProjectRoleEntity> source = getProjectRoleEntityPageObject();
		Page<ProjectRoleResponse> response = conversionUtility.pagedEntityToViewPage(source);

		assertNotNull(response);
		assertEquals(1, response.getTotalElements());
		assertEquals("TestRole", response.iterator().next().getRoleName());
	}

	@Test
	void pagedStaffEntityToViewPageTest() {

		Page<StaffEntity> source = getStaffEntityPageObject();
		Page<UserVO> response = conversionUtility.pagedStaffEntityToViewPage(source, 1L);

		assertNotNull(response);
		assertEquals(1, response.getTotalElements());
		assertEquals("first", response.iterator().next().getFirstName());
		assertNotNull(response.iterator().next().getUsersList());
		assertEquals(1, response.iterator().next().getUsersList().size());
	}

	@Test
	void getUserFromStaffTest() {

		StaffEntity staffEntity = getStaffEntity();

		List<UserEntity> users = conversionUtility.getUserFromStaff(staffEntity);

		assertNotNull(users);
		assertEquals(1, users.size());
	}

	@Test
	void mapUserEntityToUser() {

		UserEntity userEntity = getUserEntity();

		User user = conversionUtility.mapUserEntityToUser(userEntity);

		assertEquals(getUser(), user);
	}

	@Test
	void mapUserToUserEntity() {

		User user = getUser();

		UserEntity userEntity = ConversionUtility.mapUserToUserEntity(user);

		assertEquals(getUserEntity(), userEntity);
	}

	@Test
	void mapUserActivityDetailsVOToUserActivityDetailsEntity() {

		UserActivityDetailsVO userActivityVO = new UserActivityDetailsVO();
		userActivityVO.setActionId("actionId");
		userActivityVO.setActivityId(1L);

		UserActivityDetailsEntity expectedEntity = new UserActivityDetailsEntity();
		expectedEntity.setActionId("actionId");
		expectedEntity.setActivityId(1L);
		expectedEntity.setProjectId(1L);
		expectedEntity.setStaffId(1L);

		UserActivityDetailsEntity userActivityDetailsEntity = ConversionUtility.mapUserActivityDetailsVOToUserActivityDetailsEntity(
				userActivityVO, 1L, 1L);

		assertEquals(expectedEntity, userActivityDetailsEntity);
	}

	@Test
	void mapUserProjectRoleToEntity() {

		UserProjectRoleVO userProjectRoleVO = getUserProjectRoleVO();

		UserProjectRoleEntity userProjectRoleEntity = ConversionUtility.mapUserProjectRoleToEntity(userProjectRoleVO);

		assertEquals(getUserProjectRoleEntity(), userProjectRoleEntity);
	}

	private Page<ProjectRoleEntity> getProjectRoleEntityPageObject() {

		ProjectRoleEntity projectRoleEntity = new ProjectRoleEntity();
		projectRoleEntity.setRoleName("TestRole");
		projectRoleEntity.setProjectId(1L);
		projectRoleEntity.setProjectRoleId(1L);
		projectRoleEntity.setActiveInd(Boolean.TRUE);
		projectRoleEntity.setRoleDesc("TestRole");
		projectRoleEntity.setRoleStatus("Active");

		return new PageImpl<>(List.of(projectRoleEntity));
	}

	private Page<StaffEntity> getStaffEntityPageObject() {

		return new PageImpl<>(List.of(getStaffEntity()));
	}

	private StaffEntity getStaffEntity() {

		StaffEntity staffEntity = new StaffEntity();
		staffEntity.setStaffId(1L);
		staffEntity.setFirstName("first");
		staffEntity.setLastName("last");
		UserEntity userEntity = getUserEntity();
		List<UserEntity> userEntities = new ArrayList<>();
		userEntities.add(userEntity);
		staffEntity.setUsersList(userEntities);

		return staffEntity;
	}

	private UserEntity getUserEntity() {

		UserEntity userEntity = new UserEntity();
		userEntity.setUserId(1L);
		userEntity.setProjectId(1L);
		userEntity.setStartDate(LocalDate.of(2020, 1, 1));
		userEntity.setEndDate(LocalDate.of(2050, 1, 1));
		userEntity.setInactivateReason("reason");
		userEntity.setInactivateImmediately(true);
		List<UserProjectRoleEntity> userProjectRoleEntities = new ArrayList<>();
		userProjectRoleEntities.add(getUserProjectRoleEntity());
		userEntity.setUserProjectRoles(userProjectRoleEntities);
		userEntity.setApplicationType(APPLICATION_TYPE_CP);

		return userEntity;
	}

	private User getUser() {

		User user = new User();
		user.setUserId(1L);
		user.setProjectId(1L);
		user.setStartDate(LocalDate.of(2020, 1, 1));
		user.setEndDate(LocalDate.of(2050, 1, 1));
		user.setInactivateReason("reason");
		user.setInactivateImmediately(true);
		user.setApplicationType(APPLICATION_TYPE_CP);
		List<UserProjectRoleVO> userProjectRoleVOS = new ArrayList<>();
		userProjectRoleVOS.add(getUserProjectRoleVO());
		user.setUserProjectRole(userProjectRoleVOS);

		return user;
	}

	private UserProjectRoleEntity getUserProjectRoleEntity() {

		UserProjectRoleEntity userProjectRoleEntity = new UserProjectRoleEntity();
		userProjectRoleEntity.setUserProjectRoleId(1L);
		userProjectRoleEntity.setUserId(1L);
		userProjectRoleEntity.setProjectRoleId(1L);
		userProjectRoleEntity.setStartDate(LocalDate.of(2020, 1, 1));
		userProjectRoleEntity.setEndDate(LocalDate.of(2050, 1, 1));
		userProjectRoleEntity.setIsDefault(false);

		return userProjectRoleEntity;
	}

	private UserProjectRoleVO getUserProjectRoleVO() {

		UserProjectRoleVO userProjectRole = new UserProjectRoleVO();
		userProjectRole.setUserProjectRoleId(1L);
		userProjectRole.setUserId(1L);
		userProjectRole.setProjectRoleId(1L);
		userProjectRole.setStartDate(LocalDate.of(2020, 1, 1));
		userProjectRole.setEndDate(LocalDate.of(2050, 1, 1));
		userProjectRole.setIsDefault(false);

		return userProjectRole;
	}

}
