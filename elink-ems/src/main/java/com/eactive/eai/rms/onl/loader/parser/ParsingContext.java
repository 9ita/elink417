package com.eactive.eai.rms.onl.loader.parser;

/**
 * [추가 2026-01-24] XML 파싱 컨텍스트 DTO
 * TransactionLoader2ServiceImpl의 eimsGlobalVariableMap을 대체
 * - XML 파싱 중 공유되는 전역 변수들을 캡슐화
 */
public class ParsingContext {

	// 업무 관련 정보
	private String bizCode = "na";           // biz_code
	private String srcTrnCd = "";            // src_trn_cd - 거래코드
	private String inpSrvcTlmId = "";        // inp_srvc_tlm_id - 입력서비스전문ID
	private String tbObDscd = "";            // tb_ob_dscd - 당발/타발구분 (1:당발, 2:타발)
	private String frotBzwrCd = "";          // frot_bzwr_cd - 대외업무코드
	private String frotIstsCd = "";          // frot_ists_cd - 대외기관코드
	private String mdKdcd = "";              // md_kdcd - 매체종류코드
	private String frotTrnDscd = "";         // frot_trn_dscd - 대외거래구분코드
	private String ftlmByclCd = "";          // ftlm_bycl_cd - 전문분류코드
	private String recpSvrDisId = "";        // recp_svr_dis_id - 수신서버구분ID

	// 암호화 관련 정보
	private String algo = null;              // algo - 암호화 알고리즘
	private String iv = null;                // iv - 초기화 벡터
	private String secretKey = null;         // secretKey - 비밀키
	private String extOption = null;         // extOption - 확장 옵션

	public ParsingContext() {
	}

	// Getters and Setters
	public String getBizCode() {
		return bizCode;
	}

	public void setBizCode(String bizCode) {
		this.bizCode = bizCode;
	}

	public String getSrcTrnCd() {
		return srcTrnCd;
	}

	public void setSrcTrnCd(String srcTrnCd) {
		this.srcTrnCd = srcTrnCd;
	}

	public String getInpSrvcTlmId() {
		return inpSrvcTlmId;
	}

	public void setInpSrvcTlmId(String inpSrvcTlmId) {
		this.inpSrvcTlmId = inpSrvcTlmId;
	}

	public String getTbObDscd() {
		return tbObDscd;
	}

	public void setTbObDscd(String tbObDscd) {
		this.tbObDscd = tbObDscd;
	}

	public String getFrotBzwrCd() {
		return frotBzwrCd;
	}

	public void setFrotBzwrCd(String frotBzwrCd) {
		this.frotBzwrCd = frotBzwrCd;
	}

	public String getFrotIstsCd() {
		return frotIstsCd;
	}

	public void setFrotIstsCd(String frotIstsCd) {
		this.frotIstsCd = frotIstsCd;
	}

	public String getMdKdcd() {
		return mdKdcd;
	}

	public void setMdKdcd(String mdKdcd) {
		this.mdKdcd = mdKdcd;
	}

	public String getFrotTrnDscd() {
		return frotTrnDscd;
	}

	public void setFrotTrnDscd(String frotTrnDscd) {
		this.frotTrnDscd = frotTrnDscd;
	}

	public String getFtlmByclCd() {
		return ftlmByclCd;
	}

	public void setFtlmByclCd(String ftlmByclCd) {
		this.ftlmByclCd = ftlmByclCd;
	}

	public String getRecpSvrDisId() {
		return recpSvrDisId;
	}

	public void setRecpSvrDisId(String recpSvrDisId) {
		this.recpSvrDisId = recpSvrDisId;
	}

	public String getAlgo() {
		return algo;
	}

	public void setAlgo(String algo) {
		this.algo = algo;
	}

	public String getIv() {
		return iv;
	}

	public void setIv(String iv) {
		this.iv = iv;
	}

	public String getSecretKey() {
		return secretKey;
	}

	public void setSecretKey(String secretKey) {
		this.secretKey = secretKey;
	}

	public String getExtOption() {
		return extOption;
	}

	public void setExtOption(String extOption) {
		this.extOption = extOption;
	}

	/**
	 * 암호화 키 조합 반환 (기관코드_업무코드)
	 */
	public String getEncryptionKey() {
		return frotIstsCd + "_" + frotBzwrCd;
	}

	/**
	 * 암호화 정보가 설정되어 있는지 확인
	 */
	public boolean hasEncryptionInfo() {
		return algo != null;
	}

	@Override
	public String toString() {
		return "ParsingContext{" +
				"bizCode='" + bizCode + '\'' +
				", srcTrnCd='" + srcTrnCd + '\'' +
				", inpSrvcTlmId='" + inpSrvcTlmId + '\'' +
				", tbObDscd='" + tbObDscd + '\'' +
				", frotBzwrCd='" + frotBzwrCd + '\'' +
				", frotIstsCd='" + frotIstsCd + '\'' +
				", mdKdcd='" + mdKdcd + '\'' +
				", frotTrnDscd='" + frotTrnDscd + '\'' +
				", ftlmByclCd='" + ftlmByclCd + '\'' +
				", recpSvrDisId='" + recpSvrDisId + '\'' +
				", hasEncryption=" + hasEncryptionInfo() +
				'}';
	}
}
