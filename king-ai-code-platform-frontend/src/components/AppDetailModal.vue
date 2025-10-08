<template>
  <a-modal :open="open" title="应用详情" @cancel="onClose" @ok="onClose" width="640px">
    <a-descriptions bordered :column="1" size="small">
      <a-descriptions-item label="应用名称">{{ app?.appName }}</a-descriptions-item>
      <a-descriptions-item label="代码生成类型">{{ app?.codeGenType }}</a-descriptions-item>
      <a-descriptions-item label="部署标识">{{ app?.deployKey || '-' }}</a-descriptions-item>
      <a-descriptions-item label="优先级">{{ app?.priority ?? '-' }}</a-descriptions-item>
      <a-descriptions-item label="创建人">{{ app?.user?.userName || '-' }}</a-descriptions-item>
      <a-descriptions-item label="创建时间">{{ app?.createTime || '-' }}</a-descriptions-item>
      <a-descriptions-item label="更新时间">{{ app?.updateTime || '-' }}</a-descriptions-item>
      <a-descriptions-item label="初始化提示词">
        <a-typography-paragraph :ellipsis="{ rows: 4 }">{{ app?.initPrompt }}</a-typography-paragraph>
      </a-descriptions-item>
    </a-descriptions>
  </a-modal>
  
</template>

<script setup lang="ts">
import { defineProps, defineEmits } from 'vue'

const props = defineProps<{ open: boolean; app?: API.AppVO | null }>()
const emits = defineEmits<{ (e: 'close'): void }>()

const onClose = () => emits('close')
</script>

<style scoped>
</style>


