package me.moirai.storyengine.core.domain.notification;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import com.fasterxml.uuid.Generators;

import es.thalesalv.commons.core.exception.BusinessException;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import me.moirai.storyengine.common.domain.Asset;
import me.moirai.storyengine.common.enums.NotificationLevel;
import me.moirai.storyengine.common.enums.NotificationStatus;
import me.moirai.storyengine.common.enums.NotificationType;

@Entity
@Table(name = "notification")
public class Notification extends Asset {

    private static final String CANNOT_DISMISS_URGENT_BROADCAST = "URGENT BROADCAST notifications cannot be dismissed";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "public_id")
    private UUID publicId;

    @Column(name = "message")
    private String message;

    @Enumerated(EnumType.STRING)
    @Column(name = "type")
    private NotificationType type;

    @Enumerated(EnumType.STRING)
    @Column(name = "level")
    private NotificationLevel level;

    @Column(name = "adventure_id")
    private Long adventureId;

    @Column(name = "is_interactable")
    private boolean isInteractable;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "metadata", columnDefinition = "jsonb")
    private Map<String, Object> metadata;

    @OneToMany(mappedBy = "notification", cascade = CascadeType.ALL, orphanRemoval = true)
    private final List<NotificationRead> reads = new ArrayList<>();

    @OneToMany(mappedBy = "notification", cascade = CascadeType.ALL, orphanRemoval = true)
    private final List<NotificationRecipient> recipients = new ArrayList<>();

    protected Notification() {
        super();
    }

    private Notification(Builder builder) {

        super();

        this.publicId = Generators.timeBasedEpochGenerator().generate();
        this.message = builder.message;
        this.type = builder.type;
        this.level = builder.level;
        this.adventureId = builder.adventureId;
        this.isInteractable = builder.isInteractable;
        this.metadata = builder.metadata;
    }

    public static Builder builder() {
        return new Builder();
    }

    public Long getId() {
        return id;
    }

    public UUID getPublicId() {
        return publicId;
    }

    public String getMessage() {
        return message;
    }

    public NotificationType getType() {
        return type;
    }

    public NotificationLevel getLevel() {
        return level;
    }

    public Long getAdventureId() {
        return adventureId;
    }

    public boolean isInteractable() {
        return isInteractable;
    }

    public Map<String, Object> getMetadata() {
        return metadata;
    }

    public List<NotificationRecipient> getRecipients() {
        return Collections.unmodifiableList(recipients);
    }

    public List<Long> getRecipientUserIds() {
        return recipients.stream()
                .map(NotificationRecipient::getUserId)
                .toList();
    }

    public void updateMessage(String message) {
        this.message = message;
    }

    public void updateLevel(NotificationLevel level) {
        this.level = level;
    }

    public Optional<Instant> getReadDate(Long userId) {
        return reads.stream()
                .filter(r -> r.getUserId().equals(userId))
                .map(NotificationRead::getReadDate)
                .findFirst();
    }

    public NotificationStatus getStatus(Long userId) {
        return getReadDate(userId).isPresent() ? NotificationStatus.READ : NotificationStatus.UNREAD;
    }

    public void removeUser(Long userId) {

        recipients.removeIf(recipient -> recipient.getUserId().equals(userId));
        reads.removeIf(read -> read.getUserId().equals(userId));
    }

    public boolean isUndeliverable() {

        return type == NotificationType.SYSTEM && recipients.isEmpty();
    }

    public void markAsRead(Long userId) {

        if (type == NotificationType.BROADCAST && level == NotificationLevel.URGENT) {
            throw new BusinessException(CANNOT_DISMISS_URGENT_BROADCAST);
        }

        reads.add(NotificationRead.builder()
                .notification(this)
                .userId(userId)
                .readDate(Instant.now())
                .build());
    }

    public static final class Builder {

        private String message;
        private NotificationType type;
        private NotificationLevel level;
        private Long adventureId;
        private boolean isInteractable;
        private Map<String, Object> metadata;
        private final List<Long> recipientUserIds = new ArrayList<>();

        private Builder() {
        }

        public Builder message(String message) {
            this.message = message;
            return this;
        }

        public Builder type(NotificationType type) {
            this.type = type;
            return this;
        }

        public Builder level(NotificationLevel level) {
            this.level = level;
            return this;
        }

        public Builder adventureId(Long adventureId) {
            this.adventureId = adventureId;
            return this;
        }

        public Builder isInteractable(boolean isInteractable) {
            this.isInteractable = isInteractable;
            return this;
        }

        public Builder metadata(Map<String, Object> metadata) {
            this.metadata = metadata;
            return this;
        }

        public Builder recipientUserId(Long userId) {
            this.recipientUserIds.add(userId);
            return this;
        }

        public Builder recipientUserIds(List<Long> userIds) {

            if (userIds != null) {
                this.recipientUserIds.addAll(userIds);
            }

            return this;
        }

        public Notification build() {

            if (message == null || message.isBlank()) {
                throw new BusinessException("Notification message cannot be null or empty");
            }

            if (type == null) {
                throw new BusinessException("Notification type cannot be null");
            }

            if (type != NotificationType.GAME && level == null) {
                throw new BusinessException("Non-GAME notifications require a level");
            }

            if (type == NotificationType.SYSTEM && recipientUserIds.isEmpty()) {
                throw new BusinessException("SYSTEM notifications require at least one recipient");
            }

            if (type != NotificationType.SYSTEM && !recipientUserIds.isEmpty()) {
                throw new BusinessException("Only SYSTEM notifications can have recipients");
            }

            var notification = new Notification(this);

            for (var userId : recipientUserIds) {
                notification.recipients.add(NotificationRecipient.builder()
                        .notification(notification)
                        .userId(userId)
                        .build());
            }

            return notification;
        }
    }
}
