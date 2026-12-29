package com.huntingtoncare.education;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/education")
public class EducationController {
    private final EducationContentService content;

    public EducationController(EducationContentService content) { this.content = content; }

    @GetMapping
    public List<EducationContentService.EducationArticle> list(@RequestParam(defaultValue = "en") String language) {
        return content.list(language);
    }
}