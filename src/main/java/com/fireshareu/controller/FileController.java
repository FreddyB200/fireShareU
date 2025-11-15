package com.fireshareu.controller;

import com.fireshareu.dto.request.MoveFileRequest;
import com.fireshareu.dto.request.ShareFileRequest;
import com.fireshareu.dto.response.FilePermissionResponse;
import com.fireshareu.dto.response.FileResponse;
import com.fireshareu.entity.User;
import com.fireshareu.service.FilePermissionService;
import com.fireshareu.service.FileService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/files")
@RequiredArgsConstructor
public class FileController {

    private final FileService fileService;
    private final FilePermissionService filePermissionService;

    @PostMapping("/upload")
    public ResponseEntity<FileResponse> uploadFile(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "folderId", required = false) UUID folderId,
            @AuthenticationPrincipal User user) {
        FileResponse response = fileService.uploadFile(file, folderId, user);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<List<FileResponse>> getUserFiles(@AuthenticationPrincipal User user) {
        List<FileResponse> files = fileService.getUserFiles(user);
        return ResponseEntity.ok(files);
    }

    @GetMapping("/folder/{folderId}")
    public ResponseEntity<List<FileResponse>> getFilesInFolder(
            @PathVariable UUID folderId,
            @AuthenticationPrincipal User user) {
        List<FileResponse> files = fileService.getFilesInFolder(folderId, user);
        return ResponseEntity.ok(files);
    }

    @GetMapping("/{id}")
    public ResponseEntity<FileResponse> getFile(
            @PathVariable UUID id,
            @AuthenticationPrincipal User user) {
        FileResponse file = fileService.getFileById(id, user);
        return ResponseEntity.ok(file);
    }

    @GetMapping("/{id}/download")
    public ResponseEntity<Resource> downloadFile(
            @PathVariable UUID id,
            @AuthenticationPrincipal User user) {
        Resource resource = fileService.downloadFile(id, user);

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + resource.getFilename() + "\"")
                .body(resource);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteFile(
            @PathVariable UUID id,
            @AuthenticationPrincipal User user) {
        fileService.deleteFile(id, user);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}/move")
    public ResponseEntity<FileResponse> moveFile(
            @PathVariable UUID id,
            @RequestBody MoveFileRequest request,
            @AuthenticationPrincipal User user) {
        FileResponse response = fileService.moveFile(id, request, user);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/shared-with-me")
    public ResponseEntity<List<FileResponse>> getSharedFiles(@AuthenticationPrincipal User user) {
        List<FileResponse> files = fileService.getSharedFiles(user);
        return ResponseEntity.ok(files);
    }

    @PostMapping("/{id}/share")
    public ResponseEntity<FilePermissionResponse> shareFile(
            @PathVariable UUID id,
            @Valid @RequestBody ShareFileRequest request,
            @AuthenticationPrincipal User user) {
        FilePermissionResponse response = filePermissionService.shareFile(id, request, user);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}/permissions")
    public ResponseEntity<List<FilePermissionResponse>> getFilePermissions(
            @PathVariable UUID id,
            @AuthenticationPrincipal User user) {
        List<FilePermissionResponse> permissions = filePermissionService.getFilePermissions(id, user);
        return ResponseEntity.ok(permissions);
    }

    @DeleteMapping("/{id}/permissions/{permissionId}")
    public ResponseEntity<Void> revokePermission(
            @PathVariable UUID id,
            @PathVariable UUID permissionId,
            @AuthenticationPrincipal User user) {
        filePermissionService.revokePermission(id, permissionId, user);
        return ResponseEntity.noContent().build();
    }
}
