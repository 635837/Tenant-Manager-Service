package com.mars.tenantmanager.services;

import com.mars.tenantmanager.contract.CPUserActiveTime;
import com.mars.tenantmanager.contract.CPUserBaseResponse;
import com.mars.tenantmanager.contract.CPUserReport;
import com.mars.tenantmanager.contract.CPUserReportProjectIdList;
import com.mars.tenantmanager.contract.CPUserRequest;
import com.mars.tenantmanager.contract.ConfigProperties;
import com.mars.tenantmanager.model.v2.ProjectEntityV2;
import com.mars.tenantmanager.model.v2.UserEntityV2;
import com.mars.tenantmanager.repository.v2.ProjectRepositoryV2;
import com.mars.tenantmanager.repository.v2.UserActivityDetailsRepositoryV2;
import com.mars.tenantmanager.repository.v2.UserRepositoryV2;
import com.mars.tenantmanager.util.TenantManagerConstants;
import com.maximus.mars.common.credentials.service.AWSS3ManagerService;
import com.maximus.mars.crm.multitenant.service.DateTimeProvider;
import lombok.EqualsAndHashCode;
import lombok.extern.slf4j.Slf4j;
import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.supercsv.cellprocessor.ParseLong;
import org.supercsv.cellprocessor.constraint.NotNull;
import org.supercsv.cellprocessor.ift.CellProcessor;
import org.supercsv.io.CsvBeanWriter;
import org.supercsv.io.ICsvBeanWriter;
import org.supercsv.prefs.CsvPreference;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.FileWriter;
import java.nio.file.Files;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;

@Slf4j
@Configuration
@EnableScheduling
@Service
@EqualsAndHashCode(callSuper = false)
public class CPUserService extends AwsS3Service {

	private final UserActivityDetailsRepositoryV2 userActivityDetailsRepositoryV2;

	private final UserRepositoryV2 userRepositoryV2;

	private final ProjectRepositoryV2 projectRepositoryV2;

	private final CPUserReportProjectIdList projectIdList;

	@Value("${user-report.max-active-time}")
	private Double userActiveMaxTime;

	@Value("${user-report.report-generation-date}")
	private int reportGenerationDate;

	@Value("${user-report.user-report-s3-path:user-report/DEV}")
	private String s3path;

	private final static String TMP_DIR = "/tmp/";

	public CPUserService(ConfigProperties configProperties, AWSS3ManagerService awsS3ManagerService,
			UserActivityDetailsRepositoryV2 userActivityDetailsRepositoryV2, UserRepositoryV2 userRepositoryV2,
			ProjectRepositoryV2 projectRepositoryV2, CPUserReportProjectIdList projectIdList) {

		super(configProperties, awsS3ManagerService);
		this.userActivityDetailsRepositoryV2 = userActivityDetailsRepositoryV2;
		this.userRepositoryV2 = userRepositoryV2;
		this.projectRepositoryV2 = projectRepositoryV2;
		this.projectIdList = projectIdList;
	}

	@Scheduled(cron = "${user-report.schedule}")
	@SchedulerLock(name = "PublishUserReportLocks_TMServices", lockAtLeastFor = "${user-report.min-lock}", lockAtMostFor = "${user-report.max-lock}")
	public void initiateActiveUserReportGeneration() {

		try {

			log.info("List of project ids {}", projectIdList.getProjectId());

			projectIdList.getProjectId().forEach(projectId -> {

				CPUserRequest request = new CPUserRequest();
				request.setProjectId(projectId);
				LocalDate localStartDate = getStartDateValue(reportGenerationDate + 1);
				LocalDate localEndDate = getEndDateValue(reportGenerationDate);

				request.setStartDate(localStartDate);
				request.setEndDate(localEndDate);

				String fileName = generateFileName(request);
				List<CPUserActiveTime> cpUserActiveTimes = createActiveTimeData(request);
				generateCSVAndPublishUserReport(cpUserActiveTimes, fileName);
			});

		} catch (Exception ex) {

			log.error("Exception in initiateActiveUserReportGeneration: {}", ex.getLocalizedMessage());
		}
	}

	public CPUserBaseResponse createCPActiveTimeReport(CPUserRequest request) {

		CPUserBaseResponse userBaseResponse = new CPUserBaseResponse();

		try {

			List<CPUserActiveTime> cpUserActiveTimes = createActiveTimeData(request);
			userBaseResponse.setUsers(cpUserActiveTimes);
			userBaseResponse.setStatus(TenantManagerConstants.SUCCESS);
			String fileName = generateFileName(request);
			generateCSVAndPublishUserReport(cpUserActiveTimes, fileName);

		} catch (Exception ex) {

			log.error("Exception in createCPActiveTimeReport: {}", ex.getLocalizedMessage());
			userBaseResponse.setStatus(TenantManagerConstants.FAIL);
		}

		log.info("userBaseResponse {}", userBaseResponse);

		return userBaseResponse;
	}

	public static <T> Predicate<T> distinctByKey(Function<? super T, ?> keyExtractor) {

		Set<Object> seen = ConcurrentHashMap.newKeySet();

		return t -> seen.add(keyExtractor.apply(t));
	}

	private LocalDate getStartDateValue(int input) {

		LocalDate today = DateTimeProvider.get().timeNow().toLocalDate();
		today = today.withDayOfMonth(input);
		today = today.minusMonths(1);
		log.info("date range {}", today.withDayOfMonth(input));

		return today.withDayOfMonth(input);
	}

	private LocalDate getEndDateValue(int input) {

		LocalDate today = DateTimeProvider.get().timeNow().toLocalDate();

		return today.withDayOfMonth(input);
	}

	private List<CPUserActiveTime> createActiveTimeData(CPUserRequest request) {

		List<CPUserActiveTime> cpUserActiveTimes = new ArrayList<>();
		List<UserEntityV2> userEntityList = userRepositoryV2.getUsersByProject(request.getProjectId());
		log.info("size {}, userEntityList {}", userEntityList.size(), userEntityList);
		ZoneId defaultZoneId = ZoneOffset.UTC;
		ZonedDateTime startDate = request.getStartDate().atStartOfDay(defaultZoneId);
		ZonedDateTime endDate = request.getEndDate().atStartOfDay(defaultZoneId).plusDays(1L).minusSeconds(1L);
		log.info("startDate: {}, endDate: {}", startDate, endDate);
		Long defaultTime = Math.round(userActiveMaxTime * 3600L);

		for (UserEntityV2 userEntity : userEntityList) {

			long totalTime = 0L;
			List<CPUserReport> userReportList = userActivityDetailsRepositoryV2.getActiveUserReport(
					request.getProjectId(), userEntity.getUserId(), startDate, endDate);
			log.info("userReportList {} ", userReportList);

			if (!userReportList.isEmpty()) {

				List<CPUserReport> uniqueDates = userReportList.stream().filter(distinctByKey(CPUserReport::getDate))
						.collect(Collectors.toList()); // NOSONAR
				log.info("User uniqueDates size {}, {}", uniqueDates.size(), uniqueDates);

				for (CPUserReport uniqueDate : uniqueDates) {

					log.info("Filter date for {}", uniqueDate.getDate());
					List<CPUserReport> filteredDateList = userReportList.stream()
							.filter(cpUserReport -> cpUserReport.getDate().isEqual(uniqueDate.getDate()))
							.collect(Collectors.toList()); // NOSONAR
					log.info("User filteredDateList {}", filteredDateList);

					totalTime = calculateTotalTime(totalTime, defaultTime, filteredDateList);
				}

				CPUserActiveTime userActiveTime = new CPUserActiveTime();

				long hours = totalTime / 3600;
				long minutes = (totalTime / 60) % 60;
				long seconds = totalTime % 60;
				String minute;

				if (minutes >= 0 && minutes <= 9) {

					minute = "0" + minutes;

				} else {

					minute = Long.toString(minutes);
				}

				String hour = Long.toString(hours);
				String second = Long.toString(seconds);
				String time = String.join(":", hour, minute, second);

				log.info("totalTime {}, time {}", totalTime, time);
				userActiveTime.setActiveTime(time);
				userActiveTime.setUserId(userReportList.getFirst().getUserId());
				userActiveTime.setEmail(userReportList.getFirst().getEmail());
				userActiveTime.setFirstName(userReportList.getFirst().getFirstName());
				userActiveTime.setLastName(userReportList.getFirst().getLastName());
				cpUserActiveTimes.add(userActiveTime);
			}
		}

		return cpUserActiveTimes;
	}

	private Long calculateTotalTime(Long totalTime, Long defaultTime, List<CPUserReport> filteredDateList) {

		ZonedDateTime previousRecordDate = null;
		Long actualTime = 0L;
		CPUserReport lastUserReport = filteredDateList.getLast();

		if (filteredDateList.size() == 1 || (lastUserReport != null && lastUserReport.getActionId().equals("1"))) {

			actualTime = defaultTime;
			totalTime = totalTime + actualTime;

		} else if (filteredDateList.isEmpty()) {

			actualTime = 0L;
			totalTime = totalTime + actualTime;

		} else {

			for (CPUserReport report : filteredDateList) {

				if (previousRecordDate == null) {

					previousRecordDate = report.getSessionTime();
					log.info("previousRecordDate == {} && report.getActionId().equals(1) == {}", previousRecordDate,
							report.getActionId().equals("1"));

				} else if (report.getActionId().equals("2") || report.getActionId().equals("3")) {

					long timeDifference =
							report.getSessionTime().toInstant().getEpochSecond() - previousRecordDate.toInstant()
									.getEpochSecond();
					log.info("timeDifference {} seconds", timeDifference);
					actualTime = actualTime + timeDifference;
					previousRecordDate = null;
				}
			}

			if (actualTime > defaultTime) {

				actualTime = defaultTime;
			}

			totalTime = totalTime + actualTime;
		}

		log.info("actualTime {} before calculating total time {}", actualTime, totalTime);

		return totalTime;
	}

	private void generateCSVAndPublishUserReport(List<CPUserActiveTime> cpUserActiveTimes, String fileName) {

		CellProcessor[] processors = new CellProcessor[] { new ParseLong(), // userId
				new NotNull(), // First name
				new NotNull(), // Last name
				new NotNull(), // email
				new NotNull() // Active Time
		};

		try (FileWriter fileWriter = new FileWriter(fileName);
				ICsvBeanWriter beanWriter = new CsvBeanWriter(fileWriter, CsvPreference.STANDARD_PREFERENCE)) {

			String[] header = { "userId", "firstName", "lastName", "email", "activeTime" };
			beanWriter.writeHeader(header);

			for (CPUserActiveTime userActiveTime : cpUserActiveTimes) {

				beanWriter.write(userActiveTime, header, processors);
			}

			// do not remove explicit close - not saving properly without it.
			beanWriter.close(); // NOSONAR
			File file = new File(fileName);
			logFileContents(file);
			publishDataInS3(s3path + fileName, file);

			if (file.exists()) {

				printFileContent(file);
				Files.delete(file.toPath());
				log.info("file deleted ");

			} else {

				log.info("file did not exist {}, {}", fileName, file);
			}

		} catch (Exception exception) {

			log.error("Error in file generation {}", exception.getLocalizedMessage());
		}
	}

	private void logFileContents(File file) {

		try (BufferedReader br = new BufferedReader(new FileReader(file))) {

			StringBuilder logString = new StringBuilder();

			for (String line; (line = br.readLine()) != null; ) {

				logString.append(line).append("|");
			}

			log.info("csv CPUserReport contents prior to save to s3: {}", logString);

		} catch (Exception e) {

			log.error("unable to read form csv CPUserReport file. error: {}", ExceptionUtils.getRootCauseMessage(e));
		}
	}

	private static void printFileContent(File file) throws FileNotFoundException {

		Scanner input = new Scanner(file);
		StringBuilder sb = new StringBuilder();

		while (input.hasNextLine()) {

			sb.append(input.nextLine());
		}

		log.info("file Content {}", sb);
		input.close();
	}

	private String generateFileName(CPUserRequest request) {

		String fileName = "";
		ProjectEntityV2 projectEntity = projectRepositoryV2.findById(request.getProjectId()).orElse(null);
		String startDate = request.getStartDate().toString();
		startDate = startDate.replace("-", "");
		String endDate = request.getEndDate().toString();
		endDate = endDate.replace("-", "");

		if (projectEntity != null) {

			fileName = TMP_DIR + projectEntity.getProjectName() + "_" + projectEntity.getProjectId() + "_" + startDate + "_"
					+ endDate + ".csv";
		}

		log.info("Generated user report file name {}", fileName);

		return fileName;
	}

}
