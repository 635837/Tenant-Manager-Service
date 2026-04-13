package com.mars.tenantmanager.model;

import org.junit.jupiter.api.Test;

import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertNotNull;

class StaffEntityTest {

	@Test
	void staffEntityModelTest() {

		ZonedDateTime zdtNow = ZonedDateTime.now(ZoneOffset.UTC);
		Date now = Date.from(zdtNow.toInstant());

		StaffEntity staffEntity = new StaffEntity();
		staffEntity.setCorrelationId("12345");
		staffEntity.setCreatedBy("abc");
		staffEntity.setCreatedOn(now);
		staffEntity.setDateOfBirth(zdtNow);
		staffEntity.setDeploymentStaffName("name");
		staffEntity.setEmail("email@email.com");
		staffEntity.setFaxNumber("1234");
		staffEntity.setFirstName("name");
		staffEntity.setGenderCode("M");
		staffEntity.setGenericFieldDate1(zdtNow);
		staffEntity.setGenericFieldDate2(zdtNow);
		staffEntity.setGenericFieldDate3(zdtNow);
		staffEntity.setGenericFieldDate4(zdtNow);
		staffEntity.setVoidInd(1L);
		staffEntity.setUpdatedOn(now);
		staffEntity.setUpdatedBy("abc");
		staffEntity.setUniqueStaffId(1L);
		staffEntity.setUiid("123");
		staffEntity.setStaffTypeCode("123");
		staffEntity.setStaffId(1L);
		staffEntity.setSocialSecurityNumber("1234");
		staffEntity.setPhoneNumber("1234567890");
		staffEntity.setMiddleName("m");
		staffEntity.setMaxId("257866");
		staffEntity.setLastName("last");
		staffEntity.setIsMaximusInternalEmployee("yes");
		staffEntity.setGenericFieldText4("text4");
		staffEntity.setGenericFieldText3("text3");
		staffEntity.setGenericFieldText2("text2");
		staffEntity.setGenericFieldText1("text1");
		staffEntity.setGenericFieldNumber4(1L);
		staffEntity.setGenericFieldNumber3(2L);
		staffEntity.setGenericFieldNumber2(3L);
		staffEntity.setGenericFieldNumber1(4L);

		UserEntity user = new UserEntity();
		List<UserEntity> usersList = new ArrayList<>();
		usersList.add(user);
		staffEntity.setUsersList(usersList);

		assertNotNull(staffEntity.toString());
	}

}
