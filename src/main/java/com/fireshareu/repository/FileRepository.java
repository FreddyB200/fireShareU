package com.fireshareu.repository;

import com.fireshareu.entity.File;
import com.fireshareu.entity.Folder;
import com.fireshareu.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface FileRepository extends JpaRepository<File, UUID> {

    List<File> findByOwner(User owner);

    List<File> findByOwnerAndFolderIsNull(User owner);

    List<File> findByOwnerAndFolder(User owner, Folder folder);

    @Query("SELECT f FROM File f JOIN FilePermission fp ON f.id = fp.file.id WHERE fp.user = :user")
    List<File> findSharedWithUser(@Param("user") User user);
}
