package com.mars.tenantmanager.util;

import com.mars.tenantmanager.contract.BusinessDaysVO;
import com.mars.tenantmanager.contract.BusinessUnitConfigVO;
import com.mars.tenantmanager.contract.BusinessUnitListVO;
import com.mars.tenantmanager.contract.BusinessUnitVO;
import com.mars.tenantmanager.contract.DateFieldVO;
import com.mars.tenantmanager.contract.DisplayLabelVO;
import com.mars.tenantmanager.contract.FieldNewVO;
import com.mars.tenantmanager.contract.GridColumnPropertiesVO;
import com.mars.tenantmanager.contract.GridColumnVO;
import com.mars.tenantmanager.contract.GridVO;
import com.mars.tenantmanager.contract.HolidayVO;
import com.mars.tenantmanager.contract.LinkLibraryPayloadVo;
import com.mars.tenantmanager.contract.MicroServiceEndpointVO;
import com.mars.tenantmanager.contract.PageNewVO;
import com.mars.tenantmanager.contract.PermissionGroupVO;
import com.mars.tenantmanager.contract.PermissionRoleResponse;
import com.mars.tenantmanager.contract.ProjectContact;
import com.mars.tenantmanager.contract.ProjectContactEventVO;
import com.mars.tenantmanager.contract.ProjectRequest;
import com.mars.tenantmanager.contract.ProjectRoleEndpointVO;
import com.mars.tenantmanager.contract.ProjectRolePermissionVO;
import com.mars.tenantmanager.contract.ProjectRoleRequest;
import com.mars.tenantmanager.contract.ProjectRoleResponse;
import com.mars.tenantmanager.contract.ProjectRoleVO;
import com.mars.tenantmanager.contract.ProjectRolesVO;
import com.mars.tenantmanager.contract.ProjectStandaloneResponse;
import com.mars.tenantmanager.contract.ProjectStatus;
import com.mars.tenantmanager.contract.ProjectVO;
import com.mars.tenantmanager.contract.SectionConfigVO;
import com.mars.tenantmanager.contract.SectionNewVO;
import com.mars.tenantmanager.contract.StaffEventVO;
import com.mars.tenantmanager.contract.StaffRequest;
import com.mars.tenantmanager.contract.StaffVO;
import com.mars.tenantmanager.contract.TeamRequest;
import com.mars.tenantmanager.contract.TeamUserVO;
import com.mars.tenantmanager.contract.TeamVO;
import com.mars.tenantmanager.contract.TransactionsVO;
import com.mars.tenantmanager.contract.UiPermissionsVO;
import com.mars.tenantmanager.contract.User;
import com.mars.tenantmanager.contract.UserProjectRole;
import com.mars.tenantmanager.contract.UserProjectRoleVO;
import com.mars.tenantmanager.contract.UserVO;
import com.mars.tenantmanager.contract.v2.UIFieldV2VO;
import com.mars.tenantmanager.contract.v2.UIFieldsDataTypeVO;
import com.mars.tenantmanager.contract.v2.UIGridColumnV2VO;
import com.mars.tenantmanager.contract.v2.UIGridV2VO;
import com.mars.tenantmanager.contract.v2.UIPageVO;
import com.mars.tenantmanager.contract.v2.UITemplatesVO;
import com.mars.tenantmanager.model.BusinessDaysEntity;
import com.mars.tenantmanager.model.BusinessUnitEntity;
import com.mars.tenantmanager.model.DateFieldEntity;
import com.mars.tenantmanager.model.DisplayLabelEntity;
import com.mars.tenantmanager.model.FieldEntity;
import com.mars.tenantmanager.model.GridColumnEntity;
import com.mars.tenantmanager.model.GridColumnPropertiesEntity;
import com.mars.tenantmanager.model.GridEntity;
import com.mars.tenantmanager.model.HolidaysEntity;
import com.mars.tenantmanager.model.MicroServiceEndpointEntity;
import com.mars.tenantmanager.model.PageEntity;
import com.mars.tenantmanager.model.PermissionGroupEntity;
import com.mars.tenantmanager.model.ProjectContactEntity;
import com.mars.tenantmanager.model.ProjectEntity;
import com.mars.tenantmanager.model.ProjectRoleEndpointEntity;
import com.mars.tenantmanager.model.ProjectRoleEntity;
import com.mars.tenantmanager.model.ProjectRolePermissionEntity;
import com.mars.tenantmanager.model.ProjectStatusEntity;
import com.mars.tenantmanager.model.SectionEntity;
import com.mars.tenantmanager.model.StaffEntity;
import com.mars.tenantmanager.model.TeamEntity;
import com.mars.tenantmanager.model.TeamUserEntity;
import com.mars.tenantmanager.model.TransactionsEntity;
import com.mars.tenantmanager.model.UiPermissionsEntity;
import com.mars.tenantmanager.model.UserEntity;
import com.mars.tenantmanager.model.UserProjectRoleEntity;
import com.mars.tenantmanager.model.uiconfig.FieldNewEntity;
import com.mars.tenantmanager.model.uiconfig.GridNewEntity;
import com.mars.tenantmanager.model.uiconfig.PageNewEntity;
import com.mars.tenantmanager.model.uiconfig.SectionNewEntity;
import com.mars.tenantmanager.model.v2.DateFieldEntityV2;
import com.mars.tenantmanager.model.v2.DisplayLabelEntityV2;
import com.mars.tenantmanager.model.v2.FieldEntityV2;
import com.mars.tenantmanager.model.v2.GridColumnEntityV2;
import com.mars.tenantmanager.model.v2.GridColumnPropertiesEntityV2;
import com.mars.tenantmanager.model.v2.GridEntityV2;
import com.mars.tenantmanager.model.v2.PageEntityV2;
import com.mars.tenantmanager.model.v2.SectionEntityV2;
import com.mars.tenantmanager.model.v2.UIFieldEntityV2;
import com.mars.tenantmanager.model.v2.UIFieldsDataTypeEntityV2;
import com.mars.tenantmanager.model.v2.UIGridColumnEntityV2;
import com.mars.tenantmanager.model.v2.UIGridEntityV2;
import com.mars.tenantmanager.model.v2.UITemplatesEntityV2;
import com.mars.tenantmanager.model.v2.UiPermissionsEntityV2;
import com.maximus.mars.crm.multitenant.model.Auditable;
import com.maximus.mars.link.management.config.DozerConfig;
import com.maximus.mars.link.management.model.ExternalLinksEntity;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.reflect.FieldUtils;
import org.dozer.DozerBeanMapper;
import org.dozer.loader.api.BeanMappingBuilder;
import org.springframework.stereotype.Component;

import java.lang.reflect.Field;
import java.time.ZonedDateTime;
import java.util.Date;
import java.util.List;
import java.util.Objects;

import static org.dozer.loader.api.TypeMappingOptions.oneWay;

@Component
@Slf4j
public class TMDozerMapper {

	private static final DozerBeanMapper mapper;

	private static final String CREATED_ON = "createdOn";

	private static final String UPDATED_ON = "updatedOn";

	static {

		DozerConfig dozerConfig = new DozerConfig();
		mapper = dozerConfig.getDozerMapperJava8();
		//add bean mapping builder excluding audit dates as dozer does not handle conversion from Date to ZonedDateTime or another way.
		mapper.addMapping(getBuilderExcludingAuditDates(BusinessDaysEntity.class, BusinessDaysVO.class));
		mapper.addMapping(getBuilderExcludingAuditDates(BusinessUnitEntity.class, BusinessUnitListVO.class));
		mapper.addMapping(getBuilderExcludingAuditDates(BusinessUnitEntity.class, BusinessUnitConfigVO.class));
		mapper.addMapping(getBuilderExcludingAuditDates(BusinessUnitEntity.class, BusinessUnitVO.class));
		mapper.addMapping(getBuilderExcludingAuditDates(DateFieldEntity.class, DateFieldVO.class));
		mapper.addMapping(getBuilderExcludingAuditDates(DateFieldEntityV2.class, DateFieldVO.class));
		mapper.addMapping(getBuilderExcludingAuditDates(DisplayLabelEntity.class, DisplayLabelVO.class));
		mapper.addMapping(getBuilderExcludingAuditDates(DisplayLabelEntityV2.class, DisplayLabelVO.class));
		mapper.addMapping(getBuilderExcludingAuditDates(FieldEntity.class, FieldNewVO.class));
		mapper.addMapping(getBuilderExcludingAuditDates(FieldEntityV2.class, FieldNewVO.class));
		mapper.addMapping(getBuilderExcludingAuditDates(FieldNewEntity.class, FieldNewVO.class));
		mapper.addMapping(getBuilderExcludingAuditDates(GridColumnEntity.class, GridColumnVO.class));
		mapper.addMapping(getBuilderExcludingAuditDates(GridColumnEntityV2.class, GridColumnVO.class));
		mapper.addMapping(
				getBuilderExcludingAuditDates(GridColumnPropertiesEntity.class, GridColumnPropertiesVO.class));
		mapper.addMapping(
				getBuilderExcludingAuditDates(GridColumnPropertiesEntityV2.class, GridColumnPropertiesVO.class));
		mapper.addMapping(getBuilderExcludingAuditDates(GridEntity.class, GridVO.class));
		mapper.addMapping(getBuilderExcludingAuditDates(GridEntityV2.class, GridVO.class));
		mapper.addMapping(getBuilderExcludingAuditDates(GridNewEntity.class, GridVO.class));
		mapper.addMapping(getBuilderExcludingAuditDates(HolidaysEntity.class, HolidayVO.class));
		mapper.addMapping(
				getBuilderExcludingAuditDates(MicroServiceEndpointEntity.class, MicroServiceEndpointVO.class));
		mapper.addMapping(getBuilderExcludingAuditDates(PageEntity.class, PageNewVO.class));
		mapper.addMapping(getBuilderExcludingAuditDates(PageEntityV2.class, PageNewVO.class));
		mapper.addMapping(getBuilderExcludingAuditDates(PageEntityV2.class, UIPageVO.class));
		mapper.addMapping(getBuilderExcludingAuditDates(PageNewEntity.class, PageNewVO.class));
		mapper.addMapping(getBuilderExcludingAuditDates(PermissionGroupEntity.class, PermissionGroupVO.class));
		mapper.addMapping(getBuilderExcludingAuditDates(PermissionGroupEntity.class, PermissionRoleResponse.class));
		mapper.addMapping(getBuilderExcludingAuditDates(ProjectContactEntity.class, ProjectContact.class));
		mapper.addMapping(getBuilderExcludingAuditDates(ProjectContactEntity.class, ProjectContactEventVO.class));
		mapper.addMapping(getBuilderExcludingAuditDates(ProjectEntity.class, ProjectVO.class));
		mapper.addMapping(getBuilderExcludingAuditDates(ProjectEntity.class, ProjectStandaloneResponse.class));
		mapper.addMapping(getBuilderExcludingAuditDates(ProjectRoleEntity.class, ProjectRoleResponse.class));
		mapper.addMapping(getBuilderExcludingAuditDates(ProjectRoleEntity.class, ProjectRoleVO.class));
		mapper.addMapping(getBuilderExcludingAuditDates(ProjectRoleEntity.class, ProjectRolesVO.class));
		mapper.addMapping(
				getBuilderExcludingAuditDates(ProjectRolePermissionEntity.class, ProjectRolePermissionVO.class));
		mapper.addMapping(getBuilderExcludingAuditDates(ProjectStatusEntity.class, ProjectStatus.class));
		mapper.addMapping(getBuilderExcludingAuditDates(SectionEntity.class, SectionNewVO.class));
		mapper.addMapping(getBuilderExcludingAuditDates(SectionEntityV2.class, SectionConfigVO.class));
		mapper.addMapping(getBuilderExcludingAuditDates(SectionEntityV2.class, SectionNewVO.class));
		mapper.addMapping(getBuilderExcludingAuditDates(SectionNewEntity.class, SectionNewVO.class));
		mapper.addMapping(getBuilderExcludingAuditDates(StaffEntity.class, StaffEventVO.class));
		mapper.addMapping(getBuilderExcludingAuditDates(StaffEntity.class, StaffVO.class));
		mapper.addMapping(getBuilderExcludingAuditDates(TeamEntity.class, TeamVO.class));
		mapper.addMapping(getBuilderExcludingAuditDates(TeamUserEntity.class, TeamUserVO.class));
		mapper.addMapping(getBuilderExcludingAuditDates(TransactionsEntity.class, TransactionsVO.class));
		mapper.addMapping(getBuilderExcludingAuditDates(UserEntity.class, User.class));
		mapper.addMapping(getBuilderExcludingAuditDates(UserEntity.class, UserVO.class));
		mapper.addMapping(getBuilderExcludingAuditDates(UserProjectRoleEntity.class, UserProjectRoleVO.class));
		mapper.addMapping(getBuilderExcludingAuditDates(UIFieldEntityV2.class, UIFieldV2VO.class));
		mapper.addMapping(getBuilderExcludingAuditDates(UIFieldsDataTypeEntityV2.class, UIFieldsDataTypeVO.class));
		mapper.addMapping(getBuilderExcludingAuditDates(UIGridColumnEntityV2.class, UIGridColumnV2VO.class));
		mapper.addMapping(getBuilderExcludingAuditDates(UIGridEntityV2.class, UIGridV2VO.class));
		mapper.addMapping(getBuilderExcludingAuditDates(UITemplatesEntityV2.class, UITemplatesVO.class));
		mapper.addMapping(getBuilderExcludingAuditDates(UiPermissionsEntity.class, UiPermissionsVO.class));
		mapper.addMapping(getBuilderExcludingAuditDates(UiPermissionsEntityV2.class, UiPermissionsVO.class));

		mapper.addMapping(getBuilderExcludingAuditFields(BusinessDaysVO.class, BusinessDaysEntity.class));
		mapper.addMapping(getBuilderExcludingAuditFields(BusinessUnitVO.class, BusinessUnitEntity.class));
		mapper.addMapping(getBuilderExcludingAuditFields(DateFieldVO.class, DateFieldEntity.class));
		mapper.addMapping(getBuilderExcludingAuditFields(DisplayLabelVO.class, DisplayLabelEntity.class));
		mapper.addMapping(getBuilderExcludingAuditFields(FieldNewVO.class, FieldEntity.class));
		mapper.addMapping(
				getBuilderExcludingAuditFields(GridColumnPropertiesVO.class, GridColumnPropertiesEntity.class));
		mapper.addMapping(getBuilderExcludingAuditFields(GridColumnVO.class, GridColumnEntity.class));
		mapper.addMapping(getBuilderExcludingAuditFields(GridVO.class, GridEntity.class));
		mapper.addMapping(getBuilderExcludingAuditFields(HolidayVO.class, HolidaysEntity.class));
		mapper.addMapping(getBuilderExcludingAuditFields(LinkLibraryPayloadVo.class, ExternalLinksEntity.class));
		mapper.addMapping(
				getBuilderExcludingAuditFields(MicroServiceEndpointVO.class, MicroServiceEndpointEntity.class));
		mapper.addMapping(getBuilderExcludingAuditFields(PageNewVO.class, PageEntity.class));
		mapper.addMapping(getBuilderExcludingAuditFields(PermissionGroupVO.class, PermissionGroupEntity.class));
		mapper.addMapping(getBuilderExcludingAuditFields(ProjectContact.class, ProjectContactEntity.class));
		mapper.addMapping(getBuilderExcludingAuditFields(ProjectRequest.class, ProjectEntity.class));
		mapper.addMapping(getBuilderExcludingAuditFields(ProjectRoleRequest.class, ProjectRoleEntity.class));
		mapper.addMapping(getBuilderExcludingAuditFields(ProjectRoleVO.class, ProjectRoleEntity.class));
		mapper.addMapping(getBuilderExcludingAuditFields(ProjectStandaloneResponse.class, ProjectEntity.class));
		mapper.addMapping(getBuilderExcludingAuditFields(ProjectStatus.class, ProjectStatusEntity.class));
		mapper.addMapping(getBuilderExcludingAuditFields(ProjectRoleEndpointVO.class, ProjectRoleEndpointEntity.class));
		mapper.addMapping(getBuilderExcludingAuditFields(SectionNewVO.class, SectionEntity.class));
		mapper.addMapping(getBuilderExcludingAuditFields(StaffVO.class, StaffEntity.class));
		mapper.addMapping(getBuilderExcludingAuditFields(StaffRequest.class, StaffEntity.class));
		mapper.addMapping(getBuilderExcludingAuditFields(TeamRequest.class, TeamEntity.class));
		mapper.addMapping(getBuilderExcludingAuditFields(TeamUserVO.class, TeamUserEntity.class));
		mapper.addMapping(getBuilderExcludingAuditFields(User.class, UserEntity.class));
		mapper.addMapping(getBuilderExcludingAuditFields(UserProjectRole.class, UserProjectRoleEntity.class));
		mapper.addMapping(getBuilderExcludingAuditFields(UserProjectRoleVO.class, UserProjectRoleEntity.class));
		mapper.addMapping(getBuilderExcludingAuditFields(UIFieldV2VO.class, UIFieldEntityV2.class));
		mapper.addMapping(getBuilderExcludingAuditFields(UIGridColumnV2VO.class, UIGridColumnEntityV2.class));
		mapper.addMapping(getBuilderExcludingAuditFields(UIGridV2VO.class, UIGridEntityV2.class));
		mapper.addMapping(getBuilderExcludingAuditFields(UIPageVO.class, PageEntityV2.class));
		mapper.addMapping(getBuilderExcludingAuditFields(UiPermissionsVO.class, UiPermissionsEntity.class));
		mapper.addMapping(getBuilderExcludingAuditFields(UITemplatesVO.class, UITemplatesEntityV2.class));
	}

	public void map(Object obj1, Object obj2) {

		map(obj1, obj2, false);
	}

	public void map(Object source, Object destination, boolean copyAuditDates) {

		if (Objects.isNull(source) || Objects.isNull(destination)) {

			log.error("Encountered null object while trying to map values from object1 {} to object2 {}", source,
					destination);
			return;
		}

		getMapper().map(source, destination);

		if (copyAuditDates && source instanceof Auditable) {

			try {

				copyAuditDatesRecursively(source, destination);
			} catch (IllegalAccessException e) {

				log.error("IllegalAccessException occurred while copying audit dates recursively from source {} to "
						+ "destination {}", source, destination, e);
			}
		}
	}

	private void copyAuditDatesRecursively(Object source, Object destination) throws IllegalAccessException {

		copyDateValue(source, destination, CREATED_ON);
		copyDateValue(source, destination, UPDATED_ON);

		Field[] allSourceFields = FieldUtils.getAllFields(source.getClass());

		if (Objects.nonNull(allSourceFields)) {

			for (Field sourceField : allSourceFields) {

				if (sourceField.getType().isAssignableFrom(List.class)) {

					copyAuditDatesForObjectsFromList(source, destination, sourceField);
				}

				if (sourceField.getType().isAssignableFrom(Auditable.class)) {

					Object sourceValue = FieldUtils.readField(sourceField, source, true);
					Object destValue = FieldUtils.readField(destination, sourceField.getName(), true);

					if (Objects.nonNull(sourceValue) && Objects.nonNull(destValue)) {

						copyAuditDatesRecursively(sourceValue, destValue);
					}
				}
			}
		}
	}

	private void copyAuditDatesForObjectsFromList(Object source, Object destination, Field sourceField)
			throws IllegalAccessException {

		@SuppressWarnings("unchecked")
		List<Object> sourceValue = (List<Object>) FieldUtils.readField(sourceField, source, true);

		if (CollectionUtils.isNotEmpty(sourceValue)) {

			Field destField = FieldUtils.getField(destination.getClass(), sourceField.getName(), true);

			if (Objects.nonNull(destField) && destField.getType().isAssignableFrom(List.class)) {

				@SuppressWarnings("unchecked")
				List<Object> destValue = (List<Object>) FieldUtils.readField(destField, destination, true);
				if (CollectionUtils.isNotEmpty(destValue) && destValue.size() == sourceValue.size()) {

					for (int i = 0; i < sourceValue.size(); i++) {

						copyAuditDatesRecursively(sourceValue.get(i), destValue.get(i));
					}
				}
			}
		}
	}

	private void copyDateValue(Object obj1, Object obj2, String fieldName) {

		try {

			Field fromField = obj1.getClass().isAssignableFrom(Auditable.class)
					? FieldUtils.getField(obj1.getClass().getSuperclass(), fieldName, true)
					: FieldUtils.getField(obj1.getClass(), fieldName, true);
			Field toField = obj2.getClass().isAssignableFrom(Auditable.class)
					? FieldUtils.getField(obj2.getClass().getSuperclass(), fieldName, true)
					: FieldUtils.getField(obj2.getClass(), fieldName, true);
			Object value = FieldUtils.readField(fromField, obj1);

			if (Objects.isNull(toField)) {

				log.info("{} field does not exist in {} class or {} class", fieldName, obj1.getClass(),
						obj2.getClass());
				return;
			}

			if (Objects.isNull(value))
				return;

			Class<?> fromClazz = fromField.getType();
			Class<?> toClazz = toField.getType();

			if (fromClazz.isAssignableFrom(ZonedDateTime.class) && toClazz.isAssignableFrom(Date.class)) {

				FieldUtils.writeField(toField, obj2, ConversionUtility.zonedDateTimeToDate((ZonedDateTime) value),
						true);

			} else if (fromClazz.isAssignableFrom(Date.class) && toClazz.isAssignableFrom(ZonedDateTime.class)) {

				FieldUtils.writeField(toField, obj2, ConversionUtility.dateToZonedDateTime((Date) value), true);
			} else if (fromClazz.equals(toClazz)) {

				FieldUtils.writeField(toField, obj2, value, true);

			} else {

				log.error("Could not map {} field as it is declared as Date or ZonedDateTime in either {} class "
						+ "or {} class", fieldName, obj1.getClass(), obj2.getClass());
			}
		} catch (IllegalAccessException e) {

			log.error("IllegalAccessException occurred while trying to copy audit dates from {} to {}", obj1, obj2, e);
		}
	}

	@SuppressWarnings("SameReturnValue")
	private DozerBeanMapper getMapper() {

		return mapper;
	}

	/**
	 * Returns BeanMappingBuilder instance excluding audit dates. When we map entity objects to VO objects, Dozer is not
	 * able to handle Date to ZonedDateTime conversion for audit dates, and this builder ignores audit date fields, when
	 * mapping.
	 *
	 * @param sourceClass - usually an instance of Entity class
	 * @param destClass   - usually an instance of VO class
	 * @return an instance of BeanMappingBuilder excluding audit dates
	 */
	private static BeanMappingBuilder getBuilderExcludingAuditDates(Class<?> sourceClass, Class<?> destClass) {

		return new BeanMappingBuilder() {

			@Override
			protected void configure() {

				mapping(sourceClass, destClass, oneWay()).exclude(CREATED_ON).exclude(UPDATED_ON);
			}
		};
	}

	/**
	 * Returns BeanMappingBuilder instance excluding audit fields. When we map VO objects to entity objects, spring
	 * auditing feature will automatically populate audit fields before persisting to the database, by extracting the
	 * values from MarsContext.
	 *
	 * @param sourceClass - usually an instance of VO class
	 * @param destClass   - usually an instance of entity class
	 * @return an instance of BeanMappingBuilder excluding audit fields
	 */
	private static BeanMappingBuilder getBuilderExcludingAuditFields(Class<?> sourceClass, Class<?> destClass) {

		return new BeanMappingBuilder() {

			@Override
			protected void configure() {

				mapping(sourceClass, destClass, oneWay()).exclude(CREATED_ON).exclude("createdBy").exclude(UPDATED_ON)
						.exclude("updatedBy");
			}
		};
	}

}
