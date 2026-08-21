package com.mecanico.application.services;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.io.File;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

@Service
public class DatabaseBackupService {

    @Value("${spring.datasource.url}")
    private String datasourceUrl;

    @Value("${spring.datasource.username}")
    private String username;

    @Value("${spring.datasource.password}")
    private String password;

    @Value("${backup.directory:backups}")
    private String backupDirectory;

    @Scheduled(cron = "0 0 17 * * *")
    public void createDailyBackup() {
        try {
            backupDatabase();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public File backupDatabase() throws Exception {

        String databaseName = extractDatabaseName(datasourceUrl);

        File backupDir = new File(backupDirectory);
        if (!backupDir.exists()) {
            backupDir.mkdirs();
        }

        String date =
                LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));

        File backupFile =
                new File(backupDir,
                        databaseName + "-" + date + ".sql");

        ProcessBuilder processBuilder = new ProcessBuilder(
                "mysqldump",
                "--single-transaction",
                "--routines",
                "--triggers",
                "--events",
                "-u" + username,
                "-p" + password,
                databaseName
        );

        processBuilder.redirectOutput(backupFile);
        processBuilder.redirectError(ProcessBuilder.Redirect.INHERIT);

        Process process = processBuilder.start();

        int exitCode = process.waitFor();

        if (exitCode != 0) {
            throw new RuntimeException(
                    "Database backup failed. Exit code: " + exitCode);
        }

        return backupFile;
    }

    private String extractDatabaseName(String jdbcUrl) {

        String url = jdbcUrl;

        if (url.contains("?")) {
            url = url.substring(0, url.indexOf('?'));
        }

        return url.substring(url.lastIndexOf('/') + 1);
    }
}
