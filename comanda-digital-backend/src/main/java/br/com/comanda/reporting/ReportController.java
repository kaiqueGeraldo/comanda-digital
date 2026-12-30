package br.com.comanda.reporting;

import br.com.comanda.identity.Account;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
record ReportController(Reports reports) {
    @GetMapping("/reports/{view:summary|products|orders|shifts|cancellations}")
    Object read(@AuthenticationPrincipal Account account,@PathVariable String view,HttpServletRequest request) {
        if (request.getContentLengthLong()>0 || request.getHeader("Transfer-Encoding")!=null) throw ReportQuery.invalid();
        return reports.read(account.tenantId(),view,ReportQuery.parse(view,request.getQueryString()));
    }
}
