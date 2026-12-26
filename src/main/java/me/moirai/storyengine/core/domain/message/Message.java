package me.moirai.storyengine.core.domain.message;

import static org.apache.commons.lang3.StringUtils.isBlank;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import com.fasterxml.uuid.Generators;

import es.thalesalv.commons.core.exception.BusinessException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import me.moirai.storyengine.common.domain.Asset;
import me.moirai.storyengine.common.domain.DomainEvent;
import me.moirai.storyengine.common.enums.ActionOutcome;
import me.moirai.storyengine.common.enums.MessageAuthorRole;
import me.moirai.storyengine.common.enums.MessageStatus;

@Entity
@Table(name = "message")
public class Message extends Asset {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "public_id")
    private UUID publicId;

    @Column(name = "adventure_id")
    private Long adventureId;

    @Enumerated(EnumType.STRING)
    @Column(name = "role")
    private MessageAuthorRole role;

    @Column(name = "content")
    private String content;

    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private MessageStatus status;

    @Column(name = "author_id")
    private Long authorId;

    @Column(name = "author_character_id")
    private Long authorCharacterId;

    @Column(name = "author_character_name")
    private String authorCharacterName;

    @Enumerated(EnumType.STRING)
    @Column(name = "action_outcome")
    private ActionOutcome actionOutcome;

    @Column(name = "action_target")
    private String actionTarget;

    @Column(name = "action_xp_awarded")
    private Integer actionXpAwarded;

    @Transient
    private List<DomainEvent> domainEvents = new ArrayList<>();

    protected Message() {
        super();
    }

    private Message(Builder builder) {

        super();

        this.publicId = Generators.timeBasedEpochGenerator().generate();
        this.adventureId = builder.adventureId;
        this.role = builder.role;
        this.content = builder.content;
        this.status = builder.status;
        this.authorId = builder.authorId;
        this.authorCharacterId = builder.authorCharacterId;
        this.authorCharacterName = builder.authorCharacterName;
    }

    public List<DomainEvent> drainEvents() {
        var snapshot = List.copyOf(domainEvents);
        domainEvents.clear();
        return snapshot;
    }

    public void communicateChatWindowOverflow(UUID adventurePublicId) {
        domainEvents.add(new ChatMessageWindowOverflowedEvent(adventurePublicId));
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

    public Long getAdventureId() {
        return adventureId;
    }

    public MessageAuthorRole getRole() {
        return role;
    }

    public String getContent() {
        return content;
    }

    public MessageStatus getStatus() {
        return status;
    }

    public Long getAuthorId() {
        return authorId;
    }

    public Long getAuthorCharacterId() {
        return authorCharacterId;
    }

    public String getAuthorCharacterName() {
        return authorCharacterName;
    }

    public ActionOutcome getActionOutcome() {
        return actionOutcome;
    }

    public String getActionTarget() {
        return actionTarget;
    }

    public int getActionXpAwarded() {
        return actionXpAwarded == null ? 0 : actionXpAwarded;
    }

    public void recordActionOutcome(ActionOutcome outcome, String actionTarget) {
        this.actionOutcome = outcome;
        this.actionTarget = actionTarget;
    }

    public void recordXpAward(int amount) {
        this.actionXpAwarded = amount;
    }

    public void clearActionOutcome() {
        this.actionOutcome = null;
        this.actionTarget = null;
    }

    public void markAsChronicled() {
        this.status = MessageStatus.CHRONICLED;
    }

    public void updateContent(String content) {

        if (isBlank(content)) {
            throw new BusinessException("Message content cannot be null or empty");
        }

        this.content = content;
    }

    public static final class Builder {

        private Long adventureId;
        private MessageAuthorRole role;
        private String content;
        private MessageStatus status = MessageStatus.ACTIVE;
        private Long authorId;
        private Long authorCharacterId;
        private String authorCharacterName;

        private Builder() {
        }

        public Builder adventureId(Long adventureId) {
            this.adventureId = adventureId;
            return this;
        }

        public Builder role(MessageAuthorRole role) {
            this.role = role;
            return this;
        }

        public Builder content(String content) {
            this.content = content;
            return this;
        }

        public Builder status(MessageStatus status) {
            this.status = status;
            return this;
        }

        public Builder authorId(Long authorId) {
            this.authorId = authorId;
            return this;
        }

        public Builder authorCharacterId(Long authorCharacterId) {
            this.authorCharacterId = authorCharacterId;
            return this;
        }

        public Builder authorCharacterName(String authorCharacterName) {
            this.authorCharacterName = authorCharacterName;
            return this;
        }

        public Message build() {
            if (adventureId == null) {
                throw new BusinessException("Adventure ID is required");
            }

            if (role == null) {
                throw new BusinessException("Role is required");
            }

            if (content == null || content.isBlank()) {
                throw new BusinessException("Content is required");
            }

            if (isBlank(authorCharacterName)) {
                throw new BusinessException("Author character name is required");
            }

            return new Message(this);
        }
    }
}
