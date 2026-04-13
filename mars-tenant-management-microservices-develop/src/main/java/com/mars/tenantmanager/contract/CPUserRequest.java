package com.mars.tenantmanager.contract;

import lombok.Data;

import java.time.LocalDate;

@Data
public class CPUserRequest {

	Long projectId;

	LocalDate startDate;

	LocalDate endDate;

}
