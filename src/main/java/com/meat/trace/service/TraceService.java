package com.meat.trace.service;

import org.springframework.stereotype.Service;

@Service
public class TraceService {
    public void runTrace(String traceNo) {
        // 여기에 우리가 완성했던 셀레니움 + 크롭 로직이 들어갈 예정입니다.
        System.out.println("서비스에서 이력번호 처리 시작: " + traceNo);
    }
}