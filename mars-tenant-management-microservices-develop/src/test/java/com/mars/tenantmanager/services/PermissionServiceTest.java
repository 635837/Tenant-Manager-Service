package com.mars.tenantmanager.services;

import com.mars.tenantmanager.contract.FieldNewVO;
import com.mars.tenantmanager.contract.GridVO;
import com.mars.tenantmanager.contract.PageNewVO;
import com.mars.tenantmanager.contract.PermissionConfigurationRequest;
import com.mars.tenantmanager.contract.PermissionDescriptionResponse;
import com.mars.tenantmanager.contract.PermissionGroupVO;
import com.mars.tenantmanager.contract.PermissionResponse;
import com.mars.tenantmanager.contract.PermissionRoleResponse;
import com.mars.tenantmanager.contract.ProjectSaveResponse;
import com.mars.tenantmanager.contract.SectionNewVO;
import com.mars.tenantmanager.contract.UiPermissionsVO;
import com.mars.tenantmanager.model.FieldEntity;
import com.mars.tenantmanager.model.GridEntity;
import com.mars.tenantmanager.model.PermissionGroupEntity;
import com.mars.tenantmanager.model.ProjectRoleEntity;
import com.mars.tenantmanager.model.ProjectRolePermissionEntity;
import com.mars.tenantmanager.model.SectionEntity;
import com.mars.tenantmanager.model.UiPermissionsEntity;
import com.mars.tenantmanager.repository.PermissionRepository;
import com.mars.tenantmanager.repository.ProjectRolePermissionRepository;
import com.mars.tenantmanager.repository.ProjectRoleRepository;
import com.mars.tenantmanager.repository.SectionRepository;
import com.mars.tenantmanager.repository.UiPermissionRepository;
import com.mars.tenantmanager.util.TMDozerMapper;
import com.mars.tenantmanager.util.TenantManagerConstants;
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
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith({ MockitoExtension.class })
@EnableAutoConfiguration(exclude = { FlywayAutoConfiguration.class, DataSourceAutoConfiguration.class })
@ActiveProfiles("test")
@TestPropertySource(properties = { "spring.jpa.database=mysql",
		"spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver", "spring.jpa.hibernate.ddl-auto=none",
		"spring.jmx.default-domain= test3" })
class PermissionServiceTest {

	@InjectMocks
	PermissionServiceImpl permissionServices;

	@Mock
	private ProjectRoleRepository projectRoleRepository;

	@Mock
	@SuppressWarnings("unused")
	private UiPermissionRepository uiPermissionRepository;

	@Mock
	private PermissionRepository permissionRepository;

	@Mock
	private SectionRepository sectionRepository;

	@Mock
	private ProjectRolePermissionRepository projectRolePermissionRepository;

	@Spy
	@SuppressWarnings("unused")
	private TMDozerMapper mapper;

	MockedStatic<DateTimeProvider> mockedApp;

	@BeforeEach
	@SuppressWarnings("ResultOfMethodCallIgnored")
	void setUp() {

		mockedApp = Mockito.mockStatic(DateTimeProvider.class);
		DateTimeProvider mm = mock(DateTimeProvider.class);
		mockedApp.when(DateTimeProvider::get).thenReturn(mm);
		Mockito.lenient().when(mm.timeNow()).thenReturn(ZonedDateTime.parse("2025-03-03T10:15:30+01:00[Europe/Paris]"));

		ReflectionTestUtils.setField(permissionServices, "mapper", new TMDozerMapper());
	}

	@AfterEach
	void cleanup() {

		mockedApp.close();
	}

	@Test
	void getPermissionsTest(@Mock Pageable pageableMock) {

		List<ProjectRoleEntity> projectRoleEntityList = new ArrayList<>();
		ProjectRoleEntity projectRoleEntity = new ProjectRoleEntity();
		projectRoleEntity.setProjectId(44L);
		projectRoleEntity.setProjectRoleId(123L);
		projectRoleEntityList.add(projectRoleEntity);

		List<ProjectRolePermissionEntity> projectRolePermissionEntityList = new ArrayList<>();
		ProjectRolePermissionEntity projectRolePermissionEntity = new ProjectRolePermissionEntity();
		projectRolePermissionEntity.setProjectRoleId(123L);
		projectRolePermissionEntity.setPermissionGroupId(12L);
		projectRolePermissionEntityList.add(projectRolePermissionEntity);

		PermissionGroupEntity permissionGroupEntity = new PermissionGroupEntity();
		permissionGroupEntity.setPermissionGroupId(34L);
		permissionGroupEntity.setComponent("component");
		permissionGroupEntity.setCorrelationId("12345678");
		permissionGroupEntity.setCreatedBy("abc");
		permissionGroupEntity.setProjectRolePermissions(new ArrayList<>());
		permissionGroupEntity.setCreatedOn(new Date());
		permissionGroupEntity.setEffectiveEndDate(ZonedDateTime.now(ZoneOffset.UTC));
		permissionGroupEntity.setEffectiveStartDate(ZonedDateTime.now(ZoneOffset.UTC));
		List<PermissionGroupEntity> groupList = new ArrayList<>();
		groupList.add(permissionGroupEntity);

		Page<PermissionGroupEntity> permissionsGroup = new PageImpl<>(groupList);

		when(projectRoleRepository.findByProjectId(44L, LocalDate.parse("2025-03-03"))).thenReturn(projectRoleEntityList);
		when(projectRolePermissionRepository.findByProjectRoleId(projectRoleEntity.getProjectRoleId())).thenReturn(projectRolePermissionEntityList);
		when(permissionRepository.findByPermissionId(Mockito.any(), Mockito.any(Pageable.class))).thenReturn(permissionsGroup);

		PermissionResponse permissionResponse = permissionServices.getPermissions(44L, pageableMock);
		assertEquals(TenantManagerConstants.SUCCESS, permissionResponse.getStatus());
	}

	@Test
	void viewPermissionsTest() {

		PermissionRoleResponse permissionRole = new PermissionRoleResponse();
		permissionRole.setPermissionGroupName("Perm");

		when(permissionRepository.getPermissionDesc("Perm", 12L)).thenReturn("Desc");
		when(projectRolePermissionRepository.getProjectRoleId(12L)).thenReturn(12L);

		PermissionRoleResponse permissionRoleResponse = permissionServices.viewPermissions(permissionRole, 12L);
		assertEquals(TenantManagerConstants.SUCCESS, permissionRoleResponse.getStatus());
	}

	@Test
	void savePermissionsTest() {

		List<PermissionGroupEntity> permissionGroupList = new ArrayList<>();
		PermissionGroupEntity permissionGroupEntity = new PermissionGroupEntity();
		permissionGroupEntity.setPermissionGroupName("Perm");
		permissionGroupList.add(permissionGroupEntity);

		PermissionGroupVO permissionGroupVO = new PermissionGroupVO();
		permissionGroupVO.setPermissionGroupName("Perm");
		permissionGroupVO.setProjectRoleId(123L);
		permissionGroupVO.setProjectId(44L);

		when(permissionRepository.getPermissionGroup(permissionGroupVO.getProjectRoleId())).thenReturn(
				permissionGroupList);
		PermissionRoleResponse permissionRoleResponse = permissionServices.savePermissions(permissionGroupVO);
		assertEquals("fail", permissionRoleResponse.getStatus());

		permissionGroupVO.setPermissionGroupId(23L);
		when(permissionRepository.getPermissionGroupName(Mockito.any(), Mockito.any())).thenReturn("Perm");
		ProjectRoleEntity projectRoleEntity = new ProjectRoleEntity();
		projectRoleEntity.setProjectId(44L);
		projectRoleEntity.setProjectRoleId(123L);

		when(permissionRepository.getPermissionGroupName(Mockito.any(), Mockito.any())).thenReturn("Perm1");
		PermissionRoleResponse permissionRoleResponse2 = permissionServices.savePermissions(permissionGroupVO);
		assertEquals("fail", permissionRoleResponse2.getStatus());

	}

	@Test
	void savePermissionElseTest() {

		List<PermissionGroupEntity> permissionGroupList = new ArrayList<>();
		PermissionGroupEntity permissionGroupEntity = new PermissionGroupEntity();
		permissionGroupEntity.setPermissionGroupName("Perm");
		permissionGroupList.add(permissionGroupEntity);

		PermissionGroupVO permissionGroupVO = new PermissionGroupVO();
		permissionGroupVO.setPermissionGroupName("Perm");
		permissionGroupVO.setProjectRoleId(123L);
		permissionGroupVO.setProjectId(44L);

		when(permissionRepository.getPermissionGroup(permissionGroupVO.getProjectRoleId())).thenReturn(
				permissionGroupList);
		PermissionRoleResponse permissionRoleResponse = permissionServices.savePermissions(permissionGroupVO);
		assertEquals("fail", permissionRoleResponse.getStatus());

		permissionGroupVO.setPermissionGroupId(23L);
		when(permissionRepository.getPermissionGroupName(permissionGroupVO.getProjectRoleId(),
				permissionGroupVO.getPermissionGroupId())).thenReturn("Perm");
		ProjectRoleEntity projectRoleEntity = new ProjectRoleEntity();
		projectRoleEntity.setProjectId(null);
		projectRoleEntity.setProjectRoleId(null);

		when(permissionRepository.getPermissionGroupName(permissionGroupVO.getProjectRoleId(),
				permissionGroupVO.getPermissionGroupId())).thenReturn("Perm1");

		PermissionRoleResponse permissionRoleResponse2 = permissionServices.savePermissions(permissionGroupVO);

		assertEquals("fail", permissionRoleResponse2.getStatus());
	}

	@Test
	void getPermissionNameTest() {

		List<PermissionGroupEntity> permissionGroupEntityList = new ArrayList<>();
		PermissionGroupEntity permissionGroupEntity = new PermissionGroupEntity();
		permissionGroupEntity.setPermissionGroupName("Perm");
		permissionGroupEntityList.add(permissionGroupEntity);

		when(permissionRepository.getPermissionGroup(44L, "Perm")).thenReturn(permissionGroupEntityList);

		PermissionRoleResponse permissionRoleResponse2 = permissionServices.getPermissionName(44L, "Perm");

		assertEquals(TenantManagerConstants.SUCCESS, permissionRoleResponse2.getStatus());
	}

	@Test
	void getPermissionDescriptionTest() {

		PermissionGroupVO permissionGroupVO = new PermissionGroupVO();
		permissionGroupVO.setPermissionGroupName("Perm");
		List<String> permDescription = new ArrayList<>();
		permDescription.add("Perm");

		when(permissionRepository.getPermissionDescByPermName(44L,
				permissionGroupVO.getPermissionGroupName())).thenReturn(permDescription);

		PermissionDescriptionResponse permissionDescriptionResponse = permissionServices.getPermissionDescription(44L,
				permissionGroupVO);

		assertEquals(TenantManagerConstants.SUCCESS, permissionDescriptionResponse.getStatus());
	}

	@Test
	void updatePermissionPageTest() {

		PermissionConfigurationRequest permissionConfigurationRequest = new PermissionConfigurationRequest();
		permissionConfigurationRequest.setTransactionType("page");
		permissionConfigurationRequest.setRoleId(123L);
		List<PageNewVO> pages = new ArrayList<>();
		PageNewVO pageVo = new PageNewVO();
		pageVo.setKey("Contact");

		List<UiPermissionsVO> permissions = new ArrayList<>();
		UiPermissionsVO uiPermissionsVO = new UiPermissionsVO();
		uiPermissionsVO.setApplyMask(true);
		permissions.add(uiPermissionsVO);
		pageVo.setPermissions(permissions);

		List<SectionNewVO> sections = new ArrayList<>();
		SectionNewVO section = new SectionNewVO();
		section.setKey("section");
		section.setPermissions(permissions);

		List<FieldNewVO> fields = new ArrayList<>();
		FieldNewVO field = new FieldNewVO();
		field.setKey("field");
		field.setPermissions(permissions);
		fields.add(field);
		section.setFields(fields);

		List<GridVO> grids = new ArrayList<>();
		GridVO grid = new GridVO();
		grid.setKey("grid");
		grid.setPermissions(permissions);
		grids.add(grid);
		section.setGrids(grids);

		sections.add(section);
		pageVo.setSections(sections);
		pageVo.setPageId(1L);
		pages.add(pageVo);
		permissionConfigurationRequest.setPagePayload(pages);

		List<UiPermissionsEntity> uiPermissions = new ArrayList<>();
		UiPermissionsEntity uiPermissionEnt = new UiPermissionsEntity();

		uiPermissionEnt.setApplyMask(true);
		uiPermissionEnt.setCreatedBy("abc");
		uiPermissionEnt.setEffectiveEndDate(ZonedDateTime.now(ZoneOffset.UTC));
		uiPermissionEnt.setEffectiveStartDate(ZonedDateTime.now(ZoneOffset.UTC));
		uiPermissionEnt.setNoPermission(true);
		uiPermissionEnt.setObjectId(1L);
		uiPermissionEnt.setObjectType("type");
		uiPermissionEnt.setPermissionGroupId(13L);
		uiPermissionEnt.setRead(true);
		uiPermissionEnt.setUiPermissionId(13L);
		uiPermissionEnt.setUpdatedBy("abc");
		uiPermissionEnt.setUpdatedOn(new Date());
		uiPermissions.add(uiPermissionEnt);
		pageVo.setPermissions(permissions);

		List<SectionEntity> sectionSet = new ArrayList<>();
		SectionEntity sectionEnt = new SectionEntity();
		sectionEnt.setCorrelationId("123456");
		sectionEnt.setCreatedBy("abc");
		sectionEnt.setCreatedOn(new Date());
		sectionEnt.setIcon("icon");
		sectionEnt.setKey("key");
		sectionEnt.setName("name");
		sectionEnt.setSectionId(1L);
		sectionEnt.setFields(new ArrayList<>());
		sectionEnt.setGrids(new ArrayList<>());
		sectionEnt.setPermissions(uiPermissions);

		sectionSet.add(sectionEnt);

		when(projectRolePermissionRepository.getPermissionIdByProjectRoleId(
				permissionConfigurationRequest.getRoleId())).thenReturn(13L);
		when(sectionRepository.getSectionsByPage(pageVo.getPageId())).thenReturn(sectionSet);

		ProjectSaveResponse response = permissionServices.updatePermission(permissionConfigurationRequest);

		assertEquals(TenantManagerConstants.SUCCESS, response.getStatus());
	}

	@Test
	void updatePermissionPageSaveChildrenTest() {

		PermissionConfigurationRequest permissionConfigurationRequest = new PermissionConfigurationRequest();
		permissionConfigurationRequest.setTransactionType("page");
		permissionConfigurationRequest.setRoleId(123L);
		List<PageNewVO> pages = new ArrayList<>();
		PageNewVO pageVo = new PageNewVO();
		pageVo.setKey("Contact");

		List<UiPermissionsVO> permissions = new ArrayList<>();
		UiPermissionsVO uiPermissionsVO = new UiPermissionsVO();
		uiPermissionsVO.setApplyMask(true);
		permissions.add(uiPermissionsVO);
		pageVo.setPermissions(permissions);

		List<SectionNewVO> sections = new ArrayList<>();
		SectionNewVO section = new SectionNewVO();
		section.setKey("section");
		section.setPermissions(permissions);

		List<FieldNewVO> fields = new ArrayList<>();
		FieldNewVO field = new FieldNewVO();
		field.setKey("field");
		field.setPermissions(permissions);
		fields.add(field);
		section.setFields(fields);

		List<GridVO> grids = new ArrayList<>();
		GridVO grid = new GridVO();
		grid.setKey("grid");
		grid.setPermissions(permissions);
		grids.add(grid);
		section.setGrids(grids);

		sections.add(section);
		pageVo.setSections(sections);
		pageVo.setPageId(1L);
		pages.add(pageVo);
		permissionConfigurationRequest.setPagePayload(pages);

		List<UiPermissionsEntity> uiPermissions = new ArrayList<>();
		UiPermissionsEntity uiPermissionEnt = new UiPermissionsEntity();
		uiPermissionEnt.setApplyMask(true);
		uiPermissionEnt.setCreatedBy("abc");
		uiPermissionEnt.setEffectiveEndDate(ZonedDateTime.now(ZoneOffset.UTC));
		uiPermissionEnt.setEffectiveStartDate(ZonedDateTime.now(ZoneOffset.UTC));
		uiPermissionEnt.setNoPermission(true);
		uiPermissionEnt.setObjectId(1L);
		uiPermissionEnt.setObjectType("type");
		uiPermissionEnt.setPermissionGroupId(1L);
		uiPermissionEnt.setRead(true);
		uiPermissionEnt.setUiPermissionId(13L);
		uiPermissionEnt.setUpdatedBy("abc");
		uiPermissionEnt.setUpdatedOn(new Date());
		uiPermissions.add(uiPermissionEnt);
		pageVo.setPermissions(permissions);

		FieldEntity fieldEntity = new FieldEntity();
		List<FieldEntity> setFieldEntity = new ArrayList<>();

		GridEntity gridEntity = new GridEntity();
		List<GridEntity> setGridEntity = new ArrayList<>();

		gridEntity.setCreatedBy("abc");
		gridEntity.setCreatedOn(new Date());
		gridEntity.setGridId(1L);
		gridEntity.setKey("key");
		gridEntity.setName("name");
		gridEntity.setSectionId(1L);
		gridEntity.setUpdatedBy("abc");
		gridEntity.setUpdatedOn(new Date());
		setGridEntity.add(gridEntity);

		fieldEntity.setCorrelationId("12345");
		fieldEntity.setCreatedBy("abc");
		fieldEntity.setCreatedOn(new Date());
		fieldEntity.setFieldId(1L);
		fieldEntity.setPermissions(uiPermissions);
		setFieldEntity.add(fieldEntity);

		List<SectionEntity> sectionSet = new ArrayList<>();
		SectionEntity sectionEnt = new SectionEntity();
		sectionEnt.setCorrelationId("123456");
		sectionEnt.setGrids(setGridEntity);
		sectionEnt.setCreatedBy("abc");
		sectionEnt.setCreatedOn(new Date());
		sectionEnt.setIcon("icon");
		sectionEnt.setKey("key");
		sectionEnt.setName("name");
		sectionEnt.setSectionId(1L);
		sectionEnt.setFields(setFieldEntity);
		sectionEnt.setPermissions(uiPermissions);

		sectionSet.add(sectionEnt);

		when(projectRolePermissionRepository.getPermissionIdByProjectRoleId(
				permissionConfigurationRequest.getRoleId())).thenReturn(13L);
		when(sectionRepository.getSectionsByPage(pageVo.getPageId())).thenReturn(sectionSet);

		ProjectSaveResponse response = permissionServices.updatePermission(permissionConfigurationRequest);

		assertEquals(TenantManagerConstants.SUCCESS, response.getStatus());
	}

	@Test
	void updatePermissionSectionTest() {

		PermissionConfigurationRequest permissionConfigurationRequest = new PermissionConfigurationRequest();
		permissionConfigurationRequest.setTransactionType("section");
		permissionConfigurationRequest.setRoleId(123L);

		List<UiPermissionsVO> permissions = new ArrayList<>();
		UiPermissionsVO uiPermissionsVO = new UiPermissionsVO();
		uiPermissionsVO.setApplyMask(true);
		permissions.add(uiPermissionsVO);

		List<SectionNewVO> sections = new ArrayList<>();
		SectionNewVO section = new SectionNewVO();
		section.setKey("section");
		section.setSectionId(12L);
		section.setPermissions(permissions);

		List<FieldNewVO> fields = new ArrayList<>();
		FieldNewVO field = new FieldNewVO();
		field.setKey("field");
		field.setFieldId(12L);
		field.setSectionId(12L);
		field.setPermissions(permissions);
		fields.add(field);
		section.setFields(fields);

		List<GridVO> grids = new ArrayList<>();
		GridVO grid = new GridVO();
		grid.setKey("grid");
		grid.setGridId(12L);
		grid.setSectionId(12L);
		grid.setPermissions(permissions);
		grids.add(grid);
		section.setGrids(grids);
		sections.add(section);
		permissionConfigurationRequest.setSectionPayload(sections);

		SectionEntity sectionEntity = getSectionEntity();

		when(projectRolePermissionRepository.getPermissionIdByProjectRoleId(
				permissionConfigurationRequest.getRoleId())).thenReturn(123L);
		when(sectionRepository.findById(section.getSectionId())).thenReturn(Optional.of(sectionEntity));

		ProjectSaveResponse response = permissionServices.updatePermission(permissionConfigurationRequest);

		assertEquals(TenantManagerConstants.SUCCESS, response.getStatus());
	}

	private static SectionEntity getSectionEntity() {

		List<UiPermissionsEntity> permissionEntitySet = new ArrayList<>();
		UiPermissionsEntity uiPermissionsEntity = new UiPermissionsEntity();
		uiPermissionsEntity.setApplyMask(true);
		permissionEntitySet.add(uiPermissionsEntity);

		List<FieldEntity> fieldEntityList = new ArrayList<>();
		FieldEntity fieldEntity = new FieldEntity();
		fieldEntity.setKey("field");
		fieldEntity.setFieldId(12L);
		fieldEntity.setSectionId(12L);
		fieldEntity.setPermissions(permissionEntitySet);
		fieldEntityList.add(fieldEntity);

		List<GridEntity> gridSet = new ArrayList<>();
		GridEntity gridEntity = new GridEntity();
		gridEntity.setKey("grid");
		gridEntity.setGridId(12L);
		gridEntity.setSectionId(12L);
		gridEntity.setPermissions(permissionEntitySet);
		gridSet.add(gridEntity);

		SectionEntity sectionEntity = new SectionEntity();
		sectionEntity.setKey("section");
		sectionEntity.setSectionId(12L);
		sectionEntity.setFields(fieldEntityList);
		sectionEntity.setGrids(gridSet);
		sectionEntity.setPermissions(permissionEntitySet);
		return sectionEntity;
	}

	@Test
	void updatePermissionGridTest() {

		PermissionConfigurationRequest permissionConfigurationRequest = new PermissionConfigurationRequest();
		permissionConfigurationRequest.setTransactionType("grid");
		permissionConfigurationRequest.setRoleId(123L);

		List<UiPermissionsVO> permissions = new ArrayList<>();
		UiPermissionsVO uiPermissionsVO = new UiPermissionsVO();
		uiPermissionsVO.setApplyMask(true);
		permissions.add(uiPermissionsVO);

		List<GridVO> grids = new ArrayList<>();
		GridVO grid = new GridVO();
		grid.setKey("grid");
		grid.setPermissions(permissions);
		grids.add(grid);

		permissionConfigurationRequest.setGridPayload(grids);
		when(projectRolePermissionRepository.getPermissionIdByProjectRoleId(
				permissionConfigurationRequest.getRoleId())).thenReturn(13L);

		ProjectSaveResponse response = permissionServices.updatePermission(permissionConfigurationRequest);

		assertEquals(TenantManagerConstants.SUCCESS, response.getStatus());
	}

	@Test
	void updatePermissionFieldTest() {

		PermissionConfigurationRequest permissionConfigurationRequest = new PermissionConfigurationRequest();
		permissionConfigurationRequest.setTransactionType("field");
		permissionConfigurationRequest.setRoleId(123L);

		List<UiPermissionsVO> permissions = new ArrayList<>();
		UiPermissionsVO uiPermissionsVO = new UiPermissionsVO();
		uiPermissionsVO.setApplyMask(true);
		permissions.add(uiPermissionsVO);

		List<FieldNewVO> fields = new ArrayList<>();
		FieldNewVO field = new FieldNewVO();
		field.setKey("field");
		field.setPermissions(permissions);
		fields.add(field);

		permissionConfigurationRequest.setFieldPayload(fields);
		when(projectRolePermissionRepository.getPermissionIdByProjectRoleId(
				permissionConfigurationRequest.getRoleId())).thenReturn(13L);

		ProjectSaveResponse response = permissionServices.updatePermission(permissionConfigurationRequest);

		assertEquals(TenantManagerConstants.SUCCESS, response.getStatus());
	}

}
