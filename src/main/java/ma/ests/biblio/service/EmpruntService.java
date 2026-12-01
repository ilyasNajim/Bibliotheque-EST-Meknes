package ma.ests.biblio.service;

import ma.ests.biblio.dao.AdherentDAO;
import ma.ests.biblio.dao.EmpruntDAO;
import ma.ests.biblio.dao.LivreDAO;
import ma.ests.biblio.model.Adherent;
import ma.ests.biblio.model.Emprunt;
import ma.ests.biblio.model.Livre;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

public class EmpruntService {

    private EmpruntDAO empruntDAO = new EmpruntDAO();
    private LivreDAO livreDAO = new LivreDAO();
    private AdherentDAO adherentDAO = new AdherentDAO();
    private LogService logService = new LogService();

    public String emprunter(int adherentId, String isbn) {
        Adherent a = adherentDAO.findById(adherentId);
        if (a == null) return "Adhérent inexistant.";
        if (a.isBloque()) return "Adhérent bloqué.";

        if (empruntDAO.countEmpruntsEnCours(adherentId) >= 3)
            return "Quota max atteint.";

        Livre l = livreDAO.findByIsbn(isbn);
        if (l == null) return "Livre inexistant.";
        if (l.getExemplairesDisponibles() <= 0) return "Livre indisponible.";

        Emprunt e = new Emprunt(0, l, a, LocalDate.now());
        if (!empruntDAO.save(e)) {
            return "Emprunt non enregistré : vérifiez le stock et la connexion à la base.";
        }

        logService.enregistrer("Emprunt réussi : Livre " + l.getTitre() + " (ISBN: " + isbn + ") par " + a.getNom() + " (ID: " + adherentId + ")");

        return "Emprunt réussi jusqu'au " + e.getDateRetourPrevue();
    }

    public String retourner(int empruntId, String isbn, int adherentId) {
        Emprunt emprunt = empruntDAO.findById(empruntId);
        if (emprunt == null) return "Emprunt introuvable.";
        if (emprunt.getDateRetour() != null) return "Cet emprunt a déjà été retourné.";
        if (!emprunt.getLivre().getIsbn().equals(isbn)
                || emprunt.getAdherent().getId() != adherentId) {
            return "Les informations de l'emprunt ne correspondent pas.";
        }

        LocalDate dateRetour = LocalDate.now();
        if (!empruntDAO.updateDateRetour(empruntId, dateRetour)) {
            return "Le retour n'a pas été enregistré (emprunt déjà retourné ou erreur de base de données).";
        }

        long retard = ChronoUnit.DAYS.between(emprunt.getDateRetourPrevue(), dateRetour);
        logService.enregistrer("Retour emprunt ID=" + empruntId + " - Livre ISBN=" + isbn + (retard > 0 ? " avec " + retard + " jours de retard" : ""));
        if (retard > 10) {
            adherentDAO.updateBloque(adherentId, true);
            return "Retour avec " + retard + " jours de retard. Adhérent bloqué !";
        } else if (retard > 0) {
            return "Retour avec retard : " + retard + " jours.";
        }

        return "Retour effectué avec succès.";
    }

    public List<Emprunt> getAllEmprunts() {
        return empruntDAO.findAll();
    }
}
