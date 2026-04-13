package com.mars.tenantmanager.contract.v2;

import com.maximus.mars.contract.BaseResponse;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

@Data
@EqualsAndHashCode(callSuper = false)
public class UIConfigV2Response extends BaseResponse implements Serializable {

	@Serial
	private static final long serialVersionUID = 6160640267369951409L;

	private List<UIPageVO> pages;

}
