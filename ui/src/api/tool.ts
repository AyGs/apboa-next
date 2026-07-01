import { createCrudApiWithCategories } from './crud'
import type { ToolDTO, ToolVO } from '@/types'
import type { ToolConfig } from '@/types'

const { page, detail, save, update, remove, usedWithAgent, listCategories } =
  createCrudApiWithCategories<ToolVO, ToolConfig, ToolDTO>('/api/tool')

export { page, detail, save, update, remove, usedWithAgent, listCategories }
