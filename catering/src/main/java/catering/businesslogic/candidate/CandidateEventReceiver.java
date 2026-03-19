package catering.businesslogic.candidate;

public interface CandidateEventReceiver {
    
    public void updateCandidateAdded(Candidate ca, CandidateSheet cs);
    
    public void updateCandidateDeleted(Candidate ca);

    public void updateCandidateChangedData(Candidate ca);
}
