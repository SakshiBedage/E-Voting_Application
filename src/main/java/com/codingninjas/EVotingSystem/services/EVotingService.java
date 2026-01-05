package com.codingninjas.EVotingSystem.services;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.codingninjas.EVotingSystem.entities.Election;
import com.codingninjas.EVotingSystem.entities.ElectionChoice;
import com.codingninjas.EVotingSystem.entities.User;
import com.codingninjas.EVotingSystem.entities.Vote;
import com.codingninjas.EVotingSystem.repositories.ElectionChoiceRepository;
import com.codingninjas.EVotingSystem.repositories.ElectionRepository;
import com.codingninjas.EVotingSystem.repositories.UserRepository;
import com.codingninjas.EVotingSystem.repositories.VoteRepository;
import java.util.Optional;
@Service
public class EVotingService {

    @Autowired
    VoteRepository voteRepository;

    @Autowired
    UserRepository userRepository;

    @Autowired
    ElectionRepository electionRepository;

    @Autowired
    ElectionChoiceRepository electionChoiceRepository;

    public List<Vote> getAllVotes() {
    	return voteRepository.findAll();
    }

    public void addUser(User user) {
    	userRepository.save(user);
    }

    public List<User> getAllUsers() {
    	return userRepository.findAll();
    }

    public void addVote(Long userId, Long electionId, Long electionChoiceId) {
    	if (AlreadyGivenVote(userId, electionId)) {
			throw new RuntimeException("You have already given your vote");
		}
		
		// 2. Fetch required entities
		Optional<User> userOpt = userRepository.findById(userId);
		Optional<Election> electionOpt = electionRepository.findById(electionId);
		Optional<ElectionChoice> choiceOpt = electionChoiceRepository.findById(electionChoiceId);
		
		if (userOpt.isEmpty() || electionOpt.isEmpty() || choiceOpt.isEmpty()) {
			throw new RuntimeException("User, Election, or ElectionChoice not found.");
		}
		
		User user = userOpt.get();
		Election election = electionOpt.get();
		ElectionChoice choice = choiceOpt.get();
		
		// Optional but good check: ensure the choice belongs to the election
		// FIX: Use == for primitive long comparison
		if (choice.getElection().getId() != electionId.longValue()) { 
			throw new RuntimeException("Election Choice does not belong to the specified Election.");
		}
		
		// 3. Create and save the vote
		Vote vote = new Vote();
		vote.setUser(user);
		vote.setElection(election);
		vote.setElectionChoice(choice);
		
		voteRepository.save(vote);
    }

    public void addElection(Election election) {
    	electionRepository.save(election);
    }

    public boolean AlreadyGivenVote(Long userId, Long electionId) {
    	return !voteRepository.findByUserIdAndElectionId(userId, electionId).isEmpty();
    }

    public List<Election> getAllElections() {
    	return electionRepository.findAll();
    }

    public void addElectionChoice(ElectionChoice electionChoice) {
    	long electionId = electionChoice.getElection().getId();
		Optional<Election> electionOpt = electionRepository.findById(electionId);
		if (electionOpt.isEmpty()) {
			throw new RuntimeException("Election not found for the given choice.");
		}
		electionChoice.setElection(electionOpt.get());
		electionChoiceRepository.save(electionChoice);
    }

    public List<ElectionChoice> getAllElectionChoices() {
    	return electionChoiceRepository.findAll();
    }

    public Election findElectionByName(String electionName) {
    	return electionRepository.findByName(electionName)
    			.orElseThrow(() -> new RuntimeException("Election with name " + electionName + " not found."));
    }

    public long countTotalVotes() {
    	return voteRepository.count();
    }

    public long countVotesByElectionName(String electionName) {
    	Election election = findElectionByName(electionName); 
		return voteRepository.countByElection(election);
    }

    public long choicesByElection(Long electionId) {
    	return electionChoiceRepository.countByElectionId(electionId);
    }

	public ElectionChoice findElectionWinner(String electionName) {
		Election election = findElectionByName(electionName); 
		ElectionChoice winner = electionChoiceRepository.findElectionChoiceWithMaxVotes(election.getId());
		
		if (winner == null) {
			if (electionChoiceRepository.countByElectionId(election.getId()) > 0) {
				throw new RuntimeException("No votes cast yet for election: " + electionName);
			} else {
				throw new RuntimeException("No choices available for election: " + electionName);
			}
		}
		return winner;
	}
}
