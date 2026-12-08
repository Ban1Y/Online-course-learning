package com.example.course.service.impl;

import com.example.course.common.BizException;
import com.example.course.dto.FileVO;
import com.example.course.service.FileStorageService;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

@Slf4j
@Service
public class FileStorageServiceImpl implements FileStorageService {

    private static final Set<String> VIDEO_EXT = Set.of("mp4", "webm", "ogg");
    private static final Set<String> FILE_EXT = Set.of(
            "jpg", "jpeg", "png", "gif", "webp", "pdf", "txt", "md", "zip", "rar", "7z", "doc", "docx", "xls", "xlsx");

    private final Path rootDir;
    private final String uploadDir;

    public FileStorageServiceImpl(@Value("${app.upload.dir:./uploads}") String uploadDir) {
        this.uploadDir = uploadDir;
        this.rootDir = Paths.get(uploadDir).toAbsolutePath().normalize();
    }

    @PostConstruct
    public void init() throws IOException {
        Files.createDirectories(rootDir.resolve("video"));
        Files.createDirectories(rootDir.resolve("file"));
        log.info("文件上传目录: {}", rootDir);
    }

    @Override
    public FileVO save(MultipartFile file, String type) {
        if (file == null || file.isEmpty()) {
            throw new BizException("请选择要上传的文件");
        }
        boolean isVideo = "video".equals(type);
        String ext = StringUtils.getFilenameExtension(file.getOriginalFilename());
        ext = ext == null ? "" : ext.toLowerCase(Locale.ROOT);

        Set<String> allowed = isVideo ? VIDEO_EXT : FILE_EXT;
        if (!allowed.contains(ext)) {
            throw new BizException("不支持的文件格式：" + (ext.isEmpty() ? "未知" : ext)
                    + "，允许 " + String.join("/", allowed));
        }

        // 按月分目录，避免单目录文件过多
        String month = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMM"));
        String fileName = UUID.randomUUID().toString().replace("-", "") + "." + ext;
        Path targetDir = rootDir.resolve(isVideo ? "video" : "file").resolve(month);
        Path target = targetDir.resolve(fileName);

        try {
            Files.createDirectories(targetDir);
            file.transferTo(target);
        } catch (IOException e) {
            log.error("文件保存失败", e);
            throw new BizException(500, "文件保存失败，请重试");
        }

        String url = "/uploads/" + (isVideo ? "video" : "file") + "/" + month + "/" + fileName;
        return new FileVO(url, file.getOriginalFilename(), file.getSize());
    }
}
