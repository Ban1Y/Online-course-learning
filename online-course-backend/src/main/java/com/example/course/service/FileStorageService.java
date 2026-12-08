package com.example.course.service;

import com.example.course.dto.FileVO;
import org.springframework.web.multipart.MultipartFile;

public interface FileStorageService {

    /**
     * 保存上传文件到本地磁盘
     *
     * @param file 上传的文件
     * @param type video（课时视频）/ file（封面、作业附件）
     * @return 可直接访问的相对地址，如 /uploads/video/202612/xxx.mp4
     */
    FileVO save(MultipartFile file, String type);
}
