package com.diego.blog.controllers;

import com.diego.blog.domain.CreatePostRequest;
import com.diego.blog.domain.UpdatePostRequest;
import com.diego.blog.domain.dtos.CreatePostRequestDto;
import com.diego.blog.domain.dtos.PostDto;
import com.diego.blog.domain.dtos.UpdatePostRequestDto;
import com.diego.blog.domain.entities.Post;
import com.diego.blog.domain.entities.User;
import com.diego.blog.mappers.PostMapper;
import com.diego.blog.services.PostService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/posts")
@RequiredArgsConstructor
public class PostController {

    private final PostService postService;
    private final PostMapper postMapper;

    @GetMapping
    public ResponseEntity<List<PostDto>> getAllPosts(
            @RequestParam(required = false) UUID categoryId,
            @RequestParam(required = false) UUID tagId) {

        List<Post> posts = postService.getAllPosts(categoryId, tagId);
        List<PostDto> postDtos = posts.stream()
                .map(postMapper::toDto)
                .toList();

        return ResponseEntity.ok(postDtos);
    }

    @GetMapping("/drafts")
    public ResponseEntity<List<PostDto>> getDrafts(
            @AuthenticationPrincipal User user) {

        List<Post> drafts = postService.getDraftPosts(user);

        return ResponseEntity.ok(
                drafts.stream()
                        .map(postMapper::toDto)
                        .toList()
        );
    }

    @PostMapping
    public ResponseEntity<PostDto> createPost(
            @Valid @RequestBody CreatePostRequestDto dto,
            @AuthenticationPrincipal User user) {

        CreatePostRequest request = postMapper.toCreatePostRequest(dto);

        Post createdPost = postService.createPost(user, request);

        return new ResponseEntity<>(
                postMapper.toDto(createdPost),
                HttpStatus.CREATED
        );
    }

    @PutMapping("/{id}")
    public ResponseEntity<PostDto> updatePost(
            @PathVariable UUID id,
            @Valid @RequestBody UpdatePostRequestDto dto) {

        UpdatePostRequest request = postMapper.toUpdatePostRequest(dto);

        Post updatedPost = postService.updatePost(id, request);

        return ResponseEntity.ok(postMapper.toDto(updatedPost));
    }

    @GetMapping("/{id}")
    public ResponseEntity<PostDto> getPost(@PathVariable UUID id) {

        Post post = postService.getPost(id);

        return ResponseEntity.ok(postMapper.toDto(post));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePost(@PathVariable UUID id) {

        postService.deletePost(id);

        return ResponseEntity.noContent().build();
    }
}
