package com.mars.tenantmanager.contract.v2;

import com.maximus.mars.contract.BaseResponse;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;
import java.io.Serializable;

@Data
@EqualsAndHashCode(callSuper = false)
public class UIFieldV2Response extends BaseResponse implements Serializable {

	@Serial
	private static final long serialVersionUID = 1327459466699693694L;

	private UIFieldV2VO data;

}
