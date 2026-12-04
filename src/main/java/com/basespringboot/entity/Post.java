package com.basespringboot.entity;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@NoArgsConstructor   
@AllArgsConstructor
public class Post {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "PostId")
    private Long PostId;

    @NotBlank
    @Column(name = "PostTitle")
    private String PostTitle;

    @Column(name = "PostDesc")
    private String PostDesc;

    @OneToMany(mappedBy = "Post", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Reply> Replies = new ArrayList<>();
}