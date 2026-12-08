<template>
  <div class="page">
    <el-page-header @back="router.back()">
      <template #content><span>在线测试</span></template>
    </el-page-header>

    <el-card class="tip" shadow="never">
      <el-empty description="答题页面骨架待实现（负责人：前端C）" />
      <div class="todo">
        <p><b>实现要点：</b></p>
        <ol>
          <li>进页面调 <code>getPaper(quizId)</code>，渲染题目与 A/B/C/D 单选项（接口不返回答案）</li>
          <li>顶部倒计时：用 <code>quiz.duration</code> 分钟，归零自动交卷</li>
          <li>
            交卷调 <code>submitQuiz(quizId, { answers: [{questionId, answer}] })</code>，
            成功后跳 <code>/quizzes/:id/result</code>
          </li>
          <li><code>beforeunload</code> 与路由离开时二次确认，防止误关页面</li>
        </ol>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { useRoute, useRouter } from 'vue-router'

// import { getPaper, submitQuiz } from '@/api/quiz'
const route = useRoute()
const router = useRouter()
// eslint-disable-next-line no-unused-vars
const quizId = route.params.id
</script>

<style scoped>
.tip {
  margin-top: 16px;
  border-radius: 10px;
}

.todo {
  max-width: 640px;
  margin: 0 auto 20px;
  font-size: 13px;
  color: #606266;
  line-height: 2;
}

code {
  background: #f5f7fa;
  padding: 1px 5px;
  border-radius: 3px;
  color: #e6a23c;
}
</style>
