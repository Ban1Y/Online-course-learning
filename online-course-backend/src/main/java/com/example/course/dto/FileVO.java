package com.example.course.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/** 上传返回 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class FileVO {

    /** 相对地址，前端拼接后即可访问 */
    private String url;

    private String fileName;

    private Long size;
}
