//package com.eactive.eai.data.entity.onl.logger;
//
//import java.io.Serializable;
//
//import jakarta.persistence.Column;
//import jakarta.persistence.Embeddable;
//
//import org.hibernate.annotations.Comment;
//
//import lombok.Data;
//
//@Data
//@Embeddable
//public class HttpAdapterExtraHeaderId implements Serializable {
//    private static final long serialVersionUID = 1L;
//
//    @Column(name = "weekday")
//    @Comment("파티션을 위한 요일 코드(1:일요일, 2:월요일...)")
//    private Integer weekday;
//
//    @Column(name = "guid", nullable = false, length = 500)
//    @Comment("트랜잭션 별 Unique ID")
//    private String guid;
//
//    @Column(name = "service_process_number", nullable = false)
//    @Comment("서비스 처리 번호 (100/200/300/400...)")
//    private int serviceProcessNumber;
//
//    @Column(name = "name", nullable = false, length = 500)
//    @Comment("헤더 이름")
//    private String name;
//}