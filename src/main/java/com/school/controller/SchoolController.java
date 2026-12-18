package com.school.controller;

import com.school.model.Course;
import com.school.model.Student;
import com.school.service.SchoolService;
import com.school.service.StudentPhotoService;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@Controller
public class SchoolController {

    @Autowired
    private SchoolService service;

    @Autowired
    private StudentPhotoService photos;

    @GetMapping("/")
    public String index(Model model) {
        model.addAttribute("student", new Student());
        List<Course> courses = service.findAll();
        model.addAttribute("course", courses);
        return "school_form";
    }

    @PostMapping("/send")
    public String saveUser(
            @Valid @ModelAttribute("student") Student student,
            BindingResult binding,
            @RequestParam(value = "image", required = false) MultipartFile image,
            Model model) throws IOException {

        if (!binding.hasFieldErrors("email") && service.findByEmail(student.getEmail()).isPresent()) {
            binding.rejectValue("email", "email.taken", "This email is already registered");
        }
        if (student.getPassword() != null && student.getPassword().getBytes(java.nio.charset.StandardCharsets.UTF_8).length > 72) {
            binding.rejectValue("password", "password.length", "Password must fit within 72 UTF-8 bytes");
        }
        List<Course> courses = service.findAll();
        if (!binding.hasFieldErrors("course") && courses.stream()
                .noneMatch(course -> student.getCourse().equals(course.getCo_name()))) {
            binding.rejectValue("course", "course.unavailable", "Select an available course");
        }
        photos.savePhoto(student, image, binding);
        if (binding.hasErrors()) {
            model.addAttribute("course", courses);
            return "school_form";
        }

        service.saveUser(student);
        return "redirect:/login?registered";
    }

    @GetMapping("/addcourse")
    public String addcourse(Model model) {
        model.addAttribute("course", new Course());
        return "addCourse";
    }

    @PostMapping("/add")
    public String add(@ModelAttribute Course course) {
        service.addCourse(course);
        return "redirect:/addcourse?added";
    }

    @GetMapping("/list")
    public String showAll(Model model) {
        List<Student> students = service.findAllStudents();
        model.addAttribute("student", students);
        return "student_list";
    }

    @GetMapping("/editStudent/{id}")
    public String editStudent(@PathVariable int id, Model model) {
        Student student = service.getStudentById(id).orElse(null);
        List<Course> courses = service.findAll();

        if (student == null) {
            return "redirect:/list";
        }
        model.addAttribute("course", courses);
        model.addAttribute("student", student);
        return "edit-student";
    }

    @PostMapping("/updateStudent")
    public String updateStudent(
            @ModelAttribute Student student, BindingResult binding,
            @RequestParam(value = "image", required = false) MultipartFile image,
            Model model) throws IOException {

        Student existingStudent = service.getStudentById(student.getId()).orElse(null);
        if (existingStudent == null) {
            return "redirect:/list";
        }

        if (image != null && !image.isEmpty()) {
            photos.savePhoto(existingStudent, image, binding);
        }
        if (binding.hasErrors()) {
            student.setImagePath(existingStudent.getImagePath());
            model.addAttribute("course", service.findAll());
            return "edit-student";
        }

        existingStudent.setFirstName(student.getFirstName());
        existingStudent.setLastName(student.getLastName());
        existingStudent.setEmail(student.getEmail());
        existingStudent.setGender(student.getGender());
        existingStudent.setCourse(student.getCourse());

        service.updateStudent(existingStudent);

        return "redirect:/list";
    }

    @PostMapping("/deleteStudent/{id}")
    public String deleteStudent(@PathVariable int id) {
        Student student = service.getStudentById(id).orElse(null);

        if (student == null) {
            return "redirect:/list";
        }
        service.deleteStudent(id);
        return "redirect:/list";
    }

    @GetMapping("/login")
    public String loginPage() {
        return "student_login";
    }

    @GetMapping("/dashboard")
    public String dashboard(java.security.Principal principal, Model model) {
        Student student = service.getStudentById(Integer.parseInt(principal.getName())).orElse(null);
        if (student == null) {
            return "redirect:/login?error";
        }
        model.addAttribute("studentName", student.getFirstName() + " " +
                java.util.Objects.toString(student.getLastName(), ""));
        model.addAttribute("studentEmail", student.getEmail());
        model.addAttribute("studentCourse", student.getCourse());
        return "dashboard";
    }
}
