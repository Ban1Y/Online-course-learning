<template>
  <div class="page">
    <el-page-header @back="router.push(`/courses/${courseId}`)">
      <template #content><span>课程管理</span></template>
    </el-page-header>

    <!-- 基本信息 -->
    <el-card class="box" shadow="never" v-loading="loading">
      <template #header><b>基本信息</b></template>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px" style="max-width: 640px">
        <el-form-item label="课程名称" prop="title">
          <el-input v-model="form.title" maxlength="100" show-word-limit />
        </el-form-item>
        <el-form-item label="课程简介">
          <el-input v-model="form.description" type="textarea" :rows="4" />
        </el-form-item>
        <el-form-item label="上架状态">
          <el-switch v-model="form.status" :active-value="1" :inactive-value="0" active-text="已发布" inactive-text="草稿" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="saving" @click="onSave">保存</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 课时管理 -->
    <el-card class="box" shadow="never">
      <template #header>
        <div class="box-head">
          <b>课时管理</b>
          <el-button type="primary" size="small" @click="openLessonDialog()">
            <el-icon><Plus /></el-icon> 新增课时
          </el-button>
        </div>
      </template>

      <el-table :data="lessons" border stripe>
        <el-table-column type="index" label="#" width="60" align="center" />
        <el-table-column prop="title" label="标题" min-width="200" />
        <el-table-column label="视频" min-width="220">
          <template #default="{ row }">
            <el-link v-if="row.videoUrl" type="primary" :href="row.videoUrl" target="_blank">{{ row.videoUrl }}</el-link>
            <span v-else class="placeholder-tip">未上传</span>
          </template>
        </el-table-column>
        <el-table-column label="时长" width="100" align="center">
          <template #default="{ row }">{{ row.duration || 0 }} 秒</template>
        </el-table-column>
        <el-table-column prop="sortOrder" label="排序" width="80" align="center" />
        <el-table-column label="操作" width="150" align="center">
          <template #default="{ row }">
            <el-button link type="primary" @click="openLessonDialog(row)">编辑</el-button>
            <el-button link type="danger" @click="onDeleteLesson(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-empty v-if="!lessons.length" description="还没有课时，点右上角新增" />
    </el-card>

    <!-- 课时编辑弹窗 -->
    <el-dialog v-model="dialogVisible" :title="lessonForm.id ? '编辑课时' : '新增课时'" width="560px">
      <el-form ref="lessonRef" :model="lessonForm" :rules="lessonRules" label-width="80px">
        <el-form-item label="标题" prop="title">
          <el-input v-model="lessonForm.title" placeholder="例如：第 1 讲 类与对象" />
        </el-form-item>

        <el-form-item label="视频" prop="videoUrl">
          <div class="upload-row">
            <el-upload
              :show-file-list="false"
              :http-request="handleUpload"
              accept="video/mp4,video/webm"
            >
              <el-button :loading="uploading">
                <el-icon><Upload /></el-icon> 上传 MP4
              </el-button>
            </el-upload>
            <span class="file-tip">{{ lessonForm.videoUrl || '支持 mp4 / webm，单文件不超过 500MB' }}</span>
          </div>
        </el-form-item>

        <el-form-item label="时长">
          <el-input-number v-model="lessonForm.duration" :min="0" :step="10" />
          <span class="file-tip">秒（上传后自动识别，也可手改）</span>
        </el-form-item>

        <el-form-item label="排序">
          <el-input-number v-model="lessonForm.sortOrder" :min="1" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="onSubmitLesson">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getCourse, updateCourse } from '@/api/course'
import { listLessons, createLesson, updateLesson, deleteLesson } from '@/api/lesson'
import { uploadVideo } from '@/api/upload'

const route = useRoute()
const router = useRouter()
const courseId = route.params.id

const loading = ref(false)
const saving = ref(false)
const formRef = ref()
const form = reactive({ title: '', description: '', status: 1 })
const rules = {
  title: [{ required: true, message: '请输入课程名称', trigger: 'blur' }]
}

const lessons = ref([])

const dialogVisible = ref(false)
const uploading = ref(false)
const submitting = ref(false)
const lessonRef = ref()
const lessonForm = reactive({ id: null, title: '', videoUrl: '', duration: 0, sortOrder: 1 })
const lessonRules = {
  title: [{ required: true, message: '请输入课时标题', trigger: 'blur' }],
  videoUrl: [{ required: true, message: '请先上传视频', trigger: 'change' }]
}

onMounted(async () => {
  loading.value = true
  try {
    const course = await getCourse(courseId)
    form.title = course.title
    form.description = course.description
    form.status = course.status
    lessons.value = await listLessons(courseId)
  } finally {
    loading.value = false
  }
})

async function onSave() {
  await formRef.value.validate()
  saving.value = true
  try {
    await updateCourse(courseId, { ...form })
    ElMessage.success('已保存')
  } finally {
    saving.value = false
  }
}

function openLessonDialog(row) {
  if (row) {
    Object.assign(lessonForm, {
      id: row.id,
      title: row.title,
      videoUrl: row.videoUrl,
      duration: row.duration,
      sortOrder: row.sortOrder
    })
  } else {
    Object.assign(lessonForm, {
      id: null,
      title: '',
      videoUrl: '',
      duration: 0,
      sortOrder: lessons.value.length + 1
    })
  }
  dialogVisible.value = true
}

/** 自定义上传：调后端 /api/upload/video，成功后顺便读出视频时长 */
async function handleUpload(options) {
  uploading.value = true
  try {
    const data = await uploadVideo(options.file)
    lessonForm.videoUrl = data.url
    lessonForm.duration = await readDuration(data.url).catch(() => 0)
    ElMessage.success('视频上传成功')
    lessonRef.value?.validateField('videoUrl')
  } finally {
    uploading.value = false
  }
}

/** 用临时 video 元素读取时长 */
function readDuration(url) {
  return new Promise((resolve, reject) => {
    const v = document.createElement('video')
    v.preload = 'metadata'
    v.src = url
    v.onloadedmetadata = () => resolve(Math.round(v.duration) || 0)
    v.onerror = () => reject(new Error('读取时长失败'))
  })
}

async function onSubmitLesson() {
  await lessonRef.value.validate()
  submitting.value = true
  try {
    const payload = {
      title: lessonForm.title,
      videoUrl: lessonForm.videoUrl,
      duration: lessonForm.duration,
      sortOrder: lessonForm.sortOrder
    }
    if (lessonForm.id) {
      await updateLesson(lessonForm.id, payload)
    } else {
      await createLesson(courseId, payload)
    }
    ElMessage.success('已保存')
    dialogVisible.value = false
    lessons.value = await listLessons(courseId)
  } finally {
    submitting.value = false
  }
}

async function onDeleteLesson(row) {
  await ElMessageBox.confirm(`确定删除课时「${row.title}」？学生学习进度会一并删除。`, '提示', { type: 'warning' })
  await deleteLesson(row.id)
  ElMessage.success('已删除')
  lessons.value = await listLessons(courseId)
}
</script>

<style scoped>
.box {
  margin-top: 16px;
  border-radius: 10px;
}

.box-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.upload-row {
  display: flex;
  align-items: center;
  gap: 12px;
  width: 100%;
}

.file-tip {
  font-size: 12px;
  color: #909399;
  word-break: break-all;
}
</style>
