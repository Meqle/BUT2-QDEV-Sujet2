package gestionincidents.service;

import gestionincidents.IncidentService;
import gestionincidents.dao.TicketDao;
import gestionincidents.dao.TicketDaoMemory;
import gestionincidents.model.Statut;
import gestionincidents.model.Ticket;
import gestionincidents.model.Utilisateur;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class IncidentServiceTest {
    private IncidentService incidentService;
    private TicketDao ticketDao;
    private Utilisateur utilisateurTest;

    @BeforeEach
    void setUp() {

        ticketDao = new TicketDaoMemory();
        incidentService = new IncidentService(ticketDao);
        utilisateurTest = new Utilisateur(1L, "Noa Audegond", "noa@iut.fr");
    }

    //Test de creation
    @Test
    void testCreerTicket_Succes() {
        Ticket ticket = incidentService.creerTicket("Panne Écran", "L'écran ne s'allume plus", utilisateurTest);

        assertNotNull(ticket.getId(), "L'ID devrait être généré automatiquement.");
        assertEquals("Panne Écran", ticket.getTitre());
        assertEquals(Statut.NOUVEAU, ticket.getStatut(), "Le statut initial doit être NOUVEAU.");
    }

    //Test de modif complete
    @Test
    void testModifierTicket_Succes() {
        Ticket ticket = incidentService.creerTicket("Bug Logiciel", "Crash au démarrage", utilisateurTest);

        Ticket ticketModifie = incidentService.modifierTicket(
                ticket.getId(), "Bug Logiciel Corrigé", "Correction appliquée", Statut.RESOLU
        );

        assertEquals("Bug Logiciel Corrigé", ticketModifie.getTitre());
        assertEquals(Statut.RESOLU, ticketModifie.getStatut());
    }

    //Test de supp
    @Test
    void testSupprimerTicket_Succes() {
        Ticket ticket = incidentService.creerTicket("Problème Réseau", "Pas de connexion", utilisateurTest);
        Long id = ticket.getId();

        incidentService.supprimerTicket(id);

        assertNull(incidentService.obtenirTicket(id), "Le ticket devrait avoir été supprimé.");
    }

    //Test titre vide
    @Test
    void testCreerTicket_Erreur_TitreVide() {
        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            incidentService.creerTicket("", "Description", utilisateurTest);
        });

        assertEquals("Le titre du ticket ne peut pas être vide.", exception.getMessage());
    }

    //Test sans createur
    @Test
    void testCreerTicket_Erreur_SansCreateur() {
        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            incidentService.creerTicket("Titre", "Description", null);
        });

        assertEquals("Un ticket doit obligatoirement avoir un créateur.", exception.getMessage());
    }

    //Test doublon
    @Test
    void testCreerTicket_Erreur_Doublon() {
        incidentService.creerTicket("Plus d'internet", "Coupure générale", utilisateurTest);

        Exception exception = assertThrows(IllegalStateException.class, () -> {
            incidentService.creerTicket("Plus d'internet", "Autre description", utilisateurTest);
        });

        assertTrue(exception.getMessage().contains("Un ticket avec ce titre a déjà été déclaré"));
    }
}
