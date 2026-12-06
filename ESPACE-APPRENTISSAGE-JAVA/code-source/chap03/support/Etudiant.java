// Reproduction EXACTE du code du support (PDF p. 87-88), complétée des accesseurs
// que le support utilise dans EtudiantDAOJdbc (setId, getMatricule, etc.).
public class Etudiant {
    private int id;
    private String matricule;
    private String nom;
    private String prenom;
    private String email;
    private double moyenne;
    private int filiereId;

    public Etudiant() {}

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getMatricule() { return matricule; }
    public void setMatricule(String matricule) { this.matricule = matricule; }
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    public String getPrenom() { return prenom; }
    public void setPrenom(String prenom) { this.prenom = prenom; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public double getMoyenne() { return moyenne; }
    public void setMoyenne(double moyenne) { this.moyenne = moyenne; }
    public int getFiliereId() { return filiereId; }
    public void setFiliereId(int filiereId) { this.filiereId = filiereId; }
}
