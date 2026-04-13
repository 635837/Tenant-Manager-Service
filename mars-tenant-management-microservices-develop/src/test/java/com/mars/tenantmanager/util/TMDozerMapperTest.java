package com.mars.tenantmanager.util;

import com.mars.tenantmanager.contract.*;
import com.mars.tenantmanager.model.*;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class TMDozerMapperTest {

	private final TMDozerMapper mapper = new TMDozerMapper();
	private final Date date = new Date();

	@Test
	void mapEntityToVOWithAuditDates() {

		PageEntity pageEntity = getPageEntity();
		PageNewVO pageNewVO = new PageNewVO();

		mapper.map(pageEntity, pageNewVO, true);

		assertEquals(pageEntity.getPageId(), pageNewVO.getPageId());
		assertEquals(pageEntity.getCreatedOn(), Date.from(pageNewVO.getCreatedOn().toInstant()));
		assertEquals(pageEntity.getUpdatedOn(), Date.from(pageNewVO.getUpdatedOn().toInstant()));
		assertEquals(pageEntity.getCreatedBy(), pageNewVO.getCreatedBy());
		assertEquals(pageEntity.getUpdatedBy(), pageNewVO.getUpdatedBy());
		SectionEntity sectionEntity = pageEntity.getSections().getFirst();
		SectionNewVO sectionNewVO = pageNewVO.getSections().getFirst();
		assertEquals(sectionEntity.getPageId(), sectionNewVO.getPageId());
		assertEquals(sectionEntity.getCreatedOn(), Date.from(sectionNewVO.getCreatedOn().toInstant()));
		assertEquals(sectionEntity.getUpdatedOn(), Date.from(sectionNewVO.getUpdatedOn().toInstant()));
		assertEquals(sectionEntity.getCreatedBy(), sectionNewVO.getCreatedBy());
		assertEquals(sectionEntity.getUpdatedBy(), sectionNewVO.getUpdatedBy());
		UiPermissionsVO pagePermissionsVO = pageNewVO.getPermissions().getFirst();
		UiPermissionsEntity pagePermissionsEntity = pageEntity.getPermissions().getFirst();
		assertEquals(pagePermissionsEntity.getUiPermissionId(), pagePermissionsVO.getUiPermissionId());
		assertEquals(pagePermissionsEntity.getCreatedOn(), Date.from(pagePermissionsVO.getCreatedOn().toInstant()));
		assertEquals(pagePermissionsEntity.getUpdatedOn(), Date.from(pagePermissionsVO.getUpdatedOn().toInstant()));
		assertEquals(pagePermissionsEntity.getCreatedBy(), pagePermissionsVO.getCreatedBy());
		assertEquals(pagePermissionsEntity.getUpdatedBy(), pagePermissionsVO.getUpdatedBy());
		UiPermissionsVO sectionPermissionsVO = sectionNewVO.getPermissions().getFirst();
		UiPermissionsEntity sectionPermissionsEntity = sectionEntity.getPermissions().getFirst();
		assertEquals(sectionPermissionsEntity.getUiPermissionId(), sectionPermissionsVO.getUiPermissionId());
		assertEquals(sectionPermissionsEntity.getCreatedOn(), Date.from(sectionPermissionsVO.getCreatedOn().toInstant()));
		assertEquals(sectionPermissionsEntity.getUpdatedOn(), Date.from(sectionPermissionsVO.getUpdatedOn().toInstant()));
		assertEquals(sectionPermissionsEntity.getCreatedBy(), sectionPermissionsVO.getCreatedBy());
		assertEquals(sectionPermissionsEntity.getUpdatedBy(), sectionPermissionsVO.getUpdatedBy());
		FieldNewVO fieldNewVO = sectionNewVO.getFields().getFirst();
		FieldEntity fieldEntity = sectionEntity.getFields().getFirst();
		assertEquals(fieldEntity.getFieldId(), fieldNewVO.getFieldId());
		assertEquals(fieldEntity.getCreatedOn(), Date.from(fieldNewVO.getCreatedOn().toInstant()));
		assertEquals(fieldEntity.getUpdatedOn(), Date.from(fieldNewVO.getUpdatedOn().toInstant()));
		assertEquals(fieldEntity.getCreatedBy(), fieldNewVO.getCreatedBy());
		assertEquals(fieldEntity.getUpdatedBy(), fieldNewVO.getUpdatedBy());
		GridVO gridVO = sectionNewVO.getGrids().getFirst();
		GridEntity gridEntity = sectionEntity.getGrids().getFirst();
		assertEquals(gridEntity.getGridId(), gridVO.getGridId());
		assertEquals(gridEntity.getCreatedOn(), Date.from(gridVO.getCreatedOn().toInstant()));
		assertEquals(gridEntity.getUpdatedOn(), Date.from(gridVO.getUpdatedOn().toInstant()));
		assertEquals(gridEntity.getCreatedBy(), gridVO.getCreatedBy());
		assertEquals(gridEntity.getUpdatedBy(), gridVO.getUpdatedBy());
		DisplayLabelVO sectionLabelVO = sectionNewVO.getLabels().getFirst();
		DisplayLabelEntity sectionLabelEntity = sectionEntity.getLabels().getFirst();
		assertEquals(sectionLabelEntity.getDisplayLabelId(), sectionLabelVO.getDisplayLabelId());
		assertEquals(sectionLabelEntity.getCreatedOn(), Date.from(sectionLabelVO.getCreatedOn().toInstant()));
		assertEquals(sectionLabelEntity.getUpdatedOn(), Date.from(sectionLabelVO.getUpdatedOn().toInstant()));
		assertEquals(sectionLabelEntity.getCreatedBy(), sectionLabelVO.getCreatedBy());
		assertEquals(sectionLabelEntity.getUpdatedBy(), sectionLabelVO.getUpdatedBy());
		DisplayLabelVO fieldLabelVO = fieldNewVO.getLabels().getFirst();
		DisplayLabelEntity fieldLabelEntity = fieldEntity.getLabels().getFirst();
		assertEquals(fieldLabelEntity.getDisplayLabelId(), fieldLabelVO.getDisplayLabelId());
		assertEquals(fieldLabelEntity.getCreatedOn(), Date.from(fieldLabelVO.getCreatedOn().toInstant()));
		assertEquals(fieldLabelEntity.getUpdatedOn(), Date.from(fieldLabelVO.getUpdatedOn().toInstant()));
		assertEquals(fieldLabelEntity.getCreatedBy(), fieldLabelVO.getCreatedBy());
		assertEquals(fieldLabelEntity.getUpdatedBy(), fieldLabelVO.getUpdatedBy());
		DateFieldVO dateFieldVO = fieldNewVO.getDateConfig().getFirst();
		DateFieldEntity dateFieldEntity = fieldEntity.getDateConfig().getFirst();
		assertEquals(dateFieldEntity.getDateFieldId(), dateFieldVO.getDateFieldId());
		assertEquals(dateFieldEntity.getCreatedOn(), Date.from(dateFieldVO.getCreatedOn().toInstant()));
		assertEquals(dateFieldEntity.getUpdatedOn(), Date.from(dateFieldVO.getUpdatedOn().toInstant()));
		assertEquals(dateFieldEntity.getCreatedBy(), dateFieldVO.getCreatedBy());
		assertEquals(dateFieldEntity.getUpdatedBy(), dateFieldVO.getUpdatedBy());
		UiPermissionsVO fieldPermissionsVO = fieldNewVO.getPermissions().getFirst();
		UiPermissionsEntity fieldPermissionsEntity = fieldEntity.getPermissions().getFirst();
		assertEquals(fieldPermissionsEntity.getUiPermissionId(), fieldPermissionsVO.getUiPermissionId());
		assertEquals(fieldPermissionsEntity.getCreatedOn(), Date.from(fieldPermissionsVO.getCreatedOn().toInstant()));
		assertEquals(fieldPermissionsEntity.getUpdatedOn(), Date.from(fieldPermissionsVO.getUpdatedOn().toInstant()));
		assertEquals(fieldPermissionsEntity.getCreatedBy(), fieldPermissionsVO.getCreatedBy());
		assertEquals(fieldPermissionsEntity.getUpdatedBy(), fieldPermissionsVO.getUpdatedBy());
		UiPermissionsVO gridPermissionsVO = gridVO.getPermissions().getFirst();
		UiPermissionsEntity gridPermissionsEntity = gridEntity.getPermissions().getFirst();
		assertEquals(gridPermissionsEntity.getUiPermissionId(), gridPermissionsVO.getUiPermissionId());
		assertEquals(gridPermissionsEntity.getCreatedOn(), Date.from(gridPermissionsVO.getCreatedOn().toInstant()));
		assertEquals(gridPermissionsEntity.getUpdatedOn(), Date.from(gridPermissionsVO.getUpdatedOn().toInstant()));
		assertEquals(gridPermissionsEntity.getCreatedBy(), gridPermissionsVO.getCreatedBy());
		assertEquals(gridPermissionsEntity.getUpdatedBy(), gridPermissionsVO.getUpdatedBy());
		GridColumnVO gridColumnVO = gridVO.getColumns().getFirst();
		GridColumnEntity gridColumnEntity = gridEntity.getColumns().getFirst();
		assertEquals(gridColumnEntity.getGridColumnId(), gridColumnVO.getGridColumnId());
		assertEquals(gridColumnEntity.getCreatedOn(), Date.from(gridColumnVO.getCreatedOn().toInstant()));
		assertEquals(gridColumnEntity.getUpdatedOn(), Date.from(gridColumnVO.getUpdatedOn().toInstant()));
		assertEquals(gridColumnEntity.getCreatedBy(), gridColumnVO.getCreatedBy());
		assertEquals(gridColumnEntity.getUpdatedBy(), gridColumnVO.getUpdatedBy());
		UiPermissionsVO gridColumnPermissionsVO = gridColumnVO.getPermissions().getFirst();
		UiPermissionsEntity gridColumnPermissionsEntity = gridColumnEntity.getPermissions().getFirst();
		assertEquals(gridColumnPermissionsEntity.getUiPermissionId(), gridColumnPermissionsVO.getUiPermissionId());
		assertEquals(gridColumnPermissionsEntity.getCreatedOn(), Date.from(gridColumnPermissionsVO.getCreatedOn().toInstant()));
		assertEquals(gridColumnPermissionsEntity.getUpdatedOn(), Date.from(gridColumnPermissionsVO.getUpdatedOn().toInstant()));
		assertEquals(gridColumnPermissionsEntity.getCreatedBy(), gridColumnPermissionsVO.getCreatedBy());
		assertEquals(gridColumnPermissionsEntity.getUpdatedBy(), gridColumnPermissionsVO.getUpdatedBy());
		GridColumnPropertiesVO gridColumnPropertiesVO = gridColumnVO.getProperties().getFirst();
		GridColumnPropertiesEntity gridColumnPropertiesEntity = gridColumnEntity.getProperties().getFirst();
		assertEquals(gridColumnPropertiesEntity.getGridColumnPropertyId(), gridColumnPropertiesVO.getGridColumnPropertyId());
		assertEquals(gridColumnPropertiesEntity.getCreatedOn(), Date.from(gridColumnPropertiesVO.getCreatedOn().toInstant()));
		assertEquals(gridColumnPropertiesEntity.getUpdatedOn(), Date.from(gridColumnPropertiesVO.getUpdatedOn().toInstant()));
		assertEquals(gridColumnPropertiesEntity.getCreatedBy(), gridColumnPropertiesVO.getCreatedBy());
		assertEquals(gridColumnPropertiesEntity.getUpdatedBy(), gridColumnPropertiesVO.getUpdatedBy());
	}

	@Test
	void testMapVOToEntityWithoutAuditFields() {

		PageNewVO pageNewVO = new PageNewVO();
		mapper.map(getPageEntity(), pageNewVO, true);
		PageEntity pageEntity = new PageEntity();
		mapper.map(pageNewVO, pageEntity);

		assertEquals(pageEntity.getPageId(), pageNewVO.getPageId());
		assertNull(pageEntity.getCreatedOn());
		assertNull(pageEntity.getUpdatedOn());
		assertNull(pageEntity.getCreatedBy());
		assertNull(pageEntity.getUpdatedBy());
		SectionEntity sectionEntity = pageEntity.getSections().getFirst();
		SectionNewVO sectionNewVO = pageNewVO.getSections().getFirst();
		assertEquals(sectionEntity.getSectionId(), sectionNewVO.getSectionId());
		assertNull(sectionEntity.getCreatedOn());
		assertNull(sectionEntity.getUpdatedOn());
		assertNull(sectionEntity.getCreatedBy());
		assertNull(sectionEntity.getUpdatedBy());
		UiPermissionsVO pagePermissionsVO = pageNewVO.getPermissions().getFirst();
		UiPermissionsEntity pagePermissionsEntity = pageEntity.getPermissions().getFirst();
		assertEquals(pagePermissionsEntity.getUiPermissionId(), pagePermissionsVO.getUiPermissionId());
		assertNull(pagePermissionsEntity.getCreatedOn());
		assertNull(pagePermissionsEntity.getUpdatedOn());
		assertNull(pagePermissionsEntity.getCreatedBy());
		assertNull(pagePermissionsEntity.getUpdatedBy());
		UiPermissionsVO sectionPermissionsVO = sectionNewVO.getPermissions().getFirst();
		UiPermissionsEntity sectionPermissionsEntity = sectionEntity.getPermissions().getFirst();
		assertEquals(sectionPermissionsEntity.getUiPermissionId(), sectionPermissionsVO.getUiPermissionId());
		assertNull(sectionPermissionsEntity.getCreatedOn());
		assertNull(sectionPermissionsEntity.getUpdatedOn());
		assertNull(sectionPermissionsEntity.getCreatedBy());
		assertNull(sectionPermissionsEntity.getUpdatedBy());
		FieldNewVO fieldNewVO = sectionNewVO.getFields().getFirst();
		FieldEntity fieldEntity = sectionEntity.getFields().getFirst();
		assertEquals(fieldEntity.getFieldId(), fieldNewVO.getFieldId());
		assertNull(fieldEntity.getCreatedOn());
		assertNull(fieldEntity.getUpdatedOn());
		assertNull(fieldEntity.getCreatedBy());
		assertNull(fieldEntity.getUpdatedBy());
		GridVO gridVO = sectionNewVO.getGrids().getFirst();
		GridEntity gridEntity = sectionEntity.getGrids().getFirst();
		assertEquals(gridEntity.getGridId(), gridVO.getGridId());
		assertNull(gridEntity.getCreatedOn());
		assertNull(gridEntity.getUpdatedOn());
		assertNull(gridEntity.getCreatedBy());
		assertNull(gridEntity.getUpdatedBy());
		DisplayLabelVO sectionLabelVO = sectionNewVO.getLabels().getFirst();
		DisplayLabelEntity sectionLabelEntity = sectionEntity.getLabels().getFirst();
		assertEquals(sectionLabelEntity.getDisplayLabelId(), sectionLabelVO.getDisplayLabelId());
		assertNull(sectionLabelEntity.getCreatedOn());
		assertNull(sectionLabelEntity.getUpdatedOn());
		assertNull(sectionLabelEntity.getCreatedBy());
		assertNull(sectionLabelEntity.getUpdatedBy());
		DisplayLabelVO fieldLabelVO = fieldNewVO.getLabels().getFirst();
		DisplayLabelEntity fieldLabelEntity = fieldEntity.getLabels().getFirst();
		assertEquals(fieldLabelEntity.getDisplayLabelId(), fieldLabelVO.getDisplayLabelId());
		assertNull(fieldLabelEntity.getCreatedOn());
		assertNull(fieldLabelEntity.getUpdatedOn());
		assertNull(fieldLabelEntity.getCreatedBy());
		assertNull(fieldLabelEntity.getUpdatedBy());
		DateFieldVO dateFieldVO = fieldNewVO.getDateConfig().getFirst();
		DateFieldEntity dateFieldEntity = fieldEntity.getDateConfig().getFirst();
		assertEquals(dateFieldEntity.getDateFieldId(), dateFieldVO.getDateFieldId());
		assertNull(dateFieldEntity.getCreatedOn());
		assertNull(dateFieldEntity.getUpdatedOn());
		assertNull(dateFieldEntity.getCreatedBy());
		assertNull(dateFieldEntity.getUpdatedBy());
		UiPermissionsVO fieldPermissionsVO = fieldNewVO.getPermissions().getFirst();
		UiPermissionsEntity fieldPermissionsEntity = fieldEntity.getPermissions().getFirst();
		assertEquals(fieldPermissionsEntity.getUiPermissionId(), fieldPermissionsVO.getUiPermissionId());
		assertNull(fieldPermissionsEntity.getCreatedOn());
		assertNull(fieldPermissionsEntity.getUpdatedOn());
		assertNull(fieldPermissionsEntity.getCreatedBy());
		assertNull(fieldPermissionsEntity.getUpdatedBy());
		UiPermissionsVO gridPermissionsVO = gridVO.getPermissions().getFirst();
		UiPermissionsEntity gridPermissionsEntity = gridEntity.getPermissions().getFirst();
		assertEquals(gridPermissionsEntity.getUiPermissionId(), gridPermissionsVO.getUiPermissionId());
		assertNull(gridPermissionsEntity.getCreatedOn());
		assertNull(gridPermissionsEntity.getUpdatedOn());
		assertNull(gridPermissionsEntity.getCreatedBy());
		assertNull(gridPermissionsEntity.getUpdatedBy());
		GridColumnVO gridColumnVO = gridVO.getColumns().getFirst();
		GridColumnEntity gridColumnEntity = gridEntity.getColumns().getFirst();
		assertEquals(gridColumnEntity.getGridColumnId(), gridColumnVO.getGridColumnId());
		assertNull(gridColumnEntity.getCreatedOn());
		assertNull(gridColumnEntity.getUpdatedOn());
		assertNull(gridColumnEntity.getCreatedBy());
		assertNull(gridColumnEntity.getUpdatedBy());
		UiPermissionsVO gridColumnPermissionsVO = gridColumnVO.getPermissions().getFirst();
		UiPermissionsEntity gridColumnPermissionsEntity = gridColumnEntity.getPermissions().getFirst();
		assertEquals(gridColumnPermissionsEntity.getUiPermissionId(), gridColumnPermissionsVO.getUiPermissionId());
		assertNull(gridColumnPermissionsEntity.getCreatedOn());
		assertNull(gridColumnPermissionsEntity.getUpdatedOn());
		assertNull(gridColumnPermissionsEntity.getCreatedBy());
		assertNull(gridColumnPermissionsEntity.getUpdatedBy());
		GridColumnPropertiesVO gridColumnPropertiesVO = gridColumnVO.getProperties().getFirst();
		GridColumnPropertiesEntity gridColumnPropertiesEntity = gridColumnEntity.getProperties().getFirst();
		assertEquals(gridColumnPropertiesEntity.getGridColumnPropertyId(), gridColumnPropertiesVO.getGridColumnPropertyId());
		assertNull(gridColumnPropertiesEntity.getCreatedOn());
		assertNull(gridColumnPropertiesEntity.getUpdatedOn());
		assertNull(gridColumnPropertiesEntity.getCreatedBy());
		assertNull(gridColumnPropertiesEntity.getUpdatedBy());
	}

	private PageEntity getPageEntity() {

		PageEntity pageEntity = new PageEntity();
		pageEntity.setProjectId(1L);
		pageEntity.setPageId(1L);
		pageEntity.setName("testPage");
		pageEntity.setKey("pageKey");
		pageEntity.setCreatedOn(date);
		pageEntity.setCreatedBy("testUser");
		pageEntity.setUpdatedOn(date);
		pageEntity.setUpdatedBy("testUser");
		pageEntity.setSections(getSections());
		pageEntity.setPermissions(getPermissions(1L, "page", pageEntity.getPageId()));
		return pageEntity;
	}

	private List<UiPermissionsEntity> getPermissions(Long id, String objectType, Long objectId) {

		List<UiPermissionsEntity> permissionsEntities = new ArrayList<>();
		UiPermissionsEntity permissionsEntity = new UiPermissionsEntity();
		permissionsEntity.setUiPermissionId(id);
		permissionsEntity.setPermissionGroupId(1L);
		permissionsEntity.setWrite(true);
		permissionsEntity.setRead(true);
		permissionsEntity.setApplyMask(true);
		permissionsEntity.setCreatedOn(date);
		permissionsEntity.setCreatedBy("testUser");
		permissionsEntity.setUpdatedOn(date);
		permissionsEntity.setUpdatedBy("testUser");
		permissionsEntity.setObjectId(objectId);
		permissionsEntity.setObjectType(objectType);
		permissionsEntities.add(permissionsEntity);
		return permissionsEntities;
	}

	private List<SectionEntity> getSections() {

		List<SectionEntity> sectionEntities = new ArrayList<>();
		SectionEntity sectionEntity = new SectionEntity();
		sectionEntity.setSectionId(1L);
		sectionEntity.setName("testSection");
		sectionEntity.setKey("sectionKey");
		sectionEntity.setCreatedOn(date);
		sectionEntity.setCreatedBy("testUser");
		sectionEntity.setUpdatedOn(date);
		sectionEntity.setUpdatedBy("testUser");
		sectionEntity.setPermissions(getPermissions(2L, "section", sectionEntity.getSectionId()));
		sectionEntity.setFields(getFields(sectionEntity.getSectionId()));
		sectionEntity.setLabels(getLabels(1L, sectionEntity.getSectionId(), null, "Test Section"));
		sectionEntity.setGrids(getGrids(sectionEntity.getSectionId()));
		sectionEntities.add(sectionEntity);
		return sectionEntities;
	}

	private List<GridEntity> getGrids(Long sectionId) {

		List<GridEntity> gridEntities = new ArrayList<>();
		GridEntity gridEntity = new GridEntity();
		gridEntity.setGridId(1L);
		gridEntity.setSectionId(sectionId);
		gridEntity.setName("testGrid");
		gridEntity.setKey("gridKey");
		gridEntity.setCreatedOn(date);
		gridEntity.setCreatedBy("testUser");
		gridEntity.setUpdatedOn(date);
		gridEntity.setUpdatedBy("testUser");
		gridEntity.setPermissions(getPermissions(4L, "grid", gridEntity.getGridId()));
		gridEntity.setColumns(getGridColumns(gridEntity.getGridId()));
		gridEntities.add(gridEntity);
		return gridEntities;
	}

	private List<GridColumnEntity> getGridColumns(Long gridId) {

		List<GridColumnEntity> gridColumnEntities = new ArrayList<>();
		GridColumnEntity gridColumnEntity = new GridColumnEntity();
		gridColumnEntity.setGridColumnId(1L);
		gridColumnEntity.setGridId(gridId);
		gridColumnEntity.setUniqueKey("columnKey");
		gridColumnEntity.setColumnLabel("gridColumn");
		gridColumnEntity.setCreatedOn(date);
		gridColumnEntity.setCreatedBy("testUser");
		gridColumnEntity.setUpdatedOn(date);
		gridColumnEntity.setUpdatedBy("testUser");
		gridColumnEntity.setPermissions(getPermissions(5L, "column", gridColumnEntity.getGridColumnId()));
		gridColumnEntity.setProperties(getProperties(gridColumnEntity.getGridColumnId()));
		gridColumnEntities.add(gridColumnEntity);
		return gridColumnEntities;
	}

	private List<GridColumnPropertiesEntity> getProperties(Long gridColumnId) {

		List<GridColumnPropertiesEntity> gridColumnPropertiesEntities = new ArrayList<>();
		GridColumnPropertiesEntity columnPropertiesEntity = new GridColumnPropertiesEntity();
		columnPropertiesEntity.setGridColumnPropertyId(1L);
		columnPropertiesEntity.setGridColumnId(gridColumnId);
		columnPropertiesEntity.setPropertyPosition(1);
		columnPropertiesEntity.setValue("column");
		columnPropertiesEntity.setCreatedOn(date);
		columnPropertiesEntity.setCreatedBy("testUser");
		columnPropertiesEntity.setUpdatedOn(date);
		columnPropertiesEntity.setUpdatedBy("testUser");
		gridColumnPropertiesEntities.add(columnPropertiesEntity);
		return gridColumnPropertiesEntities;
	}

	private List<DisplayLabelEntity> getLabels(Long labelId, Long sectionId, Long fieldId, String label) {

		List<DisplayLabelEntity> displayLabelEntities = new ArrayList<>();
		DisplayLabelEntity displayLabelEntity = new DisplayLabelEntity();
		displayLabelEntity.setDisplayLabelId(labelId);
		displayLabelEntity.setSectionId(sectionId);
		displayLabelEntity.setFieldId(fieldId);
		displayLabelEntity.setValue(label);
		displayLabelEntity.setCreatedOn(date);
		displayLabelEntity.setCreatedBy("testUser");
		displayLabelEntity.setUpdatedOn(date);
		displayLabelEntity.setUpdatedBy("testUser");
		displayLabelEntities.add(displayLabelEntity);
		return displayLabelEntities;
	}

	private List<FieldEntity> getFields(Long sectionId) {

		List<FieldEntity> fieldEntities = new ArrayList<>();
		FieldEntity fieldEntity = new FieldEntity();
		fieldEntity.setFieldId(1L);
		fieldEntity.setSectionId(sectionId);
		fieldEntity.setName("testField");
		fieldEntity.setKey("fieldKey");
		fieldEntity.setCreatedOn(date);
		fieldEntity.setCreatedBy("testUser");
		fieldEntity.setUpdatedOn(date);
		fieldEntity.setUpdatedBy("testUser");
		fieldEntity.setPermissions(getPermissions(3L, "field", fieldEntity.getFieldId()));
		fieldEntity.setDateConfig(getDateConfig(fieldEntity.getFieldId()));
		fieldEntity.setLabels(getLabels(2L, null, fieldEntity.getFieldId(), "Test Field"));
		fieldEntities.add(fieldEntity);
		return fieldEntities;
	}

	private List<DateFieldEntity> getDateConfig(Long fieldId) {

		List<DateFieldEntity> dateFieldEntities = new ArrayList<>();
		DateFieldEntity dateFieldEntity = new DateFieldEntity();
		dateFieldEntity.setFieldId(fieldId);
		dateFieldEntity.setDateFieldId(1L);
		dateFieldEntity.setDateDisplayFormat("mm/dd/yyyy");
		dateFieldEntity.setDisablePast(true);
		dateFieldEntity.setCreatedOn(date);
		dateFieldEntity.setCreatedBy("testUser");
		dateFieldEntity.setUpdatedOn(date);
		dateFieldEntity.setUpdatedBy("testUser");
		dateFieldEntities.add(dateFieldEntity);
		return dateFieldEntities;
	}
}
