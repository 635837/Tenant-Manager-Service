package com.mars.tenantmanager.contract;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ImportUserVO implements Serializable {

	@Serial
	private static final long serialVersionUID = -1606752605157772088L;

	private String firstName;
	private String middleInitial;
	private String lastName;
	private String isMaximusInternalEmployee;
	private String email;
	private String maxId;
	private Long projectId;
	@JsonIgnore
	private String startDateString;
	@JsonIgnore
	private String endDateString;
	private LocalDate startDate;
	private LocalDate endDate;
	private String roleName;
	private String applicationType;
	private String status;
	private List<String> messages = new ArrayList<>();

}
