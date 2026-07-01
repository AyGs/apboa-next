package com.hxh.apboa.prompt.service.impl;

import com.hxh.apboa.common.cluster.core.MessagePublisher;
import com.hxh.apboa.common.entity.AgentDefinition;
import com.hxh.apboa.common.entity.SystemPromptTemplate;
import com.hxh.apboa.common.util.AgentLookupHelper;
import com.hxh.apboa.prompt.mapper.SystemPromptTemplateMapper;
import com.hxh.apboa.prompt.service.SystemPromptTemplateService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 系统提示词模板Service实现
 *
 * @author huxuehao
 */
@Service
@RequiredArgsConstructor
public class SystemPromptTemplateServiceImpl extends ServiceImpl<SystemPromptTemplateMapper, SystemPromptTemplate> implements SystemPromptTemplateService {
    private static final String AGENT_FK_COLUMN = "system_prompt_template_id";

    private final JdbcTemplate jdbcTemplate;
    private final MessagePublisher messagePublisher;

    @Override
    public List<Object> usedWithAgent(List<Long> ids) {
        return AgentLookupHelper.usedWithAgent(jdbcTemplate, AGENT_FK_COLUMN, ids);
    }

    @Override
    public List<String> listCategories() {
        return AgentLookupHelper.listCategories(this, SystemPromptTemplate::getCategory);
    }

    @Override
    public boolean deleteByIds(List<Long> ids) {
        List<Long> agentIds = AgentLookupHelper.getAgentDefinitions(jdbcTemplate, AGENT_FK_COLUMN, ids)
                .stream().map(AgentDefinition::getId).toList();
        boolean result = removeByIds(ids);
        AgentLookupHelper.publishAgentReregister(messagePublisher, agentIds);
        return result;
    }

    @Override
    public boolean doUpdate(SystemPromptTemplate entity) {
        boolean result = updateById(entity);
        List<Long> agentIds = AgentLookupHelper.getAgentDefinitions(jdbcTemplate, AGENT_FK_COLUMN, List.of(entity.getId()))
                .stream().map(AgentDefinition::getId).toList();
        AgentLookupHelper.publishAgentReregister(messagePublisher, agentIds);
        return result;
    }
}
