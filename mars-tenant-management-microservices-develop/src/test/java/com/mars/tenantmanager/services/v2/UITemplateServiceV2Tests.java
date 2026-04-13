package com.mars.tenantmanager.services.v2;

import com.mars.tenantmanager.contract.v2.UIFieldV2VO;
import com.mars.tenantmanager.contract.v2.UIGridColumnV2VO;
import com.mars.tenantmanager.contract.v2.UIGridV2Response;
import com.mars.tenantmanager.contract.v2.UIGridV2VO;
import com.mars.tenantmanager.contract.v2.UITemplateListResponse;
import com.mars.tenantmanager.contract.v2.UITemplateReqVO;
import com.mars.tenantmanager.contract.v2.UITemplateResponse;
import com.mars.tenantmanager.contract.v2.UITemplatesVO;
import com.mars.tenantmanager.model.v2.UIFieldEntityV2;
import com.mars.tenantmanager.model.v2.UIGridColumnEntityV2;
import com.mars.tenantmanager.model.v2.UIGridEntityV2;
import com.mars.tenantmanager.model.v2.UITemplatesEntityV2;
import com.mars.tenantmanager.model.v2.UiPermissionsEntityV2;
import com.mars.tenantmanager.repository.ProjectRepository;
import com.mars.tenantmanager.repository.v2.UIFieldsRepositoryV2;
import com.mars.tenantmanager.repository.v2.UIGridColumnRepositoryV2;
import com.mars.tenantmanager.repository.v2.UIGridsRepositoryV2;
import com.mars.tenantmanager.repository.v2.UITemplatesRepositoryV2;
import com.mars.tenantmanager.repository.v2.UiPermissionRepositoryV2;
import com.mars.tenantmanager.util.TMDozerMapper;
import com.mars.tenantmanager.util.TenantManagerConstants;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.isA;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith({ MockitoExtension.class })
class UITemplateServiceV2Tests {

	@InjectMocks
	private UITemplateServiceV2 uiTemplateServiceV2;

	@Mock
	private TMDozerMapper mapper;

	@Mock
	private Helper helper;

	@Mock
	private UITemplatesRepositoryV2 templatesRepository;

	@Mock
	private UiPermissionRepositoryV2 uiPermissionRepositoryV2;

	@Mock
	private UIPermissionServiceV2 uiPermissionServiceV2;

	@Mock
	private UIFieldsRepositoryV2 uiFieldsRepositoryV2;

	@Mock
	private UIGridsRepositoryV2 uiGridsRepositoryV2;

	@Mock
	private UIGridServiceV2 uiGridServiceV2;

	@Mock
	private ProjectRepository projectRepository;

	@Mock
	private UIGridColumnRepositoryV2 uiGridColumnRepositoryV2;

	@BeforeEach
	void setup_test() {
		// ARRANGE
		// No setup needed for these tests
	}

	@Test
	void saveTemplate_success_test() {

		// ARRANGE
		UITemplatesVO payload = new UITemplatesVO();
		UITemplatesEntityV2 entity = new UITemplatesEntityV2();
		entity.setTemplateId(1L);
		doAnswer(invocation -> {
			UITemplatesEntityV2 dest = invocation.getArgument(1);
			dest.setTemplateId(1L);
			return null;
		}).when(mapper).map(eq(payload), isA(UITemplatesEntityV2.class));
		when(templatesRepository.save(isA(UITemplatesEntityV2.class))).thenReturn(entity);

		// ACT
		UITemplateResponse response = uiTemplateServiceV2.saveTemplate(payload);

		// ASSERT
		assertEquals(TenantManagerConstants.SUCCESS, response.getStatus());
		assertEquals(1L, response.getData().getTemplateId());
		verify(templatesRepository).save(isA(UITemplatesEntityV2.class));
	}

	@Test
	void saveTemplate_exception_test() {

		// ARRANGE
		UITemplatesVO payload = new UITemplatesVO();
		UITemplatesEntityV2 entity = new UITemplatesEntityV2();
		doThrow(new RuntimeException("fail")).when(mapper).map(payload, entity);
		doNothing().when(helper).logError(isA(Exception.class), isA(UITemplateResponse.class));

		// ACT
		UITemplateResponse response = uiTemplateServiceV2.saveTemplate(payload);

		// ASSERT
		assertNull(response.getData());
		verify(helper).logError(isA(Exception.class), isA(UITemplateResponse.class));
	}

	@Test
	void getTemplatesByPageId_success_test() {

		// ARRANGE
		UITemplatesEntityV2 entity = new UITemplatesEntityV2();
		entity.setTemplateId(2L);
		entity.setKey("A");
		entity.setTemplateType("FORM");
		List<UITemplatesEntityV2> entities = List.of(entity);
		when(templatesRepository.findByPageId(10L)).thenReturn(entities);

		doAnswer(invocation -> {
			UITemplatesEntityV2 src = invocation.getArgument(0);
			UITemplatesVO dest = invocation.getArgument(1);
			dest.setTemplateId(src.getTemplateId());
			dest.setKey(src.getKey());
			dest.setTemplateType(src.getTemplateType());
			return null;
		}).when(mapper).map(eq(entity), isA(UITemplatesVO.class), eq(true));

		when(uiFieldsRepositoryV2.findByTemplateId(2L)).thenReturn(new ArrayList<>());
		when(uiPermissionRepositoryV2.findPermissionsByObjectTypeAndId(2L, "template")).thenReturn(new ArrayList<>());
		when(uiPermissionServiceV2.getUIPermissions(new ArrayList<>())).thenReturn(new ArrayList<>());

		// ACT
		UITemplateListResponse response = uiTemplateServiceV2.getTemplatesByPageId(10L);

		// ASSERT
		assertEquals(TenantManagerConstants.SUCCESS, response.getStatus());
		assertNotNull(response.getData());
		assertEquals("A", response.getData().getFirst().getKey());
		verify(templatesRepository).findByPageId(10L);
	}

	@Test
	void getTemplatesByPageId_exception_test() {

		// ARRANGE
		when(templatesRepository.findByPageId(11L)).thenThrow(new RuntimeException("fail"));

		// ACT
		UITemplateListResponse response = uiTemplateServiceV2.getTemplatesByPageId(11L);

		// ASSERT
		assertEquals(TenantManagerConstants.FAIL, response.getStatus());
		assertNull(response.getData());
	}

	@Test
	void getTemplateById_success_test() {

		// ARRANGE
		UITemplatesEntityV2 entity = new UITemplatesEntityV2();
		entity.setTemplateId(3L);
		entity.setKey("B");
		entity.setTemplateType("GRID");
		when(templatesRepository.findById(3L)).thenReturn(Optional.of(entity));

		// Stub for template mapping
		doAnswer(invocation -> {
			UITemplatesEntityV2 src = invocation.getArgument(0);
			UITemplatesVO dest = invocation.getArgument(1);
			dest.setTemplateId(src.getTemplateId());
			dest.setKey(src.getKey());
			dest.setTemplateType(src.getTemplateType());
			return null;
		}).when(mapper).map(isA(UITemplatesEntityV2.class), isA(UITemplatesVO.class), eq(true));

		when(uiGridsRepositoryV2.getGridId(3L)).thenReturn(null); // No grid for this test
		when(uiPermissionRepositoryV2.findPermissionsByObjectTypeAndId(3L, "template")).thenReturn(new ArrayList<>());
		when(uiPermissionServiceV2.getUIPermissions(new ArrayList<>())).thenReturn(new ArrayList<>());

		// ACT
		UITemplateResponse response = uiTemplateServiceV2.getTemplateById(3L);

		// ASSERT
		assertEquals(TenantManagerConstants.SUCCESS, response.getStatus());
		assertNotNull(response.getData());
		assertEquals("B", response.getData().getKey());
		verify(templatesRepository).findById(3L);
	}

	@Test
	void getTemplateById_notFound_test() {

		// ARRANGE
		when(templatesRepository.findById(4L)).thenReturn(Optional.empty());

		// ACT
		UITemplateResponse response = uiTemplateServiceV2.getTemplateById(4L);

		// ASSERT
		assertEquals(TenantManagerConstants.FAIL, response.getStatus());
		assertNull(response.getData());
		verify(templatesRepository).findById(4L);
	}

	@Test
	void getTemplateById_exception_test() {

		// ARRANGE
		when(templatesRepository.findById(5L)).thenThrow(new RuntimeException("fail"));
		doNothing().when(helper).logError(isA(Exception.class), isA(UITemplateResponse.class));

		// ACT
		UITemplateResponse response = uiTemplateServiceV2.getTemplateById(5L);

		// ASSERT
		assertNull(response.getData());
		verify(helper).logError(isA(Exception.class), isA(UITemplateResponse.class));
	}

	@Test
	void getTemplateByKeys_success_test() {

		// ARRANGE
		UITemplateReqVO req = new UITemplateReqVO();
		req.setProjectName("proj");
		req.setPageKey("page");
		req.setTemplateKey("tmpl");
		req.setRoleId(7L);
		List<Long> projectIds = List.of(99L);
		when(projectRepository.fetchProjectIdByProjectName("proj")).thenReturn(projectIds);

		UITemplatesEntityV2 entity = new UITemplatesEntityV2();
		entity.setTemplateId(6L);
		entity.setKey("C");
		entity.setTemplateType("FORM");
		when(templatesRepository.fetchByKeys(99L, "page", "tmpl")).thenReturn(Optional.of(entity));

		doAnswer(invocation -> {
			UITemplatesEntityV2 src = invocation.getArgument(0);
			UITemplatesVO dest = invocation.getArgument(1);
			dest.setTemplateId(src.getTemplateId());
			dest.setKey(src.getKey());
			dest.setTemplateType(src.getTemplateType());
			return null;
		}).when(mapper).map(eq(entity), isA(UITemplatesVO.class), eq(true));

		when(uiFieldsRepositoryV2.findByTemplateId(6L)).thenReturn(new ArrayList<>());
		when(uiPermissionRepositoryV2.listPermissionsByProjectRoleIdAndObjectIdAndObjectType(7L, 6L,
				"template")).thenReturn(new ArrayList<>());
		when(uiPermissionServiceV2.getUIPermissions(new ArrayList<>())).thenReturn(new ArrayList<>());

		// ACT
		UITemplateResponse response = uiTemplateServiceV2.getTemplateByKeys(req);

		// ASSERT
		assertEquals(TenantManagerConstants.SUCCESS, response.getStatus());
		assertNotNull(response.getData());
		assertEquals("C", response.getData().getKey());
		verify(templatesRepository).fetchByKeys(99L, "page", "tmpl");
	}

	@Test
	void getTemplateByKeys_templateNotFound_test() {

		// ARRANGE
		UITemplateReqVO req = new UITemplateReqVO();
		req.setProjectName("proj");
		req.setPageKey("page");
		req.setTemplateKey("tmpl");
		List<Long> projectIds = List.of(99L);
		when(projectRepository.fetchProjectIdByProjectName("proj")).thenReturn(projectIds);
		when(templatesRepository.fetchByKeys(99L, "page", "tmpl")).thenReturn(Optional.empty());

		// ACT
		UITemplateResponse response = uiTemplateServiceV2.getTemplateByKeys(req);

		// ASSERT
		assertEquals(TenantManagerConstants.FAIL, response.getStatus());
		assertNotNull(response.getErrorResponse());
		assertTrue(response.getErrorResponse().getErrorMessage().contains("Templates not found"));
	}

	@Test
	void getTemplateByKeys_projectIdNotFound_test() {

		// ARRANGE
		UITemplateReqVO req = new UITemplateReqVO();
		req.setProjectName("proj");
		when(projectRepository.fetchProjectIdByProjectName("proj")).thenReturn(new ArrayList<>());

		// ACT
		UITemplateResponse response = uiTemplateServiceV2.getTemplateByKeys(req);

		// ASSERT
		assertEquals(TenantManagerConstants.FAIL, response.getStatus());
		assertNotNull(response.getErrorResponse());
		assertTrue(response.getErrorResponse().getErrorMessage().contains("Project ID not found"));
	}

	@Test
	void getTemplateByKeys_exception_test() {

		// ARRANGE
		UITemplateReqVO req = new UITemplateReqVO();
		doThrow(new RuntimeException("fail")).when(projectRepository).fetchProjectIdByProjectName("proj");
		doNothing().when(helper).logError(isA(Exception.class), isA(UITemplateResponse.class));

		// ACT
		UITemplateResponse response = uiTemplateServiceV2.getTemplateByKeys(req);

		// ASSERT
		assertNull(response.getData());
		verify(helper).logError(isA(Exception.class), isA(UITemplateResponse.class));
	}

	@Test
	void getTemplateDetails_form_withRoleId_test() {
		// ARRANGE
		UITemplatesEntityV2 entity = new UITemplatesEntityV2();
		entity.setTemplateId(10L);
		entity.setKey("formKey");
		entity.setTemplateType("FORM");
		Long roleId = 99L;

		doAnswer(invocation -> {
			UITemplatesEntityV2 src = invocation.getArgument(0);
			UITemplatesVO dest = invocation.getArgument(1);
			dest.setTemplateId(src.getTemplateId());
			dest.setKey(src.getKey());
			dest.setTemplateType(src.getTemplateType());
			return null;
		}).when(mapper).map(isA(UITemplatesEntityV2.class), isA(UITemplatesVO.class), eq(true));

		UIFieldEntityV2 fieldEntity = new UIFieldEntityV2();
		fieldEntity.setFieldId(123L);
		fieldEntity.setKey("fieldKey");
		List<UIFieldEntityV2> fieldEntities = List.of(fieldEntity);
		when(uiFieldsRepositoryV2.findByTemplateId(10L)).thenReturn(fieldEntities);

		doAnswer(invocation -> {
			UIFieldEntityV2 src = invocation.getArgument(0);
			UIFieldV2VO dest = invocation.getArgument(1);
			dest.setFieldId(src.getFieldId());
			dest.setKey(src.getKey());
			return null;
		}).when(mapper).map(isA(UIFieldEntityV2.class), isA(UIFieldV2VO.class), eq(true));

		List<UiPermissionsEntityV2> fieldPerms = new ArrayList<>();
		when(uiPermissionRepositoryV2.listPermissionsByProjectRoleIdAndObjectIdAndObjectType(roleId, 123L,
				"fieldv2")).thenReturn(fieldPerms);
		when(uiPermissionServiceV2.getUIPermissions(fieldPerms)).thenReturn(new ArrayList<>());

		List<UiPermissionsEntityV2> templatePerms = new ArrayList<>();
		when(uiPermissionRepositoryV2.listPermissionsByProjectRoleIdAndObjectIdAndObjectType(roleId, 10L,
				"template")).thenReturn(templatePerms);
		when(uiPermissionServiceV2.getUIPermissions(templatePerms)).thenReturn(new ArrayList<>());

		// ACT
		UITemplatesVO vo = uiTemplateServiceV2.getTemplateDetails(10L, entity, roleId);

		// ASSERT
		assertEquals("formKey", vo.getKey());
		assertEquals("FORM", vo.getTemplateType());
		assertNotNull(vo.getFields());
		assertEquals(1, vo.getFields().size());
		assertNotNull(vo.getPermissions());
	}

	@Test
	void getTemplateDetails_grid_withRoleId_test() {
		// ARRANGE
		UITemplatesEntityV2 entity = new UITemplatesEntityV2();
		entity.setTemplateId(20L);
		entity.setKey("gridKey");
		entity.setTemplateType("GRID");
		Long roleId = 88L;

		doAnswer(invocation -> {
			UITemplatesEntityV2 src = invocation.getArgument(0);
			UITemplatesVO dest = invocation.getArgument(1);
			dest.setTemplateId(src.getTemplateId());
			dest.setKey(src.getKey());
			dest.setTemplateType(src.getTemplateType());
			return null;
		}).when(mapper).map(isA(UITemplatesEntityV2.class), isA(UITemplatesVO.class), eq(true));

		UIGridEntityV2 gridEntity = new UIGridEntityV2();
		gridEntity.setGridId(555L);
		when(uiGridsRepositoryV2.findByTemplateId(20L)).thenReturn(Optional.of(gridEntity));

		doAnswer(invocation -> {
			UIGridEntityV2 src = invocation.getArgument(0);
			UIGridV2VO dest = invocation.getArgument(1);
			dest.setGridId(src.getGridId());
			return null;
		}).when(mapper).map(isA(UIGridEntityV2.class), isA(UIGridV2VO.class), eq(true));

		List<UiPermissionsEntityV2> gridPerms = new ArrayList<>();
		when(uiPermissionRepositoryV2.listPermissionsByProjectRoleIdAndObjectIdAndObjectType(roleId, 555L,
				"gridv2")).thenReturn(gridPerms);
		when(uiPermissionServiceV2.getUIPermissions(gridPerms)).thenReturn(new ArrayList<>());

		UIGridColumnEntityV2 columnEntity = new UIGridColumnEntityV2();
		columnEntity.setGridColumnId(777L);
		columnEntity.setKey("colKey");
		List<UIGridColumnEntityV2> columnEntities = List.of(columnEntity);
		when(uiGridColumnRepositoryV2.findByGridId(555L)).thenReturn(columnEntities);

		doAnswer(invocation -> {
			UIGridColumnEntityV2 src = invocation.getArgument(0);
			UIGridColumnV2VO dest = invocation.getArgument(1);
			dest.setGridColumnId(src.getGridColumnId());
			dest.setKey(src.getKey());
			return null;
		}).when(mapper).map(isA(UIGridColumnEntityV2.class), isA(UIGridColumnV2VO.class), eq(true));

		List<UiPermissionsEntityV2> colPerms = new ArrayList<>();
		when(uiPermissionRepositoryV2.listPermissionsByProjectRoleIdAndObjectIdAndObjectType(roleId, 777L,
				"columnv2")).thenReturn(colPerms);
		when(uiPermissionServiceV2.getUIPermissions(colPerms)).thenReturn(new ArrayList<>());

		List<UiPermissionsEntityV2> templatePerms = new ArrayList<>();
		when(uiPermissionRepositoryV2.listPermissionsByProjectRoleIdAndObjectIdAndObjectType(roleId, 20L,
				"template")).thenReturn(templatePerms);
		when(uiPermissionServiceV2.getUIPermissions(templatePerms)).thenReturn(new ArrayList<>());

		// ACT
		UITemplatesVO vo = uiTemplateServiceV2.getTemplateDetails(20L, entity, roleId);

		// ASSERT
		assertEquals("gridKey", vo.getKey());
		assertEquals("GRID", vo.getTemplateType());
		assertNotNull(vo.getGrid());
		assertNotNull(vo.getGrid().getGridColumns());
		assertEquals(1, vo.getGrid().getGridColumns().size());
		assertNotNull(vo.getPermissions());
	}

	@Test
	void getTemplateDetails_form_withoutRoleId_test() {
		// ARRANGE
		UITemplatesEntityV2 entity = new UITemplatesEntityV2();
		entity.setTemplateId(30L);
		entity.setKey("formNoRole");
		entity.setTemplateType("FORM");

		doAnswer(invocation -> {
			UITemplatesEntityV2 src = invocation.getArgument(0);
			UITemplatesVO dest = invocation.getArgument(1);
			dest.setTemplateId(src.getTemplateId());
			dest.setKey(src.getKey());
			dest.setTemplateType(src.getTemplateType());
			return null;
		}).when(mapper).map(isA(UITemplatesEntityV2.class), isA(UITemplatesVO.class), eq(true));

		when(uiFieldsRepositoryV2.findByTemplateId(30L)).thenReturn(new ArrayList<>());

		// ACT
		UITemplatesVO vo = uiTemplateServiceV2.getTemplateDetails(30L, entity, null);

		// ASSERT
		assertEquals("formNoRole", vo.getKey());
		assertEquals("FORM", vo.getTemplateType());
		assertNotNull(vo.getFields());
	}

	@Test
	void getTemplateDetails_grid_withoutRoleId_test() {
		// ARRANGE
		UITemplatesEntityV2 entity = new UITemplatesEntityV2();
		entity.setTemplateId(40L);
		entity.setKey("gridNoRole");
		entity.setTemplateType("GRID");

		doAnswer(invocation -> {
			UITemplatesEntityV2 src = invocation.getArgument(0);
			UITemplatesVO dest = invocation.getArgument(1);
			dest.setTemplateId(src.getTemplateId());
			dest.setKey(src.getKey());
			dest.setTemplateType(src.getTemplateType());
			return null;
		}).when(mapper).map(isA(UITemplatesEntityV2.class), isA(UITemplatesVO.class), eq(true));

		UIGridEntityV2 gridEntity = new UIGridEntityV2();
		gridEntity.setGridId(888L);
		when(uiGridsRepositoryV2.findByTemplateId(40L)).thenReturn(Optional.of(gridEntity));

		doAnswer(invocation -> {
			UIGridEntityV2 src = invocation.getArgument(0);
			UIGridV2VO dest = invocation.getArgument(1);
			dest.setGridId(src.getGridId());
			return null;
		}).when(mapper).map(isA(UIGridEntityV2.class), isA(UIGridV2VO.class), eq(true));

		when(uiGridColumnRepositoryV2.findByGridId(888L)).thenReturn(new ArrayList<>());

		// ACT
		UITemplatesVO vo = uiTemplateServiceV2.getTemplateDetails(40L, entity, null);

		// ASSERT
		assertEquals("gridNoRole", vo.getKey());
		assertEquals("GRID", vo.getTemplateType());
		assertNotNull(vo.getGrid());
	}

	@Test
	void getFields_emptyList_test() {
		// ARRANGE
		Long templateId = 101L;
		UITemplatesVO templatesVO = new UITemplatesVO();
		templatesVO.setFields(new ArrayList<>());
		when(uiFieldsRepositoryV2.findByTemplateId(templateId)).thenReturn(new ArrayList<>());

		// ACT
		uiTemplateServiceV2.getFields(templateId, templatesVO);

		// ASSERT
		assertTrue(templatesVO.getFields().isEmpty());
	}

	@Test
	void getFields_nonEmptyList_test() {
		// ARRANGE
		Long templateId = 102L;
		UITemplatesVO templatesVO = new UITemplatesVO();
		templatesVO.setFields(new ArrayList<>());

		UIFieldEntityV2 fieldEntity = new UIFieldEntityV2();
		fieldEntity.setFieldId(201L);
		fieldEntity.setKey("fieldA");
		List<UIFieldEntityV2> fieldEntities = List.of(fieldEntity);
		when(uiFieldsRepositoryV2.findByTemplateId(templateId)).thenReturn(fieldEntities);

		doAnswer(invocation -> {
			UIFieldEntityV2 src = invocation.getArgument(0);
			UIFieldV2VO dest = invocation.getArgument(1);
			dest.setFieldId(src.getFieldId());
			dest.setKey(src.getKey());
			return null;
		}).when(mapper).map(isA(UIFieldEntityV2.class), isA(UIFieldV2VO.class), eq(true));

		List<UiPermissionsEntityV2> perms = new ArrayList<>();
		when(uiPermissionRepositoryV2.findPermissionsByObjectTypeAndId(201L, "fieldv2")).thenReturn(perms);
		when(uiPermissionServiceV2.getUIPermissions(perms)).thenReturn(new ArrayList<>());

		// ACT
		uiTemplateServiceV2.getFields(templateId, templatesVO);

		// ASSERT
		assertEquals(1, templatesVO.getFields().size());
		assertEquals("fieldA", templatesVO.getFields().getFirst().getKey());
		assertNotNull(templatesVO.getFields().getFirst().getPermissions());
	}

	@Test
	void getGridsAndGridColumns_gridIdNotNull_test() {
		// ARRANGE
		Long templateId = 200L;
		Long gridId = 300L;
		UITemplatesVO templatesVO = new UITemplatesVO();

		when(uiGridsRepositoryV2.getGridId(templateId)).thenReturn(gridId);

		UIGridV2VO gridVO = new UIGridV2VO();
		gridVO.setGridId(gridId);
		UIGridV2Response gridV2Response = new UIGridV2Response();
		gridV2Response.setData(gridVO);

		when(uiGridServiceV2.getGridById(gridId)).thenReturn(gridV2Response);

		// ACT
		uiTemplateServiceV2.getGridsAndGridColumns(templateId, templatesVO);

		// ASSERT
		assertNotNull(templatesVO.getGrid());
		assertEquals(gridId, templatesVO.getGrid().getGridId());
	}

	@Test
	void getTemplate_typeOtherThanFormOrGrid_test() {
		// ARRANGE
		Long templateId = 501L;
		UITemplatesEntityV2 entity = new UITemplatesEntityV2();
		entity.setTemplateId(templateId);
		entity.setKey("customKey");
		entity.setTemplateType("CUSTOM"); // Not FORM or GRID

		doAnswer(invocation -> {
			UITemplatesEntityV2 src = invocation.getArgument(0);
			UITemplatesVO dest = invocation.getArgument(1);
			dest.setTemplateId(src.getTemplateId());
			dest.setKey(src.getKey());
			dest.setTemplateType(src.getTemplateType());
			return null;
		}).when(mapper).map(isA(UITemplatesEntityV2.class), isA(UITemplatesVO.class), eq(true));

		List<UiPermissionsEntityV2> perms = new ArrayList<>();
		when(uiPermissionRepositoryV2.findPermissionsByObjectTypeAndId(templateId, "template")).thenReturn(perms);
		when(uiPermissionServiceV2.getUIPermissions(perms)).thenReturn(new ArrayList<>());

		// ACT
		UITemplatesVO vo = uiTemplateServiceV2.getTemplate(templateId, entity);

		// ASSERT
		assertEquals("customKey", vo.getKey());
		assertEquals("CUSTOM", vo.getTemplateType());
		assertTrue(vo.getFields().isEmpty()); // Should not be set
		assertNull(vo.getGrid());   // Should not be set
		assertNotNull(vo.getPermissions());
	}

	@Test
	void getTemplateDetails_typeOtherThanFormOrGrid_test() {
		// ARRANGE
		Long templateId = 601L;
		Long roleId = 77L;
		UITemplatesEntityV2 entity = new UITemplatesEntityV2();
		entity.setTemplateId(templateId);
		entity.setKey("customKey");
		entity.setTemplateType("CUSTOM"); // Not FORM or GRID

		doAnswer(invocation -> {
			UITemplatesEntityV2 src = invocation.getArgument(0);
			UITemplatesVO dest = invocation.getArgument(1);
			dest.setTemplateId(src.getTemplateId());
			dest.setKey(src.getKey());
			dest.setTemplateType(src.getTemplateType());
			return null;
		}).when(mapper).map(isA(UITemplatesEntityV2.class), isA(UITemplatesVO.class), eq(true));

		List<UiPermissionsEntityV2> perms = new ArrayList<>();
		when(uiPermissionRepositoryV2.listPermissionsByProjectRoleIdAndObjectIdAndObjectType(roleId, templateId,
				"template")).thenReturn(perms);
		when(uiPermissionServiceV2.getUIPermissions(perms)).thenReturn(new ArrayList<>());

		// ACT
		UITemplatesVO vo = uiTemplateServiceV2.getTemplateDetails(templateId, entity, roleId);

		// ASSERT
		assertEquals("customKey", vo.getKey());
		assertEquals("CUSTOM", vo.getTemplateType());
		assertTrue(vo.getFields().isEmpty()); // Should not be set
		assertNull(vo.getGrid());   // Should not be set
		assertNotNull(vo.getPermissions());
	}

	@Test
	void getFieldsDetails_withoutRoleId_test() {
		// ARRANGE
		Long templateId = 301L;
		UITemplatesVO templatesVO = new UITemplatesVO();
		templatesVO.setFields(new ArrayList<>());

		UIFieldEntityV2 fieldEntity = new UIFieldEntityV2();
		fieldEntity.setFieldId(401L);
		fieldEntity.setKey("fieldB");
		List<UIFieldEntityV2> fieldEntities = List.of(fieldEntity);
		when(uiFieldsRepositoryV2.findByTemplateId(templateId)).thenReturn(fieldEntities);

		doAnswer(invocation -> {
			UIFieldEntityV2 src = invocation.getArgument(0);
			UIFieldV2VO dest = invocation.getArgument(1);
			dest.setFieldId(src.getFieldId());
			dest.setKey(src.getKey());
			return null;
		}).when(mapper).map(isA(UIFieldEntityV2.class), isA(UIFieldV2VO.class), eq(true));

		// ACT
		uiTemplateServiceV2.getFieldsDetails(templateId, templatesVO, null);

		// ASSERT
		assertEquals(1, templatesVO.getFields().size());
		assertEquals("fieldB", templatesVO.getFields().getFirst().getKey());
		// Permissions should not be set via roleId logic
		assertTrue(templatesVO.getFields().getFirst().getPermissions().isEmpty());
	}

	@Test
	void getGridsAndGridColumnsDetails_gridV2Null_test() {
		// ARRANGE
		Long templateId = 1001L;
		UITemplatesVO templatesVO = new UITemplatesVO();
		when(uiGridsRepositoryV2.findByTemplateId(templateId)).thenReturn(Optional.empty());

		// ACT
		uiTemplateServiceV2.getGridsAndGridColumnsDetails(templateId, templatesVO, 55L);

		// ASSERT
		assertNull(templatesVO.getGrid());
	}

	@Test
	void getGridsAndGridColumnsDetails_withoutRoleId_test() {
		// ARRANGE
		Long templateId = 1002L;
		UITemplatesVO templatesVO = new UITemplatesVO();
		UIGridEntityV2 gridEntity = new UIGridEntityV2();
		gridEntity.setGridId(222L);
		when(uiGridsRepositoryV2.findByTemplateId(templateId)).thenReturn(Optional.of(gridEntity));

		doAnswer(invocation -> {
			UIGridEntityV2 src = invocation.getArgument(0);
			UIGridV2VO dest = invocation.getArgument(1);
			dest.setGridId(src.getGridId());
			return null;
		}).when(mapper).map(isA(UIGridEntityV2.class), isA(UIGridV2VO.class), eq(true));

		UIGridColumnEntityV2 columnEntity = new UIGridColumnEntityV2();
		columnEntity.setGridColumnId(333L);
		columnEntity.setKey("colX");
		List<UIGridColumnEntityV2> columnEntities = List.of(columnEntity);
		when(uiGridColumnRepositoryV2.findByGridId(222L)).thenReturn(columnEntities);

		doAnswer(invocation -> {
			UIGridColumnEntityV2 src = invocation.getArgument(0);
			UIGridColumnV2VO dest = invocation.getArgument(1);
			dest.setGridColumnId(src.getGridColumnId());
			dest.setKey(src.getKey());
			return null;
		}).when(mapper).map(isA(UIGridColumnEntityV2.class), isA(UIGridColumnV2VO.class), eq(true));

		// ACT
		uiTemplateServiceV2.getGridsAndGridColumnsDetails(templateId, templatesVO, null);

		// ASSERT
		assertNotNull(templatesVO.getGrid());
		assertNotNull(templatesVO.getGrid().getGridColumns());
		assertEquals(1, templatesVO.getGrid().getGridColumns().size());
		assertTrue(templatesVO.getGrid().getPermissions().isEmpty());
		assertTrue(templatesVO.getGrid().getGridColumns().getFirst().getPermissions().isEmpty());
	}

}
