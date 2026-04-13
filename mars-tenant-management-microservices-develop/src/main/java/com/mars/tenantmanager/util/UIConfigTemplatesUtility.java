package com.mars.tenantmanager.util;

import com.mars.tenantmanager.model.v2.PageEntityV2;
import com.mars.tenantmanager.model.v2.UIFieldEntityV2;
import com.mars.tenantmanager.model.v2.UIGridColumnEntityV2;
import com.mars.tenantmanager.model.v2.UITemplatesEntityV2;
import org.apache.commons.collections.CollectionUtils;

import java.util.List;
import java.util.Optional;

public class UIConfigTemplatesUtility {

	private UIConfigTemplatesUtility() {
		// private constructor to hide public constructor
	}

	public static UIGridColumnEntityV2 getGridColumnEntityV2(List<UIGridColumnEntityV2> columnsV2, String key) {

		UIGridColumnEntityV2 gridColumnEntityV2 = null;

		if (CollectionUtils.isNotEmpty(columnsV2)) {

			Optional<UIGridColumnEntityV2> gridColumnV2 = columnsV2.stream()
					.filter(s -> s.getKey().equalsIgnoreCase(key)).findAny();

			if (gridColumnV2.isPresent()) {

				gridColumnEntityV2 = gridColumnV2.get();
			}
		}

		return gridColumnEntityV2;
	}

	public static UIFieldEntityV2 getFieldV2Entity(List<UIFieldEntityV2> fieldV2s, String key) {

		UIFieldEntityV2 fieldEntityV2 = null;

		if (CollectionUtils.isNotEmpty(fieldV2s)) {

			Optional<UIFieldEntityV2> fieldV2 = fieldV2s.stream().filter(s -> s.getKey().equalsIgnoreCase(key))
					.findAny();

			if (fieldV2.isPresent()) {

				fieldEntityV2 = fieldV2.get();
			}
		}

		return fieldEntityV2;
	}

	public static UITemplatesEntityV2 getTemplateEntity(List<UITemplatesEntityV2> templateEntities, String key) {

		UITemplatesEntityV2 templatesEntity = null;

		if (CollectionUtils.isNotEmpty(templateEntities)) {

			Optional<UITemplatesEntityV2> template = templateEntities.stream()
					.filter(s -> s.getKey().equalsIgnoreCase(key)).findAny();

			if (template.isPresent()) {

				templatesEntity = template.get();
			}
		}

		return templatesEntity;
	}

	public static PageEntityV2 getPageEntityV2(List<PageEntityV2> pageEntityList, String key) {

		PageEntityV2 pageEntity = null;
		Optional<PageEntityV2> page = pageEntityList.stream().filter(p -> p.getKey().equalsIgnoreCase(key)).findAny();

		if (page.isPresent()) {

			pageEntity = page.get();
		}

		return pageEntity;
	}

}
