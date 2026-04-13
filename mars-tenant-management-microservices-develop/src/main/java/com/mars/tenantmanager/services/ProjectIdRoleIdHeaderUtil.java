package com.mars.tenantmanager.services;

import lombok.experimental.UtilityClass;
import org.springframework.http.HttpHeaders;

@UtilityClass
public class ProjectIdRoleIdHeaderUtil {

	public static HttpHeaders createHeadersForProjectIdAndRoleId(Long projectId, Long roleId) {

		HttpHeaders headers = new HttpHeaders();

		if (projectId != null) {

			headers.set("projectId", String.valueOf(projectId));

		}

		if (null != roleId) {

			headers.set("roleId", String.valueOf(roleId));
		}

		return headers;
	}

}
