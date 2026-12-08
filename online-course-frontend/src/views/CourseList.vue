<template>
  <div class="page">
    <div class="toolbar">
      <h2 class="page-title">课程广场</h2>
      <div class="actions">
        <el-input
          v-model="keyword"
          placeholder="搜索课程名称"
          clearable
          style="width: 240px"
          @keyup.enter="search"
          @clear="search"
        >
          <template #prefix><el-icon><Search /></el-icon></template>
        </el-input>
        <el-button @click="search">搜索</el-button>
        <el-button v-if="userStore.isTeacher" type="primary" @click="createVisible = true">
          <el-icon><Plus /></el-icon> 新建课程
        </el-button>
      </div>
    </div>

    <el-skeleton v-if="loading" :rows="6" animated />

    <template v-else>
      <el-empty v-if="!list.length" description="暂无课程" />

      <el-row v-else :gutter="16">
        <el-col v-for="item in list" :key="item.id" :xs="24" :sm="12" :md="8">
          <el-card class="course-card" shadow="hover" @click="goDetail(item.id)">
            <div class="cover" :style="coverStyle(item)">
              <span class="cover-text">{{ item.title.slice(0, 8) }}</span>
            </div>
            <div class="body">
              <h3 class="title">{{ item.title }}</h3>
              <p class="desc">{{ item.description || '暂无课程简介' }}</p>
              <div class="meta">
                <span><el-icon><User /></el-icon> {{ item.teacherName }}</span>
                <span><el-icon><VideoPlay /></el-icon> {{ item.lessonCount }} 课时</span>
              </div>
            </div>
          </el-card>
        </el-col>
      </el-row>

      <div class="pager">
        <el-pagination
          v-model:current-page="page"
          :page-size="size"
          :total="total"
          layout="total, prev, pager, next"
          background
          @current-change="load"
        />
      </div>
    </template>

    <!-- 新建课程弹窗 -->
    <el-dialog v-model="createVisible" title="新建课程" width="520px">
      <el-form ref="createRef" :model="createForm" :rules="createRules" label-width="80px">
        <el-form-item label="课程名称" prop="title">
          <el-input v-model="createForm.title" maxlength="100" show-word-limit placeholder="例如：Java 面向对象程序设计" />
        </el-form-item>
        <el-form-item label="课程简介">
          <el-input v-model="createForm.description" type="textarea" :rows="4" placeholder="简单介绍这门课讲什么" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="createVisible = false">取消</el-button>
        <el-button type="primary" :loading="creating" @click="onCreate">创建并去管理课时</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { pageCourses, createCourse } from '@/api/course'
import { useUserStore } from '@/store/user'

const router = useRouter()
const userStore = useUserStore()

const loading = ref(false)
const list = ref([])
const total = ref(0)
const page = ref(1)
const size = ref(9)
const keyword = ref('')

const createVisible = ref(false)
const creating = ref(false)
const createRef = ref()
const createForm = reactive({ title: '', description: '' })
const createRules = {
  title: [{ required: true, message: '请输入课程名称', trigger: 'blur' }]
}

onMounted(load)

async function load() {
  loading.value = true
  try {
    const data = await pageCourses({ keyword: keyword.value, page: page.value, size: size.value })
    list.value = data.list
    total.value = data.total
  } finally {
    loading.value = false
  }
}

function search() {
  page.value = 1
  load()
}

function goDetail(id) {
  router.push(`/courses/${id}`)
}

function coverStyle(item) {
  if (item.cover) {
    return { backgroundImage: `url(${item.cover})`, backgroundSize: 'cover', backgroundPosition: 'center' }
  }
  // 没有封面时用渐变色兜底
  const hue = (Number(item.id) * 47) % 360
  return { background: `linear-gradient(135deg, hsl(${hue}, 70%, 88%), hsl(${(hue + 40) % 360}, 70%, 78%))` }
}

async function onCreate() {
  await createRef.value.validate()
  creating.value = true
  try {
    const id = await createCourse({ ...createForm })
    ElMessage.success('课程已创建，去上传课时视频吧')
    createVisible.value = false
    router.push(`/teacher/courses/${id}/edit`)
  } finally {
    creating.value = false
  }
}
</script>

<style scoped>
.toolbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 16px;
  gap: 12px;
  flex-wrap: wrap;
}

.toolbar .page-title {
  margin: 0;
}

.actions {
  display: flex;
  gap: 8px;
  align-items: center;
}

.course-card {
  margin-bottom: 16px;
  cursor: pointer;
  border-radius: 10px;
  overflow: hidden;
}

.course-card :deep(.el-card__body) {
  padding: 0;
}

.cover {
  height: 108px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.cover-text {
  color: #fff;
  font-size: 18px;
  font-weight: 600;
  text-shadow: 0 2px 6px rgba(0, 0, 0, 0.18);
}

.body {
  padding: 12px 14px 14px;
}

.title {
  font-size: 15px;
  margin: 0 0 6px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.desc {
  font-size: 12px;
  color: #909399;
  margin: 0 0 10px;
  height: 34px;
  overflow: hidden;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.meta {
  display: flex;
  justify-content: space-between;
  font-size: 12px;
  color: #606266;
}

.meta span {
  display: flex;
  align-items: center;
  gap: 4px;
}

.pager {
  display: flex;
  justify-content: center;
  margin-top: 8px;
}
</style>
