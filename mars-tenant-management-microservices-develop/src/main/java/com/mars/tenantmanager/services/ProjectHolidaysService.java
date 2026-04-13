package com.mars.tenantmanager.services;

import com.mars.tenantmanager.contract.HolidaysRequest;
import com.mars.tenantmanager.contract.HolidaysResponse;

public interface ProjectHolidaysService {

	HolidaysResponse saveProjectHolidays(HolidaysRequest request);

	HolidaysResponse fetchAllHolidaysByYear(String year, Long projectId);

	void deleteHolidayById(Long holidayId);

	HolidaysResponse getPreviousCalendarHolidays(Long projectId);

}
