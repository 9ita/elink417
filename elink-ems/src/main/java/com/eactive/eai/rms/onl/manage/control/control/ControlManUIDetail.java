package com.eactive.eai.rms.onl.manage.control.control;

import java.util.List;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper=true)
public class ControlManUIDetail extends ControlManUISearch {
	List<String> arrEaiSvcName;
	String startTime;
	String endTime;
	
}
