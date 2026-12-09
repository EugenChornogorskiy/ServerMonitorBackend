package server.monitor.backend.controllers;

import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import server.monitor.backend.Printer;
import server.monitor.backend.db.productFiles.ProductFile;
import server.monitor.backend.models.ProductFileInfo;
import server.monitor.backend.services.ProductCsvService;
import server.monitor.backend.services.ProductFileService;
import server.monitor.backend.shared.dto.ResponseDto;
import server.monitor.backend.shared.enums.SuccessCode;

import java.io.IOException;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.List;

@RestController
@RequestMapping("/product")
public class ProductFilesController {
    public Printer printer;
    private final ProductFileService productFileService;
    private final ProductCsvService productCsvService;
    public ProductFilesController(Printer printer, ProductFileService productFileService, ProductCsvService productCsvService) {
        this.printer = printer;
        this.productFileService = productFileService;
        this.productCsvService = productCsvService;
    }
    @GetMapping(value = "/export", produces = "text/csv")
    public ResponseEntity<byte[]> exportCsv() {
        byte[] body = productCsvService.exportCsv().getBytes(StandardCharsets.UTF_8);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"products.csv\"")
                .contentType(new MediaType("text", "csv", StandardCharsets.UTF_8))
                .body(body);
    }
    @PostMapping(value = "/{id}/files", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ResponseDto<ProductFileInfo>> uploadFile(@PathVariable long id, @RequestParam("file") MultipartFile file) throws IOException {
        ProductFileInfo info = productFileService.upload(id, file);
        return ResponseEntity.created(URI.create("/product/files/" + info.id()))
                .body(new ResponseDto<>(SuccessCode.RESOURCE_CREATED, "Successfully uploaded", info));
    }

    @GetMapping("/{id}/files")
    public ResponseDto<List<ProductFileInfo>> listFiles(@PathVariable long id) {
        return new ResponseDto<>(SuccessCode.RESPONSE_SUCCESSFUL, "Successfully fetched", productFileService.list(id));
    }

    @GetMapping("/files/{fileId}")
    public ResponseEntity<byte[]> downloadFile(@PathVariable long fileId) {
        ProductFile file = productFileService.download(fileId);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(file.getContentType()))
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment()
                                .filename(file.getFileName(), StandardCharsets.UTF_8)
                                .build().toString())
                .body(file.getData());
    }
}
