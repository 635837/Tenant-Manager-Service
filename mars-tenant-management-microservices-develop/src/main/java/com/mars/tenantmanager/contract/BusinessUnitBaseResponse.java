package com.mars.tenantmanager.contract;

import com.maximus.mars.contract.BaseResponse;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

@Data
@EqualsAndHashCode(callSuper = false)
public class BusinessUnitBaseResponse extends BaseResponse implements Serializable {

	@Serial
	private static final long serialVersionUID = -3354650316689973899L;

	List<TeamVO> teams;
	List<BusinessUnitListVO> businessUnits;
	BusinessUnitVO data;

}
