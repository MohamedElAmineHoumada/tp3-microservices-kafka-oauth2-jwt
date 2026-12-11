package ma.fpl.filiereservice.mappers;

import ma.fpl.filiereservice.dto.FiliereRequest;
import ma.fpl.filiereservice.dto.FiliereResponse;
import ma.fpl.filiereservice.model.Filiere;
import org.springframework.stereotype.Component;

import java.util.Objects;

@Component
public class FiliereMapper {

    public Filiere toEntity(FiliereRequest dto) {
        Objects.requireNonNull(dto, "FiliereRequest ne doit pas être nul");
        return new Filiere(dto.code(), dto.libelle());
    }

    public FiliereResponse toDto(Filiere filiere) {
        Objects.requireNonNull(filiere, "Filiere ne doit pas être nulle");
        return FiliereResponse.from(filiere);
    }

    public void updateEntity(Filiere filiere, FiliereRequest dto) {
        Objects.requireNonNull(filiere, "Filiere ne doit pas être nulle");
        Objects.requireNonNull(dto, "FiliereRequest ne doit pas être nul");
        filiere.setCode(dto.code());
        filiere.setLibelle(dto.libelle());
    }
}