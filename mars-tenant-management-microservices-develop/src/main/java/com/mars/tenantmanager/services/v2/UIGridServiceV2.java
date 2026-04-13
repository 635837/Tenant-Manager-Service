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
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
public class UIGridServiceV2 {

	private final TMDozerMapper mapper;
	private final Helper helper;
	private final UIGridsRepositoryV2 gridsRepository;
	private final UIGridColumnRepositoryV2 gridColumnRepository;
	private final UiPermissionRepositoryV2 uiPermissionRepositoryV2;
	private final UIPermissionServiceV2 uiPermissionServiceV2;

	public UIGridServiceV2(TMDozerMapper mapper, Helper helper, UIGridsRepositoryV2 gridsRepository,
			UIGridColumnRepositoryV2 gridColumnRepository, UiPermissionRepositoryV2 uiPermissionRepositoryV2,
			UIPermissionServiceV2 uiPermissionServiceV2) {

		this.mapper = mapper;
		this.helper = helper;
		this.gridsRepository = gridsRepository;
		this.gridColumnRepository = gridColumnRepository;
		this.uiPermissionRepositoryV2 = uiPermissionRepositoryV2;
		this.uiPermissionServiceV2 = uiPermissionServiceV2;
	}

	public UIGridV2Response saveGrid(UIGridV2VO payload) {

		UIGridV2Response gridResponse = new UIGridV2Response();

		try {

			UIGridEntityV2 gridEntity = new UIGridEntityV2();
			mapper.map(payload, gridEntity);
			gridEntity = gridsRepository.save(gridEntity);
			payload.setGridId(gridEntity.getGridId());
			gridResponse.setData(payload);
			gridResponse.setStatus(TenantManagerConstants.SUCCESS);

		} catch (Exception ex) {

			helper.logError(ex, gridResponse);
			gridResponse.setStatus(TenantManagerConstants.FAIL);
		}

		return gridResponse;
	}

	public UIGridV2Response getGridById(Long gridId) {

		UIGridV2Response gridResponse = new UIGridV2Response();

		try {

			UIGridEntityV2 gridV2 = gridsRepository.findById(gridId).orElse(null);

			if (gridV2 != null) {

				UIGridV2VO gridVO = new UIGridV2VO();
				mapper.map(gridV2, gridVO);
				List<UiPermissionsEntityV2> uiPermissionsEntityV2Grids = uiPermissionRepositoryV2
						.findPermissionsByObjectTypeAndId(gridId, "gridv2");
				gridVO.setPermissions(uiPermissionServiceV2.getUIPermissions(uiPermissionsEntityV2Grids));
				List<UIGridColumnEntityV2> gridColumnEntity = gridColumnRepository.findByGridId(gridId);

				if (!gridColumnEntity.isEmpty()) {

					ArrayList<UIGridColumnV2VO> gridColumns = new ArrayList<>();

					gridColumnEntity.forEach(columnEntity -> {

						UIGridColumnV2VO gridColumn = new UIGridColumnV2VO();
						mapper.map(columnEntity, gridColumn);
						List<UiPermissionsEntityV2> uiPermissionsEntityV2Columns = uiPermissionRepositoryV2
								.findPermissionsByObjectTypeAndId(columnEntity.getGridColumnId(), "columnv2");
						gridColumn.setPermissions(uiPermissionServiceV2.getUIPermissions(uiPermissionsEntityV2Columns));
						gridColumns.add(gridColumn);
					});

					gridColumns.sort(Comparator.comparing(UIGridColumnV2VO::getKey));
					gridVO.setGridColumns(gridColumns);
				}

				gridResponse.setData(gridVO);
				gridResponse.setStatus(TenantManagerConstants.SUCCESS);

			} else {

				gridResponse.setStatus(TenantManagerConstants.FAIL);
			}

		} catch (Exception ex) {

			helper.logError(ex, gridResponse);
			gridResponse.setStatus(TenantManagerConstants.FAIL);
		}

		return gridResponse;
	}

	public UIGridColumnV2Response saveGridColumn(UIGridColumnV2VO payload) {

		UIGridColumnV2Response gridColumnResponse = new UIGridColumnV2Response();

		try {

			UIGridColumnEntityV2 gridColumnEntity = new UIGridColumnEntityV2();
			mapper.map(payload, gridColumnEntity);
			gridColumnEntity = gridColumnRepository.save(gridColumnEntity);
			payload.setGridColumnId(gridColumnEntity.getGridColumnId());
			gridColumnResponse.setData(payload);
			gridColumnResponse.setStatus(TenantManagerConstants.SUCCESS);

		} catch (Exception ex) {

			helper.logError(ex, gridColumnResponse);
			gridColumnResponse.setStatus(TenantManagerConstants.FAIL);
		}

		return gridColumnResponse;
	}

	public UIGridColumnV2Response getGridColumnById(Long gridColumnId) {

		UIGridColumnV2Response gridColumnResponse = new UIGridColumnV2Response();

		try {

			UIGridColumnEntityV2 gridColumnV2 = gridColumnRepository.findById(gridColumnId).orElse(null);

			if (gridColumnV2 != null) {

				UIGridColumnV2VO gridColumnVO = new UIGridColumnV2VO();
				mapper.map(gridColumnV2, gridColumnVO);
				List<UiPermissionsEntityV2> uiPermissionsEntityV2Columns = uiPermissionRepositoryV2
						.findPermissionsByObjectTypeAndId(gridColumnId, "columnv2");
				gridColumnVO.setPermissions(uiPermissionServiceV2.getUIPermissions(uiPermissionsEntityV2Columns));
				gridColumnResponse.setData(gridColumnVO);
				gridColumnResponse.setStatus(TenantManagerConstants.SUCCESS);

			} else {

				gridColumnResponse.setStatus(TenantManagerConstants.FAIL);
			}

		} catch (Exception ex) {

			helper.logError(ex, gridColumnResponse);
			gridColumnResponse.setStatus(TenantManagerConstants.FAIL);
		}

		return gridColumnResponse;
	}

}
