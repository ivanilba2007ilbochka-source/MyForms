package com.example.demo;


import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "nominations")
public class Nomination {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "title")
    private String title;

    @Column(name = "description")
    private String description;

    @OneToMany(mappedBy = "nomination", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Nominee> nominees = new ArrayList<>();

    @Column(name = "all_votes")
    private Double votes = 0.0;

    public Nomination() {}

    public Nomination(String title, String description, List<Nominee> nominees){
        this.title = title;
        this.description = description;
        this.nominees = nominees;
    }

    public double getVotes() {
        return votes != null ? votes : nominees.stream().mapToInt(Nominee::getCount).sum();
    }
    public void setVotes(double votes) {this.votes = votes;}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public List<Nominee> getNominees() { return nominees; }
    public void setNominees(List<Nominee> nominees) { this.nominees = nominees; }
}
