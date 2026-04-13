package com.mars.tenantmanager.services;

import com.mars.tenantmanager.contract.ActiveUserResponse;
import com.mars.tenantmanager.contract.BusinessDaysResponse;
import com.mars.tenantmanager.contract.BusinessDaysVO;
import com.mars.tenantmanager.contract.BusinessUnitBaseResponse;
import com.mars.tenantmanager.contract.BusinessUnitUserResponse;
import com.mars.tenantmanager.contract.BusinessUnitVO;
import com.mars.tenantmanager.contract.UserListResponse;
import com.mars.tenantmanager.contract.UserPermissionGroupRequest;

import java.util.List;

public interface BusinessUnitService {

	BusinessUnitBaseResponse createOrUpdateBusinessUnit(BusinessUnitVO businessUnitVO, Long projectId, String traceId);

	BusinessUnitBaseResponse getBusinessUnitByProject(Long projectId);

	BusinessUnitBaseResponse getBusinessUnitForTeamByProject(Long projectId);

	UserListResponse getActiveBusinessNames(UserPermissionGroupRequest request);

	ActiveUserResponse getActiveBusinessUnitsAndTeams(List<Long> taskTypeIds);

	BusinessDaysResponse saveBusinessDays(List<BusinessDaysVO> businessDaysVO, String tracId);

	BusinessDaysResponse getBusinessDays(Long projectId);

	BusinessUnitUserResponse getBusinessUnitByUserId(Long userId);

}
