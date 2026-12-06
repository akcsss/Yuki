package app.pagefault.yuki.api.billing;

import app.pagefault.yuki.agent.billing.CreditService;
import app.pagefault.yuki.api.auth.AuthPrincipal;
import app.pagefault.yuki.api.auth.AuthService;
import app.pagefault.yuki.api.response.ApiResponse;
import app.pagefault.yuki.api.web.RequestId;
import app.pagefault.yuki.domain.billing.CreditAccount;
import app.pagefault.yuki.domain.shared.Money;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1")
public final class CreditController {

    private final AuthService authService;
    private final CreditService creditService;

    public CreditController(AuthService authService, CreditService creditService) {
        this.authService = authService;
        this.creditService = creditService;
    }

    public record CreditAccountView(
            UUID userId,
            long balanceMicros,
            long reservedMicros,
            long availableMicros,
            boolean frozen,
            Instant updatedAt
    ) {
        static CreditAccountView from(CreditAccount a) {
            return new CreditAccountView(
                    a.userId(),
                    a.balance().micros(),
                    a.reserved().micros(),
                    a.available().micros(),
                    a.frozen(),
                    a.updatedAt());
        }
    }

    public record AdjustCreditRequest(
            @NotBlank String idempotencyKey,
            long deltaMicros,
            String note
    ) {
    }

    @GetMapping("/credits/account")
    public ApiResponse<CreditAccountView> getMyAccount(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            HttpServletRequest request) {
        AuthPrincipal principal = authService.authenticateBearer(authHeader);
        CreditAccount account = creditService.getOrCreateAccount(principal.subjectId());
        return ApiResponse.ok(RequestId.from(request), CreditAccountView.from(account));
    }

    @PostMapping("/admin/credits/{userId}/adjust")
    public ApiResponse<CreditAccountView> adminAdjust(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @PathVariable UUID userId,
            @Valid @RequestBody AdjustCreditRequest body,
            HttpServletRequest request) {
        AuthPrincipal admin = authService.requireAdmin(authHeader);
        String meta = "{\"admin_id\":\"" + admin.subjectId() + "\",\"note\":\""
                + (body.note() == null ? "" : body.note().replace("\"", "'")) + "\"}";
        CreditAccount updated = creditService.adjust(
                userId, body.idempotencyKey(), "admin", Money.ofMicros(body.deltaMicros()), meta);
        return ApiResponse.ok(RequestId.from(request), CreditAccountView.from(updated));
    }
}
