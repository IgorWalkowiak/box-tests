package org.example;

import java.util.LinkedList;
import java.util.List;

public class FilesObserver {
    FolderWatcher folderWatcher;
    List<FileChangeConsumer> consumers = new LinkedList<>();
    public FilesObserver(FolderWatcher folderWatcher){
        this.folderWatcher = folderWatcher;
    }
}