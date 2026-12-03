package pe.hnal.farmacia.model.servicio;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

/**
 * Envío de correos por el servidor SMTP (nodo "Servidor de Correo" del diagrama de despliegue).
 * Si no hay servidor configurado, el sistema trabaja en modo demostración y no envía el correo.
 */
@Service
public class ServicioCorreo {

    private static final Logger log = LoggerFactory.getLogger(ServicioCorreo.class);

    private final ObjectProvider<JavaMailSender> mailSender;
    private final String remitente;
    private final String host;

    public ServicioCorreo(ObjectProvider<JavaMailSender> mailSender,
                         @Value("${app.mail.from}") String remitente,
                         @Value("${spring.mail.host:}") String host) {
        this.mailSender = mailSender;
        this.remitente = remitente;
        this.host = host;
    }

    public boolean isConfigurado() {
        return host != null && !host.isBlank() && mailSender.getIfAvailable() != null;
    }

    /** @return true si el correo se envió; false si el sistema está en modo demostración. */
    public boolean enviar(String para, String asunto, String texto) {
        if (!isConfigurado()) {
            log.info("[MODO DEMO] Correo no enviado a {} - {}: {}", para, asunto, texto);
            return false;
        }
        SimpleMailMessage msg = new SimpleMailMessage();
        msg.setFrom(remitente);
        msg.setTo(para);
        msg.setSubject(asunto);
        msg.setText(texto);
        mailSender.getObject().send(msg);
        return true;
    }
}
