package com.ohgiraffer.tukk_tak.tukk_tak.notification.infrastructure.persistence;


import com.ohgiraffer.tukk_tak.tukk_tak.global.notification.NotificationType;
import com.ohgiraffer.tukk_tak.tukk_tak.notification.domain.model.Notification;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.DynamicUpdate;

import java.time.LocalDateTime;

@Entity
@DynamicUpdate
/* 알림 읽음 처리랑 알림 내용 변경이 겹치게 된 경우
*  알림 읽음 처리는 하는 도중에 내용이 변경이 되면
*  읽음 처리가 update를 하면서 알림 메시지 변경 전 거로 돌려버림
*  -> JPA는 기본적으로 하나만 바꿔도 모든 컬럼을 UPDATE 하기 때뭉님
*  그래서 DynamicUpdate느 딱 그 한 칼럼만 바꿔서 메시지가 중간에 바뀌어도 유지되게 함 */
@Getter
@Table(name = "notification")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class NotificationJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "member_id", nullable = false)
    private Long memberId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private NotificationType type;

    @Column(name = "target_id")
    private Long targetId;

    @Column(nullable = false, length = 255)
    private String message;

    @Column(name = "is_read", nullable = false)
    private boolean read;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    public static NotificationJpaEntity fromDomain(Notification notification) {
        NotificationJpaEntity entity = new NotificationJpaEntity();
        entity.id = notification.getId();
        entity.memberId = notification.getMemberId();
        entity.type = notification.getType();
        entity.targetId = notification.getTargetId();
        entity.message = notification.getMessage();
        entity.read = notification.isRead();
        entity.createdAt = notification.getCreatedAt();
        return entity;
    }

    public Notification toDomain() {
        return Notification.builder()
                .id(id)
                .memberId(memberId)
                .type(type)
                .targetId(targetId)
                .message(message)
                .read(read)
                .createdAt(createdAt)
                .build();
    }
}