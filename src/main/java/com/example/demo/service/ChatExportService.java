    package com.example.demo.service;

    import com.example.demo.model.Message;
    import org.apache.poi.ss.usermodel.Row;
    import org.apache.poi.ss.usermodel.Sheet;
    import org.apache.poi.ss.usermodel.Workbook;
    import org.apache.poi.xssf.usermodel.XSSFWorkbook;
    import org.springframework.stereotype.Service;

    import java.io.ByteArrayOutputStream;
    import java.io.IOException;
    import java.time.LocalDateTime;
    import java.time.format.DateTimeFormatter;
    import java.util.List;
    import java.util.stream.Collectors;

    @Service
    public class ChatExportService {
        public byte[] exportChatToExcel(List<Message> messages) throws IOException {

            Workbook workbook = new XSSFWorkbook();
            Sheet sheet = workbook.createSheet("Chat History");

            Row headerRow = sheet.createRow(0);
            headerRow.createCell(0).setCellValue("Дата");
            headerRow.createCell(1).setCellValue("Отправитель");
            headerRow.createCell(2).setCellValue("Сообщение");

            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm dd.MM.yyyy");

            int rowNum = 1;
            for (Message message : messages) {
                Row row = sheet.createRow(rowNum++);

                String timestamp = "Нет данных";
                if (message.getTimestamp() != null) {
                    try {
                        timestamp = message.getTimestamp().format(formatter);
                    } catch (Exception e) {
                        timestamp = "Ошибка формата даты: " + e.getMessage();
                    }
                }

                row.createCell(0).setCellValue(timestamp);
                row.createCell(1).setCellValue(message.getSenderUser().getUsername());
                row.createCell(2).setCellValue(message.getContent());
            }

            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            workbook.write(outputStream);
            workbook.close();

            return outputStream.toByteArray();
        }

        public byte[] exportChatHistoryWithinTimeFrame(List<Message> messages, LocalDateTime startDate, LocalDateTime endDate) throws IOException {
            List<Message> filteredMessages = messages.stream()
                    .filter(message -> {
                        LocalDateTime timestamp = message.getTimestamp();
                        return timestamp != null && !timestamp.isBefore(startDate) && !timestamp.isAfter(endDate);
                    })
                    .collect(Collectors.toList());

            return exportChatToExcel(filteredMessages);
        }


    }
