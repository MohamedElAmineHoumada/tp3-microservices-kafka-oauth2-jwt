package ma.fpl.etudiantservice.dto;

public record EtudiantResponse(
        Long id,
        String nom,
        String prenom,
        String cne,
        FiliereDto filiere
) {
}
