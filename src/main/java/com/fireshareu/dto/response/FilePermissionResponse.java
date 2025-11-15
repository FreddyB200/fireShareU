package com.fireshareu.dto.response;

import com.fireshareu.entity.PermissionType;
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
public class FilePermissionResponse {
    private UUID id;
    private UUID fileId;
    private String fileName;
    private UUID userId;
    private String userName;
    private String userEmail;
    private PermissionType permissionType;
    private UUID sharedById;
    private String sharedByName;
    private LocalDateTime sharedAt;
}
