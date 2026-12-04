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
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import com.basespringboot.service.PostService;
import com.basespringboot.dto.PostRequest;
import com.basespringboot.dto.PostResponse;
import com.basespringboot.entity.Post;
import com.basespringboot.exception.ResourceNotFoundException;
import com.basespringboot.repository.PostRepository;

@ExtendWith(MockitoExtension.class)
class PostServiceTest {

    @Mock
    private PostRepository postRepository;

    @InjectMocks
    private PostService service;

    private Post post(Long id, String title, String desc) {
        return new Post(id, title, desc, new ArrayList<>());
    }

    @Test
    void findAll_returnsPageOfDtos() {
        Pageable pageable = PageRequest.of(0, 20);
        Page<Post> page = new PageImpl<>(List.of(post(1L, "Titre", "Desc")), pageable, 1);
        when(postRepository.findAll(pageable)).thenReturn(page);

        Page<PostResponse> result = service.findAll(pageable);

        assertThat(result.getTotalElements()).isEqualTo(1);
        assertThat(result.getContent().get(0)).isEqualTo(new PostResponse(1L, "Titre", "Desc"));
    }

    @Test
    void findById_returnsDto_whenPostExists() {
        when(postRepository.findById(1L)).thenReturn(Optional.of(post(1L, "Titre", "Desc")));

        PostResponse result = service.findById(1L);

        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.title()).isEqualTo("Titre");
        assertThat(result.description()).isEqualTo("Desc");
    }

    @Test
    void findById_throwsNotFound_whenPostMissing() {
        when(postRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    void create_savesEntityAndReturnsDto() {
        when(postRepository.save(any(Post.class))).thenAnswer(inv -> {
            Post saved = inv.getArgument(0);
            saved.setPostId(5L);   // simule l'id généré par la base
            return saved;
        });

        PostResponse result = service.create(new PostRequest("Titre", "Desc"));

        ArgumentCaptor<Post> captor = ArgumentCaptor.forClass(Post.class);
        verify(postRepository).save(captor.capture());
        assertThat(captor.getValue().getPostTitle()).isEqualTo("Titre");
        assertThat(captor.getValue().getPostDesc()).isEqualTo("Desc");
        assertThat(result).isEqualTo(new PostResponse(5L, "Titre", "Desc"));
    }

    @Test
    void update_modifiesFieldsAndReturnsDto() {
        Post existing = post(1L, "Ancien", "Ancienne desc");
        when(postRepository.findById(1L)).thenReturn(Optional.of(existing));

        PostResponse result = service.update(1L, new PostRequest("Nouveau", "Nouvelle desc"));

        assertThat(existing.getPostTitle()).isEqualTo("Nouveau");
        assertThat(existing.getPostDesc()).isEqualTo("Nouvelle desc");
        assertThat(result).isEqualTo(new PostResponse(1L, "Nouveau", "Nouvelle desc"));
    }

    @Test
    void update_throwsNotFound_whenPostMissing() {
        when(postRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.update(99L, new PostRequest("T", "D")))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void delete_deletesPost_whenExists() {
        when(postRepository.existsById(1L)).thenReturn(true);

        service.delete(1L);

        verify(postRepository).deleteById(1L);
    }

    @Test
    void delete_throwsNotFound_andDeletesNothing_whenMissing() {
        when(postRepository.existsById(99L)).thenReturn(false);

        assertThatThrownBy(() -> service.delete(99L))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(postRepository, never()).deleteById(any());
    }
}