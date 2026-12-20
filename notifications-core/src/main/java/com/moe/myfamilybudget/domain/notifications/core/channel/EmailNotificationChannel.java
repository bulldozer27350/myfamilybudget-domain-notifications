package com.moe.myfamilybudget.domain.notifications.core.channel;

import java.util.Properties;

import jakarta.mail.Authenticator;
import jakarta.mail.Message;
import jakarta.mail.MessagingException;
import jakarta.mail.PasswordAuthentication;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.moe.myfamilybudget.domain.notifications.calculation.NotificationSettingsService;
import com.moe.myfamilybudget.domain.notifications.model.NotificationMessage;
import com.moe.myfamilybudget.domain.notifications.port.NotificationChannel;

/**
 * Envoie un mail générique lors d'une alerte, à l'adresse configurée dans les paramètres de
 * notification ({@code NotificationSettingsParameters#notificationEmailAddress}).
 *
 * <p>Charte {@code back/doc/architecture/34-charte-contenu-mails-notifications.md} du dépôt
 * MyFamilyBudget (DA-17) : ce canal ignore volontairement {@link NotificationMessage#title()} et
 * {@link NotificationMessage#body()} (qui peuvent contenir un montant ou un nom — utiles à
 * l'affichage mais interdits par mail) ; seul {@link NotificationMessage#ruleKey()} est utilisé,
 * traduit en texte fixe par {@link EmailAlertCatalog}. Ne lit jamais {@code entityId()} non plus.
 *
 * <p>Dégradation gracieuse, même logique que {@code WebPushNotificationChannel} : sans hôte SMTP
 * configuré ({@code myfamilybudget.notifications.email.host} vide), sans adresse mail enregistrée,
 * ou pour une clé de règle absente du catalogue (charte pas encore étendue à une nouvelle alerte),
 * le canal ne fait rien — journalisé dans ce dernier cas seulement, les deux premiers étant des
 * états de configuration normaux.
 */
public class EmailNotificationChannel implements NotificationChannel {

    private static final Logger LOG = LoggerFactory.getLogger(EmailNotificationChannel.class);

    private final NotificationSettingsService settingsService;
    private final String host;
    private final int port;
    private final String username;
    private final String password;
    private final String from;

    public EmailNotificationChannel(NotificationSettingsService settingsService, String host, int port,
            String username, String password, String from) {
        this.settingsService = settingsService;
        this.host = host;
        this.port = port;
        this.username = username;
        this.password = password;
        this.from = from;
    }

    @Override
    public String key() {
        return "email";
    }

    @Override
    public void send(NotificationMessage message) {
        if (host == null || host.isBlank()) {
            return;
        }
        String body = EmailAlertCatalog.bodyFor(message.ruleKey());
        if (body == null) {
            LOG.warn("Type d'alerte '{}' absent du catalogue de mail (charte doc 34) : mail non envoyé",
                    message.ruleKey());
            return;
        }
        String to = settingsService.current().notificationEmailAddress();
        if (to == null || to.isBlank()) {
            return;
        }
        try {
            Transport.send(buildMimeMessage(to, body));
        } catch (MessagingException e) {
            LOG.warn("Échec de l'envoi du mail de notification (destinataire masqué : {})", mask(to), e);
        }
    }

    private MimeMessage buildMimeMessage(String to, String body) throws MessagingException {
        Session session = Session.getInstance(smtpProperties(), authenticatorOrNull());
        MimeMessage mimeMessage = new MimeMessage(session);
        String sender = (from == null || from.isBlank()) ? username : from;
        mimeMessage.setFrom(new InternetAddress(sender));
        mimeMessage.setRecipients(Message.RecipientType.TO, InternetAddress.parse(to));
        mimeMessage.setSubject(EmailAlertCatalog.subject(), "UTF-8");
        mimeMessage.setText(body, "UTF-8");
        return mimeMessage;
    }

    private Properties smtpProperties() {
        Properties props = new Properties();
        props.put("mail.smtp.host", host);
        props.put("mail.smtp.port", String.valueOf(port));
        props.put("mail.smtp.auth", String.valueOf(username != null && !username.isBlank()));
        props.put("mail.smtp.starttls.enable", "true");
        return props;
    }

    private Authenticator authenticatorOrNull() {
        if (username == null || username.isBlank()) {
            return null;
        }
        return new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(username, password);
            }
        };
    }

    /** Masque la partie locale d'une adresse mail pour la journalisation (ex. "j***@exemple.fr"). */
    private static String mask(String address) {
        int at = address.indexOf('@');
        if (at <= 0) {
            return "***";
        }
        return address.charAt(0) + "***" + address.substring(at);
    }
}
