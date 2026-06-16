package com.scut.industrial_software.model.vo;

import com.scut.industrial_software.model.entity.ModTasks;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 管理端任务监控列表项。
 */
@Data
public class MonitorTaskItemVO {

    private String taskId;

    private String taskName;

    private Integer serverId;

    private String serverName;

    private String type;

    private Integer priority;

    private Integer cpuCoreNeed;

    private Integer memoryNeed;

    private String status;

    private Integer progress;

    private LocalDateTime queueTime;

    private LocalDateTime startTime;

    private LocalDateTime endTime;

    private Long waitDurationSeconds;

    private Long runDurationSeconds;

    private String errorMsg;

    public static MonitorTaskItemVO from(ModTasks task) {
        MonitorTaskItemVO vo = new MonitorTaskItemVO();
        vo.setTaskId("task_" + task.getTaskId());
        vo.setTaskName(task.getTaskName());
        vo.setServerId(task.getServerId());
        vo.setServerName(task.getServerName());
        vo.setType(task.getType());
        vo.setPriority(task.getPriority());
        vo.setCpuCoreNeed(task.getCpuCoreNeed());
        vo.setMemoryNeed(task.getMemoryNeed());
        vo.setStatus(task.getStatus());
        vo.setProgress(task.getProgress());
        vo.setQueueTime(task.getQueueTime());
        vo.setStartTime(task.getStartTime());
        vo.setEndTime(task.getEndTime());
        vo.setWaitDurationSeconds(task.getWaitDurationSeconds());
        vo.setRunDurationSeconds(task.getRunDurationSeconds());
        vo.setErrorMsg(task.getErrorMsg());
        return vo;
    }
}

