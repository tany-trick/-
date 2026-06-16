package com.scut.industrial_software.model.vo;

import com.scut.industrial_software.model.entity.ModTasks;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ModTasksVO {

    private String taskId;

    private String task_name;

    private String creator;

    private String simulationStage;

    private String type;

    private String computerResource;

    private Integer priority;

    private LocalDateTime creation_time;

    private LocalDateTime queueTime;

    private LocalDateTime startTime;

    private LocalDateTime endTime;

    private String status;

    private Long waitDurationSeconds;

    private Long runDurationSeconds;

    public ModTasksVO(ModTasks modTasks) {
        this.taskId = String.format("task_%d",modTasks.getTaskId());
        this.task_name = modTasks.getTaskName();
        this.creator = modTasks.getCreator();
        this.simulationStage = modTasks.getSimulationStage();
        this.type = modTasks.getType();
        this.computerResource = modTasks.getComputeResource();
        this.priority = modTasks.getPriority();
        this.creation_time = modTasks.getCreationTime();
        this.queueTime = modTasks.getQueueTime();
        this.startTime = modTasks.getStartTime();
        this.endTime = modTasks.getEndTime();
        this.status = modTasks.getStatus();
        this.waitDurationSeconds = modTasks.getWaitDurationSeconds();
        this.runDurationSeconds = modTasks.getRunDurationSeconds();
    }
}
