package com.aman.taskmanager.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.aman.taskmanager.entity.Team;

@Repository
public interface TeamRepository extends JpaRepository<Team, Long> {
}