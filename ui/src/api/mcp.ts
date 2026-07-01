import request from '@/utils/request'
import type { ApiResponse } from '@/types'
import { createCrudApi } from './crud'
import type { McpServerDTO, McpServerVO, McpToolDebugResultVO, McpToolVO } from '@/types'
import type { McpServer } from '@/types'

const crud = createCrudApi<McpServerVO, McpServer, McpServerDTO>('/api/mcp/server')

export const { page, detail, remove, usedWithAgent } = crud

export function save(entity: McpServer) {
  return request.post<ApiResponse<McpServerVO>>('/api/mcp/server', entity)
}

export function update(entity: McpServer) {
  return request.put<ApiResponse<McpServerVO>>('/api/mcp/server', entity)
}

export function activate(id: string) {
  return request.post<ApiResponse<McpServerVO>>(`/api/mcp/server/${id}/activate`)
}

export function syncTools(id: string) {
  return request.post<ApiResponse<McpServerVO>>(`/api/mcp/server/${id}/sync-tools`)
}

export function listTools(id: string) {
  return request.get<ApiResponse<McpToolVO[]>>(`/api/mcp/server/${id}/tools`)
}

export function updateToolsGlobalEnabled(id: string, toolIds: string[], enabled: boolean) {
  return request.put<ApiResponse<McpServerVO>>(`/api/mcp/server/${id}/tools/global-enabled`, {
    toolIds,
    enabled
  })
}

export function debugTool(toolId: string | number, input: Record<string, unknown>) {
  return request.post<ApiResponse<McpToolDebugResultVO>>('/api/mcp/server/tools/debug', {
    toolId,
    input
  })
}
