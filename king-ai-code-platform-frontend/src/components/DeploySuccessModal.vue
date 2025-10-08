<template>
  <a-modal :open="open" title="部署成功" @cancel="onClose" @ok="onClose">
    <a-result status="success" title="应用已成功部署！">
      <template #extra>
        <a-space>
          <a-button type="primary" :href="deployUrl" target="_blank">访问部署链接</a-button>
          <a-button @click="copyUrl">复制链接</a-button>
        </a-space>
      </template>
      <template #subTitle>
        <a-typography-text type="secondary">{{ deployUrl }}</a-typography-text>
      </template>
    </a-result>
  </a-modal>
</template>

<script setup lang="ts">
import { defineProps, defineEmits } from 'vue'
import { message } from 'ant-design-vue'

const props = defineProps<{ open: boolean; deployUrl: string }>()
const emits = defineEmits<{ (e: 'close'): void }>()

const onClose = () => emits('close')

const copyUrl = async () => {
  try {
    await navigator.clipboard.writeText(props.deployUrl)
    message.success('已复制部署链接')
  } catch (e) {
    message.error('复制失败')
  }
}
</script>

<style scoped>
</style>


