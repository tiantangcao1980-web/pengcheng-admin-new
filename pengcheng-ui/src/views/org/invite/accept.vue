<template>
  <div class="page-container">
    <n-card class="accept-card" title="接受成员邀请">
      <n-form label-placement="left" label-width="90">
        <n-form-item label="当前账号">
          <div class="current-user">
            <div>{{ userStore.user?.nickname || userStore.user?.username || '-' }}</div>
            <div class="current-user-contact">
              {{ userStore.user?.email || '未填写邮箱' }} / {{ userStore.user?.phone || '未填写手机号' }}
            </div>
          </div>
        </n-form-item>
        <n-form-item label="邀请码">
          <n-input v-model:value="inviteCode" clearable placeholder="请输入邀请码" />
        </n-form-item>
      </n-form>
      <template #footer>
        <n-space justify="end">
          <n-button @click="router.push('/dashboard')">稍后处理</n-button>
          <n-button type="primary" :loading="submitting" @click="handleAccept">
            <template #icon><n-icon><CheckmarkCircleOutline /></n-icon></template>
            接受邀请
          </n-button>
        </n-space>
      </template>
    </n-card>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useMessage } from 'naive-ui'
import { CheckmarkCircleOutline } from '@vicons/ionicons5'
import { orgInviteApi } from '@/api/org'
import { useUserStore } from '@/stores/user'

const route = useRoute()
const router = useRouter()
const message = useMessage()
const userStore = useUserStore()

const inviteCode = ref('')
const submitting = ref(false)

onMounted(() => {
  const code = route.query.code
  inviteCode.value = typeof code === 'string' ? code : ''
})

async function handleAccept() {
  const code = inviteCode.value.trim()
  if (!code) {
    message.warning('请输入邀请码')
    return
  }

  submitting.value = true
  try {
    await orgInviteApi.accept(code)
    await userStore.getInfo()
    message.success('邀请已接受，权限已刷新')
    router.push('/dashboard')
  } finally {
    submitting.value = false
  }
}
</script>

<style scoped>
.accept-card {
  max-width: 620px;
  margin: 24px auto 0;
}

.current-user {
  line-height: 1.6;
}

.current-user-contact {
  color: #666;
  font-size: 13px;
}
</style>
