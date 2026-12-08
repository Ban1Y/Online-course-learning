<template>
  <div v-if="course" class="page">
    <!-- 课程头部 -->
    <el-card class="head" shadow="never">
      <div class="head-inner">
        <div class="cover" :style="coverStyle">
          <span>{{ course.title.slice(0, 6) }}</span>
        </div>
        <div class="info">
          <h2>{{ course.title }}</h2>
          <p class="desc">{{ course.description || '暂无课程简介' }}</p>
          <div class="meta">
            <span><el-icon><User /></el-icon> {{ course.teacherName }}</span>
            <span><el-icon><VideoPlay /></el-icon> {{ course.lessonCount }} 课时</span>
            <span><el-icon><Calendar /></el-icon> {{ course.createdAt }}</span>
          </div>

          <div class="progress" v-if="userStore.isStudent && course.enrolled">
            <span>学习进度：{{ course.finishedCount || 0 }} / {{ course.lessonCount || 0 }} 课时</span>
            <el-progress :percentage="percent" :stroke-width="10" style="width: 220px" />
          </div>

          <div class="btns">
            <template v-if="userStore.isStudent">
              <el-button v-if="!course.enrolled" type="primary" @click="onEnroll">加入学习</el-button>
              <el-button v-else @click="onQuit">退出课程</el-button>
            </template>
            <el-button v-if="userStore.isTeacher" type="primary" @click="router.push(`/teacher/courses/${course.id}/edit`)">
              管理课程
            </el-button>
          </div>
        </div>
      </div>
    </el-card>

    <!-- 课时 / 作业 / 测试 -->
    <el-tabs v-model="tab" class="tabs">
      <el-tab-pane label="课时目录" name="lesson">
        <el-table :data="lessons" border stripe>
          <el-table-column type="index" label="#" width="60" align="center" />
          <el-table-column prop="title" label="课时标题" min-width="240" />
          <el-table-column label="时长" width="110" align="center">
            <template #default="{ row }">{{ formatDuration(row.duration) }}</template>
          </el-table-column>
          <el-table-column label="学习状态" width="130" align="center">
            <template #default="{ row }">
              <el-tag v-if="finishedIds.includes(row.id)" type="success" size="small">已完成</el-tag>
              <el-tag v-else-if="positionOf(row.id) > 0" size="small">学习中</el-tag>
              <el-tag v-else type="info" size="small">未开始</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="120" align="center">
            <template #default="{ row }">
              <el-button link type="primary" @click="goLesson(row)">去学习</el-button>
            </template>
          </el-table-column>
        </el-table>
        <el-empty v-if="!lessons.length" description="老师还没有上传课时" />
      </el-tab-pane>

      <el-tab-pane label="作业" name="homework">
        <el-table :data="homeworks" border stripe>
          <el-table-column prop="title" label="作业" min-width="240" />
          <el-table-column prop="deadline" label="截止时间" width="180" />
          <el-table-column label="状态" width="120" align="center">
            <template #default="{ row }">
              <el-tag v-if="row.myStatus === 2" type="success" size="small">已批改 {{ row.myScore }}</el-tag>
              <el-tag v-else-if="row.myStatus === 1" size="small">待批改</el-tag>
              <el-tag v-else type="info" size="small">未提交</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="160" align="center">
            <template #default="{ row }">
              <el-button link type="primary" @click="router.push(`/homeworks/${row.id}`)">查看</el-button>
              <el-button
                v-if="userStore.isTeacher"
                link
                type="primary"
                @click="router.push(`/homeworks/${row.id}/submits`)"
              >
                批改
              </el-button>
            </template>
          </el-table-column>
        </el-table>
        <el-empty v-if="!homeworks.length" description="暂无作业（作业模块由后端 B 实现）" />
      </el-tab-pane>

      <el-tab-pane label="在线测试" name="quiz">
        <el-table :data="quizzes" border stripe>
          <el-table-column prop="title" label="测试" min-width="220" />
          <el-table-column prop="duration" label="限时(分钟)" width="120" align="center" />
          <el-table-column prop="totalScore" label="总分" width="90" align="center" />
          <el-table-column label="我的成绩" width="120" align="center">
            <template #default="{ row }">
              <span v-if="row.myScore !== null && row.myScore !== undefined">{{ row.myScore }} 分</span>
              <span v-else class="placeholder-tip">未参加</span>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="160" align="center">
            <template #default="{ row }">
              <el-button link type="primary" @click="router.push(`/quizzes/${row.id}/take`)">去答题</el-button>
            </template>
          </el-table-column>
        </el-table>
        <el-empty v-if="!quizzes.length" description="暂无测试（测试模块由后端 B 实现）" />
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getCourse } from '@/api/course'
import { listLessons } from '@/api/lesson'
import { enrollCourse, getProgress, quitCourse } from '@/api/enroll'
import { listHomeworks } from '@/api/homework'
import { listQuizzes } from '@/api/quiz'
import { useUserStore } from '@/store/user'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const courseId = route.params.id
const tab = ref('lesson')

const course = ref(null)
const lessons = ref([])
const progresses = ref([])
const homeworks = ref([])
const quizzes = ref([])

const percent = computed(() => {
  if (!course.value?.lessonCount) return 0
  return Math.round(((course.value.finishedCount || 0) / course.value.lessonCount) * 100)
})

const finishedIds = computed(() => progresses.value.filter((p) => p.finished === 1).map((p) => p.lessonId))

onMounted(loadAll)

async function loadAll() {
  course.value = await getCourse(courseId)
  lessons.value = await listLessons(courseId)
  // 作业 / 测试列表接口由后端 B 实现，暂时返回空数组
  ;[homeworks.value, quizzes.value] = await Promise.all([listHomeworks(courseId), listQuizzes(courseId)])
  if (userStore.isStudent) {
    progresses.value = await getProgress(courseId)
  }
}

function positionOf(lessonId) {
  return progresses.value.find((p) => p.lessonId === lessonId)?.position || 0
}

function formatDuration(sec) {
  if (!sec) return '--'
  const m = Math.floor(sec / 60)
  const s = sec % 60
  return `${m} 分 ${String(s).padStart(2, '0')} 秒`
}

function isEnrolledOrTeacher() {
  return userStore.isTeacher || course.value?.enrolled
}

function goLesson(row) {
  if (!isEnrolledOrTeacher()) {
    ElMessage.warning('请先加入学习')
    return
  }
  router.push(`/courses/${courseId}/lesson/${row.id}`)
}

async function onEnroll() {
  await enrollCourse(courseId)
  ElMessage.success('已加入学习')
  await loadAll()
}

async function onQuit() {
  await ElMessageBox.confirm('退出后学习进度会被清空，确定吗？', '提示', { type: 'warning' })
  await quitCourse(courseId)
  ElMessage.success('已退出课程')
  await loadAll()
}

const coverStyle = computed(() => {
  if (course.value?.cover) {
    return { backgroundImage: `url(${course.value.cover})`, backgroundSize: 'cover' }
  }
  const hue = (Number(courseId) * 47) % 360
  return { background: `linear-gradient(135deg, hsl(${hue}, 70%, 86%), hsl(${(hue + 40) % 360}, 70%, 74%))` }
})
</script>

<style scoped>
.head {
  border-radius: 10px;
  margin-bottom: 16px;
}

.head-inner {
  display: flex;
  gap: 20px;
}

.cover {
  width: 200px;
  height: 130px;
  border-radius: 8px;
  flex-shrink: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-size: 18px;
  font-weight: 600;
  text-shadow: 0 2px 6px rgba(0, 0, 0, 0.2);
}

.info {
  flex: 1;
  min-width: 0;
}

.info h2 {
  margin: 0 0 8px;
  font-size: 20px;
}

.desc {
  color: #606266;
  font-size: 13px;
  margin: 0 0 12px;
  line-height: 1.7;
}

.meta {
  display: flex;
  gap: 18px;
  font-size: 12px;
  color: #909399;
  flex-wrap: wrap;
}

.meta span {
  display: flex;
  align-items: center;
  gap: 4px;
}

.progress {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-top: 12px;
  font-size: 12px;
  color: #606266;
}

.btns {
  margin-top: 14px;
}

.tabs {
  background: #fff;
  padding: 8px 16px 16px;
  border-radius: 10px;
}
</style>
