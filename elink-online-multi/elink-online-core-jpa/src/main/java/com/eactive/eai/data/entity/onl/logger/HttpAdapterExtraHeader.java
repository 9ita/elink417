//package com.eactive.eai.data.entity.onl.logger;
//
//import jakarta.persistence.Column;
//import jakarta.persistence.ConstraintMode;
//import jakarta.persistence.EmbeddedId;
//import jakarta.persistence.Entity;
//import jakarta.persistence.ForeignKey;
//import jakarta.persistence.Index;
//import jakarta.persistence.JoinColumn;
//import jakarta.persistence.JoinColumns;
//import jakarta.persistence.ManyToOne;
//import jakarta.persistence.Table;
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
