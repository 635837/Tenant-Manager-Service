package com.mars.tenantmanager.services;

import java.util.List;
import java.util.Map;

import com.mars.tenantmanager.contract.*;
import org.springframework.stereotype.Service;

import com.maximus.mars.contract.BaseResponse;

@Service
public interface ProjectServices {

	ProjectDetailResponse getProjectById(Long projectId);

	PageResponse getPageNamesByProjectId(Long projectId, String pageName);

	CRMConfiguration fetchProjectConfigurationDetails(Long projectId, Long projectRoleId);

	byte[] getConfigJson(Long projectId, Long projectRoleId);

	ProjectBaseResponse getProjects(String emailId);

	UserProjectRoleResponse fetchUsers(String emailId, Long projectId, String traceId, String accessToken);

	String getProjectName(Long userId);

	ProjectInfoResponse getProjectInfoById(Long projectId);

	TmAccessResponse validateTmUserAccess(String maxId, String oneloginJWTToken, String traceId, boolean generateToken);

	ConfigResponse fetchConfiguration(Long projectId);

	ConfigResponse fetchPageConfiguration(Long pageId);

	ConfigResponse fetchSectionConfiguration(Long sectionId);

	TransactionsResponse saveTransactionDetail(TransactionsRequest transactionVO, String projectName);

	List<Map<String, Object>> fetchAllFields(String projectName);

	List<Map<String, Object>> fetchFieldInfoByFieldName(String projectName, String fieldName);

	BaseResponse deleteConfig(Long projectId, String traceId);

	ProjectInfoResponse getProjectInfoByName(String projectName);

	TimeWarpOffsetResponse getTimeWarpOffset(String projectName);

}
