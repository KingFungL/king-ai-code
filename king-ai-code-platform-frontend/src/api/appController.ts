// @ts-ignore
/* eslint-disable */
import request from '@/request'

export async function getAppVoById(params: { id: number }, options?: { [key: string]: any }) {
  return request<API.BaseResponseAppVO>('/app/get/vo', {
    method: 'GET',
    params,
    ...(options || {}),
  })
}

export async function deployApp(body: { appId: number }, options?: { [key: string]: any }) {
  return request<API.BaseResponseString>('/app/deploy', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    data: body,
    ...(options || {}),
  })
}

export async function updateApp(body: API.AppUpdateRequest, options?: { [key: string]: any }) {
  return request<API.BaseResponseBoolean>('/app/update', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    data: body,
    ...(options || {}),
  })
}

export async function updateAppByAdmin(body: API.AppAdminUpdateRequest, options?: { [key: string]: any }) {
  return request<API.BaseResponseBoolean>('/app/admin/update', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    data: body,
    ...(options || {}),
  })
}

export function sseChatGenCode(params: { appId: number; message: string }) {
  const url = new URL('/app/chat/gen/code', (window as any).API_BASE_URL || '')
  url.searchParams.set('appId', String(params.appId))
  url.searchParams.set('message', params.message)
  // 使用绝对路径：request.ts 的 baseURL 仅用于 axios，不影响 EventSource
  const finalUrl = `${import.meta.env.VITE_API_BASE_URL || 'http://localhost:8123/api'}${url.pathname}?${url.searchParams.toString()}`
  return new EventSource(finalUrl, { withCredentials: true })
}


