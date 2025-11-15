package com.fireshareu.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FileResponse {
    private UUID id;
    private String name;
    private Long size;
    private String mimeType;
    private UUID folderId;
    private String folderName;
    private UUID ownerId;
    private String ownerName;
    private LocalDateTime uploadedAt;
    private boolean shared;
}
