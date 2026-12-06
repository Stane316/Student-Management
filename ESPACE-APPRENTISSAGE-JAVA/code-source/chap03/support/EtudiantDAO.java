import java.util.List;

public interface EtudiantDAO {  // Contrat de la classe
    List<Etudiant> trouverTous();
    Etudiant trouverParId(int id);
    List<Etudiant> rechercherParNom(String motif);
    void ajouter(Etudiant e);
    void modifier(Etudiant e);
    void supprimer(int id);
}
