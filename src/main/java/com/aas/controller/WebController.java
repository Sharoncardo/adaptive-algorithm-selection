package com.aas.controller;

import com.aas.service.experiment.ExperimentService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@Controller
@RequiredArgsConstructor
public class WebController {

    private final ExperimentService experimentService;

    @GetMapping("/")
    public String index(Model model) {
        model.addAttribute("pageTitle", "AAS - Adaptive Optimization via Automated Algorithm Selection");
        return "index";
    }

    @GetMapping("/history")
    public String history(Model model) {
        model.addAttribute("pageTitle", "Experiment History - AAS");
        model.addAttribute("experiments", experimentService.getAllExperiments());
        return "history";
    }

    @GetMapping("/rules")
    public String rules(Model model) {
        model.addAttribute("pageTitle", "Algorithm Selection Rules & Theory - AAS");
        return "rules";
    }
}
