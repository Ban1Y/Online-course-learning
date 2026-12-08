import request from './request'

/** 课程列表 params: { keyword, page, size } -> { total, list } */
export const pageCourses = (params) => request.get('/courses', { params })

/** 课程详情 */
export const getCourse = (id) => request.get(`/courses/${id}`)

/** 我的课程：教师=我创建的，学生=我选的 */
export const myCourses = () => request.get('/courses/mine')

/** 新建课程，返回新课程 id */
export const createCourse = (data) => request.post('/courses', data)

export const updateCourse = (id, data) => request.put(`/courses/${id}`, data)

export const deleteCourse = (id) => request.delete(`/courses/${id}`)
