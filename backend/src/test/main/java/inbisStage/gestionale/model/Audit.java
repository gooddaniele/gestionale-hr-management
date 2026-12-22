package inbisStage.gestionale.model;

import java.time.LocalDateTime;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.annotation.LastModifiedDate;

import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.Column;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

import org.springframework.data.jpa.domain.support.AuditingEntityListener;

@MappedSuperclass
@EntityListeners(AuditingEntityListener.class)
public abstract class Audit {
    //superclasse, tutte le entità devono avere un id, la data di creazione, la data dell'ultima modifica, il creatore e chi le ha modificate
    @Id 
    @GeneratedValue (strategy= GenerationType.IDENTITY)
    private Long id;

    @CreatedDate
    private LocalDateTime dataCreazione;

    @LastModifiedDate
    private LocalDateTime dataModifica;
    
    @CreatedBy 
    private String creatore; 

    @LastModifiedBy 
    private String modificatore; 

    @Column(nullable = false)
    private boolean deleted = false;

    
    public String getCreatore() {
        return creatore;
    }

    public String getModificatore() {
        return modificatore;
    }

    public LocalDateTime getDataCreazione() {
        return dataCreazione;
    }

    public LocalDateTime getDataModifica() {
        return dataModifica;
    }

    public Long getId() {
        return id;
    }

    public boolean isDeleted() {
    return deleted;
    }

    public void setDeleted(boolean deleted) {
    this.deleted = deleted;
    }

}