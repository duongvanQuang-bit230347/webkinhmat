package com.eyewear.shop.controller;

import com.eyewear.shop.dto.DashboardReport;
import com.eyewear.shop.service.DashboardReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/dashboard")
@RequiredArgsConstructor
public class DashboardReportController {
    private final DashboardReportService reportService;

    @GetMapping("/report")
    public ResponseEntity<DashboardReport> report(
            @RequestParam(name = "from", required = false) String from,
            @RequestParam(name = "to", required = false) String to) {
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(reportService.report(from, to));
    }
}