package com.sihati.auth.service.email;

/**
 * Email service interface for sending transactional emails.
 */
public interface EmailService {

    /**
     * Send email verification link to user.
     *
     * @param toEmail recipient email address
     * @param userName recipient name
     * @param verificationLink the verification URL
     */
    void sendVerificationEmail(String toEmail, String userName, String verificationLink);

    /**
     * Send password reset link to user.
     *
     * @param toEmail recipient email address
     * @param userName recipient name
     * @param resetLink the password reset URL
     */
    void sendPasswordResetEmail(String toEmail, String userName, String resetLink);

    /**
     * Send account deletion confirmation email.
     *
     * @param toEmail recipient email address
     * @param userName recipient name
     */
    void sendAccountDeletionEmail(String toEmail, String userName);
}
