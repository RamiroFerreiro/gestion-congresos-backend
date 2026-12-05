package com.tfi.gestion_congresos_backend.services.impl;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.io.ByteArrayOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import com.tfi.gestion_congresos_backend.entities.Congress;
import com.tfi.gestion_congresos_backend.entities.User;
import com.tfi.gestion_congresos_backend.exception.ArgumentNotValidException;
import com.tfi.gestion_congresos_backend.exception.UserDisabledException;
import com.tfi.gestion_congresos_backend.repository.CongressRepository;
import com.tfi.gestion_congresos_backend.security.SecurityEvaluator;
import com.tfi.gestion_congresos_backend.services.AuthorizationService;
import com.tfi.gestion_congresos_backend.services.validation.CongressParticipantInstitutionValidator;

class TariffDocumentServiceTest {
    @TempDir Path temp;
    CongressRepository repository = mock(CongressRepository.class);
    AuthorizationService auth = mock(AuthorizationService.class);
    SecurityEvaluator security = mock(SecurityEvaluator.class);
    CongressParticipantInstitutionValidator institution = mock(CongressParticipantInstitutionValidator.class);
    User user = User.builder().build();
    Congress congress = Congress.builder().build();
    TariffDocumentService service;

    @BeforeEach void setup() {
        service = new TariffDocumentService(repository, auth, security, institution);
        ReflectionTestUtils.setField(service, "directory", temp);
        when(auth.getAuthenticatedUserEntity()).thenReturn(user);
        when(security.isAdminOfCongress(user, "C")).thenReturn(true);
        when(security.isParticipantOfCongress(user, "C")).thenReturn(true);
        when(repository.findByCodeForUpdate("C")).thenReturn(Optional.of(congress));
        when(repository.findByCodeWithThematicAreas("C")).thenReturn(Optional.of(congress));
        TransactionSynchronizationManager.initSynchronization();
    }
    @AfterEach void cleanup() { TransactionSynchronizationManager.clearSynchronization(); }
    void complete(int status) { TransactionSynchronizationManager.getSynchronizations().forEach(s -> s.afterCompletion(status)); TransactionSynchronizationManager.clearSynchronization(); TransactionSynchronizationManager.initSynchronization(); }
    MockMultipartFile pdf() throws Exception {
        try (PDDocument document = new PDDocument(); ByteArrayOutputStream bytes = new ByteArrayOutputStream()) {
            document.addPage(new PDPage()); document.save(bytes);
            return new MockMultipartFile("file", "ignored.pdf", "application/pdf", bytes.toByteArray());
        }
    }
    @Test void uploadReplaceRollbackAndDelete() throws Exception {
        service.put("C", pdf()); String first = congress.getTariffDocumentPath();
        complete(TransactionSynchronization.STATUS_COMMITTED);
        assertTrue(Files.exists(temp.resolve(first)));
        assertTrue(service.get("C").exists());
        service.put("C", pdf()); String second = congress.getTariffDocumentPath();
        complete(TransactionSynchronization.STATUS_ROLLED_BACK);
        assertTrue(Files.exists(temp.resolve(first))); assertFalse(Files.exists(temp.resolve(second)));
        congress.setTariffDocumentPath(first);
        service.put("C", pdf()); String third = congress.getTariffDocumentPath();
        complete(TransactionSynchronization.STATUS_COMMITTED);
        assertFalse(Files.exists(temp.resolve(first))); assertTrue(Files.exists(temp.resolve(third)));
        service.delete("C"); complete(TransactionSynchronization.STATUS_COMMITTED);
        assertFalse(Files.exists(temp.resolve(third))); assertNull(congress.getTariffDocumentPath());
    }
    @Test void rejectsInvalidAndUnauthorized() throws Exception {
        assertThrows(ArgumentNotValidException.class, () -> service.put("C", new MockMultipartFile("file", new byte[0])));
        assertThrows(ArgumentNotValidException.class, () -> service.put("C", new MockMultipartFile("file", "%PDF- fake %%EOF".getBytes())));
        when(security.isAdminOfCongress(user, "C")).thenReturn(false);
        assertThrows(UserDisabledException.class, () -> service.put("C", pdf()));
        assertNull(congress.getTariffDocumentPath());
    }
    @Test void missingOversizedAndStorageFailureKeepPrevious() throws Exception {
        assertThrows(com.tfi.gestion_congresos_backend.exception.ResourceNotFoundException.class, () -> service.get("C"));
        MockMultipartFile oversized = new MockMultipartFile("file", new byte[10 * 1024 * 1024 + 1]);
        assertThrows(ArgumentNotValidException.class, () -> service.put("C", oversized));
        congress.setTariffDocumentPath("previous.pdf");
        Path notDirectory = Files.createFile(temp.resolve("not-directory"));
        ReflectionTestUtils.setField(service, "directory", notDirectory);
        assertThrows(java.io.IOException.class, () -> service.put("C", pdf()));
        assertEquals("previous.pdf", congress.getTariffDocumentPath());
    }
}
