<template>
  <div class="login-page">
    <div class="brand-panel">
      <h1>铁路信息管理系统</h1>
      <p>站段运营 · 设备维护 · 隐患闭环 · 调度协同</p>
    </div>
    <el-card class="login-card" shadow="hover">
      <template #header>
        <div class="login-title">账号中心</div>
      </template>
      <el-tabs v-model="activeTab">
        <el-tab-pane label="登录" name="login">
          <el-form :model="loginForm" :rules="loginRules" ref="loginFormRef" label-width="72px" class="auth-form" @keyup.enter="submitLogin">
            <el-form-item label="用户名" prop="username">
              <el-input v-model="loginForm.username" placeholder="请输入用户名" clearable />
            </el-form-item>
            <el-form-item label="密码" prop="password">
              <el-input v-model="loginForm.password" type="password" show-password placeholder="请输入密码" />
            </el-form-item>
            <el-button type="primary" class="login-btn" :loading="loading" @click="submitLogin">登录系统</el-button>
          </el-form>
        </el-tab-pane>
        <el-tab-pane label="注册" name="register">
          <el-form :model="registerForm" :rules="registerRules" ref="registerFormRef" label-width="72px" class="auth-form">
            <el-form-item label="用户名" prop="username">
              <el-input v-model="registerForm.username" placeholder="请输入新用户名" clearable @blur="checkUsername" />
            </el-form-item>
            <el-form-item label="昵称" prop="nickname">
              <el-input v-model="registerForm.nickname" placeholder="请输入昵称" clearable />
            </el-form-item>
            <el-form-item label="手机" prop="phone">
              <el-input v-model="registerForm.phone" placeholder="请输入手机号" clearable />
            </el-form-item>
            <el-form-item label="邮箱" prop="email">
              <el-input v-model="registerForm.email" placeholder="请输入邮箱" clearable />
            </el-form-item>
            <el-form-item label="部门" prop="deptId">
              <el-select v-model="registerForm.deptId" style="width: 100%" placeholder="请选择部门">
                <el-option v-for="item in deptOptions" :key="item.deptId" :value="item.deptId" :label="item.deptName" />
              </el-select>
            </el-form-item>
            <el-form-item label="角色" prop="roleId">
              <el-select v-model="registerForm.roleId" style="width: 100%" placeholder="请选择角色">
                <el-option v-for="item in roleOptions" :key="item.roleId" :value="item.roleId" :label="item.roleName" />
              </el-select>
            </el-form-item>
            <el-form-item label="性别" prop="gender">
              <el-radio-group v-model="registerForm.gender">
                <el-radio :value="1">男</el-radio>
                <el-radio :value="2">女</el-radio>
              </el-radio-group>
            </el-form-item>
            <el-form-item label="密码" prop="password">
              <el-input v-model="registerForm.password" type="password" show-password placeholder="至少6位密码" />
            </el-form-item>
            <el-form-item label="确认密码" prop="confirmPassword">
              <el-input v-model="registerForm.confirmPassword" type="password" show-password placeholder="请再次输入密码" />
            </el-form-item>
            <el-button type="success" class="login-btn" :loading="registerLoading" @click="submitRegister">注册账号</el-button>
          </el-form>
        </el-tab-pane>
      </el-tabs>
    </el-card>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { checkUsernameApi, loginApi, registerApi, registerOptionsApi } from '../api/modules'
import { useUserStore } from '../store/user'

const router = useRouter()
const userStore = useUserStore()
const activeTab = ref('login')
const loginFormRef = ref()
const registerFormRef = ref()
const loading = ref(false)
const registerLoading = ref(false)
const deptOptions = ref([])
const roleOptions = ref([])
const loginForm = reactive({ username: 'admin', password: '123456' })
const registerForm = reactive({
  username: '',
  nickname: '',
  phone: '',
  email: '',
  deptId: null,
  roleId: null,
  gender: 1,
  password: '',
  confirmPassword: ''
})
const loginRules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}
const registerRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 4, max: 20, message: '长度为4-20个字符', trigger: 'blur' }
  ],
  nickname: [{ required: true, message: '请输入昵称', trigger: 'blur' }],
  phone: [{ required: true, message: '请输入手机号', trigger: 'blur' }],
  email: [{ required: true, message: '请输入邮箱', trigger: 'blur' }],
  deptId: [{ required: true, message: '请选择部门', trigger: 'change' }],
  roleId: [{ required: true, message: '请选择角色', trigger: 'change' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }],
  confirmPassword: [{ required: true, message: '请确认密码', trigger: 'blur' }]
}

const loadRegisterOptions = async () => {
  const res = await registerOptionsApi()
  if (res.code === 200 && res.data) {
    deptOptions.value = res.data.deptOptions || []
    roleOptions.value = res.data.roleOptions || []
    if (!registerForm.deptId && deptOptions.value.length > 0) {
      registerForm.deptId = deptOptions.value[0].deptId
    }
    if (!registerForm.roleId && roleOptions.value.length > 0) {
      registerForm.roleId = roleOptions.value[0].roleId
    }
  }
}

loadRegisterOptions()

const submitLogin = async () => {
  await loginFormRef.value.validate()
  loading.value = true
  try {
    const res = await loginApi(loginForm)
    if (res.code !== 200 || !res.data?.token) {
      ElMessage.error(res.message || '登录失败，请检查账号密码或数据库配置')
      return
    }
    userStore.setLoginData(res.data)
    ElMessage.success('登录成功')
    await router.push('/system')
  } catch (error) {
    ElMessage.error(error?.response?.data?.message || '登录失败，请检查后端服务与数据库')
  } finally {
    loading.value = false
  }
}

const checkUsername = async () => {
  if (!registerForm.username) {
    return
  }
  const res = await checkUsernameApi(registerForm.username)
  if (res.code === 200 && !res.data) {
    ElMessage.warning('用户名已存在，请更换')
  }
}

const submitRegister = async () => {
  await registerFormRef.value.validate()
  if (registerForm.password !== registerForm.confirmPassword) {
    ElMessage.error('两次密码不一致')
    return
  }
  registerLoading.value = true
  try {
    const checkRes = await checkUsernameApi(registerForm.username)
    if (checkRes.code === 200 && !checkRes.data) {
      ElMessage.error('用户名已存在')
      return
    }
    const res = await registerApi(registerForm)
    if (res.code !== 200) {
      ElMessage.error(res.message || '注册失败')
      return
    }
    ElMessage.success('注册成功，请登录')
    activeTab.value = 'login'
    loginForm.username = registerForm.username
    loginForm.password = ''
    registerForm.username = ''
    registerForm.nickname = ''
    registerForm.phone = ''
    registerForm.email = ''
    registerForm.gender = 1
    registerForm.password = ''
    registerForm.confirmPassword = ''
  } catch (error) {
    ElMessage.error(error?.response?.data?.message || '注册失败，请检查后端服务')
  } finally {
    registerLoading.value = false
  }
}
</script>

<style scoped>
.login-page {
  min-height: 100vh;
  display: grid;
  grid-template-columns: 1fr 420px;
  align-items: center;
  gap: 36px;
  padding: 0 8vw;
  background:
    radial-gradient(900px 500px at -10% 0%, rgba(255, 255, 255, 0.22), transparent 60%),
    radial-gradient(700px 420px at 110% 100%, rgba(255, 255, 255, 0.2), transparent 60%),
    linear-gradient(135deg, #0f1f40 0%, #2457a6 50%, #3e8ef7 100%);
}
.brand-panel {
  max-width: 520px;
}
.brand-panel h1 {
  color: #ffffff;
  margin: 0 0 12px;
  font-size: 42px;
}
.brand-panel p {
  color: rgba(255, 255, 255, 0.85);
  font-size: 18px;
  line-height: 1.8;
}
.login-card {
  border-radius: 18px;
  border: 1px solid rgba(255, 255, 255, 0.32);
  box-shadow: 0 18px 34px rgba(11, 34, 77, 0.2);
  backdrop-filter: blur(4px);
}
.login-title {
  font-size: 20px;
  font-weight: 700;
  color: #2457a6;
}
.auth-form :deep(.el-form-item) {
  margin-bottom: 18px;
}
.login-btn {
  width: 100%;
  margin-top: 6px;
  height: 42px;
}
@media (max-width: 980px) {
  .login-page {
    grid-template-columns: 1fr;
    gap: 20px;
    padding: 24px;
  }
  .brand-panel h1 {
    font-size: 30px;
  }
}
</style>
