package com.servicehub.api.web;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class InfoController {

    @GetMapping("/api/v1/info")
    public ApiInfo info() {
        return new ApiInfo("ServiceHub API", "1.0.0", "OK", "Cadastro de serviços, contratação e avaliação.");
    }

    public record ApiInfo(String name, String version, String status, String description) {}
}
