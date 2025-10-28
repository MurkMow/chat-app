    package com.example.demo.controller;

    import com.example.demo.model.User1;
    import com.example.demo.model.RegistrationDTO;
    import com.example.demo.service.UserService;
    import org.springframework.beans.factory.annotation.Autowired;
    import org.springframework.stereotype.Controller;
    import org.springframework.ui.Model;
    import org.springframework.web.bind.annotation.GetMapping;
    import org.springframework.web.bind.annotation.ModelAttribute;
    import org.springframework.web.bind.annotation.PostMapping;

    /**
     * Контроллер для регистрации пользователей
     */
    @Controller
    public class UserController {

        @Autowired
        private UserService userService;

        /**
         * Показать форму регистрации
         * @param model модель пользователя
         * @return представление registration.html
         */
        @GetMapping("/registration")
        public String showRegistrationForm(Model model) {
            model.addAttribute("user", new RegistrationDTO());
            return "registration";
        }

        /**
         * Обработка данных формы регистрации
         * @param registrationDto DTO, содержащая данные формы
         * @return перенаправление на страницу входа
         */
        @PostMapping("/registration")
        public String registerUserAccount(@ModelAttribute("user") RegistrationDTO registrationDto) {

            userService.save(registrationDto);
            return "redirect:/login";
        }

    }
