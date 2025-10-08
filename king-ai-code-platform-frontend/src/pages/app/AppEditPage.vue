<template>
  <div class="edit-page">
    <a-card title="编辑应用">
      <a-form layout="vertical" :model="form" @finish="onSubmit">
        <a-form-item label="应用名称" name="appName" :rules="[{ required: true, message: '请输入应用名称' }]">
          <a-input v-model:value="form.appName" placeholder="请输入应用名称" />
        </a-form-item>
        <a-form-item label="封面地址" name="cover">
          <a-input v-model:value="form.cover" placeholder="请输入封面图片 URL" />
        </a-form-item>
        <a-form-item v-if="isAdmin" label="优先级" name="priority">
          <a-input-number v-model:value="form.priority" :min="0" :max="999" />
        </a-form-item>
        <a-space>
          <a-button type="primary" html-type="submit" :loading="saving">保存</a-button>
          <router-link :to="`/app/chat/${appId}`"><a-button>进入对话</a-button></router-link>
        </a-space>
      </a-form>
    </a-card>

    <a-card title="应用信息" style="margin-top: 16px">
      <a-descriptions bordered :column="1">
        <a-descriptions-item label="ID">{{ appInfo?.id }}</a-descriptions-item>
        <a-descriptions-item label="生成类型">{{ appInfo?.codeGenType }}</a-descriptions-item>
        <a-descriptions-item label="部署标识">{{ appInfo?.deployKey || '-' }}</a-descriptions-item>
        <a-descriptions-item label="部署时间">{{ appInfo?.deployedTime || '-' }}</a-descriptions-item>
        <a-descriptions-item label="创建时间">{{ appInfo?.createTime || '-' }}</a-descriptions-item>
        <a-descriptions-item label="更新时间">{{ appInfo?.updateTime || '-' }}</a-descriptions-item>
      </a-descriptions>
    </a-card>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { useRoute } from 'vue-router'
import { message } from 'ant-design-vue'
import { getAppVoById, updateApp, updateAppByAdmin } from '@/api/appController'
import { useLoginUserStore } from '@/stores/loginUser'

const route = useRoute()
const appId = computed(() => Number(route.params.id))
const loginUserStore = useLoginUserStore()

const appInfo = ref<API.AppVO | null>(null)
const saving = ref(false)
const isOwner = computed(() => appInfo.value?.userId === loginUserStore.loginUser.id)
const isAdmin = computed(() => loginUserStore.loginUser.userRole === 'admin')

const form = reactive<{ appName: string; cover?: string; priority?: number }>({
  appName: '',
  cover: '',
})

const load = async () => {
  const res = await getAppVoById({ id: appId.value })
  if (res.data.code === 0) {
    appInfo.value = res.data.data
    form.appName = appInfo.value?.appName || ''
    form.cover = appInfo.value?.cover || ''
    form.priority = appInfo.value?.priority
  }
}

const onSubmit = async () => {
  if (!isOwner.value && !isAdmin.value) {
    message.error('无权限修改')
    return
  }
  saving.value = true
  try {
    if (isAdmin.value) {
      const res = await updateAppByAdmin({ id: appId.value, appName: form.appName, cover: form.cover, priority: form.priority })
      if (res.data.code === 0) message.success('保存成功')
      else message.error(res.data.message || '保存失败')
    } else {
      const res = await updateApp({ id: appId.value, appName: form.appName, cover: form.cover })
      if (res.data.code === 0) message.success('保存成功')
      else message.error(res.data.message || '保存失败')
    }
    await load()
  } catch (e) {
    message.error('保存失败')
  } finally {
    saving.value = false
  }
}

onMounted(() => load())
</script>

<style scoped>
.edit-page {
  display: flex;
  flex-direction: column;
  gap: 16px;
}
</style>


