package com.basespringboot;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.basespringboot.service.ReplyService;
import com.basespringboot.dto.ReplyRequest;
import com.basespringboot.dto.ReplyResponse;
import com.basespringboot.entity.Post;
import com.basespringboot.entity.Reply;
import com.basespringboot.exception.ResourceNotFoundException;
import com.basespringboot.repository.PostRepository;
import com.basespringboot.repository.ReplyRepository;

@ExtendWith(MockitoExtension.class)
class ReplyServiceTest {

    @Mock
    private ReplyRepository replyRepository;

    @Mock
    private PostRepository postRepository;

    @InjectMocks
    private ReplyService service;

    private Post post(Long id) {
        return new Post(id, "Titre", "Desc", new ArrayList<>());
    }

    @Test
    void findAll_returnsDtos() {
        when(replyRepository.findAll()).thenReturn(List.of(
                new Reply(1L, "Première", post(10L)),
                new Reply(2L, "Seconde", post(10L))));

        List<ReplyResponse> result = service.findAll();

        assertThat(result).containsExactly(
                new ReplyResponse(1L, "Première", 10L),
                new ReplyResponse(2L, "Seconde", 10L));
    }

    @Test
    void findById_returnsDto_whenReplyExists() {
        when(replyRepository.findById(1L)).thenReturn(Optional.of(new Reply(1L, "Nice", post(10L))));

        assertThat(service.findById(1L)).isEqualTo(new ReplyResponse(1L, "Nice", 10L));
    }

    @Test
    void findById_throwsNotFound_whenReplyMissing() {
        when(replyRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    void findByPost_returnsDtos_whenPostExists() {
        when(postRepository.existsById(10L)).thenReturn(true);
        when(replyRepository.findByPost_PostId(10L))
                .thenReturn(List.of(new Reply(1L, "Nice", post(10L))));

        assertThat(service.findByPost(10L)).containsExactly(new ReplyResponse(1L, "Nice", 10L));
    }

    @Test
    void findByPost_throwsNotFound_whenPostMissing() {
        when(postRepository.existsById(99L)).thenReturn(false);

        assertThatThrownBy(() -> service.findByPost(99L))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(replyRepository, never()).findByPost_PostId(any());
    }

    @Test
    void create_linksReplyToPost_andReturnsDto() {
        Post post = post(10L);
        when(postRepository.findById(10L)).thenReturn(Optional.of(post));
        when(replyRepository.save(any(Reply.class))).thenAnswer(inv -> {
            Reply saved = inv.getArgument(0);
            saved.setReplyId(7L);   // simule l'id généré par la base
            return saved;
        });

        ReplyResponse result = service.create(new ReplyRequest("Nice", 10L));

        ArgumentCaptor<Reply> captor = ArgumentCaptor.forClass(Reply.class);
        verify(replyRepository).save(captor.capture());
        assertThat(captor.getValue().getReplyContent()).isEqualTo("Nice");
        assertThat(captor.getValue().getPost()).isSameAs(post);
        assertThat(result).isEqualTo(new ReplyResponse(7L, "Nice", 10L));
    }

    @Test
    void create_throwsNotFound_andSavesNothing_whenPostMissing() {
        when(postRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.create(new ReplyRequest("Nice", 99L)))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(replyRepository, never()).save(any());
    }

    @Test
    void update_changesContent() {
        Reply existing = new Reply(1L, "Ancien", post(10L));
        when(replyRepository.findById(1L)).thenReturn(Optional.of(existing));

        ReplyResponse result = service.update(1L, new ReplyRequest("Nouveau", 10L));

        assertThat(existing.getReplyContent()).isEqualTo("Nouveau");
        assertThat(result).isEqualTo(new ReplyResponse(1L, "Nouveau", 10L));
    }

    @Test
    void update_throwsNotFound_whenReplyMissing() {
        when(replyRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.update(99L, new ReplyRequest("X", 10L)))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void delete_deletesReply_whenExists() {
        when(replyRepository.existsById(1L)).thenReturn(true);

        service.delete(1L);

        verify(replyRepository).deleteById(1L);
    }

    @Test
    void delete_throwsNotFound_whenMissing() {
        when(replyRepository.existsById(99L)).thenReturn(false);

        assertThatThrownBy(() -> service.delete(99L))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(replyRepository, never()).deleteById(any());
    }
}