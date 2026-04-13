package com.mars.tenantmanager.contract.v2;

import com.maximus.mars.contract.BaseResponse;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;

@Data
@EqualsAndHashCode(callSuper = false)
public class UITemplateListResponse extends BaseResponse implements Serializable {

	@Serial
	private static final long serialVersionUID = -1550638901242929673L;

	private ArrayList<UITemplatesVO> data;

}
