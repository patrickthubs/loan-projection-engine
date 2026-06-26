package za.co.patrick.loanprojection.application;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.springframework.stereotype.Service;
import za.co.patrick.loanprojection.api.ExportFormat;
import za.co.patrick.loanprojection.api.LoanProjectionDetailResponse;
import za.co.patrick.loanprojection.api.ProjectionExportOptions;
import za.co.patrick.loanprojection.api.ScheduleEntryResponse;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.text.DecimalFormat;
import java.util.List;
import java.time.format.DateTimeFormatter;

@Service
public class ProjectionExportService {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE;
    private static final DecimalFormat MONEY_FORMAT = new DecimalFormat("#,##0.00");
    private static final float PDF_LEFT_MARGIN = 40f;
    private static final float PDF_TOP_MARGIN = 780f;
    private static final float PDF_LINE_HEIGHT = 16f;
    private static final int PDF_SCHEDULE_ROWS_PER_PAGE = 24;

    public byte[] export(LoanProjectionDetailResponse projection, ExportFormat format, ProjectionExportOptions options) {
        return switch (format) {
            case CSV -> toCsv(projection, options).getBytes(StandardCharsets.UTF_8);
            case PDF -> toPdf(projection, options);
        };
    }

    private String toCsv(LoanProjectionDetailResponse projection, ProjectionExportOptions options) {
        StringBuilder builder = new StringBuilder();
        if (options.includeSummary()) {
            builder.append("projectionId,principal,annualInterestRate,repaymentFrequency,periodicInstallment,totalRepayment,totalInterest,totalFees,totalExtraPayments,payoffDate")
                    .append(System.lineSeparator());
            var summary = projection.summary();
            builder.append(summary.projectionId()).append(',')
                    .append(summary.principal()).append(',')
                    .append(summary.annualInterestRate()).append(',')
                    .append(summary.repaymentFrequency()).append(',')
                    .append(summary.periodicInstallment()).append(',')
                    .append(summary.totalRepayment()).append(',')
                    .append(summary.totalInterest()).append(',')
                    .append(summary.totalFees()).append(',')
                    .append(summary.totalExtraPayments()).append(',')
                    .append(summary.projectedPayoffDate())
                    .append(System.lineSeparator());
        }

        if (options.includeSchedule()) {
            if (options.includeSummary()) {
                builder.append(System.lineSeparator());
            }
            builder.append("installmentNumber,paymentDate,appliedAnnualInterestRate,openingBalance,scheduledPaymentAmount,extraPaymentAmount,totalPaymentAmount,principalPortion,interestPortion,closingBalance")
                    .append(System.lineSeparator());
            for (ScheduleEntryResponse entry : filteredSchedule(projection.schedule(), options)) {
                builder.append(entry.installmentNumber()).append(',')
                        .append(entry.paymentDate()).append(',')
                        .append(entry.appliedAnnualInterestRate()).append(',')
                        .append(entry.openingBalance()).append(',')
                        .append(entry.scheduledPaymentAmount()).append(',')
                        .append(entry.extraPaymentAmount()).append(',')
                        .append(entry.totalPaymentAmount()).append(',')
                        .append(entry.principalPortion()).append(',')
                        .append(entry.interestPortion()).append(',')
                        .append(entry.closingBalance())
                        .append(System.lineSeparator());
            }
        }
        return builder.toString();
    }

    private byte[] toPdf(LoanProjectionDetailResponse projection, ProjectionExportOptions options) {
        try (PDDocument document = new PDDocument(); ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            List<ScheduleEntryResponse> schedule = filteredSchedule(projection.schedule(), options);
            addSummaryPage(document, projection, options, schedule);
            if (options.includeSchedule()) {
                addSchedulePages(document, schedule);
            }

            document.save(outputStream);
            return outputStream.toByteArray();
        } catch (IOException exception) {
            throw new IllegalStateException("Unable to export loan projection document.", exception);
        }
    }

    private void addSummaryPage(
            PDDocument document,
            LoanProjectionDetailResponse projection,
            ProjectionExportOptions options,
            List<ScheduleEntryResponse> schedule
    ) throws IOException {
        PDPage page = new PDPage();
        document.addPage(page);

        try (PDPageContentStream contentStream = new PDPageContentStream(document, page)) {
            contentStream.beginText();
            contentStream.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD), 16);
            contentStream.newLineAtOffset(PDF_LEFT_MARGIN, PDF_TOP_MARGIN);
            writeLine(contentStream, "Loan Projection Report");
            contentStream.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), 11);
            writeLine(contentStream, "Projection ID: " + projection.summary().projectionId());
            writeLine(contentStream, "Generated for Swagger-first backend validation");
            writeLine(contentStream, "");

            if (options.includeSummary()) {
                contentStream.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD), 12);
                writeLine(contentStream, "Summary");
                contentStream.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), 11);
                writeLine(contentStream, "Principal: " + money(projection.summary().principal()));
                writeLine(contentStream, "Repayment Frequency: " + projection.summary().repaymentFrequency());
                writeLine(contentStream, "Periodic Installment: " + money(projection.summary().periodicInstallment()));
                writeLine(contentStream, "Total Repayment: " + money(projection.summary().totalRepayment()));
                writeLine(contentStream, "Total Interest: " + money(projection.summary().totalInterest()));
                writeLine(contentStream, "Total Fees: " + money(projection.summary().totalFees()));
                writeLine(contentStream, "Total Extra Payments: " + money(projection.summary().totalExtraPayments()));
                writeLine(contentStream, "Projected Payoff Date: " + DATE_FORMATTER.format(projection.summary().projectedPayoffDate()));
                writeLine(contentStream, "");
            }

            if (options.includeSchedule()) {
                contentStream.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD), 12);
                writeLine(contentStream, "Schedule Snapshot");
                contentStream.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), 11);
                writeLine(contentStream, "Filtered rows: " + schedule.size());
                if (!schedule.isEmpty()) {
                    ScheduleEntryResponse first = schedule.getFirst();
                    ScheduleEntryResponse last = schedule.getLast();
                    writeLine(contentStream, "First row: installment %s on %s".formatted(first.installmentNumber(), DATE_FORMATTER.format(first.paymentDate())));
                    writeLine(contentStream, "Last row: installment %s on %s".formatted(last.installmentNumber(), DATE_FORMATTER.format(last.paymentDate())));
                }
            }

            contentStream.endText();
        }
    }

    private void addSchedulePages(PDDocument document, List<ScheduleEntryResponse> schedule) throws IOException {
        for (int start = 0; start < schedule.size(); start += PDF_SCHEDULE_ROWS_PER_PAGE) {
            PDPage page = new PDPage();
            document.addPage(page);
            try (PDPageContentStream contentStream = new PDPageContentStream(document, page)) {
                contentStream.beginText();
                contentStream.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD), 12);
                contentStream.newLineAtOffset(PDF_LEFT_MARGIN, PDF_TOP_MARGIN);
                writeLine(contentStream, "Schedule");
                contentStream.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), 9);
                writeLine(contentStream, "No | Date | Rate | Payment | Principal | Interest | Balance");
                int end = Math.min(start + PDF_SCHEDULE_ROWS_PER_PAGE, schedule.size());
                for (int index = start; index < end; index++) {
                    ScheduleEntryResponse entry = schedule.get(index);
                    writeLine(contentStream, "%s | %s | %s | %s | %s | %s | %s".formatted(
                            entry.installmentNumber(),
                            DATE_FORMATTER.format(entry.paymentDate()),
                            entry.appliedAnnualInterestRate(),
                            money(entry.totalPaymentAmount()),
                            money(entry.principalPortion()),
                            money(entry.interestPortion()),
                            money(entry.closingBalance())
                    ));
                }
                contentStream.endText();
            }
        }
    }

    private List<ScheduleEntryResponse> filteredSchedule(List<ScheduleEntryResponse> schedule, ProjectionExportOptions options) {
        return schedule.stream()
                .filter(entry -> options.fromInstallment() == null || entry.installmentNumber() >= options.fromInstallment())
                .filter(entry -> options.toInstallment() == null || entry.installmentNumber() <= options.toInstallment())
                .toList();
    }

    private void writeLine(PDPageContentStream contentStream, String line) throws IOException {
        contentStream.showText(line);
        contentStream.newLineAtOffset(0, -PDF_LINE_HEIGHT);
    }

    private String money(java.math.BigDecimal value) {
        return MONEY_FORMAT.format(value);
    }
}
