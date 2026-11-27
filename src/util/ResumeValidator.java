package util;

import model.Resume;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public class ResumeValidator {

    public Resume validate(Path file) throws IOException {

        if (!Files.exists(file) || !Files.isRegularFile(file)) {
            throw new IOException("Resume file does not exist.");
        }

        String content = Files.readString(
                file,
                StandardCharsets.UTF_8
        ).trim();

        if (content.isEmpty()) {
            throw new IOException("Resume is empty.");
        }

        if (content.length() < 20) {
            throw new IOException("Resume is too short.");
        }

        return new Resume(
                file.getFileName().toString(),
                content
        );
    }
}