package com.mars.tenantmanager.services;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mars.tenantmanager.contract.ConfigFileResponse;
import com.mars.tenantmanager.model.v2.ProjectConfigEntity;
import com.mars.tenantmanager.repository.v2.ProjectConfigRepository;
import com.mars.tenantmanager.util.TenantManagerConstants;
import com.maximus.mars.contract.ErrorResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
@Slf4j
@RequiredArgsConstructor
public class ConfigServicesImpl {

	private final ObjectMapper objectMapper;

	private final ProjectConfigRepository projectConfigRepository;

	public ConfigFileResponse getConfig(Long projectId, Long roleId) {

		ProjectConfigEntity projectConfigEntity = projectConfigRepository.findByProjectIdAndRoleId(projectId, roleId).orElse(null);
		ConfigFileResponse configResponse = new ConfigFileResponse();

		if (projectConfigEntity != null && projectConfigEntity.getConfiguration() != null) {

			try {

				@SuppressWarnings({ "rawtypes", "unchecked" })
				Map<String, Map> jsonMap = objectMapper.readValue(projectConfigEntity.getConfiguration(),
						HashMap.class);
				log.info("config success");
				configResponse.setConfig(jsonMap);
				configResponse.setProjectId(projectConfigEntity.getProjectId());
				configResponse.setRoleId(projectConfigEntity.getRoleId());
				configResponse.setStatus(TenantManagerConstants.SUCCESS);

			} catch (Exception ex) {

				log.info("getconfig error {}", ex.getLocalizedMessage());
				configResponse.setStatus(TenantManagerConstants.FAIL);
				ErrorResponse errorResponse = new ErrorResponse();
				errorResponse.setErrorCode(ex.getMessage());
				configResponse.setErrorResponse(errorResponse);
				log.error(ex.getMessage());
			}

		} else {

			configResponse.setStatus(TenantManagerConstants.FAIL);
		}

		return configResponse;
	}

}
