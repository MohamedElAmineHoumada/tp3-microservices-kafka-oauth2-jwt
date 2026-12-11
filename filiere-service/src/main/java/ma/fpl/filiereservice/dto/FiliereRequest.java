package ma.fpl.filiereservice.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record FiliereRequest(

        @NotBlank(message = "le code est obligatoire")
        @Size(max = 30, message = "le code ne doit pas dépasser 30 caractères")
        String code,

        @NotBlank(message = "le libelle est obligatoire")
        String libelle
) {
}