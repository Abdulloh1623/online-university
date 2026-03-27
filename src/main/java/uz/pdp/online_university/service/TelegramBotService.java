package uz.pdp.online_university.service;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.methods.updatingmessages.EditMessageText;
import org.telegram.telegrambots.meta.api.objects.Message;
import uz.pdp.online_university.config.OtpConfig;
import uz.pdp.online_university.entity.OtpVerification;
import uz.pdp.online_university.entity.User;
import uz.pdp.online_university.enums.OtpType;
import uz.pdp.online_university.exception.InvalidOperationException;
import uz.pdp.online_university.repository.OtpVerificationRepository;
import uz.pdp.online_university.repository.UserRepository;
import uz.pdp.online_university.utils.InlineKeyboards;
import uz.pdp.online_university.utils.MessageExecutor;

import java.time.LocalDateTime;
import java.util.Optional;

import static uz.pdp.online_university.utils.InlineKeyboards.addReaction;
import static uz.pdp.online_university.utils.InlineKeyboards.alertMessage;

@Service
@RequiredArgsConstructor
public class TelegramBotService {
    private final MessageExecutor messageExecutor;
    private final OtpConfig otpConfig;
    private final OtpService otpService;
    private final UserRepository userRepository;
    private final OtpVerificationRepository otpVerificationRepository;
    @Value("${bot.group-chat-id}")
    private String chatId;

    public void sendOTPMessage(String otp, String gmail, OtpType type, Long userId) {

        messageExecutor.execute(
                SendMessage.builder()
                        .chatId(chatId)
                        .text("""
                                <i>%s</i>
                                Yangi OTP kodi: <b>%s</b>
                                Foydalanuvchi: <b>%s</b>
                                
                                OTP Kodni yangilash uchun quyidagi tugmani bosing!
                                """.formatted(type.name(), otp, gmail))
                        .replyMarkup(InlineKeyboards.keyboardMarkup(
                                        InlineKeyboards.collection(
                                                InlineKeyboards.row(
                                                        InlineKeyboards.button("Yangilash \uD83D\uDD04", "/resend/otp/" + userId + "/" + type.name()))
                                        )
                                )
                        )
                        .parseMode("HTML")
                        .build()
        );

    }

    public void editMessage(Integer messageId, Long userId, String type) {
        Optional<OtpVerification> latestOtp = otpVerificationRepository
                .findTopByUserIdAndTypeAndVerifiedFalseOrderByCreatedAtDesc(userId, OtpType.EMAIL_VERIFICATION);

        if (latestOtp.isPresent()) {
            OtpVerification existing = latestOtp.get();
            LocalDateTime cooldownEnd = existing.getCreatedAt()
                    .plusSeconds(otpConfig.getResendCooldownSeconds());

            if (LocalDateTime.now().isBefore(cooldownEnd)) {
                throw new InvalidOperationException(
                        "Please wait before requesting a new code. Try again after "
                                + otpConfig.getResendCooldownSeconds() + " seconds."
                );
            }

            existing.setVerified(true);
            otpVerificationRepository.save(existing);
        }

        Optional<User> byId = userRepository.findById(userId);
        if (byId.isEmpty()) {
            throw new InvalidOperationException("User not found with id: " + userId);
        }
        User user = byId.get();
        String otp = otpService.generateCode();

        OtpType otpType = OtpType.valueOf(type);

        OtpVerification otpV = OtpVerification.builder()
                .user(user)
                .code(otp)
                .type(otpType)
                .expiresAt(LocalDateTime.now().plusMinutes(otpConfig.getExpirationMinutes()))
                .build();

        otpVerificationRepository.save(otpV);

        String purpose = otpType == OtpType.EMAIL_VERIFICATION
                ? "Email Verification"
                : "Password Reset";

        Message message = messageExecutor.execute(
                EditMessageText.builder()
                        .chatId(chatId)
                        .messageId(messageId)
                        .text("""
                                <i>%s</i>
                                Yangi OTP kodi: <b>%s</b>
                                Foydalanuvchi: <b>%s</b>
                                
                                OTP Kodni yangilash uchun quyidagi tugmani bosing!
                                """.formatted(purpose, otp, user.getEmail()))
                        .replyMarkup(InlineKeyboards.keyboardMarkup(
                                        InlineKeyboards.collection(
                                                InlineKeyboards.row(
                                                        InlineKeyboards.button("Yangilash \uD83D\uDD04", "/resend/otp/" + userId + "/" + type))
                                        )
                                )
                        )
                        .parseMode("HTML")
                        .build()
        );
        messageExecutor.execute(addReaction(chatId, message.getMessageId(), "\uD83C\uDF89"));
    }


}
