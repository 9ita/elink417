package com.eactive.eai.rms.onl.loader.dto;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

/**
 * Interface 데이터를 담는 DTO
 * 10개 테이블 데이터 포함:
 * TSEAIHE01 (EAIMessage), TSEAIHE02 (ServiceMessage), TSEAIMS02 (EAIReferenceMessage),
 * TSEAIFR01 (CondPerRtgInfo), TSEAIFR03 (BizKey), TSEAIHS04 (StandardMessageInfo),
 * TSEAIHS05 (StandardMessageItem), TSEAIFR06 (B2BExtract),
 * TSEAIHS14 (SubMessageInfo), TSEAIHS15 (SubMessageItem)
 */
public class InterfaceDataDto {

	private String interfaceId;
	private String interfaceName;
	private String userId;

	// 10개 테이블 데이터를 담는 Map (테이블명 -> 데이터 리스트)
	private HashMap<String, List<HashMap<String, String>>> tableDataMap;

	// 표준 메시지 키 (Onl 동기화용)
	private String stdMsgKey;

	public InterfaceDataDto() {
		this.tableDataMap = new HashMap<>();
		initializeTableLists();
	}

	private void initializeTableLists() {
		tableDataMap.put("TSEAIHE01", new ArrayList<>());
		tableDataMap.put("TSEAIHE02", new ArrayList<>());
		tableDataMap.put("TSEAIMS02", new ArrayList<>());
		tableDataMap.put("TSEAIFR01", new ArrayList<>());
		tableDataMap.put("TSEAIFR03", new ArrayList<>());
		tableDataMap.put("TSEAIHS04", new ArrayList<>());
		tableDataMap.put("TSEAIHS05", new ArrayList<>());
		tableDataMap.put("TSEAIFR06", new ArrayList<>());
		tableDataMap.put("TSEAIHS14", new ArrayList<>());
		tableDataMap.put("TSEAIHS15", new ArrayList<>());
	}

	public String getInterfaceId() {
		return interfaceId;
	}

	public void setInterfaceId(String interfaceId) {
		this.interfaceId = interfaceId;
	}

	public String getInterfaceName() {
		return interfaceName;
	}

	public void setInterfaceName(String interfaceName) {
		this.interfaceName = interfaceName;
	}

	public String getUserId() {
		return userId;
	}

	public void setUserId(String userId) {
		this.userId = userId;
	}

	public HashMap<String, List<HashMap<String, String>>> getTableDataMap() {
		return tableDataMap;
	}

	public void setTableDataMap(HashMap<String, List<HashMap<String, String>>> tableDataMap) {
		this.tableDataMap = tableDataMap;
	}

	public String getStdMsgKey() {
		return stdMsgKey;
	}

	public void setStdMsgKey(String stdMsgKey) {
		this.stdMsgKey = stdMsgKey;
	}

	/**
	 * 특정 테이블에 데이터 추가
	 */
	public void addTableData(String tableName, HashMap<String, String> data) {
		List<HashMap<String, String>> list = tableDataMap.get(tableName);
		if (list != null) {
			list.add(data);
		}
	}

	/**
	 * 특정 테이블의 데이터 리스트 가져오기
	 */
	public List<HashMap<String, String>> getTableData(String tableName) {
		return tableDataMap.get(tableName);
	}

	/**
	 * TSEAIHE01 테이블 데이터 Builder
	 */
	public static class TSEAIHE01Builder {
		private HashMap<String, String> data = new HashMap<>();

		public TSEAIHE01Builder eaisvcname(String value) {
			data.put("EAISVCNAME", value);
			return this;
		}

		public TSEAIHE01Builder eaibzwkdstcd(String value) {
			data.put("EAIBZWKDSTCD", value);
			return this;
		}

		public TSEAIHE01Builder svchmseonot(String value) {
			data.put("SVCHMSEONOT", value);
			return this;
		}

		public TSEAIHE01Builder svcmotivusedstcd(String value) {
			data.put("SVCMOTIVUSEDSTCD", value);
			return this;
		}

		public TSEAIHE01Builder svcprcesdsticname(String value) {
			data.put("SVCPRCESDSTICNAME", value);
			return this;
		}

		public TSEAIHE01Builder flowctrlroutname(String value) {
			data.put("FLOWCTRLROUTNAME", value);
			return this;
		}

		public TSEAIHE01Builder intgradsticname(String value) {
			data.put("INTGRADSTICNAME", value);
			return this;
		}

		public TSEAIHE01Builder svcbfclmnlogyn(String value) {
			data.put("SVCBFCLMNLOGYN", value);
			return this;
		}

		public TSEAIHE01Builder gstatsysadptrbzwkgroupname(String value) {
			data.put("GSTATSYSADPTRBZWKGROUPNAME", value);
			return this;
		}

		public TSEAIHE01Builder sevrloglvelno(String value) {
			data.put("SEVRLOGLVELNO", value);
			return this;
		}

		public TSEAIHE01Builder svcloglvelno(String value) {
			data.put("SVCLOGLVELNO", value);
			return this;
		}

		public TSEAIHE01Builder eaisvcdesc(String value) {
			data.put("EAISVCDESC", value);
			return this;
		}

		public TSEAIHE01Builder simyn(String value) {
			data.put("SIMYN", value);
			return this;
		}

		public TSEAIHE01Builder createby(String value) {
			data.put("CREATEBY", value);
			return this;
		}

		public TSEAIHE01Builder updateby(String value) {
			data.put("UPDATEBY", value);
			return this;
		}

		public TSEAIHE01Builder createon(String value) {
			data.put("CREATEON", value);
			return this;
		}

		public TSEAIHE01Builder updateon(String value) {
			data.put("UPDATEON", value);
			return this;
		}

	// [추가 2026-01-11] HE01 추가 필드들
	public TSEAIHE01Builder author(String value) {
		data.put("AUTHOR", value);
		return this;
	}

	public TSEAIHE01Builder dmnderrchngidname(String value) {
		data.put("DMNDERRCHNGIDNAME", value);
		return this;
	}

	public TSEAIHE01Builder eaisevrdstcd(String value) {
		data.put("EAISEVRDSTCD", value);
		return this;
	}

	public TSEAIHE01Builder trantype(String value) {
		data.put("TRANTYPE", value);
		return this;
	}

	public TSEAIHE01Builder useyn(String value) {
		data.put("USEYN", value);
		return this;
	}

	public TSEAIHE01Builder internalexternaldvcd(String value) {
		data.put("INTERNALEXTERNALDVCD", value);
		return this;
	}

		/**
		 * 기본값이 빈 문자열인 필드들을 한번에 설정
		 */
		public TSEAIHE01Builder withDefaults() {
			data.put("ERREAISVCNAME", "");
			data.put("DMNDERRCHNGIDNAME", "");
			data.put("DMNDERRFLDNAME", "");
			data.put("RSPNSERRCHNGIDNAME", "");
			data.put("RSPNSERRFLDNAME", "");
			data.put("DEVUSERID", "");
			data.put("BANKUSERID", "");
			data.put("REQCHGR", "");
			data.put("REQCHGRTLNO", "");
			data.put("RESCHGR", "");
			data.put("RESCHGRTLNO", "");
			return this;
		}

		public HashMap<String, String> build() {
			return data;
		}
	}

	/**
	 * TSEAIHE02 테이블 데이터 Builder
	 */
	public static class TSEAIHE02Builder {
		private HashMap<String, String> data = new HashMap<>();

		public TSEAIHE02Builder eaisvcname(String value) {
			data.put("EAISVCNAME", value);
			return this;
		}

		public TSEAIHE02Builder svcprcssno(String value) {
			data.put("SVCPRCSSNO", value);
			return this;
		}

		public TSEAIHE02Builder psvintfacdsticname(String value) {
			data.put("PSVINTFACDSTICNAME", value);
			return this;
		}

		public TSEAIHE02Builder psvsysbzwkdstcd(String value) {
			data.put("PSVSYSBZWKDSTCD", value);
			return this;
		}

		public TSEAIHE02Builder psvsysidname(String value) {
			data.put("PSVSYSIDNAME", value);
			return this;
		}

		public TSEAIHE02Builder psvsysadptrbzwkgroupname(String value) {
			data.put("PSVSYSADPTRBZWKGROUPNAME", value);
			return this;
		}

		public TSEAIHE02Builder chngeonot(String value) {
			data.put("CHNGEONOT", value);
			return this;
		}

		public TSEAIHE02Builder chngmsgidname(String value) {
			data.put("CHNGMSGIDNAME", value);
			return this;
		}

		public TSEAIHE02Builder bascrspnschngeonot(String value) {
			data.put("BASCRSPNSCHNGEONOT", value);
			return this;
		}

		public TSEAIHE02Builder bascrspnschngmsgidname(String value) {
			data.put("BASCRSPNSCHNGMSGIDNAME", value);
			return this;
		}

		public TSEAIHE02Builder nextsvcprcssno(String value) {
			data.put("NEXTSVCPRCSSNO", value);
			return this;
		}

		public TSEAIHE02Builder outbndroutname(String value) {
			data.put("OUTBNDROUTNAME", value);
			return this;
		}

		public TSEAIHE02Builder toutval(String value) {
			data.put("TOUTVAL", value);
			return this;
		}

		public TSEAIHE02Builder hdrctrldstcd(String value) {
			data.put("HDRCTRLDSTCD", value);
			return this;
		}

		public TSEAIHE02Builder restoption(String value) {
			data.put("RESTOPTION", value);
			return this;
		}

		/**
		 * 기본값이 빈 문자열이거나 고정값인 필드들을 한번에 설정
		 */
		public TSEAIHE02Builder withDefaults() {
			data.put("PSVSYSSVCDSTICNAME", "");
			data.put("FLOVRYN", "0");
			data.put("BASCRSPNSMSGCMPRCTNT", "");
			data.put("ERRRSPNSMSGCMPRCTNT", "");
			data.put("ERRRSPNSCHNGEONOT", "0");
			data.put("ERRRSPNSCHNGMSGIDNAME", "");
			data.put("CMPENSVCPRCSSDSTICNAME", "");
			data.put("SUPPLDELYN", "0");
			data.put("HDRREFCLSNAME", "");
			return this;
		}

		public HashMap<String, String> build() {
			return data;
		}
	}

	/**
	 * TSEAIHE01 Builder 생성 편의 메서드
	 */
	public static TSEAIHE01Builder buildTSEAIHE01() {
		return new TSEAIHE01Builder();
	}

	/**
	 * TSEAIHE02 Builder 생성 편의 메서드
	 */
	public static TSEAIHE02Builder buildTSEAIHE02() {
		return new TSEAIHE02Builder();
	}
}
