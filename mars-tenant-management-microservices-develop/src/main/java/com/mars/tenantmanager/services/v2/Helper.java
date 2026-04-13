package com.mars.tenantmanager.services.v2;

import com.mars.tenantmanager.util.TenantManagerConstants;
import com.maximus.mars.contract.BaseResponse;
import com.maximus.mars.contract.ErrorResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class Helper {

	public void logError(Exception ex, BaseResponse response) {

		log.error("Service error {}, {}", ex.getMessage(), ex.getLocalizedMessage());
		ErrorResponse errorResponse = new ErrorResponse();
		errorResponse.setErrorMessage(ex.getMessage());
		response.setErrorResponse(errorResponse);
		response.setStatus(TenantManagerConstants.FAIL);
	}

}
