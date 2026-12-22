package com.gpm.operations.client;

import com.gpm.operations.service.dto.AutreResponsableDTO;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@AuthorizedFeignClient(name = "FINANCESERVICE")
public interface FinanceRestClient {
    @GetMapping("/api/ot-externe-autre-responsables/by-ot-externe/{otExterneId}")
    List<AutreResponsableDTO> getOtExterneAutresResponsables(@PathVariable("otExterneId") Long otExterneId);

    @GetMapping("/api/bon-commande-autre-responsables/by-bon-commande/{bonCommandeId}")
    List<AutreResponsableDTO> getBonCommandeAutresResponsables(@PathVariable("bonCommandeId") Long bonCommandeId);

    @GetMapping("/api/ot-externes/{id}/can-write")
    Boolean canWriteOtExterne(@PathVariable("id") Long id);
}
