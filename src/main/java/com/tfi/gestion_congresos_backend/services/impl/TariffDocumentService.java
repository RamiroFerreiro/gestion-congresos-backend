package com.tfi.gestion_congresos_backend.services.impl;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.multipart.MultipartFile;
import com.tfi.gestion_congresos_backend.entities.Congress;
import com.tfi.gestion_congresos_backend.entities.User;
import com.tfi.gestion_congresos_backend.exception.ArgumentNotValidException;
import com.tfi.gestion_congresos_backend.exception.ResourceNotFoundException;
import com.tfi.gestion_congresos_backend.exception.UserDisabledException;
import com.tfi.gestion_congresos_backend.repository.CongressRepository;
import com.tfi.gestion_congresos_backend.security.SecurityEvaluator;
import com.tfi.gestion_congresos_backend.services.AuthorizationService;
import com.tfi.gestion_congresos_backend.services.validation.CongressParticipantInstitutionValidator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class TariffDocumentService {
    private static final long MAX_SIZE = 10L * 1024 * 1024;
    private final Path directory = Path.of("uploads", "tariffs").toAbsolutePath().normalize();
    private final CongressRepository congressRepository;
    private final AuthorizationService authorizationService;
    private final SecurityEvaluator securityEvaluator;
    private final CongressParticipantInstitutionValidator institutionValidator;

    private void authorize(String code, boolean admin) {
        User user = authorizationService.getAuthenticatedUserEntity();
        if (!(admin ? securityEvaluator.isAdminOfCongress(user, code) : securityEvaluator.isParticipantOfCongress(user, code))) {
            throw new UserDisabledException("No tiene permisos para acceder al documento de aranceles.");
        }
        institutionValidator.validateAuthenticatedParticipantInstitution(code);
    }

    @Transactional
    public void put(String code, MultipartFile file) throws IOException {
        authorize(code, true);
        Congress congress = congressRepository.findByCodeForUpdate(code).orElseThrow(() -> new ResourceNotFoundException("Congreso no encontrado."));
        if (congress.isFree()) throw new ArgumentNotValidException("Un congreso gratuito no admite PDF de aranceles.");
        if (file == null || file.isEmpty() || file.getSize() > MAX_SIZE) throw new ArgumentNotValidException("El PDF debe tener entre 1 byte y 10 MiB.");
        byte[] bytes = file.getBytes();
        if (bytes.length > MAX_SIZE || bytes.length < 5 || bytes[0] != '%' || bytes[1] != 'P' || bytes[2] != 'D' || bytes[3] != 'F' || bytes[4] != '-') {
            throw new ArgumentNotValidException("El contenido del archivo no es un PDF válido.");
        }
        try (PDDocument pdf = Loader.loadPDF(bytes)) {
            if (pdf.getNumberOfPages() < 1) throw new ArgumentNotValidException("El PDF debe contener al menos una página.");
        } catch (IOException ex) {
            throw new ArgumentNotValidException("El contenido del archivo no es un PDF válido o está protegido.");
        }
        Files.createDirectories(directory);
        String name = UUID.randomUUID() + ".pdf";
        Path target = directory.resolve(name);
        try {
            Files.write(target, bytes, java.nio.file.StandardOpenOption.CREATE_NEW);
        } catch (IOException ex) {
            try { Files.deleteIfExists(target); } catch (IOException cleanup) { ex.addSuppressed(cleanup); }
            throw ex;
        }
        String previous = congress.getTariffDocumentPath();
        congress.setTariffDocumentPath(name);
        cleanupAfterCompletion(name, previous);
    }

    @Transactional(readOnly = true)
    public Resource get(String code) throws IOException {
        authorize(code, false);
        Congress congress = congressRepository.findByCodeWithThematicAreas(code).orElseThrow(() -> new ResourceNotFoundException("Congreso no encontrado."));
        String name = congress.getTariffDocumentPath();
        if (name == null) throw new ResourceNotFoundException("El congreso no tiene PDF de aranceles.");
        Path path = resolve(name);
        if (!Files.isRegularFile(path) || !Files.isReadable(path)) throw new ResourceNotFoundException("El PDF de aranceles no está disponible.");
        return new UrlResource(path.toUri());
    }

    @Transactional
    public void delete(String code) {
        authorize(code, true);
        Congress congress = congressRepository.findByCodeForUpdate(code).orElseThrow(() -> new ResourceNotFoundException("Congreso no encontrado."));
        String previous = congress.getTariffDocumentPath();
        if (previous == null) throw new ResourceNotFoundException("El congreso no tiene PDF de aranceles.");
        congress.setTariffDocumentPath(null);
        cleanupAfterCompletion(null, previous);
    }

    private Path resolve(String name) {
        Path result = directory.resolve(name).normalize();
        if (!result.getParent().equals(directory)) throw new IllegalStateException("Ruta de documento inválida.");
        return result;
    }

    private void cleanupAfterCompletion(String created, String previous) {
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override public void afterCompletion(int status) {
                String toDelete = status == STATUS_COMMITTED ? previous : created;
                if (toDelete == null) return;
                try { Files.deleteIfExists(resolve(toDelete)); }
                catch (IOException | RuntimeException ex) { log.error("No se pudo limpiar el archivo de aranceles {}; requiere revisión manual.", toDelete, ex); }
            }
        });
    }
}
