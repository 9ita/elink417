package com.eactive.eai.rms.data.entity.man.cm;

import com.eactive.eai.data.entity.AbstractEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NonNull;
import org.hibernate.annotations.Comment;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.io.Serializable;

@Data
@EqualsAndHashCode(onlyExplicitlyIncluded = true, callSuper = true)

@Entity
@Table(name = "tseairm37")
@org.hibernate.annotations.Table(appliesTo = "tseairm37", comment = "CMLOG기본")
public class CmLogEntity extends AbstractEntity<String> implements Serializable {
   private static final long serialVersionUID = 1L;

   @Id
   @Column(unique = true, nullable = false, length = 40)
   @Comment("GUID")
   private String guid;

   @Column(name = "service_type", length = 8)
   @Comment("서비스타입")
   private String serviceType;

   @Column(name = "appl_cd", length = 4)
   @Comment("업무구분코드")
   private String applCd;

   @Column(name = "deploy_id", length = 8)
   @Comment("반영ID")
   private String deployId;

   @Column(name = "rollback_yn", length = 1)
   @Comment("롤백여부")
   private String rollbackYn;

   @Column(name = "success_yn", length = 1)
   @Comment("성공여부")
   private String successYn;

   @Column(name = "error_msg", length = 2000)
   @Comment("오류메시지")
   private String errorMsg;

   @Column(name = "deploy_time", length = 14)
   @Comment("반영시간")
   private String deployTime;

   @Column(name = "deploy_end_time", length = 14)
   @Comment("반영종료시간")
   private String deployEndTime;

   @Override
   public @NonNull String getId() {
      return guid;
   }
}