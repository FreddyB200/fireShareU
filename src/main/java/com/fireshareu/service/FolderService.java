package com.fireshareu.service;

import com.fireshareu.dto.request.CreateFolderRequest;
import com.fireshareu.dto.response.FolderResponse;
import com.fireshareu.entity.Folder;
import com.fireshareu.entity.User;
import com.fireshareu.exception.BadRequestException;
import com.fireshareu.exception.ResourceNotFoundException;
import com.fireshareu.exception.UnauthorizedException;
import com.fireshareu.repository.FolderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class FolderService {

    private final FolderRepository folderRepository;

    @Transactional
    public FolderResponse createFolder(CreateFolderRequest request, User user) {
        // Validar que la carpeta padre existe y pertenece al usuario
        if (request.getParentFolderId() != null) {
            Folder parentFolder = folderRepository.findById(request.getParentFolderId())
                    .orElseThrow(() -> new ResourceNotFoundException("Parent folder not found"));

            if (!parentFolder.getOwner().getId().equals(user.getId())) {
                throw new UnauthorizedException("You don't have access to this folder");
            }
        }

        Folder folder = Folder.builder()
                .name(request.getName())
                .parentFolderId(request.getParentFolderId())
                .owner(user)
                .build();

        folder = folderRepository.save(folder);
        return mapToFolderResponse(folder);
    }

    public List<FolderResponse> getRootFolders(User user) {
        return folderRepository.findByOwnerAndParentFolderIdIsNull(user).stream()
                .map(this::mapToFolderResponse)
                .collect(Collectors.toList());
    }

    public List<FolderResponse> getSubfolders(UUID folderId, User user) {
        Folder folder = folderRepository.findById(folderId)
                .orElseThrow(() -> new ResourceNotFoundException("Folder not found"));

        if (!folder.getOwner().getId().equals(user.getId())) {
            throw new UnauthorizedException("You don't have access to this folder");
        }

        return folderRepository.findByOwnerAndParentFolderId(user, folderId).stream()
                .map(this::mapToFolderResponse)
                .collect(Collectors.toList());
    }

    public FolderResponse getFolderById(UUID folderId, User user) {
        Folder folder = folderRepository.findById(folderId)
                .orElseThrow(() -> new ResourceNotFoundException("Folder not found"));

        if (!folder.getOwner().getId().equals(user.getId())) {
            throw new UnauthorizedException("You don't have access to this folder");
        }

        return mapToFolderResponse(folder);
    }

    @Transactional
    public void deleteFolder(UUID folderId, User user) {
        Folder folder = folderRepository.findById(folderId)
                .orElseThrow(() -> new ResourceNotFoundException("Folder not found"));

        if (!folder.getOwner().getId().equals(user.getId())) {
            throw new UnauthorizedException("You don't have access to this folder");
        }

        folderRepository.delete(folder);
    }

    private FolderResponse mapToFolderResponse(Folder folder) {
        return FolderResponse.builder()
                .id(folder.getId())
                .name(folder.getName())
                .parentFolderId(folder.getParentFolderId())
                .ownerId(folder.getOwner().getId())
                .ownerName(folder.getOwner().getName())
                .createdAt(folder.getCreatedAt())
                .build();
    }
}
