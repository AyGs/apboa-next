package com.hxh.apboa.agent.service.impl;

import com.hxh.apboa.agent.mapper.AgentSubAgentMapper;
import com.hxh.apboa.agent.service.AgentSubAgentService;
import com.hxh.apboa.common.entity.AgentSubAgent;
import com.hxh.apboa.common.util.AgentBindingHelper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 智能体子智能体关联Service实现
 *
 * @author huxuehao
 */
@Service
public class AgentSubAgentServiceImpl extends ServiceImpl<AgentSubAgentMapper, AgentSubAgent> implements AgentSubAgentService {

    @Override
    public List<Long> getSubAgentIds(Long agentDefinitionId) {
        return AgentBindingHelper.getResourceIds(this, AgentSubAgent::getParentAgentId, AgentSubAgent::getSubAgentId, agentDefinitionId);
    }

    @Override
    public Boolean insertSubAgent(Long agentDefinitionId, List<Long> subAgentIds) {
        return AgentBindingHelper.insertBindings(this, agentDefinitionId, subAgentIds,
                (parentId, subId) -> new AgentSubAgent(null, null, parentId, subId));
    }

    @Override
    public Boolean deleteSubAgent(List<Long> agentIds) {
        return AgentBindingHelper.deleteByAgentIds(this, AgentSubAgent::getParentAgentId, agentIds);
    }

    @Override
    public Boolean saveSubAgent(Long agentDefinitionId, List<Long> subAgentIds) {
        return AgentBindingHelper.replaceBindings(this, AgentSubAgent::getParentAgentId, agentDefinitionId, subAgentIds,
                (parentId, subId) -> new AgentSubAgent(null, null, parentId, subId));
    }
}
