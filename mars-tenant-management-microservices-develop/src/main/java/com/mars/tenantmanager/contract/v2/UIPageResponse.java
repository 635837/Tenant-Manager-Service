package com.mars.tenantmanager.contract.v2;

import com.maximus.mars.contract.BaseResponse;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;
import java.io.Serializable;

@Data
@EqualsAndHashCode(callSuper = false)
public class UIPageResponse extends BaseResponse implements Serializable {

	@Serial
	private static final long serialVersionUID = 6213745662104646151L;

	private UIPageVO data;

}
