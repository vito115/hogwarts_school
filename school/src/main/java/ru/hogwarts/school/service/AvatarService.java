package ru.hogwarts.school.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import ru.hogwarts.school.model.Avatar;
import ru.hogwarts.school.repository.AvatarRepository;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

@Service
public class AvatarService {

    @Autowired
    private final AvatarRepository avatarRepository;
    Logger logger = LoggerFactory.getLogger(AvatarService.class);

    public AvatarService(AvatarRepository avatarRepository) {
        this.avatarRepository = avatarRepository;
        logger.info("AvatarService initialized with AvatarRepository");
    }

    public Avatar saveAvatar(Long studentId, MultipartFile file) throws IOException {
        logger.debug("Attempting to save avatar for student ID:{}, file:{}, ({} bytes, type:{})",
                studentId, file.getOriginalFilename(), file.getSize(), file.getContentType());
        try {
            Avatar existingAvatar = avatarRepository.findByStudentId(studentId);
            if (existingAvatar != null) {
                logger.warn("Student ID:{} already has an avatar. Overwriting existing avatar.", studentId);
            }
            String fileName = "avatar_" + studentId + ".jpg";
            Path filePath = Path.of("avatars", fileName);

            logger.debug("Creating directories for path:{}", filePath.getParent());
            Files.createDirectories(filePath.getParent());

            logger.debug("Writing file to:{}", filePath);
            Files.write(filePath, file.getBytes());

            long fileSize = Files.size(filePath);
            logger.debug("File saved successfully. Size:{} bytes, path:{}",
                    fileSize, filePath);

            Avatar avatar = new Avatar();
            avatar.setStudentId(studentId);
            avatar.setFilePath(filePath.toString());
            avatar.setMediaType(file.getContentType());

            Avatar savedAvatar = avatarRepository.save(avatar);
            logger.info("Avatar saved successfully for student ID:{}. Avatar ID:{}, file path:{}, size:{} bytes",
                    studentId, savedAvatar.getId(), filePath, fileSize);
            return savedAvatar;
        } catch (Exception e) {
            logger.error("Error saving avatar for student ID:{}", studentId, e);
            throw e;
        }
    }

    public Avatar getAvatarByStudentId(Long studentId) {
        logger.debug("Fetching avatar for student ID:{}", studentId);
        try {
            Avatar avatar = avatarRepository.findByStudentId(studentId);
            if (avatar != null) {
                logger.info("Avatar found for student ID:{}. Avatar ID:{}, file path:{}, media type:{}",
                        studentId, avatar.getId(), avatar.getFilePath(), avatar.getMediaType());
                return avatar;
            } else {
                logger.warn("Avatar not found for student ID:{}", studentId);
                return null;
            }
        } catch (Exception e) {
            logger.error("Error fetching avatar for student ID:{}", studentId, e);
            throw e;
        }
    }

    public Page<Avatar> getAllAvatars(int pageNumber, int pageSize) {
        logger.debug("Getting avatars - page:{}", pageNumber);
        try {
            Page<Avatar> avatarPage = avatarRepository.findAll(PageRequest.of(pageNumber, pageSize));
            logger.info("Avatars page:{} retrieved ({} items)",
                    pageNumber,avatarPage.getNumberOfElements());
            return avatarPage;
        } catch (Exception e) {
            logger.error("Error getting avatars page:{}",
                    pageNumber, e);
            throw e;
        }
    }
}
