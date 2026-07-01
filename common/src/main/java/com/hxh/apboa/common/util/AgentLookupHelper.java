package com.hxh.apboa.common.util;

import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.baomidou.mybatisplus.extension.service.IService;
import com.hxh.apboa.common.cluster.core.MessagePublisher;
import com.hxh.apboa.common.consts.RedisChannelTopic;
import com.hxh.apboa.common.consts.TableConst;
import com.hxh.apboa.common.entity.AgentDefinition;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.jdbc.core.JdbcTemplate;

/**
 * Agent查询与通知通用工具类
 *
 * <p>消除各 ConfigServiceImpl（SensitiveWordConfigServiceImpl /
 * SystemPromptTemplateServiceImpl 等）中重复的
 * getAgentDefinitions / usedWithAgent / publishAgentReregister / listCategories 逻辑。</p>
 *
 * @author huxuehao
 */
public final class AgentLookupHelper {

    private AgentLookupHelper() {
    }

    /**
     * 通过关联列名查询引用了指定资源的 AgentDefinition 列表
     *
     * @param jdbcTemplate JDBC 模板
     * @param columnName   agent_definition 表中的外键列名（如 sensitive_word_config_id）
     * @param resourceIds  资源ID列表
     * @return AgentDefinition 列表（仅填充 id / name / description）
     */
    public static List<AgentDefinition> getAgentDefinitions(
            JdbcTemplate jdbcTemplate,
            String columnName,
            List<Long> resourceIds) {
        if (resourceIds == null || resourceIds.isEmpty()) {
            return new ArrayList<>();
        }

        String subSql = resourceIds.stream().map(String::valueOf).collect(Collectors.joining(","));
        String sql = String.format("SELECT * FROM %s WHERE %s IN (%s)", TableConst.AGENT, columnName, subSql);

        if (TenantUtils.getCurrentTenantId() != null) {
            sql += " AND tenant_id = " + TenantUtils.getCurrentTenantId();
        }

        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            AgentDefinition agent = new AgentDefinition();
            agent.setId(rs.getLong("id"));
            agent.setName(rs.getString("name"));
            agent.setDescription(rs.getString("description"));
            return agent;
        });
    }

    /**
     * 查询引用了指定资源的智能体名称列表
     *
     * @param jdbcTemplate JDBC 模板
     * @param columnName   agent_definition 表中的外键列名
     * @param resourceIds  资源ID列表
     * @return 智能体名称列表
     */
    public static List<Object> usedWithAgent(
            JdbcTemplate jdbcTemplate,
            String columnName,
            List<Long> resourceIds) {
        List<Object> names = new ArrayList<>();
        getAgentDefinitions(jdbcTemplate, columnName, resourceIds).forEach(
                agent -> names.add(agent.getName()));
        return names;
    }

    /**
     * 发布Agent重新注册通知
     *
     * @param messagePublisher 消息发布者
     * @param agentIds         需要重新注册的智能体ID列表
     */
    public static void publishAgentReregister(
            MessagePublisher messagePublisher,
            List<Long> agentIds) {
        if (agentIds == null) {
            return;
        }
        agentIds.forEach(agentId ->
                messagePublisher.publishAfterCommit(
                        RedisChannelTopic.AGENT_REREGISTER_CHANNEL, String.valueOf(agentId)));
    }

    /**
     * 查询去重的分类列表
     *
     * @param service        业务 IService
     * @param categoryGetter 分类字段的 getter
     * @return 非空分类列表
     */
    public static <T> List<String> listCategories(
            IService<T> service,
            SFunction<T, String> categoryGetter) {
        return service.lambdaQuery()
                .select(categoryGetter)
                .isNotNull(categoryGetter)
                .groupBy(categoryGetter)
                .list()
                .stream()
                .map(categoryGetter)
                .filter(category -> category != null && !category.isEmpty())
                .collect(Collectors.toList());
    }
}
