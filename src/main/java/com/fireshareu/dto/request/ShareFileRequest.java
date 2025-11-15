package com.fireshareu.dto.request;

import com.fireshareu.entity.PermissionType;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ShareFileRequest {

    @NotBlank(message = "User email is required")
    @Email(message = "Email must be valid")
    private String userEmail;

    @NotNull(message = "Permission type is required")
    private PermissionType permissionType;
}
