package com.hxh.apboa.hook.service.impl;

import com.hxh.apboa.common.entity.AgentHook;
import com.hxh.apboa.common.util.AgentBindingHelper;
import com.hxh.apboa.hook.mapper.AgentHookMapper;
import com.hxh.apboa.hook.service.AgentHookService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 智能体Hook关联Service实现
 *
 * @author huxuehao
 */
@Service
public class AgentHookServiceImpl extends ServiceImpl<AgentHookMapper, AgentHook> implements AgentHookService {

    @Override
    public List<Long> getAgentIds(List<Long> hookIds) {
        return AgentBindingHelper.getAgentIds(this, AgentHook::getHookConfigId, AgentHook::getAgentDefinitionId, hookIds);
    }

    @Override
    public List<Long> getHookIds(Long agentDefinitionId) {
        return AgentBindingHelper.getResourceIds(this, AgentHook::getAgentDefinitionId, AgentHook::getHookConfigId, agentDefinitionId);
    }

    @Override
    public Boolean insertAgentHook(Long agentDefinitionId, List<Long> hookIds) {
        return AgentBindingHelper.insertBindings(this, agentDefinitionId, hookIds,
                (agentId, hookId) -> new AgentHook(null, null, agentId, hookId));
    }

    @Override
    public Boolean deleteAgentHook(List<Long> agentIds) {
        return AgentBindingHelper.deleteByAgentIds(this, AgentHook::getAgentDefinitionId, agentIds);
    }

    @Override
    public Boolean saveAgentHook(Long agentDefinitionId, List<Long> hookIds) {
        return AgentBindingHelper.replaceBindings(this, AgentHook::getAgentDefinitionId, agentDefinitionId, hookIds,
                (agentId, hookId) -> new AgentHook(null, null, agentId, hookId));
    }
}
