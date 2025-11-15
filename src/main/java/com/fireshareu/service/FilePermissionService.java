package com.fireshareu.service;

import com.fireshareu.dto.request.ShareFileRequest;
import com.fireshareu.dto.response.FilePermissionResponse;
import com.fireshareu.entity.File;
import com.fireshareu.entity.FilePermission;
import com.fireshareu.entity.User;
import com.fireshareu.exception.BadRequestException;
import com.fireshareu.exception.ResourceNotFoundException;
import com.fireshareu.exception.UnauthorizedException;
import com.fireshareu.repository.FilePermissionRepository;
import com.fireshareu.repository.FileRepository;
import com.fireshareu.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * File Permission Service - Gestiona permisos de compartir archivos
 *
 * Funcionalidades:
 * 1. shareFile(): Comparte un archivo con otro usuario
 * 2. getFilePermissions(): Obtiene todos los permisos de un archivo
 * 3. revokePermission(): Revoca un permiso de compartir
 */
@Service
@RequiredArgsConstructor
public class FilePermissionService {

    private final FilePermissionRepository filePermissionRepository;
    private final FileRepository fileRepository;
    private final UserRepository userRepository;

    @Transactional
    public FilePermissionResponse shareFile(UUID fileId, ShareFileRequest request, User currentUser) {
        File file = fileRepository.findById(fileId)
                .orElseThrow(() -> new ResourceNotFoundException("File not found"));

        // Solo el dueño puede compartir
        if (!file.getOwner().getId().equals(currentUser.getId())) {
            throw new UnauthorizedException("Only the file owner can share it");
        }

        User targetUser = userRepository.findByEmail(request.getUserEmail())
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + request.getUserEmail()));

        // No se puede compartir consigo mismo
        if (targetUser.getId().equals(currentUser.getId())) {
            throw new BadRequestException("Cannot share file with yourself");
        }

        // Verificar si ya existe un permiso
        if (filePermissionRepository.existsByFileAndUser(file, targetUser)) {
            throw new BadRequestException("File already shared with this user");
        }

        FilePermission permission = FilePermission.builder()
                .file(file)
                .user(targetUser)
                .permissionType(request.getPermissionType())
                .sharedBy(currentUser)
                .build();

        permission = filePermissionRepository.save(permission);
        return mapToPermissionResponse(permission);
    }

    public List<FilePermissionResponse> getFilePermissions(UUID fileId, User currentUser) {
        File file = fileRepository.findById(fileId)
                .orElseThrow(() -> new ResourceNotFoundException("File not found"));

        // Solo el dueño puede ver los permisos
        if (!file.getOwner().getId().equals(currentUser.getId())) {
            throw new UnauthorizedException("Only the file owner can view permissions");
        }

        return filePermissionRepository.findByFile(file).stream()
                .map(this::mapToPermissionResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public void revokePermission(UUID fileId, UUID permissionId, User currentUser) {
        File file = fileRepository.findById(fileId)
                .orElseThrow(() -> new ResourceNotFoundException("File not found"));

        if (!file.getOwner().getId().equals(currentUser.getId())) {
            throw new UnauthorizedException("Only the file owner can revoke permissions");
        }

        FilePermission permission = filePermissionRepository.findById(permissionId)
                .orElseThrow(() -> new ResourceNotFoundException("Permission not found"));

        if (!permission.getFile().getId().equals(fileId)) {
            throw new BadRequestException("Permission does not belong to this file");
        }

        filePermissionRepository.delete(permission);
    }

    private FilePermissionResponse mapToPermissionResponse(FilePermission permission) {
        return FilePermissionResponse.builder()
                .id(permission.getId())
                .fileId(permission.getFile().getId())
                .fileName(permission.getFile().getName())
                .userId(permission.getUser().getId())
                .userName(permission.getUser().getName())
                .userEmail(permission.getUser().getEmail())
                .permissionType(permission.getPermissionType())
                .sharedById(permission.getSharedBy().getId())
                .sharedByName(permission.getSharedBy().getName())
                .sharedAt(permission.getSharedAt())
                .build();
    }
}
