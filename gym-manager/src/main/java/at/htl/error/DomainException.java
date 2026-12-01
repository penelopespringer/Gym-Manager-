package at.htl.error;

/**
 * Base type for the (closed) set of business failures. Being {@code sealed} means
 * the {@link at.htl.api.DomainExceptionMapper} switch is exhaustive at compile time.
 */
public abstract sealed class DomainException extends RuntimeException
        permits NotFoundException, DuplicateException, InvalidRequestException {

    protected DomainException(String message) {
        super(message);
    }
}
