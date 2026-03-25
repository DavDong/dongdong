<template>
  <div>
    <!-- 搜索栏 -->
    <el-row :gutter="10" style="margin-bottom: 16px;">
      <el-col :span="6">
        <el-input v-model="query.keyword" placeholder="搜索用户名" clearable @keyup.enter="loadUsers" />
      </el-col>
      <el-col :span="4">
        <el-button type="primary" @click="loadUsers">搜索</el-button>
        <el-button type="success" @click="openDialog()">新增用户</el-button>
      </el-col>
    </el-row>

    <!-- 用户表格 -->
    <el-table :data="users" v-loading="loading" border stripe>
      <el-table-column prop="username" label="用户名" width="120" />
      <el-table-column prop="nickname" label="昵称" width="120" />
      <el-table-column prop="email" label="邮箱" width="200" />
      <el-table-column label="角色" width="200">
        <template #default="{ row }">
          <el-tag v-for="role in row.roles" :key="role" size="small" style="margin-right: 4px;">
            {{ role }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="状态" width="80" align="center">
        <template #default="{ row }">
          <el-tag :type="row.enabled ? 'success' : 'danger'" size="small">
            {{ row.enabled ? '启用' : '禁用' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="160" align="center">
        <template #default="{ row }">
          <el-button size="small" @click="openDialog(row)">编辑</el-button>
          <el-button size="small" type="danger" @click="handleDelete(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 分页 -->
    <el-pagination
      v-model:current-page="currentPage"
      v-model:page-size="query.size"
      :total="total"
      :page-sizes="[10, 20, 50]"
      layout="total, sizes, prev, pager, next"
      style="margin-top: 16px; justify-content: flex-end;"
      @size-change="loadUsers"
      @current-change="loadUsers"
    />

    <!-- 新增/编辑弹窗 -->
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑用户' : '新增用户'" width="500px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="用户名" prop="username">
          <el-input v-model="form.username" :disabled="isEdit" />
        </el-form-item>
        <el-form-item label="密码" :prop="isEdit ? '' : 'password'">
          <el-input v-model="form.password" type="password" show-password
            :placeholder="isEdit ? '不填则不修改' : '请输入密码'" />
        </el-form-item>
        <el-form-item label="昵称">
          <el-input v-model="form.nickname" />
        </el-form-item>
        <el-form-item label="邮箱">
          <el-input v-model="form.email" />
        </el-form-item>
        <el-form-item label="角色">
          <el-select v-model="form.roleIds" multiple placeholder="请选择角色" style="width: 100%;">
            <el-option v-for="role in allRoles" :key="role.id" :label="role.name" :value="role.id" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getUsers, createUser, updateUser, deleteUser } from '@/api/user'
import { getRoles } from '@/api/role'

const loading = ref(false)
const submitLoading = ref(false)
const users = ref([])
const total = ref(0)
const currentPage = ref(1)
const allRoles = ref([])
const dialogVisible = ref(false)
const isEdit = ref(false)
const editingId = ref(null)
const formRef = ref()

const query = reactive({
  keyword: '',
  size: 10,
})

const form = reactive({
  username: '',
  password: '',
  nickname: '',
  email: '',
  roleIds: [],
})

const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }],
}

// 加载用户列表
async function loadUsers() {
  loading.value = true
  try {
    const res = await getUsers({
      keyword: query.keyword,
      page: currentPage.value - 1, // 后端从 0 开始
      size: query.size,
    })
    users.value = res.data.list
    total.value = res.data.total
  } finally {
    loading.value = false
  }
}

// 加载角色列表
async function loadRoles() {
  const res = await getRoles()
  allRoles.value = res.data
}

// 打开弹窗
function openDialog(row) {
  isEdit.value = !!row
  editingId.value = row?.id || null
  form.username = row?.username || ''
  form.password = ''
  form.nickname = row?.nickname || ''
  form.email = row?.email || ''
  // 编辑时回填角色 ID
  if (row) {
    form.roleIds = allRoles.value
      .filter(r => row.roles?.includes(r.name))
      .map(r => r.id)
  } else {
    form.roleIds = []
  }
  dialogVisible.value = true
}

// 提交表单
async function handleSubmit() {
  await formRef.value.validate()
  submitLoading.value = true
  try {
    const data = { ...form }
    if (isEdit.value) {
      await updateUser(editingId.value, data)
      ElMessage.success('更新成功')
    } else {
      await createUser(data)
      ElMessage.success('创建成功')
    }
    dialogVisible.value = false
    loadUsers()
  } finally {
    submitLoading.value = false
  }
}

// 删除用户
async function handleDelete(row) {
  await ElMessageBox.confirm(`确定删除用户「${row.username}」吗？`, '提示', {
    type: 'warning',
  })
  await deleteUser(row.id)
  ElMessage.success('删除成功')
  loadUsers()
}

onMounted(() => {
  loadUsers()
  loadRoles()
})
</script>
