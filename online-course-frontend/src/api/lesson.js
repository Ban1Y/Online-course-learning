import request from './request'

/** 某课程下的课时列表 */
export const listLessons = (courseId) => request.get(`/courses/${courseId}/lessons`)

/** 新增课时 { title, videoUrl, duration, sortOrder } */
export const createLesson = (courseId, data) => request.post(`/courses/${courseId}/lessons`, data)

export const updateLesson = (id, data) => request.put(`/lessons/${id}`, data)

export const deleteLesson = (id) => request.delete(`/lessons/${id}`)
