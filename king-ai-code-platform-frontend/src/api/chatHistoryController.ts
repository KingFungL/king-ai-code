// @ts-ignore
/* eslint-disable */
import request from '@/request'

export async function listByApp(
  params: { appId: number; pageSize?: number; lastCreateTime?: string },
  options?: { [key: string]: any }
) {
  const { appId, ...rest } = params
  return request<API.BaseResponseChatHistoryVOList>(`/chatHistory/app/${appId}`, {
    method: 'GET',
    params: { ...rest },
    ...(options || {}),
  })
}

export async function adminListByPage(
  body: API.ChatHistoryQueryRequest,
  options?: { [key: string]: any }
) {
  return request<API.BaseResponsePageChatHistoryVO>('/chatHistory/admin/list/page/vo', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    data: body,
    ...(options || {}),
  })
}

export async function deleteByApp(
  body: { appId: number },
  options?: { [key: string]: any }
) {
  return request<API.BaseResponseBoolean>('/chatHistory/delete/byApp', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    data: body,
    ...(options || {}),
  })
}
