package com.mars.tenantmanager.model;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.util.Date;

class ProjectRoleEntityTest {

	@Test
	void projectRoleEntityTest() {

		ZonedDateTime zdtNow = ZonedDateTime.now(ZoneOffset.UTC);
		Date now = Date.from(zdtNow.toInstant());

		ProjectRoleEntity projectRoleEntity = new ProjectRoleEntity();
		projectRoleEntity.setActiveInd(true);
		projectRoleEntity.setCorrelationId("1234");
		projectRoleEntity.setCreatedBy("Abc");
		projectRoleEntity.setCreatedOn(now);
		projectRoleEntity.setEndDate(LocalDate.now());
		projectRoleEntity.setGenericFieldDate1(zdtNow);
		projectRoleEntity.setGenericFieldDate2(zdtNow);
		projectRoleEntity.setGenericFieldDate3(zdtNow);
		projectRoleEntity.setGenericFieldDate4(zdtNow);
		projectRoleEntity.setGenericFieldNumber1(1L);
		projectRoleEntity.setGenericFieldNumber2(1L);
		projectRoleEntity.setGenericFieldNumber3(1L);
		projectRoleEntity.setGenericFieldNumber4(1L);
		projectRoleEntity.setGenericFieldText1("text1");
		projectRoleEntity.setGenericFieldText2("text2");
		projectRoleEntity.setGenericFieldText3("text3");
		projectRoleEntity.setGenericFieldText4("'text4");
		projectRoleEntity.setUpdatedOn(now);
		projectRoleEntity.setUpdatedBy("abC");
		projectRoleEntity.setUiid("uiid");
		projectRoleEntity.setStartDate(LocalDate.now());
		projectRoleEntity.setRoleStatus("status");
		projectRoleEntity.setRoleName("name");
		projectRoleEntity.setRoleDesc("desc");
		projectRoleEntity.setProjectRoleId(1L);

		ProjectRoleEntity projectRoleEntity1 = new ProjectRoleEntity();
		projectRoleEntity1.setActiveInd(true);
		projectRoleEntity1.setCorrelationId("1234");
		projectRoleEntity1.setCreatedBy("Abc");
		projectRoleEntity1.setCreatedOn(now);
		projectRoleEntity1.setEndDate(LocalDate.now());
		projectRoleEntity1.setGenericFieldDate1(zdtNow);
		projectRoleEntity1.setGenericFieldDate2(zdtNow);
		projectRoleEntity1.setGenericFieldDate3(zdtNow);
		projectRoleEntity1.setGenericFieldDate4(zdtNow);
		projectRoleEntity1.setGenericFieldNumber1(1L);
		projectRoleEntity1.setGenericFieldNumber2(1L);
		projectRoleEntity1.setGenericFieldNumber3(1L);
		projectRoleEntity1.setGenericFieldNumber4(1L);
		projectRoleEntity1.setGenericFieldText1("text1");
		projectRoleEntity1.setGenericFieldText2("text2");
		projectRoleEntity1.setGenericFieldText3("text3");
		projectRoleEntity1.setGenericFieldText4("'text4");
		projectRoleEntity1.setUpdatedOn(now);
		projectRoleEntity1.setUpdatedBy("abC");
		projectRoleEntity1.setUiid("uiid");
		projectRoleEntity1.setStartDate(LocalDate.now());
		projectRoleEntity1.setRoleStatus("status");
		projectRoleEntity1.setRoleName("name");
		projectRoleEntity1.setRoleDesc("desc");
		projectRoleEntity1.setProjectRoleId(1L);

		projectRoleEntity.toString();
		projectRoleEntity.hashCode();
		projectRoleEntity1.equals(projectRoleEntity);
	}

}
