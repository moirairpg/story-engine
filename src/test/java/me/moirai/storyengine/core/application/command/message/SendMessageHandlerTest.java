package me.moirai.storyengine.core.application.command.message;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.test.util.ReflectionTestUtils;

import es.thalesalv.commons.core.exception.NotFoundException;
import me.moirai.storyengine.common.enums.MessageAuthorRole;
import me.moirai.storyengine.common.enums.TranscriptChange;
import me.moirai.storyengine.core.application.event.message.MessageSentEvent;
import me.moirai.storyengine.core.application.event.message.MessageTranscriptChangedEvent;
import me.moirai.storyengine.core.domain.adventure.AdventureFixture;
import me.moirai.storyengine.core.domain.message.Message;
import me.moirai.storyengine.core.domain.message.MessageFixture;
import me.moirai.storyengine.core.domain.userdetails.UserFixture;
import me.moirai.storyengine.core.port.inbound.message.SendMessage;
import me.moirai.storyengine.core.port.outbound.adventure.AdventureRepository;
import me.moirai.storyengine.core.port.outbound.adventure.EnrolledCharacterData;
import me.moirai.storyengine.core.port.outbound.message.MessageRepository;
import me.moirai.storyengine.core.port.outbound.userdetails.UserRepository;

@ExtendWith(MockitoExtension.class)
public class SendMessageHandlerTest {

    @Mock
    private AdventureRepository adventureRepository;

    @Mock
    private MessageRepository messageRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private ApplicationEventPublisher eventPublisher;

    @InjectMocks
    private SendMessageHandler handler;

    @Test
    public void shouldThrowExceptionWhenAdventureIsNotFound() {

        // given
        var command = new SendMessage(UUID.randomUUID(), "Hello!", "user", true);

        when(adventureRepository.findByPublicId(any(UUID.class))).thenReturn(Optional.empty());

        // when / then
        assertThrows(NotFoundException.class, () -> handler.handle(command));
    }

    @Test
    public void shouldThrowExceptionWhenContentIsBlank() {

        // given
        var command = new SendMessage(UUID.randomUUID(), "   ", "user", true);

        // when / then
        assertThrows(IllegalArgumentException.class, () -> handler.handle(command));
    }

    @Test
    public void shouldStoreContentWithoutASpeakerPrefixWhenAMessageIsSent() {

        // given
        var command = new SendMessage(UUID.randomUUID(), "Hello!", "user", true);

        givenAdventureExists();
        givenEnrolledCharacter();

        // when
        handler.handle(command);

        // then
        var saved = ArgumentCaptor.forClass(Message.class);
        verify(messageRepository).save(saved.capture());

        assertThat(saved.getValue().getContent()).isEqualTo("Hello!");
        assertThat(saved.getValue().getRole()).isEqualTo(MessageAuthorRole.USER);
    }

    @Test
    public void shouldRecordTheAuthorWhenThePlayerIsEnrolled() {

        // given
        var command = new SendMessage(UUID.randomUUID(), "Hello!", "user", true);

        givenAdventureExists();
        givenEnrolledCharacter();

        // when
        handler.handle(command);

        // then
        var saved = ArgumentCaptor.forClass(Message.class);
        verify(messageRepository).save(saved.capture());

        assertThat(saved.getValue().getAuthorId()).isEqualTo(UserFixture.playerWithId().getId());
        assertThat(saved.getValue().getAuthorCharacterId()).isEqualTo(4L);
        assertThat(saved.getValue().getAuthorCharacterName()).isEqualTo("Aria");
    }

    @Test
    public void shouldRecordTheUsernameAsSpeakerWhenThePlayerIsNotEnrolled() {

        // given
        var command = new SendMessage(UUID.randomUUID(), "Hello!", "user", true);

        givenAdventureExists();

        when(adventureRepository.findEnrolledCharacter(anyLong(), anyString()))
                .thenReturn(Optional.empty());

        // when
        handler.handle(command);

        // then
        var saved = ArgumentCaptor.forClass(Message.class);
        verify(messageRepository).save(saved.capture());

        assertThat(saved.getValue().getAuthorId()).isEqualTo(UserFixture.playerWithId().getId());
        assertThat(saved.getValue().getAuthorCharacterId()).isNull();
        assertThat(saved.getValue().getAuthorCharacterName()).isEqualTo("user");
    }

    @Test
    public void shouldPublishTheAddedMessageBeforeTheFlowEventWhenAMessageIsSent() {

        // given
        var command = new SendMessage(UUID.randomUUID(), "Hello!", "user", true);

        givenAdventureExists();

        when(adventureRepository.findEnrolledCharacter(anyLong(), anyString()))
                .thenReturn(Optional.empty());

        // when
        handler.handle(command);

        // then
        var published = ArgumentCaptor.forClass(Object.class);
        verify(eventPublisher, times(2)).publishEvent(published.capture());

        assertThat(published.getAllValues().get(0)).isInstanceOf(MessageTranscriptChangedEvent.class);
        assertThat(published.getAllValues().get(1)).isInstanceOf(MessageSentEvent.class);
    }

    @Test
    public void shouldMarkNarrationAsPendingWhenAMessageIsSent() {

        // given
        var command = new SendMessage(UUID.randomUUID(), "Hello!", "user", true);

        givenAdventureExists();

        when(adventureRepository.findEnrolledCharacter(anyLong(), anyString()))
                .thenReturn(Optional.empty());

        // when
        handler.handle(command);

        // then
        var published = ArgumentCaptor.forClass(Object.class);
        verify(eventPublisher, times(2)).publishEvent(published.capture());

        var transcriptChange = (MessageTranscriptChangedEvent) published.getAllValues().get(0);

        assertThat(transcriptChange.update().change()).isEqualTo(TranscriptChange.MESSAGE_ADDED);
        assertThat(transcriptChange.update().isNarrationPending()).isTrue();
    }

    @Test
    public void shouldNotPublishTheFlowEventWhenNarrationIsNotRequested() {

        // given
        var command = new SendMessage(UUID.randomUUID(), "Hello!", "user", false);

        givenAdventureExists();

        when(adventureRepository.findEnrolledCharacter(anyLong(), anyString()))
                .thenReturn(Optional.empty());

        // when
        handler.handle(command);

        // then
        var published = ArgumentCaptor.forClass(Object.class);
        verify(eventPublisher, times(1)).publishEvent(published.capture());

        assertThat(published.getAllValues()).hasSize(1);
        assertThat(published.getAllValues().get(0)).isInstanceOf(MessageTranscriptChangedEvent.class);
    }

    @Test
    public void shouldNotMarkNarrationAsPendingWhenNarrationIsNotRequested() {

        // given
        var command = new SendMessage(UUID.randomUUID(), "Hello!", "user", false);

        givenAdventureExists();

        when(adventureRepository.findEnrolledCharacter(anyLong(), anyString()))
                .thenReturn(Optional.empty());

        // when
        handler.handle(command);

        // then
        var published = ArgumentCaptor.forClass(Object.class);
        verify(eventPublisher, times(1)).publishEvent(published.capture());

        var transcriptChange = (MessageTranscriptChangedEvent) published.getAllValues().get(0);

        assertThat(transcriptChange.update().change()).isEqualTo(TranscriptChange.MESSAGE_ADDED);
        assertThat(transcriptChange.update().isNarrationPending()).isFalse();
    }

    @Test
    public void shouldStoreTheMessageWhenNarrationIsNotRequested() {

        // given
        var command = new SendMessage(UUID.randomUUID(), "Hello!", "user", false);

        givenAdventureExists();
        givenEnrolledCharacter();

        // when
        handler.handle(command);

        // then
        var saved = ArgumentCaptor.forClass(Message.class);
        verify(messageRepository).save(saved.capture());

        assertThat(saved.getValue().getContent()).isEqualTo("Hello!");
        assertThat(saved.getValue().getRole()).isEqualTo(MessageAuthorRole.USER);
    }

    private void givenEnrolledCharacter() {

        when(adventureRepository.findEnrolledCharacter(anyLong(), anyString()))
                .thenReturn(Optional.of(new EnrolledCharacterData(1111L, 4L, "Aria")));
    }

    private void givenAdventureExists() {

        var adventure = AdventureFixture.privateAdventureWithId();
        var savedMessage = MessageFixture.userMessage().build();

        ReflectionTestUtils.setField(savedMessage, "publicId", UUID.randomUUID());

        when(adventureRepository.findByPublicId(any(UUID.class))).thenReturn(Optional.of(adventure));
        when(messageRepository.save(any(Message.class))).thenReturn(savedMessage);
        when(userRepository.findByUsername(anyString())).thenReturn(Optional.of(UserFixture.playerWithId()));
    }
}
