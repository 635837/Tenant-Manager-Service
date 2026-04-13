package com.mars.tenantmanager.controller;

import com.mars.tenantmanager.contract.ImportUserVO;
import com.mars.tenantmanager.services.ImportUserService;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.PrintWriter;
import java.time.LocalDate;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith({ MockitoExtension.class })
class ImportUserControllerTest {

	@InjectMocks
	ImportUserController controller;

	@Mock
	@SuppressWarnings("unused")
	private ImportUserService importUserService;

	@Test
	void exportUserTemplateTest(@Mock HttpServletResponse response, @Mock PrintWriter printWriter) throws Exception {

		ImportUserVO importUserVO = new ImportUserVO();
		importUserVO.setFirstName("Soumya");
		importUserVO.setMiddleInitial("M");
		importUserVO.setLastName("testLastName");
		importUserVO.setEmail("soumyammetagudli@maximus.com");
		importUserVO.setMaxId("414578");
		importUserVO.setIsMaximusInternalEmployee("YES");
		importUserVO.setStartDate(LocalDate.now());
		importUserVO.setEndDate(LocalDate.now());
		importUserVO.setStatus("ACTIVE");
		importUserVO.setRoleName("csr");
		importUserVO.setApplicationType("Tenant Manager");

		when(response.getWriter()).thenReturn(printWriter);

		controller.exportUserTemplate(response);

		verify(response).setContentType("text/csv");
	}

}
