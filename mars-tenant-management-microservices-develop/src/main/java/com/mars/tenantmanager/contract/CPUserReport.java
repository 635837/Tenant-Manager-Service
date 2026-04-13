package com.mars.tenantmanager.contract;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Generated;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.ZonedDateTime;

@Data
@Generated
@NoArgsConstructor
@AllArgsConstructor
public class CPUserReport {

	private Long activityId;

	private String actionId;

	private Long userId;

	private ZonedDateTime sessionTime;

	private int month;

	private int day;

	private LocalDate date;

	private String firstName;

	private String lastName;

	private String email;

	public CPUserReport(Long activityId, String actionId, Long userId, ZonedDateTime sessionTime, ZonedDateTime date, // NOSONAR
			int day, int month, String firstName, String lastName, String email) {

		this.activityId = activityId;
		this.actionId = actionId;
		this.userId = userId;
		this.sessionTime = sessionTime;
		if (null != date)
			this.date = date.toLocalDate();
		this.day = day;
		this.month = month;
		this.firstName = firstName;
		this.lastName = lastName;
		this.email = email;
	}

}
