package com.minilrs.controller;

import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/xapi/about")
public class AboutController {

  @GetMapping
  public Map<String, List<String>> about() {
    return Map.of("version", List.of("1.0.3"));
  }
}
