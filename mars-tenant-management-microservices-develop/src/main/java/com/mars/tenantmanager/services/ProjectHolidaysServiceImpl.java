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
import com.mars.tenantmanager.util.TenantManagerConstants;
import com.maximus.mars.contract.ErrorResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import java.util.function.Predicate;

@Transactional(propagation = Propagation.REQUIRED, noRollbackFor = Exception.class)
@Service
@Slf4j
@RequiredArgsConstructor
public class ProjectHolidaysServiceImpl implements ProjectHolidaysService {

	private final HolidayEnumYearRepository holidayEnumYearRepository;

	private final ProjectHolidaysRepository projectHolidaysRepository;

	private final ProjectHolidayHistoryRepository projectHolidayHistoryRepository;

	@Override
	@CacheEvict(cacheNames = { "holidays" }, allEntries = true, cacheManager = "tenantUnawareCacheManager")
	public HolidaysResponse saveProjectHolidays(HolidaysRequest request) {

		HolidaysResponse holidaysResponse = new HolidaysResponse();
		Set<String> errorMessageList = new HashSet<>();

		// To save Holidays
		List<HolidaysEntity> holidaysList = new ArrayList<>();
		log.info("request == {}", request);
		List<HolidaysEntity> existingHolidays = projectHolidaysRepository.fetchAllByYear(request.getHolidayYear(),
				request.getProjectId());
		validateRequest(request, errorMessageList, existingHolidays);

		if (errorMessageList.isEmpty()) {

			log.info("Saving holidays...");

			request.getHolidaysList().forEach(holiday -> {

				HolidaysEntity holidaysEntity = getHoliday(holiday, existingHolidays);

				if (Objects.isNull(holidaysEntity)) {

					holidaysEntity = new HolidaysEntity();
				}

				populateHolidaysEntity(request, holiday, holidaysEntity);
				holidaysList.add(holidaysEntity);
			});

			log.info("Holiday entities = {}", holidaysList);
			// To Save ENUM_Year
			EnumYearEntity enumYearEntity = holidayEnumYearRepository.findByYear(request.getHolidayYear()).orElse(null);

			if (Objects.isNull(enumYearEntity)) {

				enumYearEntity = new EnumYearEntity();
				populateEnumYearEntity(request, enumYearEntity);
			}

			enumYearEntity.setHolidays(holidaysList);

			holidayEnumYearRepository.save(enumYearEntity);

			holidaysResponse = fetchAllHolidaysByYear(request.getHolidayYear(), request.getProjectId());
			saveHolidayHistory(request, holidaysResponse);
		}

		// To send the response
		if (!errorMessageList.isEmpty()) {

			String errorMsg = String.join(", ", errorMessageList);
			ErrorResponse errorResponse = new ErrorResponse();
			errorResponse.setErrorMessage(errorMsg.trim() + TenantManagerConstants.HOLIDAY_ERROR);
			holidaysResponse.setErrorResponse(errorResponse);
			holidaysResponse.setStatus(TenantManagerConstants.FAIL);

		} else {

			holidaysResponse.setStatus(TenantManagerConstants.SUCCESS);
		}

		return holidaysResponse;
	}

	private void saveHolidayHistory(HolidaysRequest request, HolidaysResponse holidaysResponse) {

		List<HolidayHistoryEntity> holidayHistoryEntityList = new ArrayList<>();

		if (holidaysResponse.getHolidaysList() != null && !holidaysResponse.getHolidaysList().isEmpty()) {

			String holidayYear = holidaysResponse.getHolidayYear();
			Long projectId = holidaysResponse.getProjectId();

			holidaysResponse.getHolidaysList().forEach(holidayDetails -> {

				HolidayHistoryEntity holidayHistoryEntity = new HolidayHistoryEntity();

				holidayHistoryEntity.setExcludeForSrInd(holidayDetails.isExcludeForSrInd());
				holidayHistoryEntity.setExcludeForTasksInd(holidayDetails.isExcludeForTaskInd());
				holidayHistoryEntity.setHolidayDate(holidayDetails.getHolidayDate());
				holidayHistoryEntity.setHolidayName(holidayDetails.getHolidayName());
				holidayHistoryEntity.setHolidayYear(holidayYear);
				holidayHistoryEntity.setProjectId(projectId);
				holidayHistoryEntity.setHolidayId(holidayDetails.getHolidayId());

				if (request.getPeriod() != null) {

					String yearStartDate = request.getPeriod().split("-")[0];
					String yearEndDate = request.getPeriod().split("-")[1];
					holidayHistoryEntity.setYearStartDate(yearStartDate);
					holidayHistoryEntity.setYearEndDate(yearEndDate);
				}

				holidayHistoryEntity.setCorrelationId(request.getCorrelationId());
				holidayHistoryEntityList.add(holidayHistoryEntity);
			});

			projectHolidayHistoryRepository.saveAll(holidayHistoryEntityList);
		}
	}

	private void populateEnumYearEntity(HolidaysRequest request, EnumYearEntity enumYearEntity) {

		enumYearEntity.setValue(request.getHolidayYear());
		enumYearEntity.setDescription(request.getHolidayYear());
		enumYearEntity.setReportLabel(request.getHolidayYear());

		if (request.getPeriod() != null) {

			String effectiveStartDate = request.getPeriod().split("-")[0];
			String effectiveEndDate = request.getPeriod().split("-")[1];
			enumYearEntity.setEffectiveStartDate(convertStringToDate(effectiveStartDate));
			enumYearEntity.setEffectiveEndDate(convertStringToDate(effectiveEndDate));
		}
	}

	private void populateHolidaysEntity(HolidaysRequest request, HolidayDetails holiday,
			HolidaysEntity holidaysEntity) {

		if (request.getPeriod() != null) {

			String yearStartDate = request.getPeriod().split("-")[0];
			String yearEndDate = request.getPeriod().split("-")[1];
			holidaysEntity.setYearStartDate(yearStartDate);
			holidaysEntity.setYearEndDate(yearEndDate);
		}

		holidaysEntity.setExcludeForSrInd(holiday.isExcludeForSrInd());
		holidaysEntity.setExcludeForTasksInd(holiday.isExcludeForTaskInd());

		holidaysEntity.setHolidayDate(holiday.getHolidayDate());
		holidaysEntity.setHolidayName(holiday.getHolidayName());
		holidaysEntity.setHolidayYear(request.getHolidayYear());
		holidaysEntity.setProjectId(request.getProjectId());
		holidaysEntity.setCorrelationId(request.getCorrelationId());
	}

	private HolidaysEntity getHoliday(HolidayDetails holiday, List<HolidaysEntity> existingHolidays) {

		HolidaysEntity result = null;
		Optional<HolidaysEntity> holidaysEntity = existingHolidays.stream()
				.filter(t -> t.getHolidayId().equals(holiday.getHolidayId())).findAny();

		if (holidaysEntity.isPresent()) {

			result = holidaysEntity.get();
		}

		return result;
	}

	@Override
	public HolidaysResponse fetchAllHolidaysByYear(String year, Long projectId) {

		HolidaysResponse holidaysResponse = null;

		if (year != null && projectId != null) {

			List<HolidaysEntity> holidaysEntityList = projectHolidaysRepository.fetchAllByYear(year, projectId);
			holidaysResponse = new HolidaysResponse();
			holidaysResponse.setHolidayYear(year);
			holidaysResponse.setProjectId(projectId);

			if (holidaysEntityList != null && !holidaysEntityList.isEmpty()) {

				List<HolidayDetails> holidayDetailList = new ArrayList<>();

				for (HolidaysEntity holidaysEntity : holidaysEntityList) {

					holidaysResponse.setPeriod(
							holidaysEntity.getYearStartDate() + "-" + holidaysEntity.getYearEndDate());
					HolidayDetails holidayDetails = new HolidayDetails();
					holidayDetails.setHolidayName(holidaysEntity.getHolidayName());
					holidayDetails.setExcludeForSrInd(holidaysEntity.getExcludeForSrInd());
					holidayDetails.setExcludeForTaskInd(holidaysEntity.getExcludeForTasksInd());
					holidayDetails.setHolidayDate(holidaysEntity.getHolidayDate());
					holidayDetails.setHolidayId(holidaysEntity.getHolidayId());
					holidayDetailList.add(holidayDetails);
				}

				holidaysResponse.setHolidaysList(holidayDetailList);
			}

			holidaysResponse.setStatus(TenantManagerConstants.SUCCESS);
		}

		return holidaysResponse;
	}

	@Override
	@CacheEvict(cacheNames = { "holidays" }, allEntries = true, cacheManager = "tenantUnawareCacheManager")
	public void deleteHolidayById(Long holidayId) {

		log.info(" Holiday ID {}", holidayId);

		if (holidayId != null) {

			boolean check = projectHolidaysRepository.existsById(holidayId);

			if (check) {

				projectHolidaysRepository.deleteById(holidayId);
			}
		}
	}

	private void validateRequest(HolidaysRequest request, Set<String> errorMessageList,
			List<HolidaysEntity> existingHolidays) {

		if (Objects.nonNull(request.getHolidaysList()) && !request.getHolidaysList().isEmpty()) {

			List<HolidayDetails> uniqueHolidaysByDate = request.getHolidaysList().stream()
					.filter(distinctByKey(HolidayDetails::getHolidayDate)).toList(); // NOSONAR
			List<HolidayDetails> uniqueHolidaysByName = request.getHolidaysList().stream()
					.filter(distinctByKey(HolidayDetails::getHolidayName)).toList(); // NOSONAR

			if ((uniqueHolidaysByDate.size() < request.getHolidaysList().size()) || newHolidayDateAlreadyExists(
					request.getHolidaysList(), existingHolidays)) {

				errorMessageList.add("Duplicate holidays with same date are not allowed.");
			}

			if (uniqueHolidaysByName.size() < request.getHolidaysList().size() || newHolidayNameAlreadyExists(
					request.getHolidaysList(), existingHolidays)) {

				errorMessageList.add("Duplicate holidays with same name are not allowed.");
			}

		} else {

			errorMessageList.add("No holidays present in the request to add or update!");
		}
	}

	private boolean newHolidayDateAlreadyExists(List<HolidayDetails> holidaysList,
			List<HolidaysEntity> existingHolidays) {

		return holidaysList.stream().anyMatch(holiday -> {

			boolean exists = false;

			if (Objects.isNull(holiday.getHolidayId())) {

				exists = existingHolidays.stream().anyMatch(t -> t.getHolidayDate().equals(holiday.getHolidayDate()));
			}

			return exists;
		});
	}

	private boolean newHolidayNameAlreadyExists(List<HolidayDetails> holidaysList,
			List<HolidaysEntity> existingHolidays) {

		return holidaysList.stream().anyMatch(holiday -> {

			boolean exists = false;

			if (Objects.isNull(holiday.getHolidayId())) {

				exists = existingHolidays.stream()
						.anyMatch(t -> t.getHolidayName().equalsIgnoreCase(holiday.getHolidayName()));
			}

			return exists;
		});
	}

	public <T> Predicate<T> distinctByKey(Function<? super T, ?> keyExtractor) {

		Set<Object> seen = ConcurrentHashMap.newKeySet();

		return t -> seen.add(keyExtractor.apply(t));
	}

	public ZonedDateTime convertStringToDate(String dateValue) {

		ZonedDateTime date = null;
		DateTimeFormatter dtf = DateTimeFormatter.ofPattern("MM/dd/yyyy");

		if (dateValue != null) {

			try {

				date = LocalDate.parse(dateValue, dtf).atStartOfDay(ZoneOffset.UTC);

			} catch (Exception e) {

				log.error("error in convert string to ZonedDateTime {} ", dateValue, e);
			}
		}

		return date;
	}

	@Override
	public HolidaysResponse getPreviousCalendarHolidays(Long projectId) {

		HolidaysResponse holidaysResponse = null;
		Iterable<EnumYearEntity> enumYearList = holidayEnumYearRepository.findAll();
		List<Integer> yearList = new ArrayList<>();

		if (enumYearList.iterator().hasNext()) {

			for (EnumYearEntity enumYearEntity : enumYearList) {

				yearList.add(Integer.parseInt(enumYearEntity.getValue()));
			}

			Integer latestYear = Collections.max(yearList);
			holidaysResponse = fetchAllHolidaysByYear(latestYear.toString(), projectId);
		}

		return holidaysResponse;
	}

}
