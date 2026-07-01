import { createCrudApiWithCategories } from './crud'
import type { SystemPromptTemplateDTO, SystemPromptTemplateVO } from '@/types'
import type { SystemPromptTemplate } from '@/types'

const { page, detail, save, update, remove, usedWithAgent, listCategories } =
  createCrudApiWithCategories<SystemPromptTemplateVO, SystemPromptTemplate, SystemPromptTemplateDTO>(
    '/api/prompt/template'
  )

export { page, detail, save, update, remove, usedWithAgent, listCategories }
