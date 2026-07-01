import { createCrudApi } from './crud'
import type { KnowledgeBaseConfigDTO, KnowledgeBaseConfigVO } from '@/types'
import type { KnowledgeBaseConfig } from '@/types'

const { page, detail, save, update, remove, usedWithAgent } =
  createCrudApi<KnowledgeBaseConfigVO, KnowledgeBaseConfig, KnowledgeBaseConfigDTO>(
    '/api/knowledge/config'
  )

export { page, detail, save, update, remove, usedWithAgent }
