package com.eactive.eai.data.entity.onl.logger;

import com.eactive.eai.data.entity.AbstractEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.hibernate.annotations.Comment;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import java.io.Serializable;

@Data
@EqualsAndHashCode(onlyExplicitlyIncluded = true, callSuper = true)

@Entity
@Table(name="gwerrorlog")
@org.hibernate.annotations.Table(appliesTo = "gwerrorlog", comment = "gateway에서 사용하는 error 로그")
public class GatewayErrorLog extends AbstractEntity<GatewayErrorLogId> implements Serializable {
	private static final long serialVersionUID = 1L;

	@EmbeddedId
	@Comment("gateway error log id")
	private GatewayErrorLogId id;

	@Column( length=10)
	@Comment("송신수신구분")
	private String sendRecv;

	@Column(length=50)
	@Comment("송수신어댑터명")
	private String adapterName;

	@Column(length=300)
	@Comment("인스턴스명")
	private String instanceName;

	@Column(length=10)
	@Comment("엔코드")
	private String encode;

	@Column(length=100)
	@Comment("메시지키")
	private String msgKey;

	@Column(length=100)
	@Comment("추적키")
	private String traceKey;

	@Column(length=1000)
	@Comment("에러메시지")
	private String errMsg;

}
