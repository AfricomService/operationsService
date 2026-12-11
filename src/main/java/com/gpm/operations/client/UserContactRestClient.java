package com.gpm.operations.client;

import com.gpm.operations.service.dto.AffaireAclInfoDTO;
import java.util.List;
import org.springframework.web.bind.annotation.*;

@AuthorizedFeignClient(name = "PROJECTSERVICE")
public interface UserContactRestClient {
    @GetMapping("/api/find-societe-id-by-affaire-id/{affaireId}")
    Long getSocieteId(@PathVariable("affaireId") Long affaireId);

    @GetMapping("/api/affaires/{affaireId}/acl-info")
    AffaireAclInfoDTO getAffaireAclInfo(@PathVariable("affaireId") Long affaireId);

    @GetMapping("/api/clients/{clientId}/contact-logins")
    List<String> getClientContactLogins(@PathVariable("clientId") Long clientId);

    @GetMapping("/api/matricules-to-grant-permission")
    List<String> getMatriculesToGrantPermission(@RequestParam("roleCode") String roleCode, @RequestParam("societeId") Long societeId);

    @GetMapping("/api/matricule/{contactSocieteId}")
    String getMatriculeByContactSocieteId(@PathVariable("contactSocieteId") Long contactSocieteId);

    @GetMapping("/api/clients-code/{id}")
    String getClientCode(@PathVariable("id") Long id);

    @GetMapping("/api/clients/codes-by-login")
    List<String> getClientCodesByLogin(@RequestParam("login") String login);

    @PostMapping("/api/matricules")
    List<String> getMatriculesByContactSocieteIds(@RequestBody List<Long> contactSocieteIds);
}
