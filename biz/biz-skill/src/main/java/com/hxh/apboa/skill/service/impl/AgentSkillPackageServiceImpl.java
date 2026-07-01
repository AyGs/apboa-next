package com.hxh.apboa.skill.service.impl;

import com.hxh.apboa.common.entity.AgentSkillPackage;
import com.hxh.apboa.common.util.AgentBindingHelper;
import com.hxh.apboa.skill.mapper.AgentSkillPackageMapper;
import com.hxh.apboa.skill.service.AgentSkillPackageService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 智能体技能包关联Service实现
 *
 * @author huxuehao
 */
@Service
public class AgentSkillPackageServiceImpl extends ServiceImpl<AgentSkillPackageMapper, AgentSkillPackage> implements AgentSkillPackageService {

    @Override
    public List<Long> getAgentIds(List<Long> skillIds) {
        return AgentBindingHelper.getAgentIds(this, AgentSkillPackage::getSkillPackageId, AgentSkillPackage::getAgentDefinitionId, skillIds);
    }

    @Override
    public List<Long> getSkillPackageIds(Long agentDefinitionId) {
        return AgentBindingHelper.getResourceIds(this, AgentSkillPackage::getAgentDefinitionId, AgentSkillPackage::getSkillPackageId, agentDefinitionId);
    }

    @Override
    public Boolean insertAgentSkillPackage(Long agentDefinitionId, List<Long> skillPackageIds) {
        return AgentBindingHelper.insertBindings(this, agentDefinitionId, skillPackageIds,
                (agentId, skillPackageId) -> new AgentSkillPackage(null, null, agentId, skillPackageId));
    }

    @Override
    public Boolean deleteAgentSkillPackage(List<Long> agentIds) {
        return AgentBindingHelper.deleteByAgentIds(this, AgentSkillPackage::getAgentDefinitionId, agentIds);
    }

    @Override
    public Boolean saveAgentSkillPackage(Long agentDefinitionId, List<Long> skillPackageIds) {
        return AgentBindingHelper.replaceBindings(this, AgentSkillPackage::getAgentDefinitionId, agentDefinitionId, skillPackageIds,
                (agentId, skillPackageId) -> new AgentSkillPackage(null, null, agentId, skillPackageId));
    }
}
