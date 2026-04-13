package com.mars.tenantmanager.util;

import com.mars.tenantmanager.contract.v2.UITemplatesVO;
import com.mars.tenantmanager.model.v2.UITemplatesEntityV2;
import com.mars.tenantmanager.repository.v2.UITemplatesRepositoryV2;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class TemplatesV2ConfigUtility {

	private final TMDozerMapper tmDozerMapper;

	private final UITemplatesRepositoryV2 uiTemplatesRepositoryV2;

	public List<UITemplatesVO> getTemplatesForPage(Long pageId) {

		ArrayList<UITemplatesVO> templates = new ArrayList<>();

		try {

			List<UITemplatesEntityV2> templatesEntityV2s = uiTemplatesRepositoryV2.findByPageId(pageId);

			if (!templatesEntityV2s.isEmpty()) {

				templatesEntityV2s.forEach(templatesEntityV2 -> {

					UITemplatesVO templatesVO = new UITemplatesVO();
					tmDozerMapper.map(templatesEntityV2, templatesVO);
					templates.add(templatesVO);
				});

				templates.sort(Comparator.comparing(UITemplatesVO::getKey));
			}

		} catch (Exception e) {

			log.error("Error in getting templates for a Page {}, {}", e.getMessage(), e.getLocalizedMessage());
		}

		return templates;
	}

}
