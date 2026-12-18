package com.school.service;

import com.school.model.Student;
import org.springframework.stereotype.Service;
import org.springframework.validation.Errors;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.MemoryCacheImageInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

@Service
public class StudentPhotoService {
    private final Path uploads = Path.of("uploads").toAbsolutePath();

    public void savePhoto(Student student, MultipartFile image, Errors errors) throws IOException {
        if (image == null || image.isEmpty()) {
            errors.rejectValue("imagePath", "image.required", "Image is required");
            return;
        }
        String extension = photoExtension(image);
        if (extension == null) {
            errors.rejectValue("imagePath", "image.invalid", "Choose a valid JPEG or PNG photo up to 4096 × 4096 pixels");
            return;
        }
        if (errors.hasErrors()) {
            return;
        }

        Files.createDirectories(uploads);
        String fileName = UUID.randomUUID() + extension;
        image.transferTo(uploads.resolve(fileName));
        student.setImagePath("/uploads/" + fileName);
    }

    private String photoExtension(MultipartFile image) {
        try (var stream = image.getInputStream(); var input = new MemoryCacheImageInputStream(stream)) {
            var readers = ImageIO.getImageReaders(input);
            if (!readers.hasNext()) {
                return null;
            }
            ImageReader reader = readers.next();
            try {
                String extension = switch (reader.getFormatName()) {
                    case "JPEG" -> ".jpg";
                    case "png" -> ".png";
                    default -> null;
                };
                reader.setInput(input);
                if (extension == null || reader.getWidth(0) > 4096 || reader.getHeight(0) > 4096) {
                    return null;
                }
                return reader.read(0) == null ? null : extension;
            } finally {
                reader.dispose();
            }
        } catch (IOException e) {
            return null;
        }
    }
}
