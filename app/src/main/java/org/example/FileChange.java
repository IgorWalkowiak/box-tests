package org.example;

import java.nio.file.Path;

public record FileChange(
    FileChangeType change,
    Path filePath
) {
}