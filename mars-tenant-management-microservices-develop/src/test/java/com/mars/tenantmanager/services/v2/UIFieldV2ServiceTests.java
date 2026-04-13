package com.mars.tenantmanager.services.v2;

import com.mars.tenantmanager.contract.v2.UIFieldV2ListResponse;
import com.mars.tenantmanager.contract.v2.UIFieldV2Response;
import com.mars.tenantmanager.contract.v2.UIFieldV2VO;
import com.mars.tenantmanager.contract.v2.UIFieldsDataTypeResponse;
import com.mars.tenantmanager.model.v2.UIFieldEntityV2;
import com.mars.tenantmanager.model.v2.UIFieldsDataTypeEntityV2;
import com.mars.tenantmanager.model.v2.UiPermissionsEntityV2;
import com.mars.tenantmanager.repository.v2.UIFieldsDataTypeRepositoryV2;
import com.mars.tenantmanager.repository.v2.UIFieldsRepositoryV2;
import com.mars.tenantmanager.repository.v2.UiPermissionRepositoryV2;
import com.mars.tenantmanager.util.TMDozerMapper;
import com.mars.tenantmanager.util.TenantManagerConstants;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.anyBoolean;
import static org.mockito.Mockito.anyLong;
import static org.mockito.Mockito.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith({ MockitoExtension.class })
class UIFieldV2ServiceTests {

	@InjectMocks
	UIFieldServiceV2 uiFieldServiceV2;

	@Spy
	private TMDozerMapper mapper;

	@Mock
	private Helper helper;

	@Mock
	private UIFieldsRepositoryV2 fieldsRepository;

	@Mock
	private UiPermissionRepositoryV2 uiPermissionRepositoryV2;

	@Mock
	private UIPermissionServiceV2 uiPermissionServiceV2;

	@Mock
	private UIFieldsDataTypeRepositoryV2 uiFieldsDataTypeRepositoryV2;

	@BeforeEach
	void setup_test() {
		// ARRANGE
		// No setup needed for these tests
	}

	@Test
	void saveField_success_test() {

		// ARRANGE
		UIFieldV2VO vo = new UIFieldV2VO();
		List<UIFieldV2VO> voList = Collections.singletonList(vo);
		doNothing().when(mapper).map(any(), any());
		when(fieldsRepository.save(any(UIFieldEntityV2.class))).thenReturn(new UIFieldEntityV2());

		// ACT
		UIFieldV2Response response = uiFieldServiceV2.saveField(voList);

		// ASSERT
		assertEquals(TenantManagerConstants.SUCCESS, response.getStatus());
		verify(fieldsRepository).save(any(UIFieldEntityV2.class));
	}

	@Test
	void saveField_exception_test() {

		// ARRANGE
		UIFieldV2VO vo = new UIFieldV2VO();
		List<UIFieldV2VO> voList = Collections.singletonList(vo);
		doThrow(new RuntimeException("fail")).when(mapper).map(any(), any());
		doNothing().when(helper).logError(any(), any());

		// ACT
		UIFieldV2Response response = uiFieldServiceV2.saveField(voList);

		// ASSERT
		assertNull(response.getData());
		verify(helper).logError(any(), any());
	}

	@Test
	void getAllFields_success_test() {

		// ARRANGE
		UIFieldEntityV2 entity = new UIFieldEntityV2();
		entity.setFieldId(1L);
		entity.setKey("A");
		List<UIFieldEntityV2> entities = List.of(entity);
		when(fieldsRepository.findAll()).thenReturn(entities);

		// Ensure mapping copies fieldId
		doAnswer(invocation -> {
			UIFieldEntityV2 src = invocation.getArgument(0);
			UIFieldV2VO dest = invocation.getArgument(1);
			dest.setFieldId(src.getFieldId());
			dest.setKey(src.getKey());
			return null;
		}).when(mapper).map(any(UIFieldEntityV2.class), any(UIFieldV2VO.class), anyBoolean());

		List<UiPermissionsEntityV2> perms = new ArrayList<>();
		when(uiPermissionRepositoryV2.findPermissionsByObjectTypeAndId(anyLong(), anyString())).thenReturn(perms);
		when(uiPermissionServiceV2.getUIPermissions(perms)).thenReturn(new ArrayList<>());

		// ACT
		UIFieldV2ListResponse response = uiFieldServiceV2.getAllFields();

		// ASSERT
		assertEquals(TenantManagerConstants.SUCCESS, response.getStatus());
		assertNotNull(response.getData());
		verify(fieldsRepository).findAll();
	}

	@Test
	void getAllFields_exception_test() {

		// ARRANGE
		when(fieldsRepository.findAll()).thenThrow(new RuntimeException("fail"));

		// ACT
		UIFieldV2ListResponse response = uiFieldServiceV2.getAllFields();

		// ASSERT
		assertEquals(TenantManagerConstants.FAIL, response.getStatus());
		assertNull(response.getData());
	}

	@Test
	void getFieldById_success_test() {

		// ARRANGE
		UIFieldEntityV2 entity = new UIFieldEntityV2();
		entity.setFieldId(2L);
		entity.setKey("B");
		when(fieldsRepository.findById(2L)).thenReturn(Optional.of(entity));
		doNothing().when(mapper).map(any(), any(), anyBoolean());
		List<UiPermissionsEntityV2> perms = new ArrayList<>();
		when(uiPermissionRepositoryV2.findPermissionsByObjectTypeAndId(anyLong(), anyString())).thenReturn(perms);
		when(uiPermissionServiceV2.getUIPermissions(perms)).thenReturn(new ArrayList<>());

		// ACT
		UIFieldV2Response response = uiFieldServiceV2.getFieldById(2L);

		// ASSERT
		assertEquals(TenantManagerConstants.SUCCESS, response.getStatus());
		assertNotNull(response.getData());
		verify(fieldsRepository).findById(2L);
	}

	@Test
	void getFieldById_notFound_test() {

		// ARRANGE
		when(fieldsRepository.findById(3L)).thenReturn(Optional.empty());

		// ACT
		UIFieldV2Response response = uiFieldServiceV2.getFieldById(3L);

		// ASSERT
		assertEquals(TenantManagerConstants.FAIL, response.getStatus());
		assertNull(response.getData());
		verify(fieldsRepository).findById(3L);
	}

	@Test
	void getFieldById_exception_test() {

		// ARRANGE
		when(fieldsRepository.findById(anyLong())).thenThrow(new RuntimeException("fail"));
		doNothing().when(helper).logError(any(), any());

		// ACT
		UIFieldV2Response response = uiFieldServiceV2.getFieldById(4L);

		// ASSERT
		assertNull(response.getData());
		verify(helper).logError(any(), any());
	}

	@Test
	void getFieldDataTypes_success_test() {

		// ARRANGE
		UIFieldsDataTypeEntityV2 entity = new UIFieldsDataTypeEntityV2();
		List<UIFieldsDataTypeEntityV2> entities = List.of(entity);
		when(uiFieldsDataTypeRepositoryV2.findAll()).thenReturn(entities);
		doNothing().when(mapper).map(any(), any());

		// ACT
		UIFieldsDataTypeResponse response = uiFieldServiceV2.getFieldDataTypes();

		// ASSERT
		assertEquals(TenantManagerConstants.SUCCESS, response.getStatus());
		assertNotNull(response.getData());
		verify(uiFieldsDataTypeRepositoryV2).findAll();
	}

}
