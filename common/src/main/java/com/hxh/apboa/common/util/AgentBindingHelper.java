package com.hxh.apboa.common.util;

import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;
import java.util.function.BiFunction;

/**
 * Agent关联关系通用操作工具类
 *
 * <p>消除各 AgentXxxServiceImpl（AgentTool / AgentHook / AgentKnowledgeBase /
 * AgentSkillPackage / AgentSubAgent / AgentMcpTool / AgentStudio）中
 * 重复的 getAgentIds / getResourceIds / insert / delete / replace 逻辑。</p>
 *
 * @author huxuehao
 */
public final class AgentBindingHelper {

    private AgentBindingHelper() {
    }

    /**
     * 根据资源ID列表查询关联的AgentDefinitionId（去重）
     *
     * @param service          关联表的 IService
     * @param resourceIdGetter 资源ID字段的 getter（如 AgentTool::getToolId）
     * @param agentIdGetter    agentDefinitionId 字段的 getter
     * @param resourceIds      资源ID列表
     * @return 去重后的 agentDefinitionId 列表
     */
    public static <T> List<Long> getAgentIds(
            IService<T> service,
            SFunction<T, Long> resourceIdGetter,
            SFunction<T, Long> agentIdGetter,
            List<Long> resourceIds) {
        if (resourceIds == null || resourceIds.isEmpty()) {
            return List.of();
        }
        return service.lambdaQuery()
                .in(resourceIdGetter, resourceIds)
                .list()
                .stream()
                .map(agentIdGetter)
                .distinct()
                .toList();
    }

    /**
     * 根据AgentDefinitionId查询关联的资源ID列表
     *
     * @param service          关联表的 IService
     * @param agentIdGetter    agentDefinitionId 字段的 getter
     * @param resourceIdGetter 资源ID字段的 getter
     * @param agentDefinitionId 智能体定义ID
     * @return 资源ID列表
     */
    public static <T> List<Long> getResourceIds(
            IService<T> service,
            SFunction<T, Long> agentIdGetter,
            SFunction<T, Long> resourceIdGetter,
            Long agentDefinitionId) {
        return service.lambdaQuery()
                .eq(agentIdGetter, agentDefinitionId)
                .list()
                .stream()
                .map(resourceIdGetter)
                .toList();
    }

    /**
     * 按 agentDefinitionId 列表批量删除关联记录
     *
     * @param service       关联表的 IService
     * @param agentIdGetter agentDefinitionId 字段的 getter
     * @param agentIds      智能体ID列表
     * @return 是否成功
     */
    public static <T> boolean deleteByAgentIds(
            IService<T> service,
            SFunction<T, Long> agentIdGetter,
            List<Long> agentIds) {
        if (agentIds == null || agentIds.isEmpty()) {
            return true;
        }
        return service.lambdaUpdate()
                .in(agentIdGetter, agentIds)
                .remove();
    }

    /**
     * 批量插入关联记录
     *
     * @param service           关联表的 IService
     * @param agentDefinitionId 智能体定义ID
     * @param resourceIds       资源ID列表
     * @param entityFactory     创建关联实体的工厂，接收 (agentDefinitionId, resourceId) 返回实体
     * @return 是否成功
     */
    public static <T> boolean insertBindings(
            IService<T> service,
            Long agentDefinitionId,
            List<Long> resourceIds,
            BiFunction<Long, Long, T> entityFactory) {
        if (resourceIds == null || resourceIds.isEmpty()) {
            return true;
        }
        resourceIds.forEach(resourceId ->
                service.save(entityFactory.apply(agentDefinitionId, resourceId)));
        return true;
    }

    /**
     * 替换关联记录（先删除指定Agent的全部关联，再批量插入新关联）
     *
     * @param service           关联表的 IService
     * @param agentIdGetter     agentDefinitionId 字段的 getter
     * @param agentDefinitionId 智能体定义ID
     * @param resourceIds       资源ID列表
     * @param entityFactory     创建关联实体的工厂
     * @return 是否成功
     */
    public static <T> boolean replaceBindings(
            IService<T> service,
            SFunction<T, Long> agentIdGetter,
            Long agentDefinitionId,
            List<Long> resourceIds,
            BiFunction<Long, Long, T> entityFactory) {
        deleteByAgentIds(service, agentIdGetter, List.of(agentDefinitionId));
        insertBindings(service, agentDefinitionId, resourceIds, entityFactory);
        return true;
    }
}
