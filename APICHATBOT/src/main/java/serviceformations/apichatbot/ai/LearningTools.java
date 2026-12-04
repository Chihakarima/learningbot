package serviceformations.apichatbot.ai;

import lombok.RequiredArgsConstructor;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;
import serviceformations.apichatbot.dto.CategoryDtos.CategoryRequest;
import serviceformations.apichatbot.dto.CategoryDtos.CategoryResponse;
import serviceformations.apichatbot.dto.CourseDtos.CourseRequest;
import serviceformations.apichatbot.dto.CourseDtos.CourseResponse;
import serviceformations.apichatbot.dto.EnrollmentDtos.EnrollmentRequest;
import serviceformations.apichatbot.dto.EnrollmentDtos.EnrollmentResponse;
import serviceformations.apichatbot.dto.UserDtos.UserRequest;
import serviceformations.apichatbot.dto.UserDtos.UserResponse;
import serviceformations.apichatbot.services.ICategoryService;
import serviceformations.apichatbot.services.ICourseService;
import serviceformations.apichatbot.services.IEnrollmentService;
import serviceformations.apichatbot.services.IUserService;

import java.util.List;

/**
 * Outils mis à disposition du LLM (tool calling) et exposés aux clients MCP.
 * <p>
 * Chaque outil délègue à la couche service : la logique métier et les règles de validation
 * (doublons, ressources introuvables...) sont donc les mêmes que pour l'API REST.
 * Si un service lève une exception, Spring AI renvoie son message au modèle, qui l'explique à l'utilisateur.
 * <p>
 * Aucun outil de suppression n'est exposé volontairement : un agent conversationnel
 * ne doit pas pouvoir effacer des données sur une simple phrase.
 */
@Component
@RequiredArgsConstructor
public class LearningTools {

    private final ICourseService courseService;
    private final ICategoryService categoryService;
    private final IUserService userService;
    private final IEnrollmentService enrollmentService;

    // ─── Cours ────────────────────────────────────────────────

    @Tool(description = "Liste tous les cours disponibles sur la plateforme, avec leur catégorie")
    public List<CourseResponse> listerLesCours() {
        return courseService.findAll();
    }

    @Tool(description = "Recherche des cours dont le titre ou la description contient un mot-clé")
    public List<CourseResponse> rechercherCours(
            @ToolParam(description = "Mot-clé à rechercher, par exemple 'java' ou 'docker'") String motCle) {
        return courseService.search(motCle);
    }

    @Tool(description = "Liste les cours d'une catégorie donnée par son identifiant")
    public List<CourseResponse> listerLesCoursDUneCategorie(
            @ToolParam(description = "Identifiant de la catégorie") Long categorieId) {
        return courseService.findByCategory(categorieId);
    }

    @Tool(description = "Crée un nouveau cours. La catégorie est facultative ; "
            + "si l'utilisateur en nomme une, retrouve d'abord son identifiant avec listerLesCategories")
    public CourseResponse creerCours(
            @ToolParam(description = "Titre du cours") String titre,
            @ToolParam(description = "Description courte du cours", required = false) String description,
            @ToolParam(description = "Identifiant de la catégorie du cours", required = false) Long categorieId) {
        return courseService.create(new CourseRequest(titre, description, categorieId));
    }

    // ─── Catégories ───────────────────────────────────────────

    @Tool(description = "Liste toutes les catégories de cours")
    public List<CategoryResponse> listerLesCategories() {
        return categoryService.findAll();
    }

    @Tool(description = "Crée une nouvelle catégorie de cours")
    public CategoryResponse creerCategorie(@ToolParam(description = "Nom de la catégorie") String nom) {
        return categoryService.create(new CategoryRequest(nom));
    }

    // ─── Utilisateurs ─────────────────────────────────────────

    @Tool(description = "Liste tous les utilisateurs inscrits sur la plateforme")
    public List<UserResponse> listerLesUtilisateurs() {
        return userService.findAll();
    }

    @Tool(description = "Recherche des utilisateurs dont le nom ou l'adresse email contient le texte donné. "
            + "À utiliser pour retrouver l'identifiant d'une personne citée par son nom")
    public List<UserResponse> rechercherUtilisateurs(
            @ToolParam(description = "Nom, partie du nom ou adresse email, par exemple 'Alice'") String recherche) {
        return userService.search(recherche);
    }

    @Tool(description = "Crée un nouvel utilisateur avec un nom et une adresse email")
    public UserResponse creerUtilisateur(
            @ToolParam(description = "Nom complet") String nom,
            @ToolParam(description = "Adresse email (unique)") String email) {
        return userService.create(new UserRequest(nom, email));
    }

    // ─── Inscriptions ─────────────────────────────────────────

    @Tool(description = "Liste toutes les inscriptions aux cours, avec la progression de chaque apprenant")
    public List<EnrollmentResponse> listerLesInscriptions() {
        return enrollmentService.findAll();
    }

    @Tool(description = "Liste les inscriptions d'un utilisateur et sa progression dans chaque cours")
    public List<EnrollmentResponse> inscriptionsDUnUtilisateur(
            @ToolParam(description = "Identifiant de l'utilisateur") Long utilisateurId) {
        return enrollmentService.findByUser(utilisateurId);
    }

    @Tool(description = "Inscrit un utilisateur à un cours à partir de leurs identifiants")
    public EnrollmentResponse inscrireUtilisateur(
            @ToolParam(description = "Identifiant de l'utilisateur") Long utilisateurId,
            @ToolParam(description = "Identifiant du cours") Long coursId) {
        return enrollmentService.enroll(new EnrollmentRequest(utilisateurId, coursId));
    }

    @Tool(description = "Met à jour la progression (en pourcentage, de 0 à 100) d'une inscription")
    public EnrollmentResponse mettreAJourProgression(
            @ToolParam(description = "Identifiant de l'inscription") Long inscriptionId,
            @ToolParam(description = "Nouvelle progression entre 0 et 100") Double progression) {
        return enrollmentService.updateProgress(inscriptionId, progression);
    }
}
