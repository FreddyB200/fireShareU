package com.fireshareu.controller;

import com.fireshareu.dto.request.CreateFolderRequest;
import com.fireshareu.dto.response.FolderResponse;
import com.fireshareu.entity.User;
import com.fireshareu.service.FolderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/folders")
@RequiredArgsConstructor
public class FolderController {

    private final FolderService folderService;

    @PostMapping
    public ResponseEntity<FolderResponse> createFolder(
            @Valid @RequestBody CreateFolderRequest request,
            @AuthenticationPrincipal User user) {
        FolderResponse response = folderService.createFolder(request, user);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<List<FolderResponse>> getRootFolders(@AuthenticationPrincipal User user) {
        List<FolderResponse> folders = folderService.getRootFolders(user);
        return ResponseEntity.ok(folders);
    }

    @GetMapping("/{id}")
    public ResponseEntity<FolderResponse> getFolder(
            @PathVariable UUID id,
            @AuthenticationPrincipal User user) {
        FolderResponse folder = folderService.getFolderById(id, user);
        return ResponseEntity.ok(folder);
    }

    @GetMapping("/{id}/children")
    public ResponseEntity<List<FolderResponse>> getSubfolders(
            @PathVariable UUID id,
            @AuthenticationPrincipal User user) {
        List<FolderResponse> subfolders = folderService.getSubfolders(id, user);
        return ResponseEntity.ok(subfolders);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteFolder(
            @PathVariable UUID id,
            @AuthenticationPrincipal User user) {
        folderService.deleteFolder(id, user);
        return ResponseEntity.noContent().build();
    }
}
