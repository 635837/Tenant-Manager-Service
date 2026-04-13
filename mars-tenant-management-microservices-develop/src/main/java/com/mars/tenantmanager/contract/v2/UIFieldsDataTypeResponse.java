package com.mars.tenantmanager.contract.v2;

import com.maximus.mars.contract.BaseResponse;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;
import java.util.List;

@Data
@EqualsAndHashCode(callSuper = false)
public class UIFieldsDataTypeResponse extends BaseResponse {

	@Serial
	private static final long serialVersionUID = -754578360424262918L;

	private List<UIFieldsDataTypeVO> data;

}
