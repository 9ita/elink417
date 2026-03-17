package com.eactive.eai.rms.onl.manage.serviceinfo.submessage;

public class SubMessageMigQuery {

	public static final String MIG_DEL_HS01 = "DELETE FROM %s.TSEAIHS01 WHERE BZWKSVCKEYNAME = '%s';";
	public static final String MIG_INS_HS01 = "INSERT INTO %s.TSEAIHS01 "
			+ "( BZWKSVCKEYNAME"
			+ ", CICSTRANDSTICIDNFR"
			+ ", SPLIZDMNDDSTCD"
			+ ", GROUPCONO"
			+ ", RECVTRANNAME"
			+ ", PRCSSRSULTRECVTRANNO"
			+ ", SCRENDSTICIDNFR"
			+ ", OSIDINSTINO"
			+ ", WTINEXTNLDSTCD"
			+ ", OGTRANRSTRYN"
			+ ", CMPXTRANDMNDDSTCD"
			+ ", SYSOPEREVIRNDSTCD"
			+ ", TRANSTUSDSTICIDNFR"
			+ ", EAITRANNAME"
			+ ", STNDTELGMWTINEXTNLDSTCD"
			+ ", CHNLDSTCD"
			+ ", CHNLDTALSBZWKDSTCD"
			+ ", MDIADSTCD"
			+ ", TRANBRNCD"
			+ ", USEREMPID"
			+ ", EAISEVRDSTCD"
			+ ", MODFIMGTSTUSDSTCD"
			+ ", EAILASTAMNDYMS"
			+ ", BNKCD "
			+ ") VALUES ( '%s', '%s', '%s', '%s', '%s', '%s', '%s', '%s', '%s', '%s', '%s', '%s', '%s', '%s', '%s', '%s', '%s', '%s', '%s', '%s', '%s', '%s', '%s', '%s' );";
	public static final String MIG_DEL_HS04 = "DELETE FROM %s.TSEAIHS04 WHERE BZWKSVCKEYNAME = '%s';";
	public static final String MIG_INS_HS04 = "INSERT INTO %s.TSEAIHS04 "
			+ "( BZWKSVCKEYNAME"
			+ ", EAISVCNAME"
			+ ", EAITRANNAME"
			+ ", EAISEVRDSTCD"
			+ ", MODFIMGTSTUSDSTCD"
			+ ", EAILASTAMNDYMS "
			+ ") VALUES ( '%s', '%s', '%s', '%s', '%s', '%s' );";
	public static final String MIG_DEL_HS05 = "DELETE FROM %s.TSEAIHS05 WHERE BZWKSVCKEYNAME = '%s';";
	public static final String MIG_INS_HS05 = "INSERT INTO %s.TSEAIHS05 "
			+ "( BZWKSVCKEYNAME"
			+ ", COLUMNNAME"
			+ ", COLUMNVALUE "
			+ ") VALUES ( '%s', '%s', '%s' );";
}
