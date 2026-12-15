package cl.corpaliv.vinculacion.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class CorreoService {

    private final JavaMailSender mailSender;
    private final String remitente;

    public CorreoService(
            JavaMailSender mailSender,
            @Value("${corpaliv.mail.from}") String remitente
    ) {
        this.mailSender = mailSender;
        this.remitente = remitente;
    }

    public void enviarCodigoRecuperacion(String destinatario, String token) {
        SimpleMailMessage mensaje = new SimpleMailMessage();
        mensaje.setFrom(remitente);
        mensaje.setTo(destinatario);
        mensaje.setSubject("Recuperación de contraseña CORPALIV");
        mensaje.setText(
                "Recibimos una solicitud para cambiar la contraseña de tu cuenta.\n\n"
                        + "Tu código de recuperación es:\n"
                        + token
                        + "\n\nEl código vence en 15 minutos y solo puede usarse una vez. "
                        + "Si no solicitaste este cambio, ignora este correo."
        );

        mailSender.send(mensaje);
    }
}