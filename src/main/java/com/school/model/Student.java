package com.school.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.validation.constraints.Email;
<<<<<<< HEAD
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
=======
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
>>>>>>> 136a9d08764c4a547a55201c611bdf5851fff256

@Entity
public class Student {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
<<<<<<< HEAD
    @NotNull(message = "this filed cannot be empty")
=======
    @NotBlank(message = "This field cannot be empty")
    @Size(max = 255, message = "First name must be 255 characters or fewer")
>>>>>>> 136a9d08764c4a547a55201c611bdf5851fff256
    private String firstName;
    @Size(max = 255, message = "Last name must be 255 characters or fewer")
    private String lastName;
<<<<<<< HEAD
    @Email(message = "invalid email format")
=======
    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    @Size(max = 254, message = "Email must be 254 characters or fewer")
>>>>>>> 136a9d08764c4a547a55201c611bdf5851fff256
    private String email;
    @Pattern(regexp = "male|female", message = "Select one of the gender options shown")
    private String gender;
<<<<<<< HEAD
    @NotEmpty(message = "should select one course")
    private String course;
    @Pattern(regexp = "^.{8,}$",message = "password must be at least 8 characters long")
=======
    @NotBlank(message = "Select a course")
    private String course;
    @NotNull(message = "Password is required")
    @Pattern(regexp = "(?=.*\\S).{8,255}", message = "Use 8–255 characters, including at least one non-space character")
>>>>>>> 136a9d08764c4a547a55201c611bdf5851fff256
    private String password;
    @NotNull(message = "Image is required")
    private String imagePath;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getEmail() {
        return email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public String getCourse() {
        return course;
    }

    public void setCourse(String course) {
        this.course = course;
    }

    public String getImagePath() {
        return imagePath;
    }

    public void setImagePath(String imagePath) {
        this.imagePath = imagePath;
    }
}
