package com.eactive.eai.rms.data.entity.man.cm;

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
public class CmLogDetailEntityId implements Serializable {
   private static final long serialVersionUID = 1L;

   @Column(unique = true, nullable = false, length = 40)
   @Comment("GUID")
   private String guid;

   @Column(name = "resource_path", length = 8)
   @Comment("리소스경로")
   private String resourcePath;

   @Column(name = "resource_name", length = 4)
   @Comment("리소스파일명")
   private String resourceName;
}