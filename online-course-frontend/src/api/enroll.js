import request from './request'

/** 加入学习（幂等） */
export const enrollCourse = (courseId) => request.post(`/courses/${courseId}/enroll`)

/** 退出课程 */
export const quitCourse = (courseId) => request.delete(`/courses/${courseId}/enroll`)

/** 我在该课程下的课时进度列表 */
export const getProgress = (courseId) => request.get(`/courses/${courseId}/progress`)

/** 上报播放进度 { lessonId, position, finished } */
export const reportProgress = (data) => request.post('/progress', data)
