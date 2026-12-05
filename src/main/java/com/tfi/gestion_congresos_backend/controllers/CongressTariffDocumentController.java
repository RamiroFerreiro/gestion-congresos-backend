package com.tfi.gestion_congresos_backend.controllers;

import java.io.IOException;
import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import com.tfi.gestion_congresos_backend.services.impl.TariffDocumentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/congresses/{code}/tariff-document")
@RequiredArgsConstructor
@PreAuthorize("isAuthenticated()")
@Tag(name = "PDF de aranceles")
public class CongressTariffDocumentController {
    private final TariffDocumentService service;

    @Operation(summary = "Subir o reemplazar PDF de aranceles", description = "Administrador del congreso o superadministrador. Multipart con campo file; PDF con al menos una página, máximo 10 MiB. Disponible solo para congresos pagos.")
    @ApiResponses({@ApiResponse(responseCode="204", description="Documento guardado"), @ApiResponse(responseCode="400", description="PDF vacío, inválido, protegido o congreso gratuito"), @ApiResponse(responseCode="401", description="No autenticado"), @ApiResponse(responseCode="403", description="Sin permisos o institución incompleta"), @ApiResponse(responseCode="404", description="Congreso inexistente"), @ApiResponse(responseCode="413", description="Archivo demasiado grande"), @ApiResponse(responseCode="500", description="Error de almacenamiento")})
    @PutMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Void> put(@PathVariable String code, @Parameter(description="PDF de hasta 10 MiB", required=true, content=@Content(mediaType="application/pdf", schema=@Schema(type="string", format="binary"))) @RequestPart("file") MultipartFile file) throws IOException {
        service.put(code, file);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Consultar o descargar PDF", description = "Participantes activos y administradores autorizados. download=true devuelve attachment; por defecto inline. Requiere bearer token.")
    @ApiResponses({@ApiResponse(responseCode="200", description="Archivo PDF", content=@Content(mediaType="application/pdf", schema=@Schema(type="string", format="binary"))), @ApiResponse(responseCode="401", description="No autenticado"), @ApiResponse(responseCode="403", description="Sin permisos o institución incompleta"), @ApiResponse(responseCode="404", description="Congreso o archivo inexistente")})
    @GetMapping(produces = MediaType.APPLICATION_PDF_VALUE)
    public ResponseEntity<Resource> get(@PathVariable String code, @RequestParam(defaultValue="false") boolean download) throws IOException {
        Resource document = service.get(code);
        ContentDisposition disposition = (download ? ContentDisposition.attachment() : ContentDisposition.inline()).filename("aranceles.pdf").build();
        return ResponseEntity.ok().contentType(MediaType.APPLICATION_PDF).header(HttpHeaders.CONTENT_DISPOSITION, disposition.toString()).body(document);
    }

    @Operation(summary = "Quitar PDF de aranceles", description = "Administrador del congreso o superadministrador.")
    @ApiResponses({@ApiResponse(responseCode="204", description="Documento quitado"), @ApiResponse(responseCode="401", description="No autenticado"), @ApiResponse(responseCode="403", description="Sin permisos o institución incompleta"), @ApiResponse(responseCode="404", description="Congreso o documento inexistente"), @ApiResponse(responseCode="500", description="Error interno")})
    @DeleteMapping
    public ResponseEntity<Void> delete(@PathVariable String code) {
        service.delete(code);
        return ResponseEntity.noContent().build();
    }
}
