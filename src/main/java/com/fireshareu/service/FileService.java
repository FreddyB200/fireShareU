package com.fireshareu.service;

import com.fireshareu.dto.request.MoveFileRequest;
import com.fireshareu.dto.response.FileResponse;
import com.fireshareu.entity.File;
import com.fireshareu.entity.Folder;
import com.fireshareu.entity.PermissionType;
import com.fireshareu.entity.User;
import com.fireshareu.exception.ResourceNotFoundException;
import com.fireshareu.exception.UnauthorizedException;
import com.fireshareu.repository.FilePermissionRepository;
import com.fireshareu.repository.FileRepository;
import com.fireshareu.repository.FolderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class FileService {

    private final FileRepository fileRepository;
    private final FolderRepository folderRepository;
    private final FilePermissionRepository filePermissionRepository;
    private final StorageService storageService;

    @Transactional
    public FileResponse uploadFile(MultipartFile file, UUID folderId, User user) {
        Folder folder = null;

        if (folderId != null) {
            folder = folderRepository.findById(folderId)
                    .orElseThrow(() -> new ResourceNotFoundException("Folder not found"));

            if (!folder.getOwner().getId().equals(user.getId())) {
                throw new UnauthorizedException("You don't have access to this folder");
            }
        }

        String storedFilename = storageService.storeFile(file);

        File fileEntity = File.builder()
                .name(file.getOriginalFilename())
                .size(file.getSize())
                .mimeType(file.getContentType())
                .storagePath(storedFilename)
                .folder(folder)
                .owner(user)
                .build();

        fileEntity = fileRepository.save(fileEntity);
        return mapToFileResponse(fileEntity, false);
    }

    public List<FileResponse> getUserFiles(User user) {
        return fileRepository.findByOwner(user).stream()
                .map(file -> mapToFileResponse(file, isFileShared(file)))
                .collect(Collectors.toList());
    }

    public List<FileResponse> getFilesInFolder(UUID folderId, User user) {
        Folder folder = folderRepository.findById(folderId)
                .orElseThrow(() -> new ResourceNotFoundException("Folder not found"));

        if (!folder.getOwner().getId().equals(user.getId())) {
            throw new UnauthorizedException("You don't have access to this folder");
        }

        return fileRepository.findByOwnerAndFolder(user, folder).stream()
                .map(file -> mapToFileResponse(file, isFileShared(file)))
                .collect(Collectors.toList());
    }

    public FileResponse getFileById(UUID fileId, User user) {
        File file = fileRepository.findById(fileId)
                .orElseThrow(() -> new ResourceNotFoundException("File not found"));

        if (!hasReadAccess(file, user)) {
            throw new UnauthorizedException("You don't have access to this file");
        }

        return mapToFileResponse(file, isFileShared(file));
    }

    public Resource downloadFile(UUID fileId, User user) {
        File file = fileRepository.findById(fileId)
                .orElseThrow(() -> new ResourceNotFoundException("File not found"));

        if (!hasReadAccess(file, user)) {
            throw new UnauthorizedException("You don't have access to this file");
        }

        return storageService.loadFileAsResource(file.getStoragePath());
    }

    @Transactional
    public void deleteFile(UUID fileId, User user) {
        File file = fileRepository.findById(fileId)
                .orElseThrow(() -> new ResourceNotFoundException("File not found"));

        if (!file.getOwner().getId().equals(user.getId())) {
            throw new UnauthorizedException("You don't have permission to delete this file");
        }

        storageService.deleteFile(file.getStoragePath());
        fileRepository.delete(file);
    }

    @Transactional
    public FileResponse moveFile(UUID fileId, MoveFileRequest request, User user) {
        File file = fileRepository.findById(fileId)
                .orElseThrow(() -> new ResourceNotFoundException("File not found"));

        if (!file.getOwner().getId().equals(user.getId())) {
            throw new UnauthorizedException("You don't have permission to move this file");
        }

        Folder targetFolder = null;
        if (request.getFolderId() != null) {
            targetFolder = folderRepository.findById(request.getFolderId())
                    .orElseThrow(() -> new ResourceNotFoundException("Target folder not found"));

            if (!targetFolder.getOwner().getId().equals(user.getId())) {
                throw new UnauthorizedException("You don't have access to the target folder");
            }
        }

        file.setFolder(targetFolder);
        file = fileRepository.save(file);

        return mapToFileResponse(file, isFileShared(file));
    }

    public List<FileResponse> getSharedFiles(User user) {
        return fileRepository.findSharedWithUser(user).stream()
                .map(file -> mapToFileResponse(file, true))
                .collect(Collectors.toList());
    }

    private boolean hasReadAccess(File file, User user) {
        if (file.getOwner().getId().equals(user.getId())) {
            return true;
        }

        return filePermissionRepository.findByFileAndUser(file, user).isPresent();
    }

    private boolean isFileShared(File file) {
        return !filePermissionRepository.findByFile(file).isEmpty();
    }

    private FileResponse mapToFileResponse(File file, boolean shared) {
        return FileResponse.builder()
                .id(file.getId())
                .name(file.getName())
                .size(file.getSize())
                .mimeType(file.getMimeType())
                .folderId(file.getFolder() != null ? file.getFolder().getId() : null)
                .folderName(file.getFolder() != null ? file.getFolder().getName() : null)
                .ownerId(file.getOwner().getId())
                .ownerName(file.getOwner().getName())
                .uploadedAt(file.getUploadedAt())
                .shared(shared)
                .build();
    }
}
