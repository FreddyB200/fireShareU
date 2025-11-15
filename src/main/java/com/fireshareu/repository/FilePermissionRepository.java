package com.fireshareu.repository;

import com.fireshareu.entity.File;
import com.fireshareu.entity.FilePermission;
import com.fireshareu.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface FilePermissionRepository extends JpaRepository<FilePermission, UUID> {

    List<FilePermission> findByFile(File file);

    Optional<FilePermission> findByFileAndUser(File file, User user);

    boolean existsByFileAndUser(File file, User user);
}
