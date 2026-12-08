import request from './request'

/** 上传课时视频（教师），返回 { url, fileName, size } */
export function uploadVideo(file) {
  const form = new FormData()
  form.append('file', file)
  return request.post('/upload/video', form, {
    headers: { 'Content-Type': 'multipart/form-data' },
    timeout: 10 * 60 * 1000 // 大文件留足时间
  })
}

/** 上传封面 / 作业附件 */
export function uploadFile(file) {
  const form = new FormData()
  form.append('file', file)
  return request.post('/upload/file', form, {
    headers: { 'Content-Type': 'multipart/form-data' },
    timeout: 10 * 60 * 1000
  })
}
