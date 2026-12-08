<template>
  <div class="page">
    <el-page-header @back="router.back()">
      <template #content><span>作业详情</span></template>
    </el-page-header>

    <el-card class="tip" shadow="never">
      <el-empty description="作业模块页面骨架待实现（负责人：前端C ｜ 接口由后端B 提供）" />
      <div class="todo">
        <p><b>页面结构已规划，按下面顺序实现：</b></p>
        <ol>
          <li>调 <code>getHomework(id)</code> 渲染作业标题、要求、截止时间</li>
          <li>学生端：文本域 + <code>el-upload</code>（走 <code>/api/upload/file</code>）提交，调 <code>submitHomework</code></li>
          <li>已批改时展示分数与评语</li>
          <li>截止时间已过则禁用提交按钮并提示</li>
        </ol>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { useRoute, useRouter } from 'vue-router'

// 后端B 实现完 /api/homeworks/{id} 后，把下面这些接上即可
// import { getHomework, submitHomework } from '@/api/homework'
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
