package com.eactive.eai.rms.data.entity.man.chnlInfoIntegration;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Comment;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.io.Serializable;

@Data
@NoArgsConstructor
@AllArgsConstructor

@Embeddable
public class ChnlInfoIntegrationId implements Serializable {
   private static final long serialVersionUID = 1L;

   @Column(nullable = false, length = 10)
   @Comment("데이터구분코드")
   private String datadstcd;

   @Column(nullable = false, length = 10)
   @Comment("서비스종류")
   private String servicetype;

   @Column(nullable = false, length = 10)
   @Comment("코드명")
   private String codename;
}