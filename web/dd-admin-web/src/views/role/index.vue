<template>
  <div>
    <el-row style="margin-bottom: 16px;">
      <el-button type="success" @click="openDialog()">新增角色</el-button>
    </el-row>

    <el-table :data="roles" v-loading="loading" border stripe>
      <el-table-column prop="name" label="角色名" width="150" />
      <el-table-column prop="description" label="描述" />
      <el-table-column label="创建时间" width="180">
        <template #default="{ row }">
          {{ row.createdAt || '-' }}
        </template>
      </el-table-column>
      <el-table-column label="操作" width="160" align="center">
        <template #default="{ row }">
          <el-button size="small" @click="openDialog(row)">编辑</el-button>
          <el-button size="small" type="danger" @click="handleDelete(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑角色' : '新增角色'" width="400px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="角色名" prop="name">
          <el-input v-model="form.name" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="form.description" type="textarea" :rows="3" />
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
import { getRoles, createRole, updateRole, deleteRole } from '@/api/role'

const loading = ref(false)
const submitLoading = ref(false)
const roles = ref([])
const dialogVisible = ref(false)
const isEdit = ref(false)
const editingId = ref(null)
const formRef = ref()

const form = reactive({
  name: '',
  description: '',
})

const rules = {
  name: [{ required: true, message: '请输入角色名', trigger: 'blur' }],
}

// 加载角色列表
async function loadRoles() {
  loading.value = true
  try {
    const res = await getRoles()
    roles.value = res.data
  } finally {
    loading.value = false
  }
}

// 打开新增/编辑弹窗
function openDialog(row) {
  isEdit.value = !!row
  editingId.value = row?.id || null
  form.name = row?.name || ''
  form.description = row?.description || ''
  dialogVisible.value = true
}

// 提交表单
async function handleSubmit() {
  await formRef.value.validate()
  submitLoading.value = true
  try {
    if (isEdit.value) {
      await updateRole(editingId.value, form)
      ElMessage.success('更新成功')
    } else {
      await createRole(form)
      ElMessage.success('创建成功')
    }
    dialogVisible.value = false
    loadRoles()
  } finally {
    submitLoading.value = false
  }
}

// 删除角色
async function handleDelete(row) {
  await ElMessageBox.confirm(`确定删除角色「${row.name}」吗？`, '提示', {
    type: 'warning',
  })
  await deleteRole(row.id)
  ElMessage.success('删除成功')
  loadRoles()
}

onMounted(() => {
  loadRoles()
})
</script>
