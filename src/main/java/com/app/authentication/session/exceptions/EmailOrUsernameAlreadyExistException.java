package com.app.authentication.session.exceptions;

/**
 * Thrown when a user attempts to register or update an account
 * with an email or username that already exists in the system.
 *
 * <p>This is a custom runtime exception used in the authentication
 * and user management flow to signal conflicts with unique user
 * identifiers (email/username).</p>
 * <p>
 * Example usage:
 * <pre>
 * if (userRepository.existsByEmailOrUsername(email, username)) {
 *     throw new EmailOrUsernameAlreadyExistException(
 *         "Email or username already exists: " + email + " / " + username
 *     );
 * }
 * </pre>
 */
public class EmailOrUsernameAlreadyExistException extends RuntimeException {
    /**
     * Constructs a new exception with the specified detail message.
     *
     * @param message the detail message explaining the cause of the exception
     */
    public EmailOrUsernameAlreadyExistException(String message) {
        super(message);
    }

}
