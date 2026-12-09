package vn.iotstar.controller.api;

import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import vn.iotstar.model.Response;
import vn.iotstar.service.IStorageService;

@RestController
@RequestMapping("/api/upload")
public class FileUploadController {

    private final IStorageService storageService;

    public FileUploadController(IStorageService storageService) {
        this.storageService = storageService;
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> uploadFile(@RequestParam("file") MultipartFile file) {
        if (file == null || file.isEmpty()) {
            return new ResponseEntity<>(new Response(false, "File rỗng", null), HttpStatus.BAD_REQUEST);
        }
        String filename = storageService.getStorageFilename(file, UUID.randomUUID().toString());
        storageService.store(file, filename);
        return new ResponseEntity<>(new Response(true, "Upload thành công", filename), HttpStatus.OK);
    }
}