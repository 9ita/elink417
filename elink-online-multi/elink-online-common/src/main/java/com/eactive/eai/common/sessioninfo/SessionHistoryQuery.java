package com.eactive.eai.common.sessioninfo;

import com.eactive.eai.common.dao.Keys;

public class SessionHistoryQuery {

	public static final String INSERT_SESSION_HISTORY = String.join(System.getProperty("line.separator"), 
			" 	INSERT INTO",
			" 	" + Keys.TABLE_OWNER + "TSEAISM05 SM05",
			" 	(HISTORYID, GUID, USERID, UUID, HISTORYDSTCD, RSPNSRSLTDVSN, BODY, TRANTIME, REMOTEIP)",
			" 	VALUES",
			" 	(",
			"	?, ", //HISTORYID
			"	?, ", //GUID
			"	?, ", //USERID
			"	?, ", //UUID
			"	?, ", //HISTORYDSTCD
			"	?, ", //RSPNSRSLTDVSN
			"	?, ", //BODY
			"	?, ", //TRANTIME
			"	?) "  //REMOTEIP
			);
}
