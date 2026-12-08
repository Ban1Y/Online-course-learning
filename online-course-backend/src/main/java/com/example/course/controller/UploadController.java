package com.example.course.controller;

import com.example.course.common.RequireRole;
import com.example.course.common.Result;
import com.example.course.common.RoleConstant;
import com.example.course.dto.FileVO;
import com.example.course.service.FileStorageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@Tag(name = "04. 文件上传")
@RestController
@RequestMapping("/api/upload")
@RequiredArgsConstructor
public class UploadController {

    private final FileStorageService fileStorageService;

    @Operation(summary = "上传课时视频（mp4/webm/ogg）")
    @RequireRole(RoleConstant.TEACHER)
    @PostMapping("/video")
    public Result<FileVO> uploadVideo(@RequestParam("file") MultipartFile file) {
        return Result.ok(fileStorageService.save(file, "video"));
    }

    @Operation(summary = "上传封面 / 作业附件")
    @PostMapping("/file")
    public Result<FileVO> uploadFile(@RequestParam("file") MultipartFile file) {
        return Result.ok(fileStorageService.save(file, "file"));
    }
}
