package catering.businesslogic.candidate;

import java.util.ArrayList;

import catering.businesslogic.CatERing;
import catering.businesslogic.UseCaseLogicException;
import catering.businesslogic.menu.MenuEventReceiver;
import catering.businesslogic.staff.Staff;
import catering.businesslogic.user.User;

public class CandidateManager {
    
    private CandidateSheet currentCandidateSheet;
    private ArrayList<CandidateEventReceiver> eventReceivers;
    
    public CandidateManager() {
        this.eventReceivers = new ArrayList<>();
    }

    public Candidate insertNewCandidate(String name, String contact) throws UseCaseLogicException {
        User user = CatERing.getInstance().getUserManager().getCurrentUser();

        if(!user.isOrganizer()) {
            throw new UseCaseLogicException();
        }

        if(currentCandidateSheet == null){
            throw new UseCaseLogicException();
        }

        Candidate ca = currentCandidateSheet.addCandidate(name, contact);
        this.notifyCandidateAdded(ca);

        return ca;
    }

    public void deleteCandidate(Candidate c) throws UseCaseLogicException {
        User user = CatERing.getInstance().getUserManager().getCurrentUser();

        if(!user.isOrganizer()) {
            throw new UseCaseLogicException();
        }

        if(currentCandidateSheet == null){
            throw new UseCaseLogicException();
        }

        if(!currentCandidateSheet.isContain(c)){
            throw new UseCaseLogicException();
        }

        this.currentCandidateSheet.removeCandidate(c);
        this.notifyCandidateDeleted(c);
    }

    public void changeDataCandidate(Candidate c, String name, String contact) throws UseCaseLogicException{
        User user = CatERing.getInstance().getUserManager().getCurrentUser();

        if(!user.isOrganizer()) {
            throw new UseCaseLogicException();
        }

        if(currentCandidateSheet == null){
            throw new UseCaseLogicException();
        }

        if(!currentCandidateSheet.isContain(c)){
            throw new UseCaseLogicException();
        }

        if (name != null) {
            c.setName(name);
        }

        if (contact != null) {
            c.setContact(contact);
        }

        this.notifyCandidateChangedData(c);
    }

    public ArrayList<Candidate> getCandidatesInCurrentCandidateSheet(){
        return currentCandidateSheet.getAllCandidate();
    }

    public CandidateSheet getCurrentCandidateSheet() {
        return currentCandidateSheet;
    }

    public void setCurrentCandidateSheet(CandidateSheet currentCandidateSheet) {
        this.currentCandidateSheet = currentCandidateSheet;
    }

    public void addEventReceiver(CandidateEventReceiver cer) {
        this.eventReceivers.add(cer);
    }

    public void removeEventReceiver(CandidateEventReceiver cer) {
        this.eventReceivers.remove(cer);
    }

    private void notifyCandidateAdded(Candidate c) {
       for (CandidateEventReceiver cer : this.eventReceivers) {
            cer.updateCandidateAdded(c, currentCandidateSheet);
        }
    }

    private void notifyCandidateDeleted(Candidate c) {
       for (CandidateEventReceiver cer : this.eventReceivers) {
            cer.updateCandidateDeleted(c);
        }
    }

    private void notifyCandidateChangedData(Candidate c) {
       for (CandidateEventReceiver cer : this.eventReceivers) {
            cer.updateCandidateChangedData(c);
        }
    }
}
