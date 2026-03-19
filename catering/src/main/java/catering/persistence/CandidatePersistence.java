package catering.persistence;

import catering.businesslogic.candidate.Candidate;
import catering.businesslogic.candidate.CandidateEventReceiver;
import catering.businesslogic.candidate.CandidateSheet;

public class CandidatePersistence implements CandidateEventReceiver {

    @Override
    public void updateCandidateAdded(Candidate ca, CandidateSheet cs) {
        Candidate.create(cs.getId(), ca);
    }

    public void updateCandidateDeleted(Candidate ca) {
        Candidate.delete(ca);
    }

    public void updateCandidateChangedData(Candidate ca) {
        Candidate.saveCandidateData(ca);
    }

}
