package com.mars.tenantmanager.services.v2;

import com.mars.tenantmanager.contract.v2.UIPageListResponse;
import com.mars.tenantmanager.contract.v2.UIPageResponse;
import com.mars.tenantmanager.contract.v2.UIPageVO;
import com.mars.tenantmanager.model.v2.PageEntityV2;
import com.mars.tenantmanager.model.v2.UiPermissionsEntityV2;
import com.mars.tenantmanager.repository.v2.PageRepositoryV2;
import com.mars.tenantmanager.repository.v2.UiPermissionRepositoryV2;
import com.mars.tenantmanager.util.TMDozerMapper;
import com.mars.tenantmanager.util.TemplatesV2ConfigUtility;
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
import static org.mockito.Mockito.anyBoolean;
import static org.mockito.Mockito.anyLong;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith({ MockitoExtension.class })
class UIPageServiceV2Tests {

	@InjectMocks
	private UIPageServiceV2 uiPageServiceV2;

	@Mock
	private TMDozerMapper mapper;

	@Mock
	private Helper helper;

	@Mock
	private PageRepositoryV2 pageRepository;

	@Mock
	private UiPermissionRepositoryV2 uiPermissionRepositoryV2;

	@Mock
	private UIPermissionServiceV2 uiPermissionServiceV2;

	@Mock
	private TemplatesV2ConfigUtility templatesV2ConfigUtility;

	@BeforeEach
	void setup_test() {
		// ARRANGE
		// No setup needed for these tests
	}

	@Test
	void savePage_success_test() {

		// ARRANGE
		UIPageVO payload = new UIPageVO();
		PageEntityV2 entity = new PageEntityV2();
		entity.setPageId(100L);
		doNothing().when(mapper).map(any(), any());
		when(pageRepository.save(any(PageEntityV2.class))).thenReturn(entity);

		// ACT
		UIPageResponse response = uiPageServiceV2.savePage(payload);

		// ASSERT
		assertEquals(TenantManagerConstants.SUCCESS, response.getStatus());
		assertEquals(100L, response.getData().getPageId());
		verify(pageRepository).save(any(PageEntityV2.class));
	}

	@Test
	void savePage_exception_test() {

		// ARRANGE
		UIPageVO payload = new UIPageVO();
		doThrow(new RuntimeException("fail")).when(mapper).map(any(), any());
		doNothing().when(helper).logError(any(), any());

		// ACT
		UIPageResponse response = uiPageServiceV2.savePage(payload);

		// ASSERT
		assertNull(response.getData());
		verify(helper).logError(any(), any());
	}

	@Test
	void getPagesByProjectId_success_test() {

		// ARRANGE
		PageEntityV2 entity = new PageEntityV2();
		entity.setPageId(200L);
		entity.setKey("A");
		List<PageEntityV2> entities = List.of(entity);
		when(pageRepository.findByProjectId(1L)).thenReturn(entities);
		doAnswer(invocation -> {
			PageEntityV2 src = invocation.getArgument(0);
			UIPageVO dest = invocation.getArgument(1);
			dest.setPageId(src.getPageId());
			dest.setKey(src.getKey());
			return null;
		}).when(mapper).map(any(PageEntityV2.class), any(UIPageVO.class), anyBoolean());
		when(templatesV2ConfigUtility.getTemplatesForPage(200L)).thenReturn(new ArrayList<>());
		List<UiPermissionsEntityV2> perms = new ArrayList<>();
		when(uiPermissionRepositoryV2.findPermissionsByObjectTypeAndId(anyLong(), eq("pagev2"))).thenReturn(perms);
		when(uiPermissionServiceV2.getUIPermissions(perms)).thenReturn(new ArrayList<>());

		// ACT
		UIPageListResponse response = uiPageServiceV2.getPagesByProjectId(1L);

		// ASSERT
		assertEquals(TenantManagerConstants.SUCCESS, response.getStatus());
		assertNotNull(response.getData());
		assertEquals("A", response.getData().getFirst().getKey());
		verify(pageRepository).findByProjectId(1L);
	}

	@Test
	void getPagesByProjectId_exception_test() {

		// ARRANGE
		when(pageRepository.findByProjectId(anyLong())).thenThrow(new RuntimeException("fail"));

		// ACT
		UIPageListResponse response = uiPageServiceV2.getPagesByProjectId(2L);

		// ASSERT
		assertEquals(TenantManagerConstants.FAIL, response.getStatus());
		assertNull(response.getData());
	}

	@Test
	void getPageById_success_test() {

		// ARRANGE
		PageEntityV2 entity = new PageEntityV2();
		entity.setPageId(300L);
		entity.setKey("B");
		when(pageRepository.findById(300L)).thenReturn(Optional.of(entity));
		doAnswer(invocation -> {
			PageEntityV2 src = invocation.getArgument(0);
			UIPageVO dest = invocation.getArgument(1);
			dest.setPageId(src.getPageId());
			dest.setKey(src.getKey());
			return null;
		}).when(mapper).map(any(PageEntityV2.class), any(UIPageVO.class), anyBoolean());
		List<UiPermissionsEntityV2> perms = new ArrayList<>();
		when(uiPermissionRepositoryV2.findPermissionsByObjectTypeAndId(300L, "pagev2")).thenReturn(perms);
		when(uiPermissionServiceV2.getUIPermissions(perms)).thenReturn(new ArrayList<>());

		// ACT
		UIPageResponse response = uiPageServiceV2.getPageById(300L);

		// ASSERT
		assertEquals(TenantManagerConstants.SUCCESS, response.getStatus());
		assertNotNull(response.getData());
		assertEquals("B", response.getData().getKey());
		verify(pageRepository).findById(300L);
	}

	@Test
	void getPageById_notFound_test() {

		// ARRANGE
		when(pageRepository.findById(400L)).thenReturn(Optional.empty());

		// ACT
		UIPageResponse response = uiPageServiceV2.getPageById(400L);

		// ASSERT
		assertEquals(TenantManagerConstants.FAIL, response.getStatus());
		assertNull(response.getData());
		verify(pageRepository).findById(400L);
	}

	@Test
	void getPageById_exception_test() {

		// ARRANGE
		when(pageRepository.findById(anyLong())).thenThrow(new RuntimeException("fail"));
		doNothing().when(helper).logError(any(), any());

		// ACT
		UIPageResponse response = uiPageServiceV2.getPageById(500L);

		// ASSERT
		assertNull(response.getData());
		verify(helper).logError(any(), any());
	}

}
