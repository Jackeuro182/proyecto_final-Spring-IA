// Archivo: services/impl/AttendeeService.java

package mx.txalcala.springia.services.impl;

import mx.txalcala.springia.dtos.RegisterRequestDTO;
import mx.txalcala.springia.models.Attendee;
import mx.txalcala.springia.repos.AttendeeRepo;
import mx.txalcala.springia.Utils.QrGenerator;
import org.springframework.stereotype.Service;
import java.util.UUID;
import java.util.Map;
import java.util.HashMap;

@Service
public class AttendeeService {

    private final AttendeeRepo attendeeRepo;

    public AttendeeService(AttendeeRepo attendeeRepo) {
        this.attendeeRepo = attendeeRepo;
    }

    public Map<String, String> registerAttendee(RegisterRequestDTO request) {
        
        // Verificar si el email ya está registrado y evitar multiples registros con el mismo email
        if (attendeeRepo.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("ya hay un asistente con el email '" + request.getEmail() + "' por lo cual no se puede registrar.");
        }
        String qrContent = UUID.randomUUID().toString();


        Attendee newAttendee = Attendee.builder()
                .name(request.getName())
                .email(request.getEmail())
                .phone(request.getPhone())
                .qrCode(qrContent) 
                .build();

        Attendee finalAttendee = new Attendee(
                request.getName(),
                request.getEmail(),
                request.getPhone(),
                qrContent
        );

       
        attendeeRepo.save(finalAttendee);

        
        String qrCodeBase64 = QrGenerator.generateQrImageBase64(qrContent, 250, 250);

        
        Map<String, String> response = new HashMap<>();
        response.put("name", finalAttendee.getName());
        response.put("email", finalAttendee.getEmail());
        response.put("qrCodeBase64", qrCodeBase64);

        return response;
    }
}