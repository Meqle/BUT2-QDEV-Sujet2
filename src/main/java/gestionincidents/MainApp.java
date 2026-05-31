package gestionincidents;

import gestionincidents.model.Statut;
import gestionincidents.model.Ticket;
import gestionincidents.model.Utilisateur;
import gestionincidents.service.IncidentService;

import gestionincidents.dao.TicketDao;
import gestionincidents.dao.UtilisateurDao;
import gestionincidents.dao.TicketDaoMemory;
import gestionincidents.dao.UtilisateurDaoMemory;

import java.util.List;
import java.util.Scanner;

public class MainApp {
    public static void main(String[] args) {
        UtilisateurDao utilisateurDao = new UtilisateurDaoMemory();
        TicketDao ticketDao = new TicketDaoMemory();

        UtilisateurService utilisateurService = new UtilisateurService(utilisateurDao);
        IncidentService incidentService = new IncidentService(ticketDao);

        utilisateurService.creerUtilisateur("Côme", "come@iut.fr");
        
        Scanner scanner = new Scanner(System.in);
        boolean continuer = true;

        System.out.println("=================================================");
        System.out.println("  PLATEFORME DE GESTION D'INCIDENTS (SUJET 2)    ");
        System.out.println("=================================================");

        while (continuer) {
            System.out.println("\n--- MENU PRINCIPAL ---");
            System.out.println("1. Déclarer un nouvel incident");
            System.out.println("2. Consulter l'état des tickets");
            System.out.println("3. Modifier les informations d'un ticket");
            System.out.println("4. Gérer les utilisateurs (Ajouter/Lister)");
            System.out.println("5. Quitter");
            System.out.print("Votre choix : ");

            String choix = scanner.nextLine();

            switch (choix) {
                case "1":
                    System.out.println("\n[Création de Ticket]");
                    System.out.print("Entrez le titre de l'incident : ");
                    String titre = scanner.nextLine();
                    System.out.print("Entrez la description : ");
                    String description = scanner.nextLine();
                    
                    List<Utilisateur> users = utilisateurService.obtenirTousLesUtilisateurs();
                    if (users.isEmpty()) {
                        System.out.println("Erreur : Aucun utilisateur disponible pour créer le ticket.");
                        break;
                    }
                    
                    System.out.println("Sélectionnez l'ID du créateur :");
                    for (Utilisateur u : users) {
                        System.out.println("ID: " + u.getId() + " | Nom: " + u.getNom());
                    }
                    System.out.print("Votre choix (ID) : ");
                    try {
                        Long userId = Long.parseLong(scanner.nextLine());
                        Utilisateur createur = utilisateurService.obtenirUtilisateur(userId);
                        
                        Ticket t = incidentService.creerTicket(titre, description, createur);
                        System.out.println("\nSuccès : Ticket #" + t.getId() + " créé avec le statut " + t.getStatut());
                    } catch (NumberFormatException e) {
                        System.out.println("Erreur : L'ID doit être un nombre.");
                    } catch (IllegalArgumentException | IllegalStateException e) {
                        System.out.println("\nMESSAGE D'ERREUR DU SYSTÈME : " + e.getMessage());
                    }
                    break;

                case "2":
                    System.out.println("\n[Liste des tickets enregistrés]");
                    List<Ticket> tickets = incidentService.obtenirTousLesTickets();
                    if (tickets.isEmpty()) {
                        System.out.println("ℹAucun ticket déclaré pour le moment.");
                    } else {
                        for (Ticket t : tickets) {
                            System.out.println("----------------------------------------");
                            System.out.println("Ticket ID   : " + t.getId());
                            System.out.println("Titre       : " + t.getTitre());
                            System.out.println("Description : " + t.getDescription());
                            System.out.println("Statut      : " + t.getStatut());
                            System.out.println("Créateur    : " + t.getCreateur().getNom() + " (" + t.getCreateur().getEmail() + ")");
                        }
                        System.out.println("----------------------------------------");
                    }
                    break;

                case "3":
                    System.out.println("\n[Modification de Ticket]");
                    System.out.print("Entrez l'ID du ticket à modifier : ");
                    try {
                        Long idModif = Long.parseLong(scanner.nextLine());
                        Ticket ticketAModifier = incidentService.obtenirTicket(idModif);
                        
                        if (ticketAModifier == null) {
                            System.out.println("Aucun ticket trouvé avec cet ID.");
                            break;
                        }

                        System.out.print("Nouveau titre [" + ticketAModifier.getTitre() + "] : ");
                        String nTitre = scanner.nextLine();
                        if (nTitre.trim().isEmpty()) nTitre = ticketAModifier.getTitre();

                        System.out.print("Nouvelle description [" + ticketAModifier.getDescription() + "] : ");
                        String nDesc = scanner.nextLine();
                        if (nDesc.trim().isEmpty()) nDesc = ticketAModifier.getDescription();

                        System.out.println("Nouveau statut (NOUVEAU, EN_COURS, RESOLU, ANNULE) : ");
                        System.out.print("Choix : ");
                        String nStatutStr = scanner.nextLine().toUpperCase();
                        Statut nStatut = Statut.valueOf(nStatutStr);

                        incidentService.modifierTicket(idModif, nTitre, nDesc, nStatut);
                        System.out.println("✅ Ticket mis à jour avec succès !");
                        
                    } catch (IllegalArgumentException e) {
                        System.out.println("\nERREUR DE VALIDATION : " + e.getMessage());
                    } catch (Exception e) {
                        System.out.println("Erreur système : Statut invalide ou entrée incorrecte.");
                    }
                    break;

                case "4":
                    System.out.println("\n[Gestion Utilisateurs] 1. Créer  2. Lister");
                    String sousChoix = scanner.nextLine();
                    if ("1".equals(sousChoix)) {
                        System.out.print("Nom : ");
                        String nom = scanner.nextLine();
                        System.out.print("Email : ");
                        String email = scanner.nextLine();
                        try {
                            utilisateurService.creerUtilisateur(nom, email);
                            System.out.println("Utilisateur créé !");
                        } catch (Exception e) {
                            System.out.println("\nERREUR : " + e.getMessage());
                        }
                    } else {
                        for (Utilisateur u : utilisateurService.obtenirTousLesUtilisateurs()) {
                            System.out.println("ID: " + u.getId() + " | Nom: " + u.getNom() + " | Email: " + u.getEmail());
                        }
                    }
                    break;

                case "5":
                    continuer = false;
                    System.out.println("Fermeture de l'application.");
                    break;

                default:
                    System.out.println("Choix invalide.");
            }
        }
        scanner.close();
    }
}