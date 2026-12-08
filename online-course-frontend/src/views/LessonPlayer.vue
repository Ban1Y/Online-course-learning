<template>
  <div class="page player-page">
    <el-page-header class="back" @back="router.push(`/courses/${courseId}`)">
      <template #content>
        <span class="crumb">{{ courseTitle }} / {{ lesson?.title || '加载中' }}</span>
      </template>
    </el-page-header>

    <div class="wrap">
      <!-- 左侧：播放器 -->
      <div class="player-box">
        <video
          v-if="lesson?.videoUrl"
          ref="videoRef"
          class="video"
          :src="lesson.videoUrl"
          controls
          controlsList="nodownload"
          preload="metadata"
          @loadedmetadata="onLoadedMetadata"
          @timeupdate="onTimeUpdate"
          @ended="onEnded"
        ></video>
        <el-empty v-else description="该课时还没有视频，请老师先上传" />

        <div class="player-info">
          <h3>{{ lesson?.title }}</h3>
          <p class="placeholder-tip">
            观看进度会每 15 秒自动保存{{ lastSaved ? `（上次保存：${lastSaved}）` : '' }}
          </p>
        </div>
      </div>

      <!-- 右侧：课时目录 -->
      <el-card class="side" shadow="never">
        <template #header>
          <div class="side-head">
            <span>课时目录</span>
            <span class="count">{{ lessons.length }} 节</span>
          </div>
        </template>
        <ul class="lesson-list">
          <li
            v-for="(item, index) in lessons"
            :key="item.id"
            :class="{ active: item.id === currentId, done: finishedIds.includes(item.id) }"
            @click="switchLesson(item)"
          >
            <span class="idx">{{ index + 1 }}</span>
            <span class="t">{{ item.title }}</span>
            <el-icon v-if="finishedIds.includes(item.id)" class="ok"><CircleCheckFilled /></el-icon>
          </li>
        </ul>
      </el-card>
    </div>
  </div>
</template>

<script setup>
import { computed, onBeforeUnmount, onMounted, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getCourse } from '@/api/course'
import { listLessons } from '@/api/lesson'
import { getProgress, reportProgress } from '@/api/enroll'
import { useUserStore } from '@/store/user'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const courseId = route.params.id
const currentId = ref(Number(route.params.lessonId))

const videoRef = ref()
const courseTitle = ref('')
const lessons = ref([])
const progresses = ref([])
const lastSaved = ref('')
const resumePosition = ref(0)

let timer = null

const lesson = computed(() => lessons.value.find((l) => l.id === currentId.value))
const finishedIds = computed(() => progresses.value.filter((p) => p.finished === 1).map((p) => p.lessonId))

onMounted(async () => {
  const course = await getCourse(courseId)
  courseTitle.value = course.title
  lessons.value = await listLessons(courseId)
  if (userStore.isStudent) {
    progresses.value = await getProgress(courseId)
    resumePosition.value = progresses.value.find((p) => p.lessonId === currentId.value)?.position || 0
  }
  startTimer()
})

// 切换课时不需要重新进路由，直接换 src
watch(
  () => route.params.lessonId,
  async (val) => {
    if (!val) return
    await saveProgress()
    currentId.value = Number(val)
    resumePosition.value = progresses.value.find((p) => p.lessonId === currentId.value)?.position || 0
  }
)

onBeforeUnmount(async () => {
  stopTimer()
  // 离开页面前补一次上报，避免最后 15 秒丢失
  await saveProgress()
})

function startTimer() {
  stopTimer()
  timer = setInterval(saveProgress, 15000)
}

function stopTimer() {
  if (timer) {
    clearInterval(timer)
    timer = null
  }
}

/** 从上次位置继续播放（快看完的就从头开始，避免直接卡在结尾） */
function onLoadedMetadata() {
  const v = videoRef.value
  if (!v || !resumePosition.value) return
  if (resumePosition.value < v.duration - 5) {
    v.currentTime = resumePosition.value
  }
}

function onTimeUpdate() {
  // 仅用于界面上的即时反馈，真正上报走定时器
}

async function onEnded() {
  const v = videoRef.value
  await saveProgress(true)
  if (v && lesson.value) {
    const item = progresses.value.find((p) => p.lessonId === lesson.value.id)
    if (item) item.finished = 1
  }
}

async function saveProgress(forceFinish = false) {
  const v = videoRef.value
  // 教师不记录学习进度（后端也会拦）
  if (!userStore.isStudent || !v || !lesson.value) return
  const position = Math.floor(v.currentTime || 0)
  if (position <= 0) return

  const finished = forceFinish || (v.duration > 0 && position / v.duration >= 0.95)
  try {
    await reportProgress({ lessonId: lesson.value.id, position, finished })
    lastSaved.value = new Date().toLocaleTimeString()
    const item = progresses.value.find((p) => p.lessonId === lesson.value.id)
    if (item) {
      item.position = position
      if (finished) item.finished = 1
    } else {
      progresses.value.push({ lessonId: lesson.value.id, position, finished: finished ? 1 : 0 })
    }
  } catch (e) {
    /* 进度上报失败不打断观看，拦截器已提示 */
  }
}

function switchLesson(item) {
  if (item.id === currentId.value) return
  router.replace(`/courses/${courseId}/lesson/${item.id}`)
}
</script>

<style scoped>
.player-page {
  max-width: 1180px;
}

.back {
  margin-bottom: 14px;
}

.crumb {
  font-size: 14px;
  color: #606266;
}

.wrap {
  display: flex;
  gap: 16px;
  align-items: flex-start;
}

.player-box {
  flex: 1;
  min-width: 0;
  background: #000;
  border-radius: 10px;
  overflow: hidden;
}

.video {
  width: 100%;
  max-height: 520px;
  display: block;
  background: #000;
}

.player-info {
  background: #fff;
  padding: 14px 16px;
}

.player-info h3 {
  margin: 0 0 6px;
  font-size: 16px;
}

.side {
  width: 300px;
  flex-shrink: 0;
  border-radius: 10px;
}

.side-head {
  display: flex;
  justify-content: space-between;
  font-size: 14px;
  font-weight: 600;
}

.count {
  color: #909399;
  font-weight: normal;
  font-size: 12px;
}

.lesson-list {
  list-style: none;
  margin: 0;
  padding: 0;
  max-height: 460px;
  overflow-y: auto;
}

.lesson-list li {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 10px 8px;
  border-radius: 6px;
  cursor: pointer;
  font-size: 13px;
  color: #303133;
}

.lesson-list li:hover {
  background: #f5f7fa;
}

.lesson-list li.active {
  background: #ecf5ff;
  color: #409eff;
  font-weight: 600;
}

.idx {
  width: 20px;
  text-align: center;
  color: #909399;
  flex-shrink: 0;
}

.t {
  flex: 1;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.ok {
  color: #67c23a;
}
</style>
