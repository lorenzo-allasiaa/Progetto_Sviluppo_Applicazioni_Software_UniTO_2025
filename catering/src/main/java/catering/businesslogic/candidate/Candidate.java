package catering.businesslogic.candidate;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.Date;

import catering.businesslogic.staff.ExpirationDate;
import catering.persistence.PersistenceManager;
import catering.persistence.ResultHandler;

public class Candidate {
    
    private int id;
    private String name;
    private String contact;

    public Candidate() {
        // Default constructor
    }

    public Candidate(String name, String contact) {
        this.name = name;
        this.contact = contact;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }   

    public void setName(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public String getContact() {
        return contact;
    }   

    public void setContact(String contact) {
        this.contact = contact;
    }

    public static void create(int candidateSheetId, Candidate candidate){
        String caInsert = "INSERT INTO Candidates (name, contact, id_candidate_sheet) VALUES (?, ?, ?)";
        PersistenceManager.executeUpdate(caInsert, candidate.name, candidate.contact, candidateSheetId);
        candidate.id = PersistenceManager.getLastId();
    }

    public static void delete(Candidate candidate) {
        PersistenceManager.executeUpdate("DELETE FROM Candidates WHERE id = ?", candidate.id);
    }

    public static void saveCandidateData(Candidate candidate) {
        String caUpdate = "UPDATE Candidates SET name = ?, contact = ? WHERE id = ?";
        PersistenceManager.executeUpdate(caUpdate, candidate.name, candidate.contact, candidate.id);
    }

    public static Candidate loadById(int id){
        String query = "SELECT * FROM Candidates WHERE id = ?";
        return loadCandidateByQuery(query, id);
    }

    private static Candidate loadCandidateByQuery(String query, Object param){
        final Candidate[] candidateHolder = new Candidate[1];
        final boolean[] candidateFound = new boolean[1];

        PersistenceManager.executeQuery(query, new ResultHandler() {
            @Override
            public void handle(ResultSet rs) throws SQLException {
                candidateFound[0] = true;

                Candidate s = new Candidate();
                s.id = rs.getInt("id");
                s.name = rs.getString("name");
                s.contact = rs.getString("contact");
                candidateHolder[0] = s;
            }
        }, param);

        if (!candidateFound[0]) {
            return null;
        }

        Candidate candidate = candidateHolder[0];
        return candidate;
    }
}
