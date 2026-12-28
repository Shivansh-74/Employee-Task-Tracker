package com.tracker.service;
import com.tracker.entity.Task;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class ExportService {
    private static final DateTimeFormatter DT = DateTimeFormatter.ofPattern("dd-MMM-yyyy HH:mm");
    private static final DateTimeFormatter D = DateTimeFormatter.ofPattern("dd-MMM-yyyy");

    public byte[] tasksToExcel(List<Task> tasks) throws IOException {
        try (Workbook wb = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sh = wb.createSheet("Task Report");
            CellStyle head = wb.createCellStyle();
            head.setFillForegroundColor(IndexedColors.ROYAL_BLUE.getIndex());
            head.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            Font f = wb.createFont(); f.setBold(true); f.setColor(IndexedColors.WHITE.getIndex()); head.setFont(f);

            String[] cols = {"#", "Task", "Project", "Employee", "Priority", "Status", "Assigned", "Due Date",
                    "Task Done", "Testing Done", "Commit Done", "Hold (hrs)", "Aging (days)", "Aging Bucket", "Overdue"};
            Row h = sh.createRow(0);
            for (int i = 0; i < cols.length; i++) { Cell c = h.createCell(i); c.setCellValue(cols[i]); c.setCellStyle(head); }

            int r = 1;
            for (Task t : tasks) {
                Row row = sh.createRow(r);
                int i = 0;
                row.createCell(i++).setCellValue(r);
                row.createCell(i++).setCellValue(t.getTitle());
                row.createCell(i++).setCellValue(t.getProject().getName());
                row.createCell(i++).setCellValue(t.getAssignedTo() == null ? "" : t.getAssignedTo().getFullName());
                row.createCell(i++).setCellValue(t.getPriority().getLabel());
                row.createCell(i++).setCellValue(t.getStatus().getLabel());
                row.createCell(i++).setCellValue(dt(t.getAssignedAt()));
                row.createCell(i++).setCellValue(t.getDueDate() == null ? "" : D.format(t.getDueDate()));
                row.createCell(i++).setCellValue(dt(t.getTaskDoneAt()));
                row.createCell(i++).setCellValue(dt(t.getTestingDoneAt()));
                row.createCell(i++).setCellValue(dt(t.getCommitDoneAt()));
                row.createCell(i++).setCellValue(Math.round(t.getTotalHoldMinutes() / 6.0) / 10.0);
                row.createCell(i++).setCellValue(t.getAgingDays());
                row.createCell(i++).setCellValue(t.getAgingBucket());
                row.createCell(i).setCellValue(t.isOverdue() ? "Yes" : "No");
                r++;
            }
            for (int i = 0; i < cols.length; i++) sh.autoSizeColumn(i);
            sh.createFreezePane(0, 1);
            wb.write(out);
            return out.toByteArray();
        }
    }
    private String dt(LocalDateTime d) { return d == null ? "" : DT.format(d); }
}
