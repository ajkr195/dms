package com.navatech.dms.controller.web;

import com.navatech.dms.dto.UserRegistrationDto;
import com.navatech.dms.exception.BusinessValidationException;
import com.navatech.dms.service.AppDomainService;
import com.navatech.dms.service.AppUserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
@RequiredArgsConstructor
public class AuthWebController {

    private final AppDomainService domainService;
    private final AppUserService userService;

    @GetMapping("/")
    public String rootRedirect() {
        return "redirect:/dashboard";
    }

    @GetMapping("/login")
    public String loginPage(Model model) {
        model.addAttribute("domains", domainService.findAllDomains());
        if (!model.containsAttribute("registrationDto")) {
            model.addAttribute("registrationDto", new UserRegistrationDto());
        }
        return "login";
    }

    @PostMapping("/register")
    public String registerUser(@Valid @ModelAttribute("registrationDto") UserRegistrationDto dto,
                               BindingResult bindingResult,
                               Model model) {
        model.addAttribute("domains", domainService.findAllDomains());
        if (bindingResult.hasErrors()) {
            model.addAttribute("openRegisterModal", true);
            return "login";
        }
        try {
            userService.registerNewUser(dto);
            model.addAttribute("registrationSuccess",
                    "Registration submitted! Your account is pending SuperUser activation before you can sign in.");
            model.addAttribute("registrationDto", new UserRegistrationDto());
            return "login";
        } catch (BusinessValidationException ex) {
            model.addAttribute("registrationErrors", ex.getErrors());
            model.addAttribute("openRegisterModal", true);
            return "login";
        }
    }
}
