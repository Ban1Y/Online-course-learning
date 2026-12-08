<template>
  <div class="page">
    <el-page-header @back="router.back()">
      <template #content><span>作业批改</span></template>
    </el-page-header>

    <el-card class="tip" shadow="never">
      <el-empty description="作业批改页面骨架待实现（负责人：前端C）" />
      <div class="todo">
        <p><b>实现要点：</b></p>
        <ol>
          <li>调 <code>listSubmits(homeworkId)</code> 渲染提交表格：学生姓名 / 提交时间 / 状态 / 分数</li>
          <li>行内"批改"按钮弹窗，输入分数（0~100）与评语，调 <code>gradeSubmit(submitId, {score, comment})</code></li>
          <li>批改成功后局部刷新该行，不要整页 reload</li>
        </ol>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { useRoute, useRouter } from 'vue-router'

// import { listSubmits, gradeSubmit } from '@/api/homework'
const route = useRoute()
const router = useRouter()
// eslint-disable-next-line no-unused-vars
const homeworkId = route.params.id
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
