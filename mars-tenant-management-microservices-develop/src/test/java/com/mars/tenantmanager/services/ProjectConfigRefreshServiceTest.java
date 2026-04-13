package com.mars.tenantmanager.services;

import com.mars.tenantmanager.contract.CRMConfiguration;
import com.mars.tenantmanager.contract.FieldNewVO;
import com.mars.tenantmanager.contract.GridColumnVO;
import com.mars.tenantmanager.contract.GridVO;
import com.mars.tenantmanager.contract.PageNewVO;
import com.mars.tenantmanager.contract.RefreshResponse;
import com.mars.tenantmanager.contract.SectionNewVO;
import com.mars.tenantmanager.model.v2.DateFieldEntityV2;
import com.mars.tenantmanager.model.v2.DisplayLabelEntityV2;
import com.mars.tenantmanager.model.v2.FieldEntityV2;
import com.mars.tenantmanager.model.v2.GridColumnEntityV2;
import com.mars.tenantmanager.model.v2.GridColumnPropertiesEntityV2;
import com.mars.tenantmanager.model.v2.GridEntityV2;
import com.mars.tenantmanager.model.v2.PageEntityV2;
import com.mars.tenantmanager.model.v2.ProjectRoleEntityV2;
import com.mars.tenantmanager.model.v2.SectionEntityV2;
import com.mars.tenantmanager.model.v2.UiPermissionsEntityV2;
import com.mars.tenantmanager.repository.v2.DateFieldRepositoryV2;
import com.mars.tenantmanager.repository.v2.DisplayLabelRepositoryV2;
import com.mars.tenantmanager.repository.v2.FieldRepositoryV2;
import com.mars.tenantmanager.repository.v2.GridColumnPropertiesRepositoryV2;
import com.mars.tenantmanager.repository.v2.GridColumnRepositoryV2;
import com.mars.tenantmanager.repository.v2.GridRepositoryV2;
import com.mars.tenantmanager.repository.v2.PageRepositoryV2;
import com.mars.tenantmanager.repository.v2.ProjectConfigRepository;
import com.mars.tenantmanager.repository.v2.ProjectRoleRepositoryV2;
import com.mars.tenantmanager.repository.v2.SectionRepositoryV2;
import com.mars.tenantmanager.repository.v2.UiPermissionRepositoryV2;
import com.mars.tenantmanager.util.TMDozerMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.when;

@ExtendWith({ MockitoExtension.class })
class ProjectConfigRefreshServiceTest {

	@InjectMocks
	private ProjectConfigRefreshService projectConfigRefreshService;

	@Mock
	@SuppressWarnings("unused")
	private PageRepositoryV2 pageRepoV2;

	@Mock
	@SuppressWarnings("unused")
	private SectionRepositoryV2 sectionRepoV2;

	@Mock
	@SuppressWarnings("unused")
	private DisplayLabelRepositoryV2 displayLabelRepoV2;

	@Mock
	@SuppressWarnings("unused")
	private FieldRepositoryV2 fieldRepoV2;

	@Mock
	@SuppressWarnings("unused")
	private DateFieldRepositoryV2 dateFieldRepoV2;

	@Mock
	@SuppressWarnings("unused")
	private GridRepositoryV2 gridRepoV2;

	@Mock
	@SuppressWarnings("unused")
	private GridColumnRepositoryV2 gridColumnRepoV2;

	@Mock
	private GridColumnPropertiesRepositoryV2 gridColumnPropertiesRepositoryV2;

	@Mock
	private UiPermissionRepositoryV2 uiPermissionRepositoryV2;

	@Mock
	private ProjectRoleRepositoryV2 projectRoleRepositoryV2;

	@Mock
	@SuppressWarnings("unused")
	private ProjectConfigRepository projectConfigRepository;

	@Spy
	@SuppressWarnings("unused")
	private TMDozerMapper mapper;

	@BeforeEach
	void setUp() {

		ReflectionTestUtils.setField(projectConfigRefreshService, "mapper", new TMDozerMapper());
	}

	@Test
	void getConfigDetailsTest() {

		List<PageEntityV2> pages = new ArrayList<>();
		PageEntityV2 pageEntityV2 = new PageEntityV2();
		pageEntityV2.setPageId(1L);
		pages.add(pageEntityV2);
		when(pageRepoV2.findByProjectId(Mockito.anyLong())).thenReturn(pages);

		List<SectionEntityV2> sectionEntityV2s = new ArrayList<>();
		SectionEntityV2 sectionEntityV2 = new SectionEntityV2();
		sectionEntityV2.setSectionId(1L);
		sectionEntityV2s.add(sectionEntityV2);
		when(sectionRepoV2.findByPageId(Mockito.anyLong())).thenReturn(sectionEntityV2s);

		List<FieldEntityV2> fieldEntityV2s = new ArrayList<>();
		FieldEntityV2 fieldEntityV2 = new FieldEntityV2();
		fieldEntityV2.setFieldId(1L);
		fieldEntityV2s.add(fieldEntityV2);
		when(fieldRepoV2.findBySectionId(Mockito.anyLong())).thenReturn(fieldEntityV2s);

		DateFieldEntityV2 dateFieldEntity = new DateFieldEntityV2();
		dateFieldEntity.setFieldId(1L);
		Optional<DateFieldEntityV2> dateFieldEntityV2 = Optional.of(dateFieldEntity);
		when(dateFieldRepoV2.findByFieldId(Mockito.anyLong())).thenReturn(dateFieldEntityV2);

		List<GridEntityV2> gridEntityV2s = new ArrayList<>();
		GridEntityV2 gridEntityV2 = new GridEntityV2();
		gridEntityV2.setSectionId(1L);
		gridEntityV2s.add(gridEntityV2);
		when(gridRepoV2.findBySectionId(Mockito.anyLong())).thenReturn(gridEntityV2s);

		List<GridColumnEntityV2> gridColumnEntityV2s = new ArrayList<>();
		GridColumnEntityV2 gridColumnEntityV2 = new GridColumnEntityV2();
		gridColumnEntityV2.setGridId(1L);
		gridColumnEntityV2s.add(gridColumnEntityV2);
		when(gridColumnRepoV2.findByGridId(Mockito.anyLong())).thenReturn(gridColumnEntityV2s);

		List<GridColumnPropertiesEntityV2> gridColumnPropertiesEntityV2s = new ArrayList<>();
		GridColumnPropertiesEntityV2 gridColumnPropertiesEntityV2 = new GridColumnPropertiesEntityV2();
		gridColumnPropertiesEntityV2.setGridColumnId(1L);
		gridColumnPropertiesEntityV2.setGridColumnPropertyId(1L);
		gridColumnPropertiesEntityV2s.add(gridColumnPropertiesEntityV2);
		when(gridColumnPropertiesRepositoryV2.findByGridColumnId(Mockito.anyLong())).thenReturn(
				gridColumnPropertiesEntityV2s);

		List<DisplayLabelEntityV2> displayLabelEntityV2s = new ArrayList<>();
		DisplayLabelEntityV2 displayLabelEntityV2 = new DisplayLabelEntityV2();
		displayLabelEntityV2.setFieldId(1L);
		displayLabelEntityV2s.add(displayLabelEntityV2);
		when(displayLabelRepoV2.findByFieldId(Mockito.anyLong())).thenReturn(displayLabelEntityV2s);

		List<ProjectRoleEntityV2> projectRoleEntityV2s = new ArrayList<>();
		ProjectRoleEntityV2 projectRoleEntityV2 = new ProjectRoleEntityV2();
		projectRoleEntityV2.setProjectId(1L);
		projectRoleEntityV2.setProjectRoleId(1L);
		projectRoleEntityV2.setRoleName("Manager");
		projectRoleEntityV2s.add(projectRoleEntityV2);
		when(projectRoleRepositoryV2.findByProjectId(Mockito.anyLong())).thenReturn(projectRoleEntityV2s);

		List<UiPermissionsEntityV2> uiPermissionsEntityV2s = new ArrayList<>();
		UiPermissionsEntityV2 uiPermissionsEntityV2 = new UiPermissionsEntityV2();
		uiPermissionsEntityV2.setUiPermissionId(1L);
		uiPermissionsEntityV2s.add(uiPermissionsEntityV2);
		when(uiPermissionRepositoryV2.listPermissionsByProjectRoleId(Mockito.anyLong())).thenReturn(
				uiPermissionsEntityV2s);

		RefreshResponse response = projectConfigRefreshService.getConfigDetails(1L);

		assertNotNull(response);
	}

	@Test
	void getErrorStringTest() {

		String error1 = "error1";
		String error2 = "error2";
		String expectedString = "Failed roles - error1,error2";

		String actualString = projectConfigRefreshService.getErrorString(List.of(error1, error2));

		assertEquals(expectedString, actualString);
	}

	@Test
	void getSummaryTest() {

		CRMConfiguration crmConfiguration = new CRMConfiguration();
		PageNewVO page = new PageNewVO();
		SectionNewVO section = new SectionNewVO();
		GridVO grid = new GridVO();
		GridColumnVO gridColumn = new GridColumnVO();
		FieldNewVO fieldNewVO = new FieldNewVO();

		grid.setColumns(List.of(gridColumn));
		section.setGrids(List.of(grid));
		section.setFields(List.of(fieldNewVO));
		page.setSections(List.of(section));
		crmConfiguration.setPages(List.of(page));

		String expectedString = "pageCount = 1sectionCount = 1gridCount = 1fieldCount = 1labelCount = 0gridColumnCount = 1permissionsCount = 0propertyCount = 0dateConfigCount = 0\n";

		String actualString = projectConfigRefreshService.getSummary(crmConfiguration);

		assertEquals(expectedString, actualString);
	}

}
