package com.tfi.gestion_congresos_backend.services.impl;

import com.tfi.gestion_congresos_backend.repository.CongressRepository;
import com.tfi.gestion_congresos_backend.repository.PaperAuthorRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.tfi.gestion_congresos_backend.dtos.CongressBankDetailRequestDTO;
import com.tfi.gestion_congresos_backend.dtos.CongressBankDetailResponseDTO;
import com.tfi.gestion_congresos_backend.dtos.CongressPaperTypeResponseDTO;
import com.tfi.gestion_congresos_backend.dtos.PaperBankDetailsResponseDTO;
import com.tfi.gestion_congresos_backend.entities.Congress;
import com.tfi.gestion_congresos_backend.entities.CongressBankDetail;
import com.tfi.gestion_congresos_backend.entities.Paper;
import com.tfi.gestion_congresos_backend.entities.PaperAuthor;
import com.tfi.gestion_congresos_backend.entities.User;
import com.tfi.gestion_congresos_backend.exception.ArgumentNotValidException;
import com.tfi.gestion_congresos_backend.exception.ResourceAlreadyExistsException;
import com.tfi.gestion_congresos_backend.exception.ResourceNotFoundException;
import com.tfi.gestion_congresos_backend.exception.UserDisabledException;
import com.tfi.gestion_congresos_backend.mapper.CongressBankDetailMapper;
import com.tfi.gestion_congresos_backend.repository.CongressBankDetailRepository;
import com.tfi.gestion_congresos_backend.repository.PaperRepository;
import com.tfi.gestion_congresos_backend.security.SecurityEvaluator;
import com.tfi.gestion_congresos_backend.services.AuthorizationService;
import com.tfi.gestion_congresos_backend.services.CongressBankDetailService;
import com.tfi.gestion_congresos_backend.services.CongressPaperTypeService;
import com.tfi.gestion_congresos_backend.services.CongressService;
import com.tfi.gestion_congresos_backend.services.EmailService;
import com.tfi.gestion_congresos_backend.services.PaperService;
import com.tfi.gestion_congresos_backend.services.validation.CongressParticipantInstitutionValidator;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class CongressBankDetailImpl implements CongressBankDetailService{

    private final CongressBankDetailRepository bankDetailRepository;
    private final PaperRepository paperRepository;
    private final CongressRepository congressRepository;
    private final PaperAuthorRepository  paperAuthorRepository;

    private final CongressBankDetailMapper bankDetailMapper;
    private final CongressParticipantInstitutionValidator institutionValidator;
    private final SecurityEvaluator securityEvaluator;

    private final AuthorizationService authorizationService;
    private final EmailService emailService;
    private final CongressPaperTypeService congressPaperTypeService;

    ///----------------------------------------------------------CREATE----------------------------------------------------------///
    
    @Transactional
    @Override
    public CongressBankDetailResponseDTO create(String congressCode, CongressBankDetailRequestDTO request) {

        //1. Obtener la entidad del usuario autenticado
        User authenticatedUser = authorizationService.getAuthenticatedUserEntity();

        //2. Validar autorización que sea superAdmin o Admin del congreso
        if (!securityEvaluator.isAdminOfCongress(authenticatedUser, congressCode)) {
            throw new UserDisabledException("No tienes permisos de administración sobre este congreso para registrar datos bancarios.");
        }
        
        //3. Validar que el administrador tenga su institución definida
        validateCurrentUserInstitution(congressCode);
        
        //4. Validar existencia del congreso
        Congress congress = getCongressEntityByCode(congressCode);

        //5. Validar que el congreso sea de pago
        if (Boolean.TRUE.equals(congress.isFree())) {
            throw new ArgumentNotValidException("No se pueden registrar datos bancarios en un congreso gratuito.");
        }

        //6. Validar que no existan datos bancarios cargados previamente
        if (bankDetailRepository.existsByCongress_Code(congressCode)) {
            throw new ResourceAlreadyExistsException("El congreso ya cuenta con datos bancarios registrados.");
        }

        //7. Mapear, guardar y retornar DTO
        CongressBankDetail bankDetail = bankDetailMapper.toEntity(request, congress);
        CongressBankDetail savedBankDetail = bankDetailRepository.save(bankDetail);

        return bankDetailMapper.toCongressBankDetailResponseDTO(savedBankDetail);
    }

    ///----------------------------------------------------------GET----------------------------------------------------------///
    
    @Override
    @Transactional(readOnly = true)
    public CongressBankDetailResponseDTO getByCongressCode(String congressCode) {
        
        User authenticatedUser = authorizationService.getAuthenticatedUserEntity();

        //1. Validar que el usuario sea Súper Admin o participe en el congreso
        if (!securityEvaluator.isParticipantOfCongress(authenticatedUser, congressCode)) {
            throw new UserDisabledException("No tienes permisos para ver los datos bancarios de este congreso.");
        }
        
        //2. Validar que el usuario tenga su institución definida
        validateCurrentUserInstitution(congressCode);

        //3. Validar que el congreso exista
        getCongressEntityByCode(congressCode);

        //4. Buscar los datos bancarios
        CongressBankDetail bankDetail = bankDetailRepository.findByCongress_Code(congressCode)
                .orElseThrow(() -> new ResourceNotFoundException("El congreso no tiene datos bancarios registrados."));

        return bankDetailMapper.toCongressBankDetailResponseDTO(bankDetail);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByCongressCode(String congressCode) {

        // 1. Verificar que el congreso exista
        getCongressEntityByCode(congressCode);

        // 2. Validar que el usuario tenga su institución definida
        validateCurrentUserInstitution(congressCode);

        // 3. Consultar si existen datos bancarios
        return bankDetailRepository.existsByCongress_Code(congressCode);
    }

    ///----------------------------------------------------------UPDATE----------------------------------------------------------///
    
    @Override
    @Transactional
    public CongressBankDetailResponseDTO update(String congressCode, CongressBankDetailRequestDTO request) {

        //1. Obtener la entidad del usuario autenticado
        User authenticatedUser = authorizationService.getAuthenticatedUserEntity();

        //2. Validar autorización que sea superAdmin o Admin del congreso
        if (!securityEvaluator.isAdminOfCongress(authenticatedUser, congressCode)) {
            throw new UserDisabledException("No tienes permisos de administración sobre este congreso para actualizar datos bancarios.");
        }
        
        //3. Validar institución del administrador
        validateCurrentUserInstitution(congressCode);

        //4. Buscar los datos bancarios asociados al congreso
        CongressBankDetail bankDetail = getBankDetailEntityByCongressCode(congressCode);

        //5. Validar opcionalmente que el congreso asociado no haya mutado a gratuito
        if (Boolean.TRUE.equals(bankDetail.getCongress().isFree())) {
            throw new ArgumentNotValidException("No se pueden actualizar datos bancarios en un congreso gratuito.");
        }

        //6. Modificar la entidad existente con los datos nuevos
        bankDetailMapper.updateEntityFromDto(request, bankDetail);

        //7. Guardar los cambios    
        CongressBankDetail updatedBankDetail = bankDetailRepository.save(bankDetail);

        notifyMainAuthorsWithPendingPayments(bankDetail.getCongress());

        //8. Devolver el DTO de respuesta
        return bankDetailMapper.toCongressBankDetailResponseDTO(updatedBankDetail);
    }

    ///----------------------------------------------------------DELETE----------------------------------------------------------///
    
    @Override
    @Transactional
    public void delete(String congressCode) {

        //1. Obtener la entidad del usuario autenticado
        User authenticatedUser = authorizationService.getAuthenticatedUserEntity();

        //2. Validar autorización que sea superAdmin o Admin del congreso
        if (!securityEvaluator.isAdminOfCongress(authenticatedUser, congressCode)) {
            throw new UserDisabledException("No tienes permisos de administración sobre este congreso para eliminar datos bancarios.");
        }
        
        //3. Validar institución del administrador
        validateCurrentUserInstitution(congressCode);

        //4. Buscar los datos bancarios asociados
        CongressBankDetail bankDetail = getBankDetailEntityByCongressCode(congressCode);

        //5. Eliminar la entidad
        bankDetailRepository.delete(bankDetail);
    }

    /**
     * Recupera la entidad de datos bancarios asociada al código del congreso o lanza 404.
     */
    private CongressBankDetail getBankDetailEntityByCongressCode(String congressCode) {
        return bankDetailRepository.findByCongress_Code(congressCode)
                .orElseThrow(() -> new ResourceNotFoundException("No se encontraron datos bancarios para el congreso con código: " + congressCode));
    }
    
    private void validateCurrentUserInstitution(String congressCode) {
    	institutionValidator.validateAuthenticatedParticipantInstitution(
                congressCode
        );
    }

    private void notifyMainAuthorsWithPendingPayments(Congress congress) {
        for (User mainAuthor : paperRepository
                .findMainAuthorsWithPendingPaymentsByCongressCode(congress.getCode())) {
            try {
                emailService.sendCongressBankDetailsUpdatedNotification(mainAuthor, congress);
            } catch (RuntimeException exception) {
                log.error("No se pudo preparar el correo de datos bancarios actualizados para el usuario {} del congreso {}.",
                        mainAuthor.getCode(), congress.getCode(), exception);
            }
        }
    }

    private Congress getCongressEntityByCode(String code) {
        return congressRepository.findByCodeWithThematicAreas(code)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Congreso no encontrado con código: " + code
                        )
                );
    }

    @Override
    @Transactional(readOnly = true)
    public PaperBankDetailsResponseDTO getBankDetailsByPaperCode(String paperCode) {

        // 1. Obtener el usuario autenticado
        User authenticatedUser = authorizationService.getAuthenticatedUserEntity();

        // 2. Validar que el Paper exista (Lanza ResourceNotFoundException si no existe)
        Paper paper = paperRepository.findByCode(paperCode)
                    .orElseThrow(() -> new ResourceNotFoundException("No se encontró el trabajo con código: " + paperCode));
        Long paperId = paper.getPaperId();
        Congress congress = paper.getCongress();
        String congressCode = congress.getCode();

        boolean isAdmin = securityEvaluator.isAdminOfCongress(authenticatedUser, congressCode);
        boolean isExpositor = securityEvaluator.isExpositorOfCongress(authenticatedUser, congressCode);

        // 3. Validar rol expositor o administrador en ese congreso
        if (!isExpositor && !isAdmin) {
            throw new UserDisabledException("Solo los usuarios con rol EXPOSITOR o ADMINISTRADOR pueden consultar los datos bancarios de un trabajo.");
        }

        // 4, 5 y 6. Validaciones exclusivas para el Expositor (un Admin no es autor del trabajo)
        if (!isAdmin) {

            // 4. Validar que el usuario forme parte de este Paper
            PaperAuthor authorRelation = getPaperAuthorByPaperIdAndUserId(paperId, authenticatedUser.getUserId());

            // 5. Validar que el usuario sea el 'main_author' (Opcional: quitar si coautores pueden ver los datos)
            if (!authorRelation.isMainAuthor()) {
                throw new UserDisabledException("Solo el autor principal del trabajo está autorizado a consultar los datos bancarios para el pago.");
            }

            // 6. Validar institución del usuario en el congreso
            validateCurrentUserInstitution(congressCode);
        }

        // 7. Validar que el congreso no sea gratuito
        if (congress.isFree()) {
            throw new ArgumentNotValidException("Este congreso es gratuito y no requiere datos bancarios ni aranceles.");
        }

        // 8. Obtener los datos bancarios del congreso y mapearlos a su DTO
        CongressBankDetail bankDetailEntity = bankDetailRepository.findByCongress_Code(congressCode)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No se encontraron datos bancarios configurados para el congreso: " + congressCode
                ));
        CongressBankDetailResponseDTO bankDetailDTO = bankDetailMapper.toCongressBankDetailResponseDTO(bankDetailEntity);

        // 9. Obtener el DTO interno de CongressPaperType a partir del paperCode
        CongressPaperTypeResponseDTO paperTypeDTO = congressPaperTypeService.getCongressPaperTypeByPaperCode(paperCode);

        // 10. Construir y retornar el DTO contenedor
        return PaperBankDetailsResponseDTO.builder()
                .congressBankDetails(bankDetailDTO)
                .paperTypeDetails(paperTypeDTO)
                .tariffDocumentAvailable(congress.getTariffDocumentPath() != null)
                .build();
    }

    ///PRIVADOS
    private PaperAuthor getPaperAuthorByPaperIdAndUserId(Long paperId, Long userId) {
        return paperAuthorRepository.findByPaper_PaperIdAndAuthor_UserId(paperId, userId)
                .orElseThrow(() -> new UserDisabledException("El usuario no forma parte de los autores de este trabajo."));
    }
}


