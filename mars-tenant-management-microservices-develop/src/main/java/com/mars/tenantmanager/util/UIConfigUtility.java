package com.mars.tenantmanager.util;

import com.mars.tenantmanager.model.*;
import org.apache.commons.collections.CollectionUtils;

import java.util.List;
import java.util.Optional;

public class UIConfigUtility {

	private UIConfigUtility() {
		// private constructor to hide public constructor
	}

	public static UiPermissionsEntity getUiPermissionEntity(List<UiPermissionsEntity> uiPermissionsEntities,
			Long permissionGroupId, String objectType) {

		UiPermissionsEntity uiPermissionsEntity = null;

		if (CollectionUtils.isNotEmpty(uiPermissionsEntities)) {

			Optional<UiPermissionsEntity> uiPermission = uiPermissionsEntities.stream().filter(
					s -> s.getPermissionGroupId().equals(permissionGroupId) && s.getObjectType().equals(objectType))
					.findAny();

			if (uiPermission.isPresent()) {

				uiPermissionsEntity = uiPermission.get();
			}
		}

		return uiPermissionsEntity;
	}

	public static GridColumnPropertiesEntity getPropertiesEntity(List<GridColumnPropertiesEntity> properties,
			String value) {

		GridColumnPropertiesEntity propertiesEntity = null;

		if (CollectionUtils.isNotEmpty(properties)) {

			Optional<GridColumnPropertiesEntity> label = properties.stream()
					.filter(s -> s.getValue().equalsIgnoreCase(value)).findAny();

			if (label.isPresent()) {

				propertiesEntity = label.get();
			}
		}

		return propertiesEntity;
	}

	public static GridColumnEntity getGridColumnEntity(List<GridColumnEntity> columns, String key) {

		GridColumnEntity gridColumnEntity = null;

		if (CollectionUtils.isNotEmpty(columns)) {

			Optional<GridColumnEntity> gridColumn = columns.stream().filter(s -> s.getUniqueKey().equalsIgnoreCase(key))
					.findAny();

			if (gridColumn.isPresent()) {

				gridColumnEntity = gridColumn.get();
			}
		}

		return gridColumnEntity;
	}

	public static DisplayLabelEntity getDisplayLabelEntity(List<DisplayLabelEntity> labels, String languageCode) {

		DisplayLabelEntity displayLabelEntity = null;

		if (CollectionUtils.isNotEmpty(labels)) {

			Optional<DisplayLabelEntity> label = labels.stream()
					.filter(s -> s.getLanguageCode().equalsIgnoreCase(languageCode)).findAny();

			if (label.isPresent()) {

				displayLabelEntity = label.get();
			}
		}

		return displayLabelEntity;
	}

	public static GridEntity getGridEntity(List<GridEntity> grids, String key) {

		GridEntity gridEntity = null;

		if (CollectionUtils.isNotEmpty(grids)) {

			Optional<GridEntity> grid = grids.stream().filter(s -> s.getKey().equalsIgnoreCase(key)).findAny();

			if (grid.isPresent()) {

				gridEntity = grid.get();
			}
		}

		return gridEntity;
	}

	public static FieldEntity getFieldEntity(List<FieldEntity> fields, String key) {

		FieldEntity fieldEntity = null;

		if (CollectionUtils.isNotEmpty(fields)) {

			Optional<FieldEntity> field = fields.stream().filter(s -> s.getKey().equalsIgnoreCase(key)).findAny();

			if (field.isPresent()) {

				fieldEntity = field.get();
			}
		}

		return fieldEntity;
	}

	public static SectionEntity getSectionEntity(List<SectionEntity> sectionEntities, String key) {

		SectionEntity sectionEntity = null;

		if (CollectionUtils.isNotEmpty(sectionEntities)) {

			Optional<SectionEntity> section = sectionEntities.stream().filter(s -> s.getKey().equalsIgnoreCase(key))
					.findAny();

			if (section.isPresent()) {

				sectionEntity = section.get();
			}
		}

		return sectionEntity;
	}

	public static PageEntity getPageEntity(List<PageEntity> pageEntityList, String key) {

		PageEntity pageEntity = null;
		Optional<PageEntity> page = pageEntityList.stream().filter(p -> p.getKey().equalsIgnoreCase(key)).findAny();

		if (page.isPresent()) {

			pageEntity = page.get();
		}

		return pageEntity;
	}

}
