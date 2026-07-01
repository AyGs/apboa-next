package com.hxh.apboa.knowledge.service.impl;

import com.hxh.apboa.common.entity.AgentKnowledgeBase;
import com.hxh.apboa.common.util.AgentBindingHelper;
import com.hxh.apboa.knowledge.mapper.AgentKnowledgeBaseMapper;
import com.hxh.apboa.knowledge.service.AgentKnowledgeBaseService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 智能体知识库关联Service实现
 *
 * @author huxuehao
 */
@Service
public class AgentKnowledgeBaseServiceImpl extends ServiceImpl<AgentKnowledgeBaseMapper, AgentKnowledgeBase> implements AgentKnowledgeBaseService {

    @Override
    public List<Long> getAgentIds(List<Long> knowledgeIds) {
        return AgentBindingHelper.getAgentIds(this, AgentKnowledgeBase::getKnowledgeBaseConfigId, AgentKnowledgeBase::getAgentDefinitionId, knowledgeIds);
    }

    @Override
    public List<Long> getKnowledgeIds(Long agentDefinitionId) {
        return AgentBindingHelper.getResourceIds(this, AgentKnowledgeBase::getAgentDefinitionId, AgentKnowledgeBase::getKnowledgeBaseConfigId, agentDefinitionId);
    }

    @Override
    public Boolean insertAgentKnowledge(Long agentDefinitionId, List<Long> knowledgeIds) {
        return AgentBindingHelper.insertBindings(this, agentDefinitionId, knowledgeIds,
                (agentId, knowledgeId) -> new AgentKnowledgeBase(null, null, agentId, knowledgeId));
    }

    @Override
    public Boolean deleteAgentKnowledge(List<Long> agentIds) {
        return AgentBindingHelper.deleteByAgentIds(this, AgentKnowledgeBase::getAgentDefinitionId, agentIds);
    }

    @Override
    public Boolean saveAgentKnowledge(Long agentDefinitionId, List<Long> knowledgeIds) {
        return AgentBindingHelper.replaceBindings(this, AgentKnowledgeBase::getAgentDefinitionId, agentDefinitionId, knowledgeIds,
                (agentId, knowledgeId) -> new AgentKnowledgeBase(null, null, agentId, knowledgeId));
    }
}
