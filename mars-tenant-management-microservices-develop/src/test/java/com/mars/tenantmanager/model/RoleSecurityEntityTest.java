package com.mars.tenantmanager.model;

import org.junit.jupiter.api.Test;

import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class RoleSecurityEntityTest {

	@Test
	void roleSecurityEntityTest() {

		ZonedDateTime zdtNow = ZonedDateTime.now(ZoneOffset.UTC);
		Date now = Date.from(zdtNow.toInstant());

		RoleSecurityEntity roleSecurityEntity = getRoleSecurityEntity(now, zdtNow);

		RoleSecurityEntity roleEntity = getRoleSecurityEntity(now, zdtNow);

		assertEquals(roleEntity, roleSecurityEntity);
		assertNotNull(roleSecurityEntity.toString());
	}

	private static RoleSecurityEntity getRoleSecurityEntity(Date now, ZonedDateTime zdtNow) {

		RoleSecurityEntity roleSecurityEntity = new RoleSecurityEntity();
		roleSecurityEntity.setActiveInd(1);
		roleSecurityEntity.setCreatedBy("Abc");
		roleSecurityEntity.setCreatedOn(now);
		roleSecurityEntity.setDeploymentName("name");
		roleSecurityEntity.setGenericField1Num(1L);
		roleSecurityEntity.setGenericField1Text("text1");
		roleSecurityEntity.setGenericField2Num(2L);
		roleSecurityEntity.setGenericField2Text("text2");
		roleSecurityEntity.setGenericField3Num(3L);
		roleSecurityEntity.setGenericField3Text("Text3");
		roleSecurityEntity.setGenericField4Num(4L);
		roleSecurityEntity.setGenericField4Text("text4");
		roleSecurityEntity.setUpdatedOn(now);
		roleSecurityEntity.setUpdatedBy("abc");
		roleSecurityEntity.setTransactionId("1");
		roleSecurityEntity.setRoleName("roleName");
		roleSecurityEntity.setRoleId(1L);
		roleSecurityEntity.setPortal("port");
		roleSecurityEntity.setGenericFieldDate4(zdtNow);
		roleSecurityEntity.setGenericFieldDate3(zdtNow);
		roleSecurityEntity.setGenericFieldDate1(zdtNow);
		roleSecurityEntity.setGenericFieldDate2(zdtNow);
		return roleSecurityEntity;
	}

}
