package com.basespringboot.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity 
@Getter // Getters 
@Setter // Setters
@NoArgsConstructor   
@AllArgsConstructor
public class Reply {
    @Id // Primary Key
    @GeneratedValue(strategy = GenerationType.IDENTITY) // Auto Increment
    @Column(name = "ReplyId") // Column name
    private Long ReplyId;
    

    @NotBlank // Not Null
    @Column(name = "ReplyContent") // Column name
    private String ReplyContent;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "PostId")   // Foreign Key
    private Post Post;
}
