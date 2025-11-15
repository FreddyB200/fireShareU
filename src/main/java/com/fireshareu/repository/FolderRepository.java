package com.fireshareu.repository;

import com.fireshareu.entity.Folder;
import com.fireshareu.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface FolderRepository extends JpaRepository<Folder, UUID> {

    List<Folder> findByOwnerAndParentFolderIdIsNull(User owner);

    List<Folder> findByOwnerAndParentFolderId(User owner, UUID parentFolderId);

    List<Folder> findByOwner(User owner);
}
