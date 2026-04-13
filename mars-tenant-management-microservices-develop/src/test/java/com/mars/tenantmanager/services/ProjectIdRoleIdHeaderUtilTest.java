package com.mars.tenantmanager.services;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class ProjectIdRoleIdHeaderUtilTest {

	@Test
	void createHeadersForProjectIdAndRoleId_existing_test() {

		Long projectId = 1L;
		Long roleId = 1L;

		HttpHeaders headers = ProjectIdRoleIdHeaderUtil.createHeadersForProjectIdAndRoleId(projectId, roleId);

		assertEquals("1", headers.getFirst("projectId"));
		assertEquals("1", headers.getFirst("roleId"));
	}

	@Test
	void createHeadersForProjectIdAndRoleId_null_test() {

		HttpHeaders headers = ProjectIdRoleIdHeaderUtil.createHeadersForProjectIdAndRoleId(null, null);

		assertNull(headers.get("projectId"));
		assertNull(headers.get("roleId"));
	}

}
