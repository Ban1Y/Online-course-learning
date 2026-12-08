import request from './request'

// ---------------- 在线测试（接口已就绪，实现待后端B） ----------------

export const listQuizzes = (courseId) => request.get(`/courses/${courseId}/quizzes`)

/** 创建测试 { title, duration, questions: [{content, optionA..D, answer, score}] } */
export const createQuiz = (courseId, data) => request.post(`/courses/${courseId}/quizzes`, data)

export const updateQuiz = (id, data) => request.put(`/quizzes/${id}`, data)

export const deleteQuiz = (id) => request.delete(`/quizzes/${id}`)

/** 取卷：{ quiz, questions }，题目中不含正确答案 */
export const getPaper = (id) => request.get(`/quizzes/${id}`)

/** 交卷 { answers: [{questionId, answer}] } -> { score, totalScore, correctCount, questionCount } */
export const submitQuiz = (id, data) => request.post(`/quizzes/${id}/submit`, data)

/** 我的成绩（逐题对错） */
export const getMyRecord = (id) => request.get(`/quizzes/${id}/record`)

/** 教师：全班成绩 */
export const listRecords = (id) => request.get(`/quizzes/${id}/records`)
