package ma.fpl.etudiantservice.entities;

import jakarta.persistence.*;

@Entity
@Table(name = "filieres_snapshot")
public class FiliereSnapshot {

    @Id
    private Long id;                       // id venu de filiere-service, non généré ici

    @Column(nullable = false)
    private String code;

    @Column(nullable = false)
    private String libelle;

    @Column(nullable = false)
    private boolean active = true;

    protected FiliereSnapshot() { }

    public FiliereSnapshot(Long id) { this.id = id; }

    public Long getId() { return id; }
    public String getCode() { return code; }
    public String getLibelle() { return libelle; }
    public boolean isActive() { return active; }
    public void setCode(String code) { this.code = code; }
    public void setLibelle(String libelle) { this.libelle = libelle; }
    public void setActive(boolean active) { this.active = active; }
}