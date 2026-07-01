package com.hxh.apboa.studio.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hxh.apboa.common.entity.AgentStudio;
import com.hxh.apboa.common.util.AgentBindingHelper;
import com.hxh.apboa.studio.mapper.AgentStudioMapper;
import com.hxh.apboa.studio.service.AgentStudioService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 描述：AgentStudioServiceImpl
 *
 * @author huxuehao
 **/
@Service
public class AgentStudioServiceImpl extends ServiceImpl<AgentStudioMapper, AgentStudio> implements AgentStudioService {

    @Override
    public List<Long> getAgentIds(List<Long> studioId) {
        return AgentBindingHelper.getAgentIds(this, AgentStudio::getStudioId, AgentStudio::getAgentDefinitionId, studioId);
    }

    @Override
    public Long getStudioIdByAgentId(Long agentId) {
        return lambdaQuery()
                .in(AgentStudio::getAgentDefinitionId, agentId)
                .oneOpt()
                .map(AgentStudio::getStudioId).orElse(null);
    }

    @Override
    public Boolean insertAgentStudio(Long agentDefinitionId, List<Long> studioIds) {
        return AgentBindingHelper.insertBindings(this, agentDefinitionId, studioIds,
                (agentId, studioId) -> new AgentStudio(null, null, agentId, studioId));
    }

    @Override
    public Boolean deleteAgentStudio(List<Long> agentIds) {
        return AgentBindingHelper.deleteByAgentIds(this, AgentStudio::getAgentDefinitionId, agentIds);
    }

    @Override
    public Boolean saveAgentStudio(Long agentDefinitionId, List<Long> studioIds) {
        return AgentBindingHelper.replaceBindings(this, AgentStudio::getAgentDefinitionId, agentDefinitionId, studioIds,
                (agentId, studioId) -> new AgentStudio(null, null, agentId, studioId));
    }
}
