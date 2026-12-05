package app.pagefault.yuki.domain.billing;

import app.pagefault.yuki.domain.shared.DomainPreconditions;
import app.pagefault.yuki.domain.shared.Money;

import java.time.Instant;
import java.util.UUID;

public record CreditReservation(
        UUID id,
        UUID userId,
        String idempotencyKey,
        UUID runId,
        String source,
        Money reserved,
        Money settled,
        ReservationStatus status,
        Instant expiresAt,
        Instant createdAt,
        Instant updatedAt
) {

    public CreditReservation {
        DomainPreconditions.requireNonNull(id, "id");
        DomainPreconditions.requireNonNull(userId, "userId");
        DomainPreconditions.requireNonBlank(idempotencyKey, "idempotencyKey");
        DomainPreconditions.requireNonBlank(source, "source");
        DomainPreconditions.requireNonNull(reserved, "reserved");
        DomainPreconditions.requireNonNull(status, "status");
        DomainPreconditions.requireNonNull(expiresAt, "expiresAt");
        DomainPreconditions.requireNonNull(createdAt, "createdAt");
        DomainPreconditions.requireNonNull(updatedAt, "updatedAt");
    }
}
