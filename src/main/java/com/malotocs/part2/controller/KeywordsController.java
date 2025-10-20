package com.malotocs.part2.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.malotocs.part2.domain.entity.Part2KeyWords;
import com.malotocs.part2.domain.service.KeywordsGenerator;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/keywords")
@RequiredArgsConstructor
public class KeywordsController {
    private final KeywordsGenerator keywordsGenerator;

    @PostMapping("/generate")
    public Part2KeyWords generate(/*@RequestBody KeywordsGenerateRequest req*/) throws JsonProcessingException {
//        int count = (req.getCount() == null || req.getCount() <= 0) ? 3 : Math.min(req.getCount(), 10);
        return keywordsGenerator.generate();
    }
    @GetMapping("/check")
    public String check(){
        Part2KeyWords last = keywordsGenerator.peekLst();
        return last.toString();
    }

}
