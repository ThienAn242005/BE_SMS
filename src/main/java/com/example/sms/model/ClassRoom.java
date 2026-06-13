// ClassRoom.java
package com.example.sms.model;

import jakarta.persistence.*;
import lombok.*;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;

@Entity
@Table(name = "classrooms")
@Data
@NoArgsConstructor
@AllArgsConstructor
@ToString(exclude = "students")
public class ClassRoom {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String className;
    private int courseYear;

    @OneToMany(mappedBy = "classRoom", cascade = CascadeType.ALL)
    @JsonIgnore
    private List<Student> students;
    @OneToOne
    @JoinColumn(name = "advisor_id")
    private Teacher advisor;
}
