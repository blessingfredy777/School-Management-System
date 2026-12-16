package com.school;

import com.school.controller.SchoolController;
import com.school.model.Course;
import com.school.model.Student;
import com.school.service.SchoolService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@WebMvcTest(SchoolController.class)
class RegistrationValidationTests {
    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private SchoolService service;

    private final Course course = new Course();

    @BeforeEach
    void setUpCourse() {
        course.setCo_name("Math");
        when(service.findAll()).thenReturn(List.of(course));
    }

    @Test
    void invalidNameEmailAndPasswordReturnInlineErrorsAndPreserveCourses() throws Exception {
        mvc.perform(multipart("/send").with(user("punnya")).with(csrf())
                        .file(photo())
                        .param("firstName", " ")
                        .param("email", "invalid-email")
                        .param("password", "bad1234")
                        .param("course", "Math"))
                .andExpect(status().isOk())
                .andExpect(view().name("school_form"))
                .andExpect(model().attributeHasFieldErrorCode("student", "firstName", "NotBlank"))
                .andExpect(model().attributeHasFieldErrorCode("student", "email", "Email"))
                .andExpect(model().attributeHasFieldErrorCode("student", "password", "Pattern"))
                .andExpect(model().errorCount(3))
                .andExpect(model().attribute("course", List.of(course)))
                .andExpect(content().string(containsString("novalidate")))
                .andExpect(content().string(containsString("aria-describedby=\"firstName-error\"")))
                .andExpect(content().string(containsString("aria-describedby=\"email-error\"")))
                .andExpect(content().string(containsString("aria-describedby=\"password-help password-error\"")))
                .andExpect(content().string(containsString("This field cannot be empty")))
                .andExpect(content().string(containsString("Invalid email format")))
                .andExpect(content().string(containsString("including at least one non-space character</span>")))
                .andExpect(content().string(not(containsString("bad1234"))));

        verify(service, never()).saveUser(any());
    }

    @Test
    void missingPhotoReturnsFieldError() throws Exception {
        mvc.perform(multipart("/send").with(user("punnya")).with(csrf())
                        .param("firstName", "Sam")
                        .param("email", "student@example.com")
                        .param("password", "password123")
                        .param("course", "Math"))
                .andExpect(status().isOk())
                .andExpect(view().name("school_form"))
                .andExpect(model().attributeHasFieldErrorCode("student", "imagePath", "image.required"))
                .andExpect(content().string(containsString("aria-describedby=\"image-error photo-help\"")))
                .andExpect(content().string(containsString("Image is required")));

        verify(service, never()).saveUser(any());
    }

    @Test
    void omittedCredentialsAndBlankCourseReturnFieldErrors() throws Exception {
        mvc.perform(multipart("/send").with(user("punnya")).with(csrf()).file(photo())
                        .param("firstName", "Sam")
                        .param("course", " "))
                .andExpect(status().isOk())
                .andExpect(model().attributeHasFieldErrors("student", "email", "password", "course"))
                .andExpect(model().errorCount(3));

        verify(service, never()).saveUser(any());
    }

    @Test
    void invalidDetailsAndFakePhotoReturnFieldErrors() throws Exception {
        mvc.perform(multipart("/send").with(user("punnya")).with(csrf())
                        .file(new MockMultipartFile("image", "photo.png", "image/png", new byte[]{1}))
                        .param("firstName", "Sam")
                        .param("lastName", "a".repeat(256))
                        .param("email", "invalid")
                        .param("password", "short")
                        .param("gender", "invalid")
                        .param("course", "Unavailable"))
                .andExpect(status().isOk())
                .andExpect(model().attributeHasFieldErrors("student", "lastName", "email", "password", "gender"))
                .andExpect(model().attributeHasFieldErrorCode("student", "course", "course.unavailable"))
                .andExpect(model().attributeHasFieldErrorCode("student", "imagePath", "image.invalid"));

        verify(service, never()).saveUser(any());
    }

    @Test
    void validRegistrationStoresPhotoAndRedirects() throws Exception {
        mvc.perform(multipart("/send").with(user("punnya")).with(csrf()).file(photo())
                        .param("firstName", "Sam")
                        .param("email", "student@example.com")
                        .param("password", "password123")
                        .param("course", "Math"))
                .andExpect(redirectedUrl("/list"));

        ArgumentCaptor<Student> student = ArgumentCaptor.forClass(Student.class);
        verify(service).saveUser(student.capture());
        String imagePath = student.getValue().getImagePath();
        assertTrue(imagePath.matches("/uploads/[0-9a-f-]{36}\\.png"));
        Path uploadedPhoto = Path.of(imagePath.substring(1));
        try {
            assertTrue(Files.isRegularFile(uploadedPhoto));
        } finally {
            Files.deleteIfExists(uploadedPhoto);
        }
    }

    private MockMultipartFile photo() throws Exception {
        var bytes = new ByteArrayOutputStream();
        ImageIO.write(new BufferedImage(1, 1, BufferedImage.TYPE_INT_RGB), "png", bytes);
        return new MockMultipartFile("image", "photo.png", "image/png", bytes.toByteArray());
    }
}
