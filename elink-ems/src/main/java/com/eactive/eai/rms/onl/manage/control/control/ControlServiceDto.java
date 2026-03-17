package com.eactive.eai.rms.onl.manage.control.control;

import lombok.Data;

@Data
public class ControlServiceDto {
	String eaibzwkdstcd;
	
	String eaisvcname;//osidinstino
	String eaisvcdesc;//adptrbzwkgroupdesc
	
	// 통제 테이블 공통
	String eaictrlname;
	String eaictrldsticctnt;
	
}
