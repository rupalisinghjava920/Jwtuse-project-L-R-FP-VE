package com.collage.managment.entity;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.*;
import javax.persistence.*;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@ToString
@Table(name = "user_profile")
@Entity
public class UserProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    private Long phone;
    private String address;
    private String gender;
    private String dob;
    private String profilePicture;

    @OneToOne
    @JoinColumn(name = "user_id")
    @JsonBackReference
    private User user;



}
