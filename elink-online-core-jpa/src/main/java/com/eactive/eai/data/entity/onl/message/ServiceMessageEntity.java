package com.eactive.eai.data.entity.onl.message;

import java.io.Serializable;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapsId;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;

import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.Comment;

import com.eactive.eai.data.entity.AbstractEntity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NonNull;
import lombok.ToString;

@Data
@EqualsAndHashCode(onlyExplicitlyIncluded = true, callSuper = true)

@Entity
@Table(name = "tseaihe02")
@org.hibernate.annotations.Table(appliesTo = "tseaihe02", comment = "EAI서비스정보")
public class ServiceMessageEntity extends AbstractEntity<ServiceMessageEntityId> implements Serializable {

	private static final long serialVersionUID = 1L;

	@EmbeddedId
	private ServiceMessageEntityId id;

	@Column(length = 1)
	@Comment("기본응답변환유무")
	private String bascrspnschngeonot;

	@Column(length = 50)
	@Comment("기본응답변환메시지ID")
	private String bascrspnschngmsgidname;

	@Column(length = 20)
	@Comment("기본응답메시지비교값")
	private String bascrspnsmsgcmprctnt;

	@Column(length = 1)
	@Comment("변환유무")
	private String chngeonot;

	@Column(length = 50)
	@Comment("변환메시지ID")
	private String chngmsgidname;

	@Column(length = 20)
	@Comment("보상서비스처리코드")
	private String cmpensvcprcssdsticname;

	@Column(length = 1)
	@Comment("오류응답변환유무")
	private String errrspnschngeonot;

	@Column(length = 50)
	@Comment("오류응답변환메시지ID")
	private String errrspnschngmsgidname;

	@Column(length = 20)
	@Comment("오류응답메시지비교값")
	private String errrspnsmsgcmprctnt;

	@Column(length = 1)
	@Comment("FailOver여부")
	private String flovryn;

	@Column(length = 2)
	@Comment("헤더제어구분코드")
	private String hdrctrldstcd;

	@Column(length = 100)
	@Comment("참고클래스명")
	private String hdrrefclsname;

	@Comment("다음서비스처리번호")
	@ColumnDefault("0")
	private Integer nextsvcprcssno;

	@Column(length = 50)
	@Comment("Outbound라우팅명")
	private String outbndroutname;

	@Column(length = 4)
	@Comment("수동인터페이스유형")
	private String psvintfacdsticname;

	@Column(length = 50)
	@Comment("수동시스템어댑터업무그룹명")
	private String psvsysadptrbzwkgroupname;

	@Column(length = 4)
	@Comment("수동업무시스템명")
	private String psvsysbzwkdstcd;

	@Column(length = 12)
	@Comment("수동시스템ID")
	private String psvsysidname;

	@Column(length = 20)
	@Comment("수동시스템서비스구분명")
	private String psvsyssvcdsticname;

	@Column(length = 1000)
	@Comment("REST 옵션")
	private String restoption;

	@Column(length = 1)
	@Comment("추가삭제여부")
	private String suppldelyn;

	@Column(length = 2)
	@Comment("타임아웃 코드")
	private String timeoutcode;

	@Comment("타임아웃값")
	@ColumnDefault("0")
	private Long toutval;

	@ManyToOne
	@JoinColumn(name = "eaisvcname", insertable = false, updatable = false)
	@MapsId("eaisvcname")
	@ToString.Exclude
	private EAIMessageEntity eaimessage;

	@OneToMany(mappedBy = "serviceMessageEntity", cascade = CascadeType.ALL, orphanRemoval = true)
	@OrderBy("eaisvcname, svcprcssno, refmsgidno")
	@ToString.Exclude
	private List<EAIReferenceMessage> eaiReferenceMessages;

	@OneToMany(mappedBy = "serviceMessageEntity", cascade = CascadeType.ALL, orphanRemoval = true)
	@OrderBy("eaisvcname, svcprcssno, ruleserno")
	@ToString.Exclude
	private List<CondPerRtgInfoEntity> condPerRtgInfos;
	
	@Override
	public @NonNull ServiceMessageEntityId getId() {
		return id;
	}
}
