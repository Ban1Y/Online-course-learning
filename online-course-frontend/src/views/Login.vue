<template>
  <div class="login-page">
    <div class="login-card">
      <div class="brand">
        <el-icon :size="30" color="#409eff"><Reading /></el-icon>
        <h1>在线课程学习系统</h1>
        <p>面向对象程序设计 · 期末小组作业</p>
      </div>

      <el-form ref="formRef" :model="form" :rules="rules" label-position="top" @keyup.enter="onSubmit">
        <el-form-item label="用户名" prop="username">
          <el-input v-model="form.username" placeholder="请输入用户名" size="large" clearable>
            <template #prefix><el-icon><User /></el-icon></template>
          </el-input>
        </el-form-item>

        <el-form-item label="密码" prop="password">
          <el-input v-model="form.password" type="password" placeholder="请输入密码" size="large" show-password>
            <template #prefix><el-icon><Lock /></el-icon></template>
          </el-input>
        </el-form-item>

        <el-button type="primary" size="large" class="submit" :loading="loading" @click="onSubmit">
          登 录
        </el-button>
      </el-form>

      <div class="demo">
        <span>演示账号（密码均为 123456）：</span>
        <el-button link type="primary" @click="fill('teacher')">教师 teacher</el-button>
        <el-button link type="primary" @click="fill('student1')">学生 student1</el-button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/store/user'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const formRef = ref()
const loading = ref(false)
const form = reactive({ username: '', password: '' })

const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

function fill(username) {
  form.username = username
  form.password = '123456'
}

async function onSubmit() {
  await formRef.value.validate()
  loading.value = true
  try {
    const user = await userStore.login({ ...form })
    ElMessage.success(`欢迎回来，${user.realName}`)
    router.replace(route.query.redirect || '/courses')
  } catch (e) {
    /* 错误提示已在拦截器中统一处理 */
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #e8f2ff 0%, #f5f7fa 45%, #eef7f1 100%);
}

.login-card {
  width: 400px;
  padding: 36px 36px 28px;
  background: #fff;
  border-radius: 14px;
  box-shadow: 0 12px 32px rgba(64, 158, 255, 0.12);
}

.brand {
  text-align: center;
  margin-bottom: 24px;
}

.brand h1 {
  font-size: 20px;
  margin: 10px 0 6px;
}

.brand p {
  margin: 0;
  font-size: 12px;
  color: #909399;
}

.submit {
  width: 100%;
  margin-top: 4px;
}

.demo {
  margin-top: 20px;
  padding-top: 14px;
  border-top: 1px dashed #ebeef5;
  font-size: 12px;
  color: #909399;
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 4px;
}
</style>
