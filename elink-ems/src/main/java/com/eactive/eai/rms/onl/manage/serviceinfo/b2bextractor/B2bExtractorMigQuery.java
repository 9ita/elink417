package com.eactive.eai.rms.onl.manage.serviceinfo.b2bextractor;

public class B2bExtractorMigQuery {
	
	public static final String MIG_DEL_FR06 = "DELETE FROM %s.TSEAIFR06 WHERE EAISVCNAME = '%s';";
	public static final String MIG_INS_FR06 = "INSERT INTO %s.TSEAIFR06 "
			+ "( EAISVCNAME"
			+ ", SVCPRCSSNO"
			+ ", SVCROUTCLSNAME"
			+ ", ADPTRROUTCLSNAME"
			+ ", EAISEVRDSTCD"
			+ ", MODFIMGTSTUSDSTCD"
			+ ", EAILASTAMNDYMS "
			+ ") VALUES ( '%s', %s, '%s', '%s', '%s', '%s', '%s' );";
}
