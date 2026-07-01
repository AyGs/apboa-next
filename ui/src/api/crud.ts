/**
 * CRUD API 工厂函数
 *
 * 消除 tool / hook / knowledge / prompt / sensitive / skill 等 API 模块中
 * 重复的 page / detail / save / update / remove / usedWithAgent / listCategories 样板代码。
 *
 * @author huxuehao
 */

import request from '@/utils/request'
import type { ApiResponse, PageResult } from '@/types'

export interface CrudApi<VO, Entity, DTO = Record<string, unknown>> {
  page: (query: DTO) => Promise<import('axios').AxiosResponse<ApiResponse<PageResult<VO>>>>
  detail: (id: string) => Promise<import('axios').AxiosResponse<ApiResponse<VO>>>
  save: (entity: Entity) => Promise<import('axios').AxiosResponse<ApiResponse<boolean>>>
  update: (entity: Entity) => Promise<import('axios').AxiosResponse<ApiResponse<boolean>>>
  remove: (ids: string[]) => Promise<import('axios').AxiosResponse<ApiResponse<boolean>>>
  usedWithAgent: (ids: string[]) => Promise<import('axios').AxiosResponse<ApiResponse<unknown[]>>>
}

export interface CrudApiWithCategories<VO, Entity, DTO = Record<string, unknown>>
  extends CrudApi<VO, Entity, DTO> {
  listCategories: () => Promise<import('axios').AxiosResponse<ApiResponse<string[]>>>
}

/**
 * 创建标准 CRUD API
 *
 * @param basePath API 基础路径，如 '/api/tool'
 */
export function createCrudApi<VO, Entity, DTO = Record<string, unknown>>(
  basePath: string
): CrudApi<VO, Entity, DTO> {
  return {
    page(query: DTO) {
      return request.get<ApiResponse<PageResult<VO>>>(`${basePath}/page`, { params: query })
    },
    detail(id: string) {
      return request.get<ApiResponse<VO>>(`${basePath}/${id}`)
    },
    save(entity: Entity) {
      return request.post<ApiResponse<boolean>>(basePath, entity)
    },
    update(entity: Entity) {
      return request.put<ApiResponse<boolean>>(basePath, entity)
    },
    remove(ids: string[]) {
      return request.delete<ApiResponse<boolean>>(basePath, { data: ids })
    },
    usedWithAgent(ids: string[]) {
      return request.post<ApiResponse<unknown[]>>(`${basePath}/used-with-agent`, ids)
    }
  }
}

/**
 * 创建带分类查询的 CRUD API
 *
 * @param basePath API 基础路径，如 '/api/tool'
 */
export function createCrudApiWithCategories<VO, Entity, DTO = Record<string, unknown>>(
  basePath: string
): CrudApiWithCategories<VO, Entity, DTO> {
  return {
    ...createCrudApi<VO, Entity, DTO>(basePath),
    listCategories() {
      return request.get<ApiResponse<string[]>>(`${basePath}/get/categories`)
    }
  }
}
