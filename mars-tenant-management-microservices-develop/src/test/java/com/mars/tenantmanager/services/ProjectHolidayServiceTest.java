package com.mars.tenantmanager.services;

import com.mars.tenantmanager.contract.HolidayDetails;
import com.mars.tenantmanager.contract.HolidaysRequest;
import com.mars.tenantmanager.contract.HolidaysResponse;
import com.mars.tenantmanager.model.EnumYearEntity;
import com.mars.tenantmanager.model.HolidayHistoryEntity;
import com.mars.tenantmanager.model.HolidaysEntity;
import com.mars.tenantmanager.repository.HolidayEnumYearRepository;
import com.mars.tenantmanager.repository.ProjectHolidayHistoryRepository;
import com.mars.tenantmanager.repository.ProjectHolidaysRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

@ExtendWith({ MockitoExtension.class })
class ProjectHolidayServiceTest {

	@InjectMocks
	ProjectHolidaysServiceImpl projectHolidaysService;

	@Mock
	private HolidayEnumYearRepository holidayEnumYearRepository;

	@Mock
	private ProjectHolidaysRepository projectHolidaysRepository;

	@Mock
	private ProjectHolidayHistoryRepository projectHolidayHistoryRepository;

	@Test
	void blockDuplicateSaveProjectHolidaysTest() {

		HolidaysRequest request = new HolidaysRequest();
		request.setHolidayYear("2020");
		request.setPeriod("01/01/2020 - 12/31/2030");
		request.setCreatedOn(ZonedDateTime.now(ZoneOffset.UTC));
		request.setCreatedBy("admin");
		request.setUpdatedBy(null);
		request.setUpdatedOn(null);

		HolidayDetails holidayDetails = new HolidayDetails();
		holidayDetails.setHolidayId(1L);
		holidayDetails.setHolidayName("Christmas");
		holidayDetails.setExcludeForSrInd(true);
		holidayDetails.setExcludeForTaskInd(true);
		holidayDetails.setHolidayDate(LocalDate.now());

		HolidayDetails holidayDetails2 = new HolidayDetails();
		holidayDetails2.setHolidayId(2L);
		holidayDetails2.setHolidayName("Christmas");
		holidayDetails2.setExcludeForSrInd(true);
		holidayDetails2.setExcludeForTaskInd(true);
		holidayDetails2.setHolidayDate(LocalDate.now());

		List<HolidayDetails> holidaysList = new ArrayList<>();
		holidaysList.add(holidayDetails);
		holidaysList.add(holidayDetails2);

		request.setHolidaysList(holidaysList);
		request.setProjectId(1L);
		request.setCorrelationId("2we47899983jd");
		request.setUiid("12334");

		HolidaysEntity holidaysEntity = new HolidaysEntity();
		holidaysEntity.setHolidayId(2L);
		holidaysEntity.setYearStartDate("01/01/2020");
		holidaysEntity.setYearEndDate("12/31/2020");
		holidaysEntity.setHolidayName("Christmas");
		holidaysEntity.setExcludeForSrInd(true);
		holidaysEntity.setExcludeForTasksInd(true);
		holidaysEntity.setHolidayDate(LocalDate.of(2020, 12, 25));
		holidaysEntity.setHolidayYear("2020");

		List<HolidaysEntity> holidaysEntityList = new ArrayList<>();
		holidaysEntityList.add(holidaysEntity);

		when(projectHolidaysRepository.fetchAllByYear(Mockito.anyString(), Mockito.anyLong()))
		        .thenReturn(holidaysEntityList);

		HolidaysResponse holidaysResponse = projectHolidaysService.saveProjectHolidays(request);

		assertEquals(
		        "Duplicate holidays with same name are not allowed., Duplicate holidays with same date are not allowed. - holiday/s already exists",
		        holidaysResponse.getErrorResponse().getErrorMessage());
	}

	@Test
	void saveProjectHolidaysTestWithNoHolidayDetailsList() {

		HolidaysRequest request = new HolidaysRequest();
		request.setHolidayYear("2020");
		request.setPeriod("01/01/2020 - 12/31/2020");
		request.setCreatedOn(ZonedDateTime.now(ZoneOffset.UTC));
		request.setCreatedBy("admin");
		request.setUpdatedBy(null);
		request.setUpdatedOn(null);

		List<HolidayDetails> holidaysList = new ArrayList<>();

		request.setHolidaysList(holidaysList);
		request.setProjectId(1L);
		request.setCorrelationId("2we47899983jd");
		request.setUiid("12334");

		HolidaysEntity holidaysEntity = new HolidaysEntity();
		holidaysEntity.setHolidayId(2L);
		holidaysEntity.setYearStartDate("01/01/2020");
		holidaysEntity.setYearEndDate("12/31/2020");
		holidaysEntity.setHolidayName("Christmas");
		holidaysEntity.setExcludeForSrInd(true);
		holidaysEntity.setExcludeForTasksInd(true);
		holidaysEntity.setHolidayDate(LocalDate.of(2020, 12, 25));
		holidaysEntity.setHolidayYear("2020");

		List<HolidaysEntity> holidaysEntityList = new ArrayList<>();
		holidaysEntityList.add(holidaysEntity);

		when(projectHolidaysRepository.fetchAllByYear(Mockito.anyString(), Mockito.anyLong()))
		        .thenReturn(holidaysEntityList);

		HolidaysResponse holidaysResponse = projectHolidaysService.saveProjectHolidays(request);

		assertEquals("fail", holidaysResponse.getStatus());
	}

	@Test
	void fetchAllHolidaysByYearTest() {

		HolidaysEntity holidaysEntity = new HolidaysEntity();
		holidaysEntity.setHolidayId(1L);
		holidaysEntity.setYearStartDate("01/01/2020");
		holidaysEntity.setYearEndDate("12/31/2020");
		holidaysEntity.setHolidayName("Christmas");
		holidaysEntity.setExcludeForSrInd(true);
		holidaysEntity.setExcludeForTasksInd(true);
		holidaysEntity.setHolidayDate(LocalDate.of(2020, 12, 25));
		holidaysEntity.setHolidayId(1L);

		List<HolidaysEntity> holidaysEntityList = new ArrayList<>();
		holidaysEntityList.add(holidaysEntity);

		when(projectHolidaysRepository.fetchAllByYear(Mockito.anyString(), Mockito.anyLong()))
		        .thenReturn(holidaysEntityList);

		HolidaysResponse holidaysResponse = projectHolidaysService.fetchAllHolidaysByYear("2020", 1L);

		assertEquals("success", holidaysResponse.getStatus());
	}

	@Test
	void deleteHolidayByIdTest() {

		when(projectHolidaysRepository.existsById(Mockito.anyLong())).thenReturn(true);

		doNothing().when(projectHolidaysRepository).deleteById(Mockito.anyLong());

		projectHolidaysService.deleteHolidayById(1L);

		verify(projectHolidaysRepository).deleteById(1L);
	}

	@Test
	void getPreviousCalendarHolidaysTest() {

		EnumYearEntity enumYearEntity = new EnumYearEntity();
		enumYearEntity.setValue("2019");
		List<EnumYearEntity> enumYearList = new ArrayList<>();
		enumYearList.add(enumYearEntity);

		when(holidayEnumYearRepository.findAll()).thenReturn(enumYearList);

		HolidaysEntity holidaysEntity = new HolidaysEntity();
		holidaysEntity.setHolidayId(1L);
		holidaysEntity.setYearStartDate("01/01/2019");
		holidaysEntity.setYearEndDate("12/31/2019");
		holidaysEntity.setHolidayName("Christmas");
		holidaysEntity.setExcludeForSrInd(true);
		holidaysEntity.setExcludeForTasksInd(true);
		holidaysEntity.setHolidayDate(LocalDate.of(2019, 12, 25));
		holidaysEntity.setHolidayId(1L);

		List<HolidaysEntity> holidaysEntityList = new ArrayList<>();
		holidaysEntityList.add(holidaysEntity);

		when(projectHolidaysRepository.fetchAllByYear(Mockito.anyString(), Mockito.anyLong()))
		        .thenReturn(holidaysEntityList);

		HolidaysResponse holidaysResponse = projectHolidaysService.getPreviousCalendarHolidays(1L);

		assertEquals("success", holidaysResponse.getStatus());
	}

	@Test
	void allowSaveProjectHolidaysTest() {

		HolidaysRequest request = new HolidaysRequest();
		request.setHolidayYear("2020");
		request.setPeriod("01/01/2020 - 12/31/2020");
		request.setCreatedOn(ZonedDateTime.now(ZoneOffset.UTC));
		request.setCreatedBy("admin");
		request.setUpdatedBy(null);
		request.setUpdatedOn(null);

		HolidayDetails holidayDetails = new HolidayDetails();
		holidayDetails.setHolidayName("Diwali");
		holidayDetails.setExcludeForSrInd(true);
		holidayDetails.setExcludeForTaskInd(true);
		holidayDetails.setHolidayDate(LocalDate.of(2020, 11, 10));

		List<HolidayDetails> holidaysList = new ArrayList<>();
		holidaysList.add(holidayDetails);

		request.setHolidaysList(holidaysList);
		request.setProjectId(1L);
		request.setCorrelationId("2we47899983jd");
		request.setUiid("12334");

		HolidaysEntity holidaysEntity = new HolidaysEntity();
		holidaysEntity.setHolidayId(2L);
		holidaysEntity.setYearStartDate("01/01/2020");
		holidaysEntity.setYearEndDate("12/31/2020");
		holidaysEntity.setHolidayName("Christmas");
		holidaysEntity.setExcludeForSrInd(true);
		holidaysEntity.setExcludeForTasksInd(true);
		holidaysEntity.setHolidayDate(LocalDate.of(2020, 12, 25));
		holidaysEntity.setHolidayYear("2020");

		List<HolidaysEntity> holidaysEntityList = new ArrayList<>();
		holidaysEntityList.add(holidaysEntity);

		when(projectHolidaysRepository.fetchAllByYear(Mockito.anyString(), Mockito.anyLong()))
		        .thenReturn(holidaysEntityList);

		List<HolidayHistoryEntity> holidayHistoryEntities = new ArrayList<>();
		when(projectHolidayHistoryRepository.saveAll(Mockito.any())).thenReturn(holidayHistoryEntities);

		HolidaysResponse holidaysResponse = projectHolidaysService.saveProjectHolidays(request);

		assertEquals("success", holidaysResponse.getStatus());
	}

}
