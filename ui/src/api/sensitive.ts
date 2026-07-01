import { createCrudApiWithCategories } from './crud'
import type { SensitiveWordConfigDTO, SensitiveWordConfigVO } from '@/types'
import type { SensitiveWordConfig } from '@/types'

const { page, detail, save, update, remove, usedWithAgent, listCategories } =
  createCrudApiWithCategories<SensitiveWordConfigVO, SensitiveWordConfig, SensitiveWordConfigDTO>(
    '/api/sensitive/config'
  )

export { page, detail, save, update, remove, usedWithAgent, listCategories }
