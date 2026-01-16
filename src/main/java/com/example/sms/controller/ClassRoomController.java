    package com.example.sms.controller;

    import com.example.sms.model.ClassRoom;
    import com.example.sms.services.ClassRoomService;
    import com.example.sms.services.StudentService;

    import org.springframework.stereotype.Controller;
    import org.springframework.ui.Model;
    import org.springframework.web.bind.annotation.*;

    import java.util.Optional;

    @Controller
    @RequestMapping("/classrooms")
    public class ClassRoomController {

        private final ClassRoomService classRoomService;
        private final StudentService studentService;

        public ClassRoomController(ClassRoomService classRoomService, StudentService studentService) {
            this.classRoomService = classRoomService;
            this.studentService = studentService;
        }

        // ----------------------------
        // 1. LIST ALL CLASSROOMS
        // ----------------------------
        @GetMapping
        public String listClassRooms(Model model) {
            model.addAttribute("classrooms", classRoomService.getAll());
            return "classrooms/list"; // templates/classrooms/list.html
        }

        // ----------------------------
        // 2. CREATE FORM
        // ----------------------------
        @GetMapping("/create")
        public String createForm(Model model) {
            model.addAttribute("classroom", new ClassRoom());
            model.addAttribute("students", studentService.getAll()); // Nếu muốn gán student
            return "classrooms/form"; // templates/classrooms/form.html
        }

        // ----------------------------
        // 3. EDIT FORM
        // ----------------------------
        @GetMapping("/edit/{id}")
        public String editForm(@PathVariable Long id, Model model) {
            Optional<ClassRoom> optionalClassRoom = classRoomService.getById(id);
            if (optionalClassRoom.isPresent()) {
                model.addAttribute("classroom", optionalClassRoom.get());
                model.addAttribute("students", studentService.getAll());
                return "classrooms/form";
            } else {
                return "redirect:/classrooms";
            }
        }

        // ----------------------------
        // 4. SAVE/UPDATE CLASSROOM
        // ----------------------------
        @PostMapping("/save")
        public String saveClassRoom(@ModelAttribute ClassRoom classRoom) {
            classRoomService.save(classRoom);
            return "redirect:/classrooms";
        }

        // ----------------------------
        // 5. DELETE CLASSROOM
        // ----------------------------
        @GetMapping("/delete/{id}")
        public String deleteClassRoom(@PathVariable Long id) {
            classRoomService.delete(id);
            return "redirect:/classrooms";
        }
    }
