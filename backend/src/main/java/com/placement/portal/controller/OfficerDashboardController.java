package com.placement.portal.controller;

import com.placement.portal.dto.OfficerDashboardResponse;
import com.placement.portal.service.OfficerDashboardService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/officer")
public class OfficerDashboardController {
    private final OfficerDashboardService dashboard;
    public OfficerDashboardController(OfficerDashboardService dashboard) {
        this.dashboard = dashboard;
    }
    @GetMapping("/dashboard")
    public OfficerDashboardResponse dashboard() {
        return dashboard.summary();
    }
}
