package ma.fpl.etudiantservice.mapper;

import ma.fpl.etudiantservice.dto.EtudiantRequest;
import ma.fpl.etudiantservice.dto.EtudiantResponse;
import ma.fpl.etudiantservice.dto.FiliereDto;
import ma.fpl.etudiantservice.entities.Etudiant;
import ma.fpl.etudiantservice.entities.FiliereSnapshot;
import org.springframework.stereotype.Component;

@Component
public class EtudiantMapper {

    public Etudiant toEntity(EtudiantRequest dto) {
        Etudiant etudiant = new Etudiant();
        etudiant.setNom(dto.nom());
        etudiant.setPrenom(dto.prenom());
        etudiant.setCne(dto.cne());
        etudiant.setFiliereId(dto.filiereId());
        return etudiant;
    }

    public EtudiantResponse toDto(Etudiant etudiant, FiliereDto filiereDto) {
        return new EtudiantResponse(
                etudiant.getId(),
                etudiant.getNom(),
                etudiant.getPrenom(),
                etudiant.getCne(),
                filiereDto
        );
    }

    public FiliereDto toFiliereDto(FiliereSnapshot f) {
        return f == null ? null
                : new FiliereDto(f.getId(), f.getCode(), f.getLibelle(), f.isActive());
    }

    public void updateEntity(Etudiant etudiant, EtudiantRequest dto) {
        etudiant.setNom(dto.nom());
        etudiant.setPrenom(dto.prenom());
        etudiant.setCne(dto.cne());
        etudiant.setFiliereId(dto.filiereId());
    }
}