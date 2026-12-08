package com.academicerp.controller;

import com.academicerp.config.AppUserPrincipal;
import com.academicerp.dto.DashboardDto;
import com.academicerp.dto.StudentProfileDto;
import com.academicerp.service.StudentService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** STUDENT role only (see SecurityConfig). Data always belongs to the logged-in student. */
@RestController
@RequestMapping("/api/students")
public class StudentController {

    private final StudentService studentService;

    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    // GET /api/students/profile
    @GetMapping("/profile")
    public StudentProfileDto getProfile(@AuthenticationPrincipal AppUserPrincipal principal) {
        return studentService.getProfileForUser(principal.getUserId());
    }

    // GET /api/students/dashboard
    @GetMapping("/dashboard")
    public DashboardDto getDashboard(@AuthenticationPrincipal AppUserPrincipal principal) {
        return studentService.getDashboardForUser(principal.getUserId());
    }
}
