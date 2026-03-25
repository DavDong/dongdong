<template>
  <div>
    <h2>你好，{{ userStore.userInfo?.nickname || userStore.userInfo?.username }}</h2>
    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :span="6">
        <el-card shadow="hover">
          <template #header>用户总数</template>
          <div style="font-size: 32px; font-weight: bold; text-align: center;">
            {{ stats.userCount }}
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover">
          <template #header>角色总数</template>
          <div style="font-size: 32px; font-weight: bold; text-align: center;">
            {{ stats.roleCount }}
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { reactive, onMounted } from 'vue'
import { useUserStore } from '@/stores/user'
import { getUsers } from '@/api/user'
import { getRoles } from '@/api/role'

const userStore = useUserStore()

const stats = reactive({
  userCount: 0,
  roleCount: 0,
})

onMounted(async () => {
  try {
    const [usersRes, rolesRes] = await Promise.all([
      getUsers({ page: 0, size: 1 }),
      getRoles(),
    ])
    stats.userCount = usersRes.data.total
    stats.roleCount = rolesRes.data.length
  } catch (e) {
    // 非 ADMIN 用户可能无权限，忽略错误
  }
})
</script>
