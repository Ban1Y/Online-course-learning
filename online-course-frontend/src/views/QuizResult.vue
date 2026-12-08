<template>
  <div class="page">
    <el-page-header @back="router.back()">
      <template #content><span>测试成绩</span></template>
    </el-page-header>

    <el-card class="tip" shadow="never">
      <el-empty description="成绩页面骨架待实现（负责人：前端C）" />
      <div class="todo">
        <p><b>实现要点：</b></p>
        <ol>
          <li>调 <code>getMyRecord(quizId)</code>，顶部展示得分 / 总分（可用 <code>el-progress type="dashboard"</code>）</li>
          <li>下方逐题展示：题干、我的答案、正确答案、对错标记</li>
          <li>教师视角改为调 <code>listRecords(quizId)</code> 展示全班成绩表格</li>
        </ol>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { useRoute, useRouter } from 'vue-router'

// import { getMyRecord, listRecords } from '@/api/quiz'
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
