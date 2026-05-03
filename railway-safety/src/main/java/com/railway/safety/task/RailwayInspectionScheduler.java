package com.railway.safety.task;

import com.railway.safety.service.RailwayInspectionService;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class RailwayInspectionScheduler {

    private final RailwayInspectionService inspectionService;

    @Scheduled(cron = "0 0 0 * * ?")
    public void generateInspectionTasks() {
        inspectionService.generateTasksForToday();
    }
}
