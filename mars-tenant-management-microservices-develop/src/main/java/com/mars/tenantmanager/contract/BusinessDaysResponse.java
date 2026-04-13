package com.mars.tenantmanager.contract;

import com.maximus.mars.contract.BaseResponse;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

@Data
@EqualsAndHashCode(callSuper = false)
public class BusinessDaysResponse extends BaseResponse implements Serializable {

	@Serial
	private static final long serialVersionUID = -1447392589449960975L;

	BusinessDaysVO data;

	List<BusinessDaysVO> businessDays;

}
