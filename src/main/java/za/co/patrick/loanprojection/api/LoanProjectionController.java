package za.co.patrick.loanprojection.api;

import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import za.co.patrick.loanprojection.application.LoanProjectionFacade;
import za.co.patrick.loanprojection.application.ProjectionExportService;

import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/loan-projections")
public class LoanProjectionController {

    private final LoanProjectionFacade loanProjectionFacade;
    private final ProjectionExportService projectionExportService;

    public LoanProjectionController(LoanProjectionFacade loanProjectionFacade, ProjectionExportService projectionExportService) {
        this.loanProjectionFacade = loanProjectionFacade;
        this.projectionExportService = projectionExportService;
    }

    @PostMapping
    ResponseEntity<LoanProjectionSummaryResponse> createProjection(@Valid @RequestBody CreateLoanProjectionRequest request) {
        LoanProjectionSummaryResponse response = loanProjectionFacade.createProjection(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{projectionId}")
                .buildAndExpand(response.projectionId())
                .toUri();
        return ResponseEntity.created(location).body(response);
    }

    @GetMapping("/{projectionId}")
    LoanProjectionDetailResponse getProjection(@PathVariable UUID projectionId) {
        return loanProjectionFacade.getProjection(projectionId);
    }

    @GetMapping("/{projectionId}/schedule")
    List<ScheduleEntryResponse> getSchedule(@PathVariable UUID projectionId) {
        return loanProjectionFacade.getSchedule(projectionId);
    }

    @GetMapping("/{projectionId}/export")
    ResponseEntity<byte[]> exportProjection(
            @PathVariable UUID projectionId,
            @RequestParam(defaultValue = "CSV") ExportFormat format,
            @RequestParam(defaultValue = "true") boolean includeSummary,
            @RequestParam(defaultValue = "true") boolean includeSchedule,
            @RequestParam(required = false) Integer fromInstallment,
            @RequestParam(required = false) Integer toInstallment
    ) {
        LoanProjectionDetailResponse projection = loanProjectionFacade.getProjection(projectionId);
        ProjectionExportOptions options = new ProjectionExportOptions(includeSummary, includeSchedule, fromInstallment, toInstallment);
        byte[] content = projectionExportService.export(projection, format, options);
        String filename = "loan-projection-%s.%s".formatted(projectionId, format.fileExtension());
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"%s\"".formatted(filename))
                .contentType(MediaType.parseMediaType(format.mediaType()))
                .body(content);
    }

    @PostMapping("/compare")
    List<ScenarioComparisonResponse> compare(@Valid @RequestBody CompareLoanProjectionsRequest request) {
        return loanProjectionFacade.compare(request);
    }
}
