package com.example.demo;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "nominees")
public class Nominee {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name")
    private String name;

    @Column(name = "count")
    private int nominationCount;

    @JsonIgnore
    @ManyToOne(fetch = jakarta.persistence.FetchType.LAZY, optional = false)
    @JoinColumn(name = "nomination_id", nullable = false)
    private Nomination nomination;

    @Column(name = "percentage")
    private Double nominationPercentage = 0.0;

    public Nominee() {}

    public Nominee (String name, Nomination nomination){
        this.name = name;
        this.nomination = nomination;
    }

    public double getNominationPercentage() {
        return nominationPercentage != null ? nominationPercentage : 0.0;
    }
    public void setNominationPercentage(double percentage) {this.nominationPercentage = percentage;}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() {return this.name;}
    public void setName(String name) {this.name = name;}

    public int getCount() { return nominationCount; }
    public void setCount(int count) { this.nominationCount = count; }

    public Nomination getNomination() {return this.nomination;}
    public void setNomination(Nomination nomination) { this.nomination = nomination; }
}
