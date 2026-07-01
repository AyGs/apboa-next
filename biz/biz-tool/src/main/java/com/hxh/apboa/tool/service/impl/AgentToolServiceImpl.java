package com.hxh.apboa.tool.service.impl;

import com.hxh.apboa.common.entity.AgentTool;
import com.hxh.apboa.common.util.AgentBindingHelper;
import com.hxh.apboa.tool.mapper.AgentToolMapper;
import com.hxh.apboa.tool.service.AgentToolService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 智能体工具关联Service实现
 *
 * @author huxuehao
 */
@Service
public class AgentToolServiceImpl extends ServiceImpl<AgentToolMapper, AgentTool> implements AgentToolService {

    @Override
    public List<Long> getAgentIds(List<Long> tools) {
        return AgentBindingHelper.getAgentIds(this, AgentTool::getToolId, AgentTool::getAgentDefinitionId, tools);
    }

    @Override
    public List<Long> getToolIds(Long agentDefinitionId) {
        return AgentBindingHelper.getResourceIds(this, AgentTool::getAgentDefinitionId, AgentTool::getToolId, agentDefinitionId);
    }

    @Override
    public Boolean insertAgentTool(Long agentDefinitionId, List<Long> toolIds) {
        return AgentBindingHelper.insertBindings(this, agentDefinitionId, toolIds,
                (agentId, toolId) -> new AgentTool(null, null, agentId, toolId));
    }

    @Override
    public Boolean deleteAgentTool(List<Long> agentIds) {
        return AgentBindingHelper.deleteByAgentIds(this, AgentTool::getAgentDefinitionId, agentIds);
    }

    @Override
    public Boolean saveAgentTool(Long agentDefinitionId, List<Long> toolIds) {
        return AgentBindingHelper.replaceBindings(this, AgentTool::getAgentDefinitionId, agentDefinitionId, toolIds,
                (agentId, toolId) -> new AgentTool(null, null, agentId, toolId));
    }
}
