package com.mars.tenantmanager.contract;

import com.maximus.mars.contract.BaseResponse;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

@Data
@EqualsAndHashCode(callSuper = false)
public class CPUserBaseResponse extends BaseResponse implements Serializable {

	@Serial
	private static final long serialVersionUID = -1810460898144074834L;

	List<CPUserActiveTime> users;

}
