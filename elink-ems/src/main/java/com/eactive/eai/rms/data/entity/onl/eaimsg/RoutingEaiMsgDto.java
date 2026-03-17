package com.eactive.eai.rms.data.entity.onl.eaimsg;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor

public class RoutingEaiMsgDto {

	/** 서비스코드 - tseaihe01 */
	@JsonProperty("EAISVCNAME")
	private String eaiSvcName;

	/** 서버인스턴스명 - tseaiad02 */
	@JsonProperty("EAISEVRINSTNCNAME")
	private String eaiSevrInstncName;

	/** 인터페이스 사용유형 - tseaihe01 */
	@JsonProperty("SVCMOTIVUSEDSTCD")
	private String svcMotivUsedStcd;

	/** 수동인터페이스 유형 - tseaihe02 */
	@JsonProperty("PSVINTFACDSTICNAME")
	private String psvIntfacDsticName;

	/** 거래건수 - tseaisr01.wholprcssnoitm */
	@JsonProperty("TOT")
	private Integer tot;

	/** Flow contro - tseaihe01 */
	@JsonProperty("FLOWCTRLROUTNAME")
	private String flowCtrlRoutName;

	/** 비동기 라우팅명 - tseaifr02 */
	@JsonProperty("NONMOTIVROUTURINAME")
	private String nonMotivRoutUriName;

	/** 업무구분코드 - tseaihe01 */
	@JsonProperty("EAIBZWKDSTCD")
	private String eaiBzwkDstcd;

}
