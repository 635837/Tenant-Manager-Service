package com.mars.tenantmanager.services.v2;

import com.mars.tenantmanager.contract.v2.UIFieldV2ListResponse;
import com.mars.tenantmanager.contract.v2.UIFieldV2Response;
import com.mars.tenantmanager.contract.v2.UIFieldV2VO;
import com.mars.tenantmanager.contract.v2.UIFieldsDataTypeResponse;
import com.mars.tenantmanager.contract.v2.UIFieldsDataTypeVO;
import com.mars.tenantmanager.model.v2.UIFieldEntityV2;
import com.mars.tenantmanager.model.v2.UiPermissionsEntityV2;
import com.mars.tenantmanager.repository.v2.UIFieldsDataTypeRepositoryV2;
import com.mars.tenantmanager.repository.v2.UIFieldsRepositoryV2;
import com.mars.tenantmanager.repository.v2.UiPermissionRepositoryV2;
import com.mars.tenantmanager.util.TMDozerMapper;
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
public class UIFieldServiceV2 {

	private final TMDozerMapper mapper;

	private final Helper helper;

	private final UIFieldsRepositoryV2 fieldsRepository;

	private final UiPermissionRepositoryV2 uiPermissionRepositoryV2;

	private final UIPermissionServiceV2 uiPermissionServiceV2;

	private final UIFieldsDataTypeRepositoryV2 uiFieldsDataTypeRepositoryV2;

	public UIFieldV2Response saveField(List<UIFieldV2VO> fields) {

		UIFieldV2Response fieldResponse = new UIFieldV2Response();

		try {

			for (UIFieldV2VO fieldVo : fields) {

				UIFieldEntityV2 fieldEntity = new UIFieldEntityV2();
				mapper.map(fieldVo, fieldEntity);
				fieldsRepository.save(fieldEntity);
			}

			fieldResponse.setStatus(TenantManagerConstants.SUCCESS);

		} catch (Exception ex) {

			helper.logError(ex, fieldResponse);
		}

		return fieldResponse;
	}

	public UIFieldV2ListResponse getAllFields() {

		UIFieldV2ListResponse fieldListResponse = new UIFieldV2ListResponse();

		try {

			Iterable<UIFieldEntityV2> fieldsRepositoryAll = fieldsRepository.findAll();
			ArrayList<UIFieldV2VO> fields = new ArrayList<>();

			fieldsRepositoryAll.forEach(fieldEntity -> {

				UIFieldV2VO fieldVO = new UIFieldV2VO();
				mapper.map(fieldEntity, fieldVO, true);
				List<UiPermissionsEntityV2> uiPermissionsEntityV2Fields = uiPermissionRepositoryV2.findPermissionsByObjectTypeAndId(
						fieldVO.getFieldId(), "fieldv2");
				fieldVO.setPermissions(uiPermissionServiceV2.getUIPermissions(uiPermissionsEntityV2Fields));
				fields.add(fieldVO);
			});

			fields.sort(Comparator.comparing(UIFieldV2VO::getKey));
			fieldListResponse.setData(fields);
			fieldListResponse.setStatus(TenantManagerConstants.SUCCESS);

		} catch (Exception ex) {

			log.error("Field Service error {}, {}", ex.getMessage(), ex.getLocalizedMessage());
			fieldListResponse.setStatus(TenantManagerConstants.FAIL);
		}

		return fieldListResponse;
	}

	public UIFieldV2Response getFieldById(Long fieldId) {

		UIFieldV2Response fieldResponse = new UIFieldV2Response();

		try {

			UIFieldEntityV2 fieldV2 = fieldsRepository.findById(fieldId).orElse(null);

			if (fieldV2 != null) {

				UIFieldV2VO fieldVO = new UIFieldV2VO();
				mapper.map(fieldV2, fieldVO, true);
				List<UiPermissionsEntityV2> uiPermissionsEntityV2Fields = uiPermissionRepositoryV2.findPermissionsByObjectTypeAndId(
						fieldId, "fieldv2");
				fieldVO.setPermissions(uiPermissionServiceV2.getUIPermissions(uiPermissionsEntityV2Fields));
				fieldResponse.setData(fieldVO);
				fieldResponse.setStatus(TenantManagerConstants.SUCCESS);

			} else {

				fieldResponse.setStatus(TenantManagerConstants.FAIL);
			}

		} catch (Exception ex) {

			helper.logError(ex, fieldResponse);
		}

		return fieldResponse;
	}

	public UIFieldsDataTypeResponse getFieldDataTypes() {

		UIFieldsDataTypeResponse uiFieldsDataTypeResponse = new UIFieldsDataTypeResponse();
		List<UIFieldsDataTypeVO> dataTypeVOS = new ArrayList<>();

		uiFieldsDataTypeRepositoryV2.findAll().forEach(object -> {

			UIFieldsDataTypeVO uiFieldsDataTypeVO = new UIFieldsDataTypeVO();
			mapper.map(object, uiFieldsDataTypeVO);
			dataTypeVOS.add(uiFieldsDataTypeVO);
		});

		uiFieldsDataTypeResponse.setData(dataTypeVOS);
		uiFieldsDataTypeResponse.setStatus(TenantManagerConstants.SUCCESS);

		return uiFieldsDataTypeResponse;
	}

}
