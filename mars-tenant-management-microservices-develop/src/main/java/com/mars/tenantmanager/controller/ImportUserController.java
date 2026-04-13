package com.mars.tenantmanager.controller;

import com.mars.tenantmanager.contract.ImportUserVO;
import com.mars.tenantmanager.services.ImportUserService;
import com.mars.tenantmanager.util.TenantManagerConstants;
import com.maximus.mars.contract.BaseResponse;
import com.maximus.mars.contract.ErrorResponse;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.supercsv.io.CsvBeanWriter;
import org.supercsv.io.ICsvBeanWriter;
import org.supercsv.prefs.CsvPreference;

import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static com.mars.tenantmanager.util.TenantManagerConstants.X_B3_TRACEID;

@CrossOrigin(maxAge = 4000)
@RestController
@RequestMapping("/mars/tm")
@Slf4j
@RequiredArgsConstructor
public class ImportUserController {

	private final ImportUserService importUserService;

	private static final List<ImportUserVO> listUsers = new ArrayList<>();

	static {

		listUsers.add(new ImportUserVO("John", "", "Doe", "Yes", "JohnDoe@maximus.com", "123456", 123L, "", "",
				LocalDate.now(), null, "csr", "ConnectionPoint", "ACTIVE", null));
	}

	@GetMapping("/export/usertemplate")
	public void exportUserTemplate(HttpServletResponse response) throws IOException {

		response.setContentType("text/csv");

		String headerKey = "Content-Disposition";
		String headerValue = "attachment; filename=users_template.csv";
		response.setHeader(headerKey, headerValue);

		ICsvBeanWriter csvWriter = new CsvBeanWriter(response.getWriter(), CsvPreference.STANDARD_PREFERENCE);
		String[] csvHeader = { "First Name", "Middle Name", "Last Name", "Email", "Maximus ID", "Is Maximus Employee",
				"Start Date", "End Date", "Status", "Role Name", "Application Type" };
		String[] nameMapping = { "firstName", "middleInitial", "lastName", "email", "maxId",
				"isMaximusInternalEmployee", "startDate", "endDate", "status", "roleName", "applicationType" };

		csvWriter.writeHeader(csvHeader);

		for (ImportUserVO user : listUsers) {

			csvWriter.write(user, nameMapping);
		}

		csvWriter.close();
	}

	@CacheEvict(cacheNames = { "usersByProject",
			"teams" }, allEntries = true, cacheManager = "tenantUnawareCacheManager")
	@PostMapping(value = "/import/userlist", consumes = "multipart/form-data")
	public BaseResponse importUserList(@RequestHeader Map<String, String> headers,
			@RequestParam("transactionId") String transactionId, @RequestParam("userId") String userId,
			@RequestParam("file") MultipartFile file, @RequestParam("projectId") Long projectId) {

		BaseResponse response = new BaseResponse();
		response.setStatus(TenantManagerConstants.SUCCESS);

		try {

			importUserService.validateAndImportUserList(file, response, projectId, transactionId, userId,
					headers.get(X_B3_TRACEID));

		} catch (Exception e) {

			log.error("Exception {} occurred during user list import -> {}", e.getClass().getCanonicalName(),
					e.getLocalizedMessage(), e);
			setResponseFailStatus(response, response.getErrorResponse().getErrorMessage());
		}

		return response;
	}

	private void setResponseFailStatus(BaseResponse response, String message) {

		if (response.getErrorResponse() == null) {

			response.setErrorResponse(new ErrorResponse());
		}

		response.getErrorResponse().setErrorMessage(message);
		response.setStatus(TenantManagerConstants.FAIL);
	}

}
