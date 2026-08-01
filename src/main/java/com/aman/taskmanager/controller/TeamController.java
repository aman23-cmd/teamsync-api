package com.aman.taskmanager.controller;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.aman.taskmanager.entity.Team;
import com.aman.taskmanager.entity.TeamMember;
import com.aman.taskmanager.service.TeamService;

import jakarta.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/teams")
public class TeamController {

    @Autowired
    private TeamService teamService;

    @PostMapping
    public ResponseEntity<?> createTeam(@RequestBody Map<String, String> body, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        String name = body.get("name");

        Team team = teamService.createTeam(name, userId);
        return new ResponseEntity<>(team, HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<?> getAllTeams() {
        List<Team> teams = teamService.getAllTeams();
        return new ResponseEntity<>(teams, HttpStatus.OK);
    }

    @PostMapping("/{teamId}/members")
    public ResponseEntity<?> addMember(@PathVariable Long teamId,
                                        @RequestBody Map<String, Long> body,
                                        HttpServletRequest request) {
        Long requestingUserId = (Long) request.getAttribute("userId");
        Long newUserId = body.get("userId");

        TeamMember member = teamService.addMember(teamId, newUserId, requestingUserId);
        return new ResponseEntity<>(member, HttpStatus.CREATED);
    }

}