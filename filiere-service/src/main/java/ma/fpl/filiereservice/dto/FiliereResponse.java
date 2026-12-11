package ma.fpl.filiereservice.dto;

import ma.fpl.filiereservice.model.Filiere;

public record FiliereResponse(
        Long id,
        String code,
        String libelle
) {
    public static FiliereResponse from(Filiere filiere) {
        return new FiliereResponse(
                filiere.getId(),
                filiere.getCode(),
                filiere.getLibelle()
        );
    }
}