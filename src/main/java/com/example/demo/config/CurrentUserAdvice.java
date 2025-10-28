    package com.example.demo.config;

    import com.example.demo.model.User1;
    import com.example.demo.repository.UserRepository;
    import org.springframework.security.core.annotation.AuthenticationPrincipal;
    import org.springframework.security.core.userdetails.UserDetails;
    import org.springframework.stereotype.Controller;
    import org.springframework.web.bind.annotation.ControllerAdvice;
    import org.springframework.web.bind.annotation.ModelAttribute;

    import jakarta.servlet.http.HttpSession;

    @ControllerAdvice(annotations = Controller.class)
    public class CurrentUserAdvice {

        private final UserRepository userRepository;

        public CurrentUserAdvice(UserRepository userRepository) {
            this.userRepository = userRepository;
        }

        @ModelAttribute
        public void addCurrentUserToSession(@AuthenticationPrincipal UserDetails userDetails, HttpSession session) {
            if (userDetails != null) {
                User1 user = userRepository.findByUsername(userDetails.getUsername());
                if (user != null) {
                    session.setAttribute("currentUser", user.getUsername());
                }
            }
        }
    }
