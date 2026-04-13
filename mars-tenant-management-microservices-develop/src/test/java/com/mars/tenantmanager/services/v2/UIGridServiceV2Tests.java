package com.mars.tenantmanager.services.v2;

import com.mars.tenantmanager.contract.v2.UIGridColumnV2Response;
import com.mars.tenantmanager.contract.v2.UIGridColumnV2VO;
import com.mars.tenantmanager.contract.v2.UIGridV2Response;
import com.mars.tenantmanager.contract.v2.UIGridV2VO;
import com.mars.tenantmanager.model.v2.UIGridColumnEntityV2;
import com.mars.tenantmanager.model.v2.UIGridEntityV2;
import com.mars.tenantmanager.model.v2.UiPermissionsEntityV2;
import com.mars.tenantmanager.repository.v2.UIGridColumnRepositoryV2;
import com.mars.tenantmanager.repository.v2.UIGridsRepositoryV2;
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
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.anyLong;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith({ MockitoExtension.class })
class UIGridServiceV2Tests {

	@InjectMocks
	private UIGridServiceV2 uiGridServiceV2;

	@Mock
	private TMDozerMapper mapper;

	@Mock
	private Helper helper;

	@Mock
	private UIGridsRepositoryV2 gridsRepository;

	@Mock
	private UIGridColumnRepositoryV2 gridColumnRepository;

	@Mock
	private UiPermissionRepositoryV2 uiPermissionRepositoryV2;

	@Mock
	private UIPermissionServiceV2 uiPermissionServiceV2;

	@BeforeEach
	void setup_test() {
		// ARRANGE
		// No setup needed for these tests
	}

	@Test
	void saveGrid_success_test() {

		// ARRANGE
		UIGridV2VO payload = new UIGridV2VO();
		UIGridEntityV2 entity = new UIGridEntityV2();
		entity.setGridId(10L);
		doNothing().when(mapper).map(any(), any());
		when(gridsRepository.save(any(UIGridEntityV2.class))).thenReturn(entity);

		// ACT
		UIGridV2Response response = uiGridServiceV2.saveGrid(payload);

		// ASSERT
		assertEquals(TenantManagerConstants.SUCCESS, response.getStatus());
		assertEquals(10L, response.getData().getGridId());
		verify(gridsRepository).save(any(UIGridEntityV2.class));
	}

	@Test
	void saveGrid_exception_test() {

		// ARRANGE
		UIGridV2VO payload = new UIGridV2VO();
		doThrow(new RuntimeException("fail")).when(mapper).map(any(), any());
		doNothing().when(helper).logError(any(), any());

		// ACT
		UIGridV2Response response = uiGridServiceV2.saveGrid(payload);

		// ASSERT
		assertEquals(TenantManagerConstants.FAIL, response.getStatus());
		assertNull(response.getData());
		verify(helper).logError(any(), any());
	}

	@Test
	void getGridById_success_test() {

		// ARRANGE
		UIGridEntityV2 entity = new UIGridEntityV2();
		entity.setGridId(20L);
		entity.setKey("gridKey");
		when(gridsRepository.findById(20L)).thenReturn(Optional.of(entity));
		doAnswer(invocation -> {
			UIGridEntityV2 src = invocation.getArgument(0);
			UIGridV2VO dest = invocation.getArgument(1);
			dest.setGridId(src.getGridId());
			dest.setKey(src.getKey());
			return null;
		}).when(mapper).map(any(UIGridEntityV2.class), any(UIGridV2VO.class));
		List<UiPermissionsEntityV2> gridPerms = new ArrayList<>();
		when(uiPermissionRepositoryV2.findPermissionsByObjectTypeAndId(anyLong(), eq("gridv2"))).thenReturn(gridPerms);
		when(uiPermissionServiceV2.getUIPermissions(gridPerms)).thenReturn(new ArrayList<>());
		UIGridColumnEntityV2 colEntity = new UIGridColumnEntityV2();
		colEntity.setGridColumnId(30L);
		colEntity.setKey("colKey");
		List<UIGridColumnEntityV2> colEntities = List.of(colEntity);
		when(gridColumnRepository.findByGridId(20L)).thenReturn(colEntities);
		doAnswer(invocation -> {
			UIGridColumnEntityV2 src = invocation.getArgument(0);
			UIGridColumnV2VO dest = invocation.getArgument(1);
			dest.setGridColumnId(src.getGridColumnId());
			dest.setKey(src.getKey());
			return null;
		}).when(mapper).map(any(UIGridColumnEntityV2.class), any(UIGridColumnV2VO.class));
		List<UiPermissionsEntityV2> colPerms = new ArrayList<>();
		when(uiPermissionRepositoryV2.findPermissionsByObjectTypeAndId(anyLong(), eq("columnv2"))).thenReturn(colPerms);
		when(uiPermissionServiceV2.getUIPermissions(colPerms)).thenReturn(new ArrayList<>());

		// ACT
		UIGridV2Response response = uiGridServiceV2.getGridById(20L);

		// ASSERT
		assertEquals(TenantManagerConstants.SUCCESS, response.getStatus());
		assertNotNull(response.getData());
		assertEquals(20L, response.getData().getGridId());
		assertEquals("gridKey", response.getData().getKey());
		assertNotNull(response.getData().getGridColumns());
		verify(gridsRepository).findById(20L);
		verify(gridColumnRepository).findByGridId(20L);
	}

	@Test
	void getGridById_notFound_test() {

		// ARRANGE
		when(gridsRepository.findById(21L)).thenReturn(Optional.empty());

		// ACT
		UIGridV2Response response = uiGridServiceV2.getGridById(21L);

		// ASSERT
		assertEquals(TenantManagerConstants.FAIL, response.getStatus());
		assertNull(response.getData());
		verify(gridsRepository).findById(21L);
	}

	@Test
	void getGridById_exception_test() {

		// ARRANGE
		when(gridsRepository.findById(anyLong())).thenThrow(new RuntimeException("fail"));
		doNothing().when(helper).logError(any(), any());

		// ACT
		UIGridV2Response response = uiGridServiceV2.getGridById(22L);

		// ASSERT
		assertEquals(TenantManagerConstants.FAIL, response.getStatus());
		assertNull(response.getData());
		verify(helper).logError(any(), any());
	}

	@Test
	void saveGridColumn_success_test() {

		// ARRANGE
		UIGridColumnV2VO payload = new UIGridColumnV2VO();
		UIGridColumnEntityV2 entity = new UIGridColumnEntityV2();
		entity.setGridColumnId(40L);
		doNothing().when(mapper).map(any(), any());
		when(gridColumnRepository.save(any(UIGridColumnEntityV2.class))).thenReturn(entity);

		// ACT
		UIGridColumnV2Response response = uiGridServiceV2.saveGridColumn(payload);

		// ASSERT
		assertEquals(TenantManagerConstants.SUCCESS, response.getStatus());
		assertEquals(40L, response.getData().getGridColumnId());
		verify(gridColumnRepository).save(any(UIGridColumnEntityV2.class));
	}

	@Test
	void saveGridColumn_exception_test() {

		// ARRANGE
		UIGridColumnV2VO payload = new UIGridColumnV2VO();
		doThrow(new RuntimeException("fail")).when(mapper).map(any(), any());
		doNothing().when(helper).logError(any(), any());

		// ACT
		UIGridColumnV2Response response = uiGridServiceV2.saveGridColumn(payload);

		// ASSERT
		assertEquals(TenantManagerConstants.FAIL, response.getStatus());
		assertNull(response.getData());
		verify(helper).logError(any(), any());
	}

	@Test
	void getGridColumnById_success_test() {

		// ARRANGE
		UIGridColumnEntityV2 entity = new UIGridColumnEntityV2();
		entity.setGridColumnId(50L);
		entity.setKey("colKey");
		when(gridColumnRepository.findById(50L)).thenReturn(Optional.of(entity));
		doAnswer(invocation -> {
			UIGridColumnEntityV2 src = invocation.getArgument(0);
			UIGridColumnV2VO dest = invocation.getArgument(1);
			dest.setGridColumnId(src.getGridColumnId());
			dest.setKey(src.getKey());
			return null;
		}).when(mapper).map(any(UIGridColumnEntityV2.class), any(UIGridColumnV2VO.class));
		List<UiPermissionsEntityV2> perms = new ArrayList<>();
		when(uiPermissionRepositoryV2.findPermissionsByObjectTypeAndId(anyLong(), eq("columnv2"))).thenReturn(perms);
		when(uiPermissionServiceV2.getUIPermissions(perms)).thenReturn(new ArrayList<>());

		// ACT
		UIGridColumnV2Response response = uiGridServiceV2.getGridColumnById(50L);

		// ASSERT
		assertEquals(TenantManagerConstants.SUCCESS, response.getStatus());
		assertNotNull(response.getData());
		assertEquals(50L, response.getData().getGridColumnId());
		assertEquals("colKey", response.getData().getKey());
		verify(gridColumnRepository).findById(50L);
	}

	@Test
	void getGridColumnById_notFound_test() {

		// ARRANGE
		when(gridColumnRepository.findById(51L)).thenReturn(Optional.empty());

		// ACT
		UIGridColumnV2Response response = uiGridServiceV2.getGridColumnById(51L);

		// ASSERT
		assertEquals(TenantManagerConstants.FAIL, response.getStatus());
		assertNull(response.getData());
		verify(gridColumnRepository).findById(51L);
	}

	@Test
	void getGridColumnById_exception_test() {

		// ARRANGE
		when(gridColumnRepository.findById(anyLong())).thenThrow(new RuntimeException("fail"));
		doNothing().when(helper).logError(any(), any());

		// ACT
		UIGridColumnV2Response response = uiGridServiceV2.getGridColumnById(52L);

		// ASSERT
		assertEquals(TenantManagerConstants.FAIL, response.getStatus());
		assertNull(response.getData());
		verify(helper).logError(any(), any());
	}

}
