package com.eactive.eai.rms.data.entity.man.adapterstatus;

import com.eactive.eai.data.entity.AbstractEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.hibernate.annotations.Comment;

import jakarta.persistence.*;
import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(onlyExplicitlyIncluded = true, callSuper = true)

@Entity
@Table(name = "adapter_status_send_history")
@org.hibernate.annotations.Table(appliesTo = "adapter_status_send_history", comment = "어댑터 상태정보 송신 히스토리")
public class AdapterStatusSendHistory extends AbstractEntity<Long> implements Serializable {

    @Id
    @TableGenerator(name = "adapter_status_send_history", table = "hibernate_sequences", initialValue = 1, allocationSize = 1)
    @GeneratedValue(strategy = GenerationType.TABLE, generator = "adapter_status_send_history")
    @Column(name = "id")
    private Long id;

    @Column(length = 10)
    @Comment("데이터소스명")
    private String datasourcename;

    @Column(length = 20)
    @Comment("알림 채널")
    private String channel;

    @Column(length = 10)
    @Comment("알림 레벨")
    private String level;

    @Column(length = 10)
    @Comment("메시지 타입")
    private String type;

    @Column(length = 50)
    @Comment("어댑터 그룹")
    private String adaptergroup;

    @Column(length = 50)
    @Comment("인스턴스명")
    private String instance;

    @Column(length = 10)
    @Comment("상태")
    private String status;

    @Column
    @Comment("알림 시각")
    private LocalDateTime sendtime;

}
