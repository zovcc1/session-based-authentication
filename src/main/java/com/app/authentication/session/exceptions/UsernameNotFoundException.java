package com.app.authentication.session.exceptions;

/**
 * Thrown to indicate that a requested username could not be found
 * in the system.
 *
 * <p>This exception is typically used in authentication or user
 * management workflows when a lookup for a username fails.</p>
 *
 * <p>Example usage:</p>
 * <pre>
 * if (!userRepository.existsByUsername(userLoginDto.username())) {
 *     throw new UsernameNotFoundException(
 *         "Username " + userLoginDto.username() + " not found"
 *     );
 * }
 * </pre>
 */
public class UsernameNotFoundException extends RuntimeException {

    /**
     * Constructs a new {@code UsernameNotFoundException} with the
     * specified detail message.
     *
     * @param message the detail message explaining which username
     *                was not found
     */
    public UsernameNotFoundException(String message) {
        super(message);
    }
}
