package com.example.demo;

import jakarta.persistence.*;

@Entity
@Table(name = "voters")
public class Voter {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "phone_number")
    private String phoneNumber;

    @Column(name = "passwords", nullable = false)
    private String password;

    @Enumerated(EnumType.STRING)
    @Column(name = "role", nullable = false)
    private Roles role = Roles.ROLE_VOTER;

    @Column(name = "isvoted", nullable = false, columnDefinition = "boolean default false")
    private boolean isVoted;

    public boolean getIsVoted() {return this.isVoted;}
    public void setIsVoted(boolean isVoted) {this.isVoted = isVoted;}

    public Long getId() {return this.id;}

    public String getName() {return this.name;}
    public void setName(String name) {this.name = name;}

    public String getPhoneNumber() {return this.phoneNumber;}
    public void setPhoneNumber(String phoneNumber) {this.phoneNumber = phoneNumber;}

    public Roles getRole(){return role;}
    public void setRole(Roles role) {this.role = role;}

    public String getPassword() {return this.password;}
    public void setPassword(String password) {this.password = password;}

}
