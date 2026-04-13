package com.mars.tenantmanager.contract.v2;

import com.maximus.mars.contract.BaseResponse;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;
import java.io.Serializable;

@Data
@EqualsAndHashCode(callSuper = false)
public class UIGridV2Response extends BaseResponse implements Serializable {

	@Serial
	private static final long serialVersionUID = 3497912423658154532L;

	private UIGridV2VO data;

}
