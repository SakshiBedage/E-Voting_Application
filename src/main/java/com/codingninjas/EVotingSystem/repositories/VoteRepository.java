package com.codingninjas.EVotingSystem.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.codingninjas.EVotingSystem.entities.Election;
import com.codingninjas.EVotingSystem.entities.Vote;

public interface VoteRepository extends JpaRepository<Vote, Long> {
	// For uniqueness check
	List<Vote> findByUserIdAndElectionId(Long userId, Long electionId);
	
	// For counting votes by election
	long countByElection(Election election);
}