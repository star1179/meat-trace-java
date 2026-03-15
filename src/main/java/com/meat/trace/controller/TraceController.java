package com.meat.trace.controller;

import com.meat.trace.service.TraceService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class TraceController {
    private final TraceService traceService;

    public TraceController(TraceService traceService) {
        this.traceService = traceService;
    }

    @GetMapping("/")
    public String index() {
        return "index"; // index.html 파일을 보여줌
    }

    @PostMapping("/api/trace")
    public String startTrace(@RequestParam("traceNo") String traceNo) {
        traceService.runTrace(traceNo);
        return "redirect:/?success=true"; // 작업 후 메인으로 리다이렉트
    }
}