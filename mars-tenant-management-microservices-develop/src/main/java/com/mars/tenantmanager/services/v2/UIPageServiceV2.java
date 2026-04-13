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
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class UIPageServiceV2 {

	private final TMDozerMapper mapper;

	private final Helper helper;

	private final PageRepositoryV2 pageRepository;

	private final UiPermissionRepositoryV2 uiPermissionRepositoryV2;

	private final UIPermissionServiceV2 uiPermissionServiceV2;

	private final TemplatesV2ConfigUtility templatesV2ConfigUtility;

	public UIPageResponse savePage(UIPageVO payload) {

		UIPageResponse pageResponse = new UIPageResponse();

		try {

			PageEntityV2 pageEntity = new PageEntityV2();
			mapper.map(payload, pageEntity);
			pageEntity = pageRepository.save(pageEntity);
			payload.setPageId(pageEntity.getPageId());
			pageResponse.setData(payload);
			pageResponse.setStatus(TenantManagerConstants.SUCCESS);

		} catch (Exception ex) {

			helper.logError(ex, pageResponse);
		}

		return pageResponse;
	}

	public UIPageListResponse getPagesByProjectId(Long projectId) {

		UIPageListResponse pagesResponse = new UIPageListResponse();

		try {

			List<PageEntityV2> pageEntityList = pageRepository.findByProjectId(projectId);
			ArrayList<UIPageVO> pages = new ArrayList<>();

			pageEntityList.forEach(pageEntityV2 -> {

				UIPageVO pageVO = new UIPageVO();
				mapper.map(pageEntityV2, pageVO, true);
				pageVO.setTemplates(templatesV2ConfigUtility.getTemplatesForPage(pageEntityV2.getPageId()));
				List<UiPermissionsEntityV2> uiPermissionsEntityV2Pages = uiPermissionRepositoryV2.findPermissionsByObjectTypeAndId(
						pageVO.getPageId(), "pagev2");
				pageVO.setPermissions(uiPermissionServiceV2.getUIPermissions(uiPermissionsEntityV2Pages));
				pages.add(pageVO);
			});

			pages.sort(Comparator.comparing(UIPageVO::getKey));
			pagesResponse.setData(pages);
			pagesResponse.setStatus(TenantManagerConstants.SUCCESS);

		} catch (Exception ex) {

			log.error("PageService error {}, {}", ex.getMessage(), ex.getLocalizedMessage());
			pagesResponse.setStatus(TenantManagerConstants.FAIL);
		}

		return pagesResponse;
	}

	public UIPageResponse getPageById(Long pageId) {

		UIPageResponse pageResponse = new UIPageResponse();

		try {

			PageEntityV2 pageEntity = pageRepository.findById(pageId).orElse(null);

			if (pageEntity != null) {

				UIPageVO pageVO = new UIPageVO();
				mapper.map(pageEntity, pageVO, true);
				List<UiPermissionsEntityV2> uiPermissionsEntityV2Pages = uiPermissionRepositoryV2.findPermissionsByObjectTypeAndId(
						pageId, "pagev2");
				pageVO.setPermissions(uiPermissionServiceV2.getUIPermissions(uiPermissionsEntityV2Pages));
				pageResponse.setData(pageVO);
				pageResponse.setStatus(TenantManagerConstants.SUCCESS);

			} else {

				pageResponse.setStatus(TenantManagerConstants.FAIL);
			}

		} catch (Exception ex) {

			helper.logError(ex, pageResponse);
		}

		return pageResponse;
	}

}
