<template>
  <div class="chat-page">
    <div class="toolbar">
      <a-space>
        <a-typography-title :level="4">{{ appInfo?.appName || '应用对话' }}</a-typography-title>
        <a-button @click="showDetail = true">应用详情</a-button>
        <a-button type="primary" :loading="deployLoading" @click="onDeploy">部署应用</a-button>
      </a-space>
    </div>
    <div class="main-content">
      <div class="chat-section" ref="chatSectionRef">
        <div class="messages">
          <div v-for="(msg, idx) in messages" :key="idx" :class="['msg', msg.role]">
            <MarkdownRenderer v-if="msg.role === 'ai'" :content="msg.content" />
            <div v-else class="user-text">{{ msg.content }}</div>
          </div>
        </div>
        <div class="input-bar">
          <a-input-search v-model:value="input" :loading="sending" enter-button="发送" placeholder="输入提示词..." @search="onSend" />
        </div>
      </div>
      <div class="preview-section">
        <iframe v-if="previewUrl" :src="previewUrl" frameborder="0" class="preview-iframe"></iframe>
        <div v-else class="preview-empty">暂无预览，请先生成</div>
      </div>
    </div>

    <AppDetailModal :open="showDetail" :app="appInfo" @close="showDetail = false" />
    <DeploySuccessModal :open="deploySuccessOpen" :deployUrl="deployUrl" @close="deploySuccessOpen = false" />
  </div>
</template>

<script setup lang="ts">
import { onMounted, onBeforeUnmount, ref, computed, nextTick } from 'vue'
import { useRoute } from 'vue-router'
import { message } from 'ant-design-vue'
import { getAppVoById, deployApp, sseChatGenCode } from '@/api/appController'
import { listByApp } from '@/api/chatHistoryController'
import { getStaticPreviewUrl } from '@/env'
import { formatCodeGenType } from '@/codeGenTypes'
import AppDetailModal from '@/components/AppDetailModal.vue'
import DeploySuccessModal from '@/components/DeploySuccessModal.vue'
import MarkdownRenderer from '@/components/MarkdownRenderer.vue'

type ChatMsg = { role: 'user' | 'ai'; content: string }

const route = useRoute()
const appId = computed(() => Number(route.params.id))

const appInfo = ref<API.AppVO | null>(null)
const messages = ref<ChatMsg[]>([])
const input = ref('')
const sending = ref(false)
const eventSource = ref<EventSource | null>(null)
const chatSectionRef = ref<HTMLDivElement | null>(null)
const previewUrl = ref('')

const showDetail = ref(false)
const deployLoading = ref(false)
const deploySuccessOpen = ref(false)
const deployUrl = ref('')

const scrollToBottom = async () => {
  await nextTick()
  const el = chatSectionRef.value
  if (el) el.scrollTop = el.scrollHeight
}

const updatePreview = () => {
  if (!appInfo.value) return
  const codeGenType = formatCodeGenType(appInfo.value.codeGenType)
  previewUrl.value = getStaticPreviewUrl(codeGenType, String(appInfo.value.id))
}

const loadAppInfo = async () => {
  const res = await getAppVoById({ id: appId.value })
  if (res.data.code === 0) {
    appInfo.value = res.data.data
    updatePreview()
  }
}

const loadRecentHistory = async () => {
  const res = await listByApp({ appId: appId.value, pageSize: 20 })
  if (res.data.code === 0) {
    const list = res.data.data || []
    messages.value = list.map(item => ({
      role: item.messageType === 'user' ? 'user' : 'ai',
      content: item.message || '',
    }))
  }
}

const closeSSE = () => {
  if (eventSource.value) {
    eventSource.value.close()
    eventSource.value = null
  }
}

const generateCode = async (userMessage: string) => {
  sending.value = true
  // 先推入用户消息与占位的 AI 消息
  messages.value.push({ role: 'user', content: userMessage })
  messages.value.push({ role: 'ai', content: '' })
  await scrollToBottom()

  closeSSE()
  const es = sseChatGenCode({ appId: appId.value, message: userMessage })
  eventSource.value = es
  es.onmessage = (e) => {
    try {
      const data = JSON.parse(e.data) as { d?: string }
      if (data?.d) {
        const lastIndex = messages.value.length - 1
        messages.value[lastIndex].content += data.d
      }
    } catch {}
  }
  es.addEventListener('done', async () => {
    sending.value = false
    closeSSE()
    updatePreview()
    await scrollToBottom()
  })
  es.onerror = () => {
    sending.value = false
    closeSSE()
    message.error('生成失败或连接中断')
  }
}

const onSend = async () => {
  if (!input.value?.trim()) return
  try {
    await generateCode(input.value.trim())
    input.value = ''
  } catch (e) {
    message.error('发送失败')
  }
}

const onDeploy = async () => {
  if (!appId.value) return
  deployLoading.value = true
  try {
    const res = await deployApp({ appId: appId.value })
    if (res.data.code === 0) {
      deployUrl.value = res.data.data || ''
      deploySuccessOpen.value = true
    } else {
      message.error(res.data.message || '部署失败')
    }
  } catch (e) {
    message.error('部署失败')
  } finally {
    deployLoading.value = false
  }
}

onMounted(async () => {
  await Promise.all([loadAppInfo(), loadRecentHistory()])
  await scrollToBottom()
})

onBeforeUnmount(() => closeSSE())
</script>

<style scoped>
.chat-page {
  display: flex;
  flex-direction: column;
}
.toolbar {
  margin-bottom: 12px;
}
.main-content {
  display: flex;
  gap: 12px;
  height: calc(100vh - 220px);
}
.chat-section {
  flex: 1;
  display: flex;
  flex-direction: column;
  border: 1px solid #f0f0f0;
  border-radius: 8px;
  overflow: hidden;
}
.messages {
  flex: 1;
  padding: 12px;
  overflow: auto;
}
.msg {
  padding: 8px 10px;
  border-radius: 6px;
  margin-bottom: 10px;
}
.msg.user {
  background: #f5f5f5;
}
.msg.ai {
  background: #fff;
  border: 1px solid #f0f0f0;
}
.input-bar {
  padding: 8px;
  border-top: 1px solid #f0f0f0;
}
.preview-section {
  flex: 1;
  border: 1px solid #f0f0f0;
  border-radius: 8px;
  overflow: hidden;
}
.preview-iframe {
  width: 100%;
  height: 100%;
}
.preview-empty {
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #999;
}

@media (max-width: 1024px) {
  .main-content {
    flex-direction: column;
  }
  .chat-section,
  .preview-section {
    flex: none;
    height: 50vh;
  }
}
</style>


