package com.mars.tenantmanager.services;

import com.mars.tenantmanager.contract.FieldNewVO;
import com.mars.tenantmanager.contract.GridColumnVO;
import com.mars.tenantmanager.contract.GridVO;
import com.mars.tenantmanager.contract.PageNewVO;
import com.mars.tenantmanager.contract.PermissionConfigurationRequest;
import com.mars.tenantmanager.contract.ProjectSaveResponse;
import com.mars.tenantmanager.contract.SectionNewVO;
import com.mars.tenantmanager.contract.UiPermissionsVO;
import com.mars.tenantmanager.model.v2.FieldEntityV2;
import com.mars.tenantmanager.model.v2.GridColumnEntityV2;
import com.mars.tenantmanager.model.v2.GridEntityV2;
import com.mars.tenantmanager.model.v2.SectionEntityV2;
import com.mars.tenantmanager.model.v2.UiPermissionsEntityV2;
import com.mars.tenantmanager.repository.v2.FieldRepositoryV2;
import com.mars.tenantmanager.repository.v2.GridColumnRepositoryV2;
import com.mars.tenantmanager.repository.v2.GridRepositoryV2;
import com.mars.tenantmanager.repository.v2.ProjectRolePermissionRepositoryV2;
import com.mars.tenantmanager.repository.v2.ProjectRoleRepositoryV2;
import com.mars.tenantmanager.repository.v2.SectionRepositoryV2;
import com.mars.tenantmanager.repository.v2.UiPermissionRepositoryV2;
import com.mars.tenantmanager.util.TenantManagerConstants;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.context.ActiveProfiles;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith({ MockitoExtension.class })
@ActiveProfiles("test")
class UpdatePermissionsServiceImplTest {

	@InjectMocks
	UpdatePermissionsServiceImpl updatePermissionsService;

	@Mock
	private ProjectRolePermissionRepositoryV2 projectRolePermissionRepositoryV2;

	@Mock
	private ProjectRoleRepositoryV2 projectRoleRepositoryV2;

	@Mock
	private UiPermissionRepositoryV2 uiPermissionRepositoryV2;

	@Mock
	private SectionRepositoryV2 sectionRepositoryV2;

	@Mock
	private FieldRepositoryV2 fieldRepositoryV2;

	@Mock
	private GridRepositoryV2 gridRepositoryV2;

	@Mock
	@SuppressWarnings("unused")
	private GridColumnRepositoryV2 gridColumnRepository;

	@Mock
	@SuppressWarnings("unused")
	private ProjectConfigPermissionService permissionService;

	@Test
	void updatePermissionPageTest() {

		PermissionConfigurationRequest permissionConfigurationRequest = new PermissionConfigurationRequest();
		permissionConfigurationRequest.setRoleId(590L);
		permissionConfigurationRequest.setProjectId(1L);
		List<PageNewVO> pages = new ArrayList<>();
		PageNewVO pageNewVO = getPageNewVO();
		pages.add(pageNewVO);
		permissionConfigurationRequest.setPagePayload(pages);

		List<UiPermissionsEntityV2> permissionsEntityV2List = new ArrayList<>();
		UiPermissionsEntityV2 uiPermissionsEntityV2 = new UiPermissionsEntityV2();
		uiPermissionsEntityV2.setNoPermission(true);
		uiPermissionsEntityV2.setPermissionGroupId(1L);
		uiPermissionsEntityV2.setObjectId(1L);
		uiPermissionsEntityV2.setObjectType("type");
		permissionsEntityV2List.add(uiPermissionsEntityV2);
		List<Long> roleIds = new ArrayList<>();
		Long lng = 1L;
		Long a = 2L;
		roleIds.add(lng);
		roleIds.add(a);
		when(projectRoleRepositoryV2.getProjectRoleIds(1L)).thenReturn(roleIds);
		when(uiPermissionRepositoryV2.findByPermissionGroupId(Mockito.anyLong())).thenReturn(permissionsEntityV2List);

		List<SectionEntityV2> sections = new ArrayList<>();
		SectionEntityV2 sectionEntityV2 = new SectionEntityV2();
		sectionEntityV2.setSectionId(1L);
		sectionEntityV2.setPageId(1L);
		sections.add(sectionEntityV2);
		when(sectionRepositoryV2.findSectionsByPageId(pageNewVO.getPageId())).thenReturn(sections);

		List<FieldEntityV2> fields = new ArrayList<>();
		FieldEntityV2 fieldEntityV2 = new FieldEntityV2();
		fieldEntityV2.setFieldId(1L);
		fields.add(fieldEntityV2);
		List<GridEntityV2> grids = new ArrayList<>();
		GridEntityV2 gridEntityV2 = new GridEntityV2();
		gridEntityV2.setGridId(1L);
		grids.add(gridEntityV2);
		when(fieldRepositoryV2.findBySectionId(Mockito.anyLong())).thenReturn(fields);
		when(gridRepositoryV2.findBySectionId(Mockito.anyLong())).thenReturn(grids);

		permissionConfigurationRequest.setTransactionType(TenantManagerConstants.TRANSACTION_TYPE_PAGE);

		when(projectRolePermissionRepositoryV2.getPermissionIdByProjectRoleId(Mockito.anyLong())).thenReturn(1L);

		ProjectSaveResponse projectSaveResponse = new ProjectSaveResponse();
		projectSaveResponse = updatePermissionsService.updatePermissions(permissionConfigurationRequest,
				projectSaveResponse);

		assertEquals(TenantManagerConstants.SUCCESS, projectSaveResponse.getStatus());
	}

	private static PageNewVO getPageNewVO() {

		PageNewVO pageNewVO = new PageNewVO();
		pageNewVO.setPageId(1L);

		List<UiPermissionsVO> permissions = new ArrayList<>();
		UiPermissionsVO uiPermissionsVO = new UiPermissionsVO();
		uiPermissionsVO.setNoPermission(false);
		uiPermissionsVO.setRead(false);
		uiPermissionsVO.setWrite(true);
		uiPermissionsVO.setObjectId(1L);
		uiPermissionsVO.setObjectType(TenantManagerConstants.TRANSACTION_TYPE_PAGE);
		uiPermissionsVO.setApplyMask(true);
		uiPermissionsVO.setApplyToAllRoles(true);
		permissions.add(uiPermissionsVO);
		pageNewVO.setPermissions(permissions);
		return pageNewVO;
	}

	@Test
	void updatePermissionSectionTest() {

		PermissionConfigurationRequest permissionConfigurationRequest = getPermissionConfigurationRequest();

		List<Long> roleIds = new ArrayList<>();
		Long lng = 1L;
		Long a = 2L;
		roleIds.add(lng);
		roleIds.add(a);
		when(projectRoleRepositoryV2.getProjectRoleIds(1L)).thenReturn(roleIds);
		when(projectRolePermissionRepositoryV2.getPermissionIdByProjectRoleId(Mockito.anyLong())).thenReturn(195L);
		List<GridEntityV2> gridEntityV2s = new ArrayList<>();
		GridEntityV2 gridEntityV2 = new GridEntityV2();
		gridEntityV2.setGridId(1L);
		gridEntityV2.setSectionId(1L);
		gridEntityV2.setKey("grid");
		gridEntityV2s.add(gridEntityV2);

		when(gridRepositoryV2.findBySectionId(Mockito.anyLong())).thenReturn(gridEntityV2s);

		List<FieldEntityV2> fieldEntityV2s = new ArrayList<>();
		FieldEntityV2 fieldEntityV2 = new FieldEntityV2();
		fieldEntityV2.setFieldId(1L);
		fieldEntityV2.setSectionId(1L);
		fieldEntityV2.setKey("section");
		fieldEntityV2s.add(fieldEntityV2);

		when(fieldRepositoryV2.findBySectionId(Mockito.anyLong())).thenReturn(fieldEntityV2s);

		UiPermissionsEntityV2 uiPermissionsEntity = new UiPermissionsEntityV2();
		uiPermissionsEntity.setApplyMask(true);
		uiPermissionsEntity.setUiPermissionId(1L);

		UiPermissionsEntityV2 uiPermissionsEntity1 = new UiPermissionsEntityV2();
		uiPermissionsEntity1.setApplyMask(true);
		uiPermissionsEntity1.setUiPermissionId(1L);

		ProjectSaveResponse projectSaveResponse = new ProjectSaveResponse();
		projectSaveResponse = updatePermissionsService.updatePermissions(permissionConfigurationRequest,
				projectSaveResponse);

		assertEquals(TenantManagerConstants.SUCCESS, projectSaveResponse.getStatus());
	}

	private static PermissionConfigurationRequest getPermissionConfigurationRequest() {

		PermissionConfigurationRequest permissionConfigurationRequest = new PermissionConfigurationRequest();
		permissionConfigurationRequest.setTransactionType(TenantManagerConstants.TRANSACTION_TYPE_SECTION);
		permissionConfigurationRequest.setProjectId(1L);
		List<SectionNewVO> sections = new ArrayList<>();
		SectionNewVO sectionNewVO = new SectionNewVO();
		sectionNewVO.setSectionId(1L);
		List<UiPermissionsVO> permissions = new ArrayList<>();
		UiPermissionsVO uiPermissionsVO = new UiPermissionsVO();
		uiPermissionsVO.setNoPermission(false);
		uiPermissionsVO.setRead(true);
		uiPermissionsVO.setWrite(false);
		uiPermissionsVO.setApplyMask(true);
		uiPermissionsVO.setApplyToAllRoles(true);
		permissions.add(uiPermissionsVO);
		sections.add(sectionNewVO);
		sectionNewVO.setPermissions(permissions);
		permissionConfigurationRequest.setSectionPayload(sections);
		return permissionConfigurationRequest;
	}

	@Test
	void updateFieldUiPermissionTest() {

		PermissionConfigurationRequest permissionConfigurationRequest = getConfigurationRequest();

		List<Long> roleIds = new ArrayList<>();
		Long lng = 1L;
		Long a = 2L;
		roleIds.add(lng);
		roleIds.add(a);

		when(projectRoleRepositoryV2.getProjectRoleIds(1L)).thenReturn(roleIds);
		when(projectRolePermissionRepositoryV2.getPermissionIdByProjectRoleId(Mockito.anyLong())).thenReturn(195L);

		ProjectSaveResponse projectSaveResponse = new ProjectSaveResponse();
		projectSaveResponse = updatePermissionsService.updatePermissions(permissionConfigurationRequest,
				projectSaveResponse);

		assertEquals(TenantManagerConstants.SUCCESS, projectSaveResponse.getStatus());
	}

	private static PermissionConfigurationRequest getConfigurationRequest() {

		PermissionConfigurationRequest permissionConfigurationRequest = new PermissionConfigurationRequest();
		List<FieldNewVO> fields = new ArrayList<>();
		FieldNewVO fieldNewVO = new FieldNewVO();
		fieldNewVO.setFieldId(1L);
		fieldNewVO.setSectionId(1L);
		fields.add(fieldNewVO);
		List<UiPermissionsVO> permissions = new ArrayList<>();
		UiPermissionsVO uiPermissionsVO = new UiPermissionsVO();
		uiPermissionsVO.setNoPermission(false);
		uiPermissionsVO.setApplyMask(false);
		uiPermissionsVO.setWrite(false);
		uiPermissionsVO.setRead(true);
		uiPermissionsVO.setApplyToAllRoles(true);
		permissions.add(uiPermissionsVO);
		fieldNewVO.setPermissions(permissions);
		permissionConfigurationRequest.setProjectId(1L);
		permissionConfigurationRequest.setFieldPayload(fields);
		permissionConfigurationRequest.setTransactionType(TenantManagerConstants.TRANSACTION_TYPE_FIELD);
		return permissionConfigurationRequest;
	}

	@Test
	void updateUIGridPermission() {

		PermissionConfigurationRequest permissionConfigurationRequest = getRequest();

		List<Long> roleIds = new ArrayList<>();
		Long lng = 1L;
		Long a = 2L;
		roleIds.add(lng);
		roleIds.add(a);
		when(projectRoleRepositoryV2.getProjectRoleIds(1L)).thenReturn(roleIds);

		when(projectRolePermissionRepositoryV2.getPermissionIdByProjectRoleId(Mockito.anyLong())).thenReturn(195L);

		List<GridColumnEntityV2> gridColumnEntityV2s = new ArrayList<>();
		GridColumnEntityV2 gridColumnEntityV2 = new GridColumnEntityV2();
		gridColumnEntityV2.setGridId(1L);
		gridColumnEntityV2.setGridId(1L);
		gridColumnEntityV2.setUniqueKey("gridColumn");
		gridColumnEntityV2s.add(gridColumnEntityV2);

		when(gridColumnRepository.findByGridId(Mockito.anyLong())).thenReturn(gridColumnEntityV2s);

		UiPermissionsEntityV2 uiPermissionsEntity = new UiPermissionsEntityV2();
		uiPermissionsEntity.setApplyMask(true);
		uiPermissionsEntity.setUiPermissionId(1L);

		ProjectSaveResponse projectSaveResponse = new ProjectSaveResponse();
		projectSaveResponse = updatePermissionsService.updatePermissions(permissionConfigurationRequest,
				projectSaveResponse);

		assertEquals(TenantManagerConstants.SUCCESS, projectSaveResponse.getStatus());
	}

	private static PermissionConfigurationRequest getRequest() {

		PermissionConfigurationRequest permissionConfigurationRequest = new PermissionConfigurationRequest();
		permissionConfigurationRequest.setRoleId(590L);
		permissionConfigurationRequest.setProjectId(1L);
		permissionConfigurationRequest.setTransactionType(TenantManagerConstants.TRANSACTION_TYPE_GRID);
		List<GridVO> grids = new ArrayList<>();
		GridVO gridVO = new GridVO();
		gridVO.setGridId(1L);
		List<UiPermissionsVO> permissions = new ArrayList<>();
		UiPermissionsVO uiPermissionsVO = new UiPermissionsVO();
		uiPermissionsVO.setApplyMask(true);
		uiPermissionsVO.setRead(true);
		uiPermissionsVO.setWrite(false);
		uiPermissionsVO.setNoPermission(false);
		uiPermissionsVO.setApplyToAllRoles(true);
		permissions.add(uiPermissionsVO);
		gridVO.setPermissions(permissions);
		grids.add(gridVO);
		permissionConfigurationRequest.setGridPayload(grids);
		return permissionConfigurationRequest;
	}

	@Test
	void updateUIGridColumnPermission() {

		PermissionConfigurationRequest permissionConfigurationRequest = new PermissionConfigurationRequest();
		permissionConfigurationRequest.setRoleId(590L);
		permissionConfigurationRequest.setTransactionType(TenantManagerConstants.TRANSACTION_TYPE_COLUMN);
		permissionConfigurationRequest.setProjectId(1L);
		List<GridColumnVO> gridColumnVOS = getGridColumnVOS();
		permissionConfigurationRequest.setGridColumnPayload(gridColumnVOS);

		List<Long> roleIds = new ArrayList<>();
		Long lng = 1L;
		Long a = 2L;
		roleIds.add(lng);
		roleIds.add(a);

		when(projectRoleRepositoryV2.getProjectRoleIds(1L)).thenReturn(roleIds);
		when(projectRolePermissionRepositoryV2.getPermissionIdByProjectRoleId(Mockito.anyLong())).thenReturn(195L);

		ProjectSaveResponse projectSaveResponse = new ProjectSaveResponse();
		projectSaveResponse = updatePermissionsService.updatePermissions(permissionConfigurationRequest,
				projectSaveResponse);

		assertEquals(TenantManagerConstants.SUCCESS, projectSaveResponse.getStatus());
	}

	private static List<GridColumnVO> getGridColumnVOS() {

		List<GridColumnVO> gridColumnVOS = new ArrayList<>();
		GridColumnVO gridColumnVO = new GridColumnVO();
		gridColumnVO.setGridColumnId(1L);
		gridColumnVO.setGridId(1L);

		List<UiPermissionsVO> permissions = new ArrayList<>();
		UiPermissionsVO uiPermissionsVO = new UiPermissionsVO();
		uiPermissionsVO.setNoPermission(false);
		uiPermissionsVO.setApplyMask(false);
		uiPermissionsVO.setWrite(false);
		uiPermissionsVO.setRead(true);
		uiPermissionsVO.setApplyToAllRoles(true);
		permissions.add(uiPermissionsVO);
		gridColumnVO.setPermissions(permissions);
		gridColumnVOS.add(gridColumnVO);
		return gridColumnVOS;
	}

	@Test
	void updatePermissionsException() {

		ProjectSaveResponse projectSaveResponse = new ProjectSaveResponse();
		projectSaveResponse.setStatus(TenantManagerConstants.FAIL);

		ProjectSaveResponse result = updatePermissionsService.updatePermissions(null, projectSaveResponse);

		assertEquals(TenantManagerConstants.FAIL, result.getStatus());
	}

	@Test
	void updatePermissionsEDefault() {

		PermissionConfigurationRequest permissionConfigurationRequest = new PermissionConfigurationRequest();
		permissionConfigurationRequest.setRoleId(590L);
		permissionConfigurationRequest.setTransactionType("abc");
		permissionConfigurationRequest.setProjectId(1L);

		UiPermissionsVO uiPermissionsVO = new UiPermissionsVO();
		uiPermissionsVO.setNoPermission(false);
		uiPermissionsVO.setApplyMask(false);
		uiPermissionsVO.setWrite(false);
		uiPermissionsVO.setRead(true);
		uiPermissionsVO.setApplyToAllRoles(true);

		when(projectRolePermissionRepositoryV2.getPermissionIdByProjectRoleId(Mockito.anyLong())).thenReturn(1L);

		ProjectSaveResponse projectSaveResponse = new ProjectSaveResponse();
		projectSaveResponse = updatePermissionsService.updatePermissions(permissionConfigurationRequest,
				projectSaveResponse);

		assertEquals(TenantManagerConstants.FAIL, projectSaveResponse.getStatus());
	}

}
