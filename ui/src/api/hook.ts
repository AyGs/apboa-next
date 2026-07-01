import { createCrudApi } from './crud'
import type { HookConfigDTO, HookConfigVO } from '@/types'
import type { HookConfig } from '@/types'

const { page, detail, save, update, remove, usedWithAgent } =
  createCrudApi<HookConfigVO, HookConfig, HookConfigDTO>('/api/hook-config')

export { page, detail, save, update, remove, usedWithAgent }
