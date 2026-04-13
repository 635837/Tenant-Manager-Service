package com.mars.tenantmanager.services;

import com.mars.tenantmanager.contract.ProjectSaveResponse;
import com.mars.tenantmanager.contract.UiPermissionsVO;
import com.mars.tenantmanager.contract.v2.UIFieldV2VO;
import com.mars.tenantmanager.contract.v2.UIGridColumnV2VO;
import com.mars.tenantmanager.contract.v2.UIGridV2VO;
import com.mars.tenantmanager.contract.v2.UIPageVO;
import com.mars.tenantmanager.contract.v2.UIPermissionConfigurationRequestV2;
import com.mars.tenantmanager.contract.v2.UITemplatesVO;
import com.mars.tenantmanager.model.v2.UIFieldEntityV2;
import com.mars.tenantmanager.model.v2.UIGridColumnEntityV2;
import com.mars.tenantmanager.model.v2.UIGridEntityV2;
import com.mars.tenantmanager.model.v2.UITemplatesEntityV2;
import com.mars.tenantmanager.model.v2.UiPermissionsEntityV2;
import com.mars.tenantmanager.repository.v2.ProjectRolePermissionRepositoryV2;
import com.mars.tenantmanager.repository.v2.ProjectRoleRepositoryV2;
import com.mars.tenantmanager.repository.v2.UIFieldsRepositoryV2;
import com.mars.tenantmanager.repository.v2.UIGridColumnRepositoryV2;
import com.mars.tenantmanager.repository.v2.UIGridsRepositoryV2;
import com.mars.tenantmanager.repository.v2.UITemplatesRepositoryV2;
import com.mars.tenantmanager.repository.v2.UiPermissionRepositoryV2;
import com.mars.tenantmanager.services.v2.UIPermissionServiceV2;
import com.mars.tenantmanager.util.TenantManagerConstants;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith({ MockitoExtension.class })
class UIPermissionV2ServiceTest {

	@InjectMocks
	private UIPermissionServiceV2 uiPermissionServiceV2;

	@Mock
	private UiPermissionRepositoryV2 uiPermissionRepositoryV2;

	@Mock
	private ProjectRolePermissionRepositoryV2 projectRolePermissionRepositoryV2;

	@Mock
	private UITemplatesRepositoryV2 uiTemplatesRepositoryV2;

	@Mock
	private UIFieldsRepositoryV2 uiFieldsRepositoryV2;

	@Mock
	private UIGridsRepositoryV2 uiGridsRepositoryV2;

	@Mock
	private UIGridColumnRepositoryV2 uiGridColumnRepositoryV2;

	@Mock
	private ProjectRoleRepositoryV2 projectRoleRepositoryV2;

	public List<UiPermissionsEntityV2> createPermissionEntity() {

		List<UiPermissionsEntityV2> uiPermissionsEntity = new ArrayList<>();
		uiPermissionsEntity.add(new UiPermissionsEntityV2());

		return uiPermissionsEntity;
	}

	@Test
	void updatePermissionV2Test() {

		UIPermissionConfigurationRequestV2 uIPermissionConfigurationRequest = new UIPermissionConfigurationRequestV2();
		uIPermissionConfigurationRequest.setRoleId(1L);
		uIPermissionConfigurationRequest.setProjectId(1L);
		List<UIPageVO> pages = new ArrayList<>();
		UIPageVO uIPageVO = getUiPageVO();
		pages.add(uIPageVO);
		uIPermissionConfigurationRequest.setPageV2Payload(pages);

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

		List<UITemplatesEntityV2> templates = new ArrayList<>();
		UITemplatesEntityV2 template = new UITemplatesEntityV2();
		template.setTemplateId(1L);
		template.setPageId(1L);
		templates.add(template);
		when(uiTemplatesRepositoryV2.findByPageId(uIPageVO.getPageId())).thenReturn(templates);

		List<UIFieldEntityV2> fields = new ArrayList<>();
		UIFieldEntityV2 fieldEntityV2 = new UIFieldEntityV2();
		fieldEntityV2.setFieldId(1L);
		fields.add(fieldEntityV2);

		UIGridEntityV2 gridEntityV2 = new UIGridEntityV2();
		gridEntityV2.setGridId(1L);

		List<UIGridColumnEntityV2> columns = new ArrayList<>();
		UIGridColumnEntityV2 columnV2 = new UIGridColumnEntityV2();
		columnV2.setGridColumnId(1L);
		columns.add(columnV2);
		when(uiFieldsRepositoryV2.findByTemplateId(Mockito.anyLong())).thenReturn(fields);
		when(uiGridsRepositoryV2.findByTemplateId(Mockito.anyLong())).thenReturn(Optional.of(gridEntityV2));
		when(uiGridColumnRepositoryV2.findByGridId(Mockito.anyLong())).thenReturn(columns);

		uIPermissionConfigurationRequest.setTransactionType(TenantManagerConstants.TRANSACTION_TYPE_PAGEV2);
		when(projectRolePermissionRepositoryV2.getPermissionIdByProjectRoleId(Mockito.anyLong())).thenReturn(10L);
		ProjectSaveResponse projectSaveResponse = new ProjectSaveResponse();

		projectSaveResponse = uiPermissionServiceV2.updatePermissionsV2(uIPermissionConfigurationRequest,
				projectSaveResponse);

		assertEquals(TenantManagerConstants.SUCCESS, projectSaveResponse.getStatus());
	}

	private static UIPageVO getUiPageVO() {

		UIPageVO uIPageVO = new UIPageVO();
		uIPageVO.setPageId(1L);

		List<UiPermissionsVO> permissions = new ArrayList<>();
		UiPermissionsVO uiPermissionsVO = new UiPermissionsVO();
		uiPermissionsVO.setNoPermission(false);
		uiPermissionsVO.setRead(false);
		uiPermissionsVO.setWrite(true);
		uiPermissionsVO.setObjectId(1L);
		uiPermissionsVO.setObjectType(TenantManagerConstants.TRANSACTION_TYPE_PAGEV2);
		uiPermissionsVO.setApplyMask(true);
		uiPermissionsVO.setApplyToAllRoles(true);
		permissions.add(uiPermissionsVO);
		uIPageVO.setPermissions(permissions);
		return uIPageVO;
	}

	@Test
	void updatePermissionTemplateTest() {

		UIPermissionConfigurationRequestV2 uIPermissionConfigurationRequest = getUiPermissionConfigurationRequestV2();

		List<Long> roleIds = new ArrayList<>();
		Long lng = 1L;
		Long a = 2L;
		roleIds.add(lng);
		roleIds.add(a);
		when(projectRoleRepositoryV2.getProjectRoleIds(1L)).thenReturn(roleIds);
		when(projectRolePermissionRepositoryV2.getPermissionIdByProjectRoleId(Mockito.anyLong())).thenReturn(195L);
		UIGridEntityV2 gridEntityV2 = new UIGridEntityV2();
		gridEntityV2.setGridId(1L);
		gridEntityV2.setTemplateId(1L);
		gridEntityV2.setKey("gridv2");

		when(uiGridsRepositoryV2.findByTemplateId(Mockito.anyLong())).thenReturn(Optional.of(gridEntityV2));

		List<UIFieldEntityV2> fieldEntityV2s = new ArrayList<>();
		UIFieldEntityV2 fieldEntityV2 = new UIFieldEntityV2();
		fieldEntityV2.setFieldId(1L);
		fieldEntityV2.setTemplateId(1L);
		fieldEntityV2.setKey("template");
		fieldEntityV2s.add(fieldEntityV2);

		when(uiFieldsRepositoryV2.findByTemplateId(Mockito.anyLong())).thenReturn(fieldEntityV2s);

		UiPermissionsEntityV2 uiPermissionsEntity = new UiPermissionsEntityV2();
		uiPermissionsEntity.setApplyMask(true);
		uiPermissionsEntity.setUiPermissionId(1L);

		UiPermissionsEntityV2 uiPermissionsEntity1 = new UiPermissionsEntityV2();
		uiPermissionsEntity1.setApplyMask(true);
		uiPermissionsEntity1.setUiPermissionId(1L);

		ProjectSaveResponse projectSaveResponse = new ProjectSaveResponse();

		projectSaveResponse = uiPermissionServiceV2.updatePermissionsV2(uIPermissionConfigurationRequest,
				projectSaveResponse);

		assertEquals(TenantManagerConstants.SUCCESS, projectSaveResponse.getStatus());
	}

	private static UIPermissionConfigurationRequestV2 getUiPermissionConfigurationRequestV2() {

		UIPermissionConfigurationRequestV2 uIPermissionConfigurationRequest = new UIPermissionConfigurationRequestV2();
		uIPermissionConfigurationRequest.setTransactionType(TenantManagerConstants.TRANSACTION_TYPE_TEMPLATE);
		uIPermissionConfigurationRequest.setProjectId(1L);
		List<UITemplatesVO> templates = new ArrayList<>();
		UITemplatesVO template = new UITemplatesVO();
		template.setTemplateId(1L);
		List<UiPermissionsVO> permissions = new ArrayList<>();
		UiPermissionsVO uiPermissionsVO = new UiPermissionsVO();
		uiPermissionsVO.setNoPermission(false);
		uiPermissionsVO.setRead(true);
		uiPermissionsVO.setWrite(false);
		uiPermissionsVO.setApplyMask(true);
		uiPermissionsVO.setApplyToAllRoles(true);
		permissions.add(uiPermissionsVO);
		templates.add(template);
		template.setPermissions(permissions);
		uIPermissionConfigurationRequest.setTemplateV2Payload(templates);
		return uIPermissionConfigurationRequest;
	}

	@Test
	void updateUIFieldV2PermissionTest() {

		UIPermissionConfigurationRequestV2 uIPermissionConfigurationRequest = getPermissionConfigurationRequestV2();

		List<Long> roleIds = new ArrayList<>();
		Long lng = 1L;
		Long a = 2L;
		roleIds.add(lng);
		roleIds.add(a);

		when(projectRoleRepositoryV2.getProjectRoleIds(1L)).thenReturn(roleIds);
		when(projectRolePermissionRepositoryV2.getPermissionIdByProjectRoleId(Mockito.anyLong())).thenReturn(10L);

		ProjectSaveResponse projectSaveResponse = new ProjectSaveResponse();
		projectSaveResponse = uiPermissionServiceV2.updatePermissionsV2(uIPermissionConfigurationRequest,
				projectSaveResponse);

		assertEquals(TenantManagerConstants.SUCCESS, projectSaveResponse.getStatus());
	}

	private static UIPermissionConfigurationRequestV2 getPermissionConfigurationRequestV2() {

		UIPermissionConfigurationRequestV2 uIPermissionConfigurationRequest = new UIPermissionConfigurationRequestV2();
		List<UIFieldV2VO> fields = new ArrayList<>();
		UIFieldV2VO field = new UIFieldV2VO();
		field.setFieldId(1L);
		field.setTemplateId(1L);
		fields.add(field);
		List<UiPermissionsVO> permissions = new ArrayList<>();
		UiPermissionsVO uiPermissionsVO = new UiPermissionsVO();
		uiPermissionsVO.setNoPermission(false);
		uiPermissionsVO.setApplyMask(false);
		uiPermissionsVO.setWrite(false);
		uiPermissionsVO.setRead(true);
		uiPermissionsVO.setApplyToAllRoles(true);
		permissions.add(uiPermissionsVO);
		field.setPermissions(permissions);
		uIPermissionConfigurationRequest.setProjectId(1L);
		uIPermissionConfigurationRequest.setFieldV2Payload(fields);
		uIPermissionConfigurationRequest.setTransactionType(TenantManagerConstants.TRANSACTION_TYPE_FIELDV2);
		return uIPermissionConfigurationRequest;
	}

	@Test
	void updateUIGridPermission() {

		UIPermissionConfigurationRequestV2 uIPermissionConfigurationRequest = getConfigurationRequestV2();

		List<Long> roleIds = new ArrayList<>();
		Long lng = 1L;
		Long a = 2L;
		roleIds.add(lng);
		roleIds.add(a);
		when(projectRoleRepositoryV2.getProjectRoleIds(1L)).thenReturn(roleIds);

		when(projectRolePermissionRepositoryV2.getPermissionIdByProjectRoleId(Mockito.anyLong())).thenReturn(195L);

		List<UIGridColumnEntityV2> gridColumnEntityV2s = new ArrayList<>();
		UIGridColumnEntityV2 gridColumnEntityV2 = new UIGridColumnEntityV2();
		gridColumnEntityV2.setGridId(1L);
		gridColumnEntityV2.setGridId(1L);
		gridColumnEntityV2.setKey("gridColumnv2");
		gridColumnEntityV2s.add(gridColumnEntityV2);

		when(uiGridColumnRepositoryV2.findByGridId(Mockito.anyLong())).thenReturn(gridColumnEntityV2s);

		UiPermissionsEntityV2 uiPermissionsEntity = new UiPermissionsEntityV2();
		uiPermissionsEntity.setApplyMask(true);
		uiPermissionsEntity.setUiPermissionId(1L);

		ProjectSaveResponse projectSaveResponse = new ProjectSaveResponse();
		projectSaveResponse = uiPermissionServiceV2.updatePermissionsV2(uIPermissionConfigurationRequest,
				projectSaveResponse);

		assertEquals(TenantManagerConstants.SUCCESS, projectSaveResponse.getStatus());
	}

	private static UIPermissionConfigurationRequestV2 getConfigurationRequestV2() {

		UIPermissionConfigurationRequestV2 uIPermissionConfigurationRequest = new UIPermissionConfigurationRequestV2();
		uIPermissionConfigurationRequest.setRoleId(1L);
		uIPermissionConfigurationRequest.setProjectId(1L);
		uIPermissionConfigurationRequest.setTransactionType(TenantManagerConstants.TRANSACTION_TYPE_GRIDV2);
		UIGridV2VO gridVO = new UIGridV2VO();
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
		uIPermissionConfigurationRequest.setGridV2Payload(gridVO);
		return uIPermissionConfigurationRequest;
	}

	@Test
	void updateUIGridColumnPermission() {

		UIPermissionConfigurationRequestV2 uIPermissionConfigurationRequest = new UIPermissionConfigurationRequestV2();
		uIPermissionConfigurationRequest.setRoleId(1L);
		uIPermissionConfigurationRequest.setTransactionType(TenantManagerConstants.TRANSACTION_TYPE_GRID_COLUMNV2);
		uIPermissionConfigurationRequest.setProjectId(1L);
		List<UIGridColumnV2VO> gridColumnVOS = getUiGridColumnV2VOS();
		uIPermissionConfigurationRequest.setGridColumnV2Payload(gridColumnVOS);

		List<Long> roleIds = new ArrayList<>();
		Long lng = 1L;
		Long a = 2L;
		roleIds.add(lng);
		roleIds.add(a);

		when(projectRoleRepositoryV2.getProjectRoleIds(1L)).thenReturn(roleIds);
		when(projectRolePermissionRepositoryV2.getPermissionIdByProjectRoleId(Mockito.anyLong())).thenReturn(195L);

		ProjectSaveResponse projectSaveResponse = new ProjectSaveResponse();
		projectSaveResponse = uiPermissionServiceV2.updatePermissionsV2(uIPermissionConfigurationRequest,
				projectSaveResponse);

		assertEquals(TenantManagerConstants.SUCCESS, projectSaveResponse.getStatus());
	}

	private static List<UIGridColumnV2VO> getUiGridColumnV2VOS() {

		List<UIGridColumnV2VO> gridColumnVOS = new ArrayList<>();
		UIGridColumnV2VO gridColumnVO = new UIGridColumnV2VO();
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
	void updatePermissionsV2_exception_test() {

		ProjectSaveResponse projectSaveResponse = new ProjectSaveResponse();
		projectSaveResponse.setStatus(TenantManagerConstants.FAIL);

		ProjectSaveResponse result = uiPermissionServiceV2.updatePermissionsV2(null, projectSaveResponse);

		assertEquals(TenantManagerConstants.FAIL, result.getStatus());
	}

	@Test
	void updatePermissionsEDefault() {

		UIPermissionConfigurationRequestV2 uIPermissionConfigurationRequest = new UIPermissionConfigurationRequestV2();
		uIPermissionConfigurationRequest.setRoleId(1L);
		uIPermissionConfigurationRequest.setTransactionType("abc");
		uIPermissionConfigurationRequest.setProjectId(1L);

		UiPermissionsVO uiPermissionsVO = new UiPermissionsVO();
		uiPermissionsVO.setNoPermission(false);
		uiPermissionsVO.setApplyMask(false);
		uiPermissionsVO.setWrite(false);
		uiPermissionsVO.setRead(true);
		uiPermissionsVO.setApplyToAllRoles(true);

		when(projectRolePermissionRepositoryV2.getPermissionIdByProjectRoleId(Mockito.anyLong())).thenReturn(1L);

		ProjectSaveResponse projectSaveResponse = new ProjectSaveResponse();
		projectSaveResponse = uiPermissionServiceV2.updatePermissionsV2(uIPermissionConfigurationRequest,
				projectSaveResponse);

		assertEquals(TenantManagerConstants.FAIL, projectSaveResponse.getStatus());
	}

}
