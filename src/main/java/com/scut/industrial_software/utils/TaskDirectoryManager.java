package com.scut.industrial_software.utils;

import com.scut.industrial_software.model.vo.TaskFileInfoVO;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

@Component
public class TaskDirectoryManager {

    private final Path tasksRootPath;

    public TaskDirectoryManager(@Value("${files.tasks.path}") String tasksRootPath) {
        if (!StringUtils.hasText(tasksRootPath)) {
            throw new IllegalStateException("files.tasks.path is required");
        }
        this.tasksRootPath = Paths.get(tasksRootPath).toAbsolutePath().normalize();
    }

    public Path createTaskDirectories(Integer userId, Integer taskId) throws IOException {
        if (userId == null || taskId == null) {
            throw new IllegalArgumentException("userId and taskId are required");
        }
        Path taskRoot = getTaskRoot(userId, taskId);
        Files.createDirectories(taskRoot.resolve("input"));
        Files.createDirectories(taskRoot.resolve("output"));
        Files.createDirectories(taskRoot.resolve("logs"));
        Files.createDirectories(taskRoot.resolve("scripts"));
        return taskRoot;
    }

    public Path getTaskRoot(Integer userId, Integer taskId) {
        if (userId == null || taskId == null) {
            throw new IllegalArgumentException("userId and taskId are required");
        }
        return tasksRootPath.resolve("user_" + userId).resolve("task_" + taskId).normalize();
    }

    public Path getInputDir(Integer userId, Integer taskId) throws IOException {
        Path inputDir = getTaskRoot(userId, taskId).resolve("input").normalize();
        Files.createDirectories(inputDir);
        return inputDir;
    }

    public Path getOutputDir(Integer userId, Integer taskId) throws IOException {
        Path outputDir = getTaskRoot(userId, taskId).resolve("output").normalize();
        Files.createDirectories(outputDir);
        return outputDir;
    }

    public Path resolveFile(Path directory, String fileName) {
        if (directory == null) {
            throw new IllegalArgumentException("directory is required");
        }
        if (!StringUtils.hasText(fileName)) {
            throw new IllegalArgumentException("fileName is required");
        }
        if (fileName.contains("/") || fileName.contains("\\")
                || ".".equals(fileName) || "..".equals(fileName)) {
            throw new IllegalArgumentException("fileName is invalid");
        }

        Path baseDir = directory.toAbsolutePath().normalize();
        Path filePath = baseDir.resolve(fileName).normalize();
        if (!filePath.startsWith(baseDir)) {
            throw new IllegalArgumentException("fileName is invalid");
        }
        return filePath;
    }

    public List<TaskFileInfoVO> listFiles(Path directory) throws IOException {
        if (directory == null || !Files.isDirectory(directory)) {
            return List.of();
        }

        try (Stream<Path> stream = Files.list(directory)) {
            return stream
                    .filter(Files::isRegularFile)
                    .map(this::toTaskFileInfoVO)
                    .sorted(Comparator.comparing(TaskFileInfoVO::getLastModified).reversed())
                    .toList();
        }
    }

    public Path generateRunBat(Integer userId, Integer taskId, String solverExePath) throws IOException {
        if (userId == null || taskId == null) {
            throw new IllegalArgumentException("userId and taskId are required");
        }
        if (!StringUtils.hasText(solverExePath)) {
            throw new IllegalArgumentException("solverExePath is required");
        }

        Path inputDir = getInputDir(userId, taskId);
        Path batFile = inputDir.resolve("run.bat");
        String content = "@echo off\r\n"
                + "copy \""+ solverExePath +"/INSIDES_Simulink.cpp"+" \"%~dp0\"  >nul\r\n"
                + "@echo off\r\n"
                + "copy \""+ solverExePath +"/INSIDES_Simulink.mexw64"+" \"%~dp0\"  >nul\r\n"
                + "@echo off\r\n"
                + "copy \""+ solverExePath +"/tdy_template.xml"+" \"%~dp0\"  >nul\r\n"
                + "Path=" + solverExePath + ";%~dp0\r\n"
                + "thudynamics main.ins";
        Files.writeString(batFile, content, StandardCharsets.UTF_8);
        return batFile;
    }

    public Path generateMaixiRunBat(Integer userId, Integer taskId, String maixiWorkDir,
                                    String maixiBatName, Integer ompThreads) throws IOException {
        if (userId == null || taskId == null) {
            throw new IllegalArgumentException("userId and taskId are required");
        }
        if (!StringUtils.hasText(maixiWorkDir)) {
            throw new IllegalArgumentException("maixiWorkDir is required");
        }
        if (!StringUtils.hasText(maixiBatName)) {
            throw new IllegalArgumentException("maixiBatName is required");
        }
        int threads = ompThreads == null ? 8 : ompThreads;
        if (threads <= 0) {
            throw new IllegalArgumentException("ompThreads must be greater than 0");
        }

        String workDir = normalizeBatchValue(maixiWorkDir, "maixiWorkDir").replace('/', '\\');
        String batName = normalizeBatchValue(maixiBatName, "maixiBatName");
        if (batName.contains("/") || batName.contains("\\")) {
            throw new IllegalArgumentException("maixiBatName must be a file name");
        }

        Path inputDir = getInputDir(userId, taskId);
        Path batFile = inputDir.resolve("run.bat");
        String content = "@echo off\r\n"
                + "chcp 65001 >nul\r\n"
                + "setlocal\r\n"
                + "set \"MAIXI_WORK_DIR=" + workDir + "\"\r\n"
                + "set \"MAIXI_BAT=" + batName + "\"\r\n"
                + "set \"INPUT_FILE=%~dp0main.mx\"\r\n"
                + "if not exist \"%INPUT_FILE%\" set \"INPUT_FILE=%~dp0main.k\"\r\n"
                + "if not exist \"%INPUT_FILE%\" (\r\n"
                + "  echo Maixi input file not found: main.mx or main.k\r\n"
                + "  exit /b 2\r\n"
                + ")\r\n"
                + "if not exist \"%MAIXI_WORK_DIR%\\%MAIXI_BAT%\" (\r\n"
                + "  echo Maixi solver not found: %MAIXI_WORK_DIR%\\%MAIXI_BAT%\r\n"
                + "  exit /b 3\r\n"
                + ")\r\n"
                + "pushd \"%MAIXI_WORK_DIR%\"\r\n"
                + "call \"%MAIXI_BAT%\" -f \"%INPUT_FILE%\" -omp " + threads + "\r\n"
                + "set \"EXIT_CODE=%ERRORLEVEL%\"\r\n"
                + "popd\r\n"
                + "exit /b %EXIT_CODE%\r\n";
        Files.writeString(batFile, content, StandardCharsets.UTF_8);
        return batFile;
    }

    public Path generateSanyiRunBat(Integer userId, Integer taskId, Integer ompThreads) throws IOException {
        if (userId == null || taskId == null) {
            throw new IllegalArgumentException("userId and taskId are required");
        }
        int threads = ompThreads == null ? 8 : ompThreads;
        if (threads <= 0) {
            throw new IllegalArgumentException("ompThreads must be greater than 0");
        }

        Path inputDir = getInputDir(userId, taskId);
        Path batFile = inputDir.resolve("run.bat");
        String content = "@echo off\r\n"
                + "if not defined SANYI_SOLVER_EXE (\r\n"
                + "  echo SANYI_SOLVER_EXE is not defined.\r\n"
                + "  exit /b 2\r\n"
                + ")\r\n"
                + "set OMP_NUM_THREADS=" + threads + "\r\n"
                + "cd /d \"%~dp0\"\r\n"
                + "if not exist main.pc (\r\n"
                + "  echo Error: input file main.pc doesn't exist.\r\n"
                + "  exit /b 2\r\n"
                + ")\r\n"
                + "\"%SANYI_SOLVER_EXE%\" \"main.pc\"\r\n"
                + "exit /b %errorlevel%\r\n";
        Files.writeString(batFile, content, StandardCharsets.UTF_8);
        return batFile;
    }

    public String formatFileSize(long fileSize) {
        if (fileSize < 1024) {
            return fileSize + " B";
        }
        double kb = fileSize / 1024.0;
        if (kb < 1024) {
            return String.format("%.1f KB", kb);
        }
        double mb = kb / 1024.0;
        if (mb < 1024) {
            return String.format("%.1f MB", mb);
        }
        return String.format("%.1f GB", mb / 1024.0);
    }

    private String normalizeBatchValue(String value, String fieldName) {
        String trimmed = value == null ? "" : value.trim();
        if (!StringUtils.hasText(trimmed) || trimmed.contains("\"")
                || trimmed.contains("\r") || trimmed.contains("\n")) {
            throw new IllegalArgumentException(fieldName + " is invalid");
        }
        return trimmed;
    }

    private TaskFileInfoVO toTaskFileInfoVO(Path path) {
        try {
            TaskFileInfoVO fileInfo = new TaskFileInfoVO();
            long fileSize = Files.size(path);
            fileInfo.setFileName(path.getFileName().toString());
            fileInfo.setFileSize(fileSize);
            fileInfo.setFileSizeDisplay(formatFileSize(fileSize));
            fileInfo.setLastModified(LocalDateTime.ofInstant(
                    Files.getLastModifiedTime(path).toInstant(),
                    ZoneId.systemDefault()
            ));
            return fileInfo;
        } catch (IOException ex) {
            throw new IllegalStateException("读取任务文件信息失败", ex);
        }
    }
}

