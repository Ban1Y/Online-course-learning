import request from './request'

// ---------------- 作业（接口已就绪，实现待后端B） ----------------

export const listHomeworks = (courseId) => request.get(`/courses/${courseId}/homeworks`)

export const createHomework = (courseId, data) => request.post(`/courses/${courseId}/homeworks`, data)

export const updateHomework = (id, data) => request.put(`/homeworks/${id}`, data)

export const deleteHomework = (id) => request.delete(`/homeworks/${id}`)

/** 作业详情：{ homework, mySubmit } */
export const getHomework = (id) => request.get(`/homeworks/${id}`)

/** 提交作业 { content, fileUrl } */
export const submitHomework = (id, data) => request.post(`/homeworks/${id}/submit`, data)

/** 教师：全班提交列表 */
export const listSubmits = (id) => request.get(`/homeworks/${id}/submits`)

/** 教师：批改 { score, comment } */
export const gradeSubmit = (id, data) => request.put(`/submits/${id}/grade`, data)
