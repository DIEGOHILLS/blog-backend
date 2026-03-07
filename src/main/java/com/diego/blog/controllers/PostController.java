package com.diego.blog.controllers;

import com.diego.blog.domain.CreatePostRequest;
import com.diego.blog.domain.UpdatePostRequest;
import com.diego.blog.domain.dtos.CreatePostRequestDto;
import com.diego.blog.domain.dtos.PostDto;
import com.diego.blog.domain.dtos.UpdatePostRequestDto;
import com.diego.blog.domain.entities.Post;
import com.diego.blog.domain.entities.User;
import com.diego.blog.mappers.PostMapper;
import com.diego.blog.security.BlogUserDetails;
import com.diego.blog.services.PostService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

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
            @RequestParam(required = false) UUID tagId
    ) {
        List<Post> posts = postService.getAllPosts(categoryId, tagId);

        List<PostDto> postDtos = posts.stream()
                .map(postMapper::toDto)
                .toList();

        return ResponseEntity.ok(postDtos);
    }

    @GetMapping("/drafts")
    public ResponseEntity<List<PostDto>> getDrafts(
            @AuthenticationPrincipal BlogUserDetails principal
    ) {
        if (principal == null) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "User must be logged in"
            );
        }

        User user = principal.getUser();

        List<Post> draftPosts = postService.getDraftPosts(user);

        List<PostDto> postDtos = draftPosts.stream()
                .map(postMapper::toDto)
                .toList();

        return ResponseEntity.ok(postDtos);
    }

    @PostMapping
    public ResponseEntity<PostDto> createPost(
            @Valid @RequestBody CreatePostRequestDto createPostRequestDto,
            @AuthenticationPrincipal BlogUserDetails principal
    ) {
        if (principal == null) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "User must be logged in to create a post"
            );
        }

        User user = principal.getUser();

        CreatePostRequest createPostRequest =
                postMapper.toCreatePostRequest(createPostRequestDto);

        Post createdPost =
                postService.createPost(user, createPostRequest);

        PostDto createdPostDto =
                postMapper.toDto(createdPost);

        return new ResponseEntity<>(createdPostDto, HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<PostDto> updatePost(
            @PathVariable UUID id,
            @Valid @RequestBody UpdatePostRequestDto updatePostRequestDto
    ) {
        UpdatePostRequest updatePostRequest =
                postMapper.toUpdatePostRequest(updatePostRequestDto);

        Post updatedPost =
                postService.updatePost(id, updatePostRequest);

        PostDto updatedPostDto =
                postMapper.toDto(updatedPost);

        return ResponseEntity.ok(updatedPostDto);
    }

    @GetMapping("/{id}")
    public ResponseEntity<PostDto> getPost(
            @PathVariable UUID id
    ) {
        Post post = postService.getPost(id);

        PostDto postDto = postMapper.toDto(post);

        return ResponseEntity.ok(postDto);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePost(
            @PathVariable UUID id
    ) {
        postService.deletePost(id);

        return ResponseEntity.noContent().build();
    }
}
