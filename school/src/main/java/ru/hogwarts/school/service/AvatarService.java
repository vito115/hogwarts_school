package ru.hogwarts.school.service;

import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import ru.hogwarts.school.model.Avatar;
import ru.hogwarts.school.model.Student;
import ru.hogwarts.school.repository.AvatarRepository;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

@Service
public class AvatarService {

    @Autowired
    private final AvatarRepository avatarRepository;

    public AvatarService(AvatarRepository avatarRepository) {
        this.avatarRepository = avatarRepository;
    }

    public Avatar saveAvatar(Long studentId, MultipartFile file) throws IOException {

        String fileName = "avatar_" + studentId + ".jpg";
        Path filePath = Path.of("avatars", fileName);
        Files.createDirectories(filePath.getParent());
        Files.write(filePath, file.getBytes());

        Avatar avatar = new Avatar();
        avatar.setStudentId(studentId);
        avatar.setFilePath(filePath.toString());
        avatar.setMediaType(file.getContentType());

        return avatarRepository.save(avatar);
    }

    public Avatar getAvatarByStudentId(Long studentId) {
        return avatarRepository.findByStudentId(studentId);
    }

    public Page<Avatar> getAllAvatars(int pageNumber, int pageSize) {
        return avatarRepository.findAll(PageRequest.of(pageNumber, pageSize));
    }

}
