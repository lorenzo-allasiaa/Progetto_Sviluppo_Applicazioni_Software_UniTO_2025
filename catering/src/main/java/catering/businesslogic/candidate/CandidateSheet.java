package catering.businesslogic.candidate;

import java.util.ArrayList;

public class CandidateSheet {
    
    private int id;
    private ArrayList<Candidate> candidates;

    public CandidateSheet() {
        this.candidates = new ArrayList<>();
    }

    public Candidate addCandidate(String name,String contact) {
        Candidate candidate = new Candidate(name, contact);
        candidates.add(candidate);
        return candidate;
    }

    public void addCandidate(Candidate candidate) {
        candidates.add(candidate);
    }

    public void removeCandidate(Candidate candidate) {
        candidates.remove(candidate);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }   

    public boolean isContain(Candidate c) {
        return candidates.contains(c);
    }

    public ArrayList<Candidate> getAllCandidate() {
        return new ArrayList<>(candidates);
    }
}
