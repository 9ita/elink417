package com.eactive.eai.rms.onl.manage.serviceinfo.b2bservice;

public class B2bServiceQuery {

	public static final String MIG_DEL_HE03 = "DELETE FROM %s.TSEAIHE03 WHERE EXTNLINSTIIDNFINAME = '%s';";
	public static final String MIG_INS_HE03 = "INSERT INTO %s.TSEAIHE03 "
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
