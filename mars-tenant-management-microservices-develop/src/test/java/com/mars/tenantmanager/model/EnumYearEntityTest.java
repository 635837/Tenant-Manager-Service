package com.mars.tenantmanager.model;

import org.junit.jupiter.api.Test;

import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.assertNotNull;

class EnumYearEntityTest {

	@Test
	void enumYearEntityTest() {

		ZonedDateTime zdtNow = ZonedDateTime.now(ZoneOffset.UTC);
		Date now = Date.from(zdtNow.toInstant());

		EnumYearEntity enumYearEntity = getEnumYearEntity(now, zdtNow);

		assertNotNull(enumYearEntity.toString());
	}

	private static EnumYearEntity getEnumYearEntity(Date now, ZonedDateTime zdtNow) {

		EnumYearEntity enumYearEntity = new EnumYearEntity();
		enumYearEntity.setCorrelationId("1234");
		enumYearEntity.setCreatedBy("abc");
		enumYearEntity.setCreatedOn(now);
		enumYearEntity.setDescription("desc");
		enumYearEntity.setEffectiveEndDate(zdtNow);
		enumYearEntity.setEffectiveStartDate(zdtNow);
		enumYearEntity.setGenericFieldDate1(zdtNow);
		enumYearEntity.setGenericFieldDate2(zdtNow);
		enumYearEntity.setGenericFieldDate3(zdtNow);
		enumYearEntity.setGenericFieldDate4(zdtNow);
		enumYearEntity.setValue("value");
		enumYearEntity.setUpdatedOn(now);
		enumYearEntity.setUpdatedBy("abc");
		enumYearEntity.setUiid("uiid");
		enumYearEntity.setScope("scope");
		enumYearEntity.setReportLabel("report");
		enumYearEntity.setOrderByDefault(1.0f);
		enumYearEntity.setGenericFieldText4("text4");
		enumYearEntity.setGenericFieldText3("text3");
		enumYearEntity.setGenericFieldText2("text2");
		enumYearEntity.setGenericFieldText1("text1");
		enumYearEntity.setGenericFieldNumber4(1L);
		enumYearEntity.setGenericFieldNumber2(2L);
		enumYearEntity.setGenericFieldNumber3(3L);
		enumYearEntity.setGenericFieldNumber1(4L);
		return enumYearEntity;
	}

}
