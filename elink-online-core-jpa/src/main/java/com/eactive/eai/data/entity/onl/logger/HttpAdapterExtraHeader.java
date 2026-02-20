//package com.eactive.eai.data.entity.onl.logger;
//
//import javax.persistence.Column;
//import javax.persistence.ConstraintMode;
//import javax.persistence.EmbeddedId;
//import javax.persistence.Entity;
//import javax.persistence.ForeignKey;
//import javax.persistence.Index;
//import javax.persistence.JoinColumn;
//import javax.persistence.JoinColumns;
//import javax.persistence.ManyToOne;
//import javax.persistence.Table;
//
//import org.hibernate.annotations.Comment;
//
//import com.eactive.eai.data.entity.AbstractEntity;
//
//import lombok.Data;
//import lombok.EqualsAndHashCode;
//import lombok.ToString;
//
//@Data
//@EqualsAndHashCode(onlyExplicitlyIncluded = true, callSuper = true)
//
//@Entity
//@Table(name = "http_adapter_extra_header", indexes = {
//		@Index(name = "idx_guid_service_number", columnList = "weekday, guid, service_process_number") })
//public class HttpAdapterExtraHeader extends AbstractEntity<HttpAdapterExtraHeaderId> {
//
//	private static final long serialVersionUID = 1L;
//
//	@EmbeddedId
//	private HttpAdapterExtraHeaderId id;
//
//	@Column(name = "value", nullable = false, length = 500)
//	@Comment("헤더 값")
//	private String value;
//
//	@ManyToOne
//	@JoinColumns({
//			@JoinColumn(name = "weekday", referencedColumnName = "weekday", insertable = false, updatable = false, foreignKey = @ForeignKey(ConstraintMode.NO_CONSTRAINT)),
//			@JoinColumn(name = "guid", referencedColumnName = "guid", insertable = false, updatable = false, foreignKey = @ForeignKey(ConstraintMode.NO_CONSTRAINT)),
//			@JoinColumn(name = "service_process_number", referencedColumnName = "service_process_number", insertable = false, updatable = false, foreignKey = @ForeignKey(ConstraintMode.NO_CONSTRAINT)) })
//	@ToString.Exclude
//	private HttpAdapterExtraLog log;
//}
