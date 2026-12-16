package com.school.controller;

import com.school.model.Course;
import com.school.model.Student;
import com.school.service.SchoolService;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.MemoryCacheImageInputStream;
import java.io.IOException;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.UUID;

@Controller
public class SchoolController {

    @Autowired
    private SchoolService service;

    @GetMapping("/")
    public String index(Model model) {
        model.addAttribute("student", new Student());
        List<Course> courses = service.findAll();
        model.addAttribute("course", courses);
        return "school_form";
    }

    @PostMapping("/send")
    public String saveUser(
<<<<<<< HEAD
            @Valid @ModelAttribute Student student,
            @RequestParam("image") MultipartFile image ,
            BindingResult binding )throws IOException {
=======
            @Valid @ModelAttribute("student") Student student,
            BindingResult binding,
            @RequestParam(value = "image", required = false) MultipartFile image,
            Model model) throws IOException {
>>>>>>> 136a9d08764c4a547a55201c611bdf5851fff256

        String extension = null;
        if (image == null || image.isEmpty()) {
            binding.rejectValue("imagePath", "image.required", "Image is required");
        } else {
            extension = photoExtension(image);
            if (extension == null) {
                binding.rejectValue("imagePath", "image.invalid", "Choose a valid JPEG or PNG photo up to 4096 × 4096 pixels");
            }
        }
        List<Course> courses = service.findAll();
        if (!binding.hasFieldErrors("course") && courses.stream()
                .noneMatch(course -> student.getCourse().equals(course.getCo_name()))) {
            binding.rejectValue("course", "course.unavailable", "Select an available course");
        }
        if (binding.hasErrors()){
            return "school_form";
        }else {

<<<<<<< HEAD
            // Save student details
            service.saveUser(student);

            return "redirect:/list";
        }
=======
        if (binding.hasErrors()) {
            model.addAttribute("course", courses);
            return "school_form";
        }

        Path uploadPath = Paths.get("uploads").toAbsolutePath();
        Files.createDirectories(uploadPath);

        String fileName = UUID.randomUUID() + extension;
        try (var input = image.getInputStream()) {
            Files.copy(input, uploadPath.resolve(fileName), StandardCopyOption.REPLACE_EXISTING);
        }
        student.setImagePath("/uploads/" + fileName);
        service.saveUser(student);
        return "redirect:/list";
>>>>>>> 136a9d08764c4a547a55201c611bdf5851fff256
    }

    private String photoExtension(MultipartFile image) {
        try (var stream = image.getInputStream(); var input = new MemoryCacheImageInputStream(stream)) {
            var readers = ImageIO.getImageReaders(input);
            if (!readers.hasNext()) {
                return null;
            }
            ImageReader reader = readers.next();
            try {
                String extension = switch (reader.getFormatName()) {
                    case "JPEG" -> ".jpg";
                    case "png" -> ".png";
                    default -> null;
                };
                reader.setInput(input);
                if (extension == null || reader.getWidth(0) > 4096 || reader.getHeight(0) > 4096) {
                    return null;
                }
                return reader.read(0) == null ? null : extension;
            } finally {
                reader.dispose();
            }
        } catch (IOException e) {
            return null;
        }
    }

    @GetMapping("/addcourse")
    public String addcourse(Model model) {
        model.addAttribute("course", new Course());
        return "addCourse";
    }

    @PostMapping("/add")
    public String add(@ModelAttribute Course course) {
        service.addCourse(course);
        return "redirect:/addcourse";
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
            @ModelAttribute Student student,
            @RequestParam("image") MultipartFile image)
            throws IOException {

        // Get existing student details
        Student existingStudent =
                service.getStudentById(student.getId()).orElse(null);

        if (existingStudent == null) {
            return "redirect:/list";
        }

        // Update normal details
        existingStudent.setFirstName(student.getFirstName());
        existingStudent.setLastName(student.getLastName());
        existingStudent.setEmail(student.getEmail());
        existingStudent.setGender(student.getGender());
        existingStudent.setCourse(student.getCourse());

        // Check whether a new image is selected
        if (!image.isEmpty()) {

            Path uploadPath = Paths.get("uploads").toAbsolutePath();

            Files.createDirectories(uploadPath);

            String originalName = image.getOriginalFilename();

            String extension = "";

            if (originalName != null && originalName.contains(".")) {
                extension = originalName.substring(
                        originalName.lastIndexOf("."));
            }

            String fileName = UUID.randomUUID() + extension;

            Path filePath = uploadPath.resolve(fileName);

            Files.copy(image.getInputStream(), filePath,
                    StandardCopyOption.REPLACE_EXISTING);

            // Update image path
            existingStudent.setImagePath("/uploads/" + fileName);
        }

        // Save updated student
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

    @PostMapping("/login")
    public String login(@RequestParam String email, @RequestParam String password,
                        HttpServletRequest request, Model model) {

        // Authenticate student
        Student student = service.authenticateStudent(email, password).orElse(null);

        // Check credentials
        if (student == null) {

            model.addAttribute("error", "Invalid Email or Password");

            return "student_login";
        }

        // Create session
        HttpSession session = request.getSession();

        // Change session ID after authentication
        request.changeSessionId();

        // Store student details in session
        session.setAttribute("studentId", student.getId());

        session.setAttribute("studentName",
                student.getFirstName() + " " + student.getLastName());

        session.setAttribute("studentEmail", student.getEmail());

        return "redirect:/dashboard";
    }

    @GetMapping("/dashboard")
    public String dashboard(HttpSession session, Model model) {

        // Check whether the student is logged in
        if (session.getAttribute("studentId") == null) {

            return "redirect:/login";
        }

        model.addAttribute("studentName",
                session.getAttribute("studentName"));

        model.addAttribute("studentEmail",
                session.getAttribute("studentEmail"));

        return "dashboard";
    }

    @PostMapping("/logout")
    public String logout(
            HttpSession session,
            HttpServletResponse response) {

        // Invalidate session
        session.invalidate();
        
        return "redirect:/login";
    }
}
