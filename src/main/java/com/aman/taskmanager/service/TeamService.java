package com.aman.taskmanager.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.aman.taskmanager.entity.Team;
import com.aman.taskmanager.entity.TeamMember;
import com.aman.taskmanager.exception.BadRequestException;
import com.aman.taskmanager.exception.UnauthorizedException;
import com.aman.taskmanager.repository.TeamMemberRepository;
import com.aman.taskmanager.repository.TeamRepository;

@Service
public class TeamService {

    @Autowired
    private TeamRepository teamRepository;

    @Autowired
    private TeamMemberRepository teamMemberRepository;

    public Team createTeam(String name, Long creatorUserId) {
        Team team = new Team();
        team.setName(name);
        team.setCreatedBy(creatorUserId);

        Team savedTeam = teamRepository.save(team);

        TeamMember member = new TeamMember();
        member.setTeamId(savedTeam.getId());
        member.setUserId(creatorUserId);
        member.setRole(TeamMember.Role.ADMIN);

        teamMemberRepository.save(member);

        return savedTeam;
    }

    public List<Team> getAllTeams() {
        return teamRepository.findAll();
    }

    public TeamMember addMember(Long teamId, Long newUserId, Long requestingUserId) {
        TeamMember requester = teamMemberRepository.findByTeamIdAndUserId(teamId, requestingUserId)
                .orElseThrow(() -> new UnauthorizedException("You are not a member of this team"));

        if (requester.getRole() != TeamMember.Role.ADMIN) {
            throw new UnauthorizedException("Only admins can add members");
        }

        if (teamMemberRepository.findByTeamIdAndUserId(teamId, newUserId).isPresent()) {
            throw new BadRequestException("User is already a member of this team");
        }

        TeamMember newMember = new TeamMember();
        newMember.setTeamId(teamId);
        newMember.setUserId(newUserId);
        newMember.setRole(TeamMember.Role.MEMBER);

        return teamMemberRepository.save(newMember);
    }

}