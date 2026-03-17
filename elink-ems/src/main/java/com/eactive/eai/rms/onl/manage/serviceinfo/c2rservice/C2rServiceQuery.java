package com.eactive.eai.rms.onl.manage.serviceinfo.c2rservice;

public class C2rServiceQuery {

	public static final String MIG_DEL_HE04 = "DELETE FROM %s.TSEAIHE04 WHERE EXTNLINSTIIDNFINAME = '%s';";
	public static final String MIG_INS_HE04 = "INSERT INTO %s.TSEAIHE04 "
			+ "( EXTNLINSTIIDNFINAME"
			+ ", SVCPRCSSNO"
			+ ", PSVINTFACDSTICNAME"
			+ ", PSVSYSBZWKDSTCD"
			+ ", PSVSYSIDNAME"
			+ ", PSVSYSSVCDSTICNAME"
			+ ", PSVSYSADPTRBZWKGROUPNAME"
			+ ", FLOVRYN"
			+ ", CHNGEONOT"
			+ ", CHNGMSGIDNAME"
			+ ", BASCRSPNSMSGCMPRCTNT"
			+ ", BASCRSPNSCHNGEONOT"
			+ ", BASCRSPNSCHNGMSGIDNAME"
			+ ", ERRRSPNSMSGCMPRCTNT"
			+ ", ERRRSPNSCHNGEONOT"
			+ ", ERRRSPNSCHNGMSGIDNAME"
			+ ", NEXTSVCPRCSSNO"
			+ ", OUTBNDROUTNAME"
			+ ", TOUTVAL"
			+ ", CMPENSVCPRCSSDSTICNAME"
			+ ", SUPPLDELYN"
			+ ", HDRCTRLDSTCD"
			+ ", HDRREFCLSNAME"
			+ ", EAISEVRDSTCD"
			+ ", MODFIMGTSTUSDSTCD"
			+ ", EAILASTAMNDYMS"
			+ ", ADPTRBZWKGROUPDESC "
			+ ") VALUES ( '%s', %s, '%s', '%s', '%s', '%s', '%s', '%s', '%s', '%s', '%s', '%s', '%s', '%s', '%s', '%s', %s, '%s', %s, '%s', '%s', '%s', '%s', '%s', '%s', '%s', '%s' );";
	
}
