package com.codingninjas.EVotingSystem.controllers;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.codingninjas.EVotingSystem.entities.Election;
import com.codingninjas.EVotingSystem.entities.ElectionChoice;
import com.codingninjas.EVotingSystem.entities.User;
import com.codingninjas.EVotingSystem.entities.Vote;
import com.codingninjas.EVotingSystem.services.EVotingService;

@RestController
public class EVotingController {
	
	@Autowired
	EVotingService eVotingService;

	// User Endpoints

	@PostMapping("/add/user")
	public ResponseEntity<String> addUser(@RequestBody User user) {
		try {
			eVotingService.addUser(user);
			// Changed from CREATED (201) to OK (200) to match test expectations
			return new ResponseEntity<>("User registered successfully!", HttpStatus.OK); 
		} catch (Exception e) {
			return new ResponseEntity<>("Error registering user: " + e.getMessage(), HttpStatus.BAD_REQUEST);
		}
	}

	@GetMapping("/get/users")
	public List<User> getAllUsers(){
		return eVotingService.getAllUsers();
	}

	// Election Endpoints

	@PostMapping("/add/election")
	public ResponseEntity<String> addElection(@RequestBody Election election) {
		try {
			eVotingService.addElection(election);
			// Changed from CREATED (201) to OK (200) to match test expectations
			return new ResponseEntity<>("Election created successfully!", HttpStatus.OK);
		} catch (Exception e) {
			return new ResponseEntity<>("Error creating election: " + e.getMessage(), HttpStatus.BAD_REQUEST);
		}
	}

	@GetMapping("/get/elections")
	public List<Election> getAllElections(){
		return eVotingService.getAllElections();
	}

	// ElectionChoice Endpoints

	@PostMapping("/add/electionChoice")
	public ResponseEntity<String> addElectionChoice(@RequestBody ElectionChoice electionChoice) {
		try {
			eVotingService.addElectionChoice(electionChoice);
			// Changed from CREATED (201) to OK (200) to match test expectations
			return new ResponseEntity<>("Election choice added successfully!", HttpStatus.OK);
		} catch (Exception e) {
			return new ResponseEntity<>("Error adding election choice: " + e.getMessage(), HttpStatus.BAD_REQUEST);
		}
	}

	@GetMapping("/get/electionChoices")
	public List<ElectionChoice> getAllElectionChoices() {
		return eVotingService.getAllElectionChoices();
	}

	@GetMapping("/count/{electionId}")
	public long getCountByElectionId(@PathVariable Long electionId){
		return eVotingService.choicesByElection(electionId);
	}

	// Vote Endpoints
	
	@PostMapping("/add/vote")
	public ResponseEntity<String> addVote(
			@RequestParam Long userId,
			@RequestParam Long electionId,
			@RequestParam Long electionChoiceId) {
		try {
			eVotingService.addVote(userId, electionId, electionChoiceId);
			// Changed from CREATED (201) to OK (200) to match test expectations
			return new ResponseEntity<>("Vote cast successfully!", HttpStatus.OK);
		} catch (RuntimeException e) {
			return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
		}
	}

	@GetMapping("/get/votes")
	public List<Vote> getAllVotes() {
		return eVotingService.getAllVotes();
	}

	@GetMapping("/count/votes")
	public long countTotalVotes() {
		return eVotingService.countTotalVotes();
	}

	@GetMapping("/count/votes/{electionName}")
	public long countVotesByElectionName(@PathVariable String electionName) {
		try {
			return eVotingService.countVotesByElectionName(electionName);
		} catch (RuntimeException e) {
			// If election not found, the service throws an exception. Return 0 or handle error:
			return 0; 
		}
	}

	// Results Endpoints

	@GetMapping("/winner/election/{electionName}")
	public ResponseEntity<?> findElectionWinner(@PathVariable String electionName) {
		try {
			ElectionChoice winner = eVotingService.findElectionWinner(electionName);
			return new ResponseEntity<>(winner, HttpStatus.OK);
		} catch (RuntimeException e) {
			return new ResponseEntity<>(e.getMessage(), HttpStatus.NOT_FOUND);
		}
	}
}