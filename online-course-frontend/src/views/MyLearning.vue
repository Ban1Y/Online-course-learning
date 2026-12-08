<template>
  <div class="page">
    <h2 class="page-title">{{ userStore.isTeacher ? '我创建的课程' : '我的学习' }}</h2>

    <el-table v-loading="loading" :data="list" border stripe>
      <el-table-column prop="title" label="课程" min-width="220">
        <template #default="{ row }">
          <el-link type="primary" @click="router.push(`/courses/${row.id}`)">{{ row.title }}</el-link>
        </template>
      </el-table-column>

      <el-table-column prop="teacherName" label="教师" width="120" />

      <el-table-column label="课时" width="90" align="center">
        <template #default="{ row }">{{ row.lessonCount || 0 }}</template>
      </el-table-column>

      <el-table-column v-if="userStore.isStudent" label="学习进度" width="200">
        <template #default="{ row }">
          <el-progress
            :percentage="progressOf(row)"
            :stroke-width="10"
            :status="progressOf(row) === 100 ? 'success' : undefined"
          />
        </template>
      </el-table-column>

      <el-table-column label="状态" width="100" align="center">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small">
            {{ row.status === 1 ? '已发布' : '草稿' }}
          </el-tag>
        </template>
      </el-table-column>

      <el-table-column label="操作" width="180" align="center">
        <template #default="{ row }">
          <el-button link type="primary" @click="router.push(`/courses/${row.id}`)">查看</el-button>
          <el-button
            v-if="userStore.isTeacher"
            link
            type="primary"
            @click="router.push(`/teacher/courses/${row.id}/edit`)"
          >
            管理
          </el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-empty v-if="!loading && !list.length" :description="userStore.isTeacher ? '你还没有创建课程' : '还没有选课，去课程广场逛逛'" />
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { myCourses } from '@/api/course'
import { useUserStore } from '@/store/user'

const router = useRouter()
const userStore = useUserStore()

const loading = ref(false)
const list = ref([])

onMounted(async () => {
  loading.value = true
  try {
    list.value = await myCourses()
  } finally {
    loading.value = false
  }
})

function progressOf(row) {
  if (!row.lessonCount) return 0
  return Math.round(((row.finishedCount || 0) / row.lessonCount) * 100)
}
</script>
