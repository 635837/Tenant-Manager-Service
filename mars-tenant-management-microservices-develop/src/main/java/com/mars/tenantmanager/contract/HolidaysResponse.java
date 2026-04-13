package com.mars.tenantmanager.contract;

import com.maximus.mars.contract.BaseResponse;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

@Data
@EqualsAndHashCode(callSuper = false)
public class HolidaysResponse extends BaseResponse implements Serializable {

	@Serial
	private static final long serialVersionUID = -8650923494681194478L;

	private String holidayYear;
	private String period;
	private List<HolidayDetails> holidaysList;
	private Long projectId;

}
