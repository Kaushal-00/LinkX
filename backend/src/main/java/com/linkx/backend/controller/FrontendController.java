package com.linkx.backend.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class FrontendController {

    @GetMapping({
            "/login",
            "/register",
            "/dashboard",
            "/profile",
            "/links/{id}/analytics"
    })
    public String forwardToFrontend() {

        return "forward:/index.html";
    }
}