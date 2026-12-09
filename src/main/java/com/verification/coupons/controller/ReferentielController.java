package com.verification.coupons.controller;

import com.verification.coupons.dto.ReferentielsResponse;
import com.verification.coupons.model.Devise;
import com.verification.coupons.model.Pays;
import com.verification.coupons.model.TypeRecharge;
import com.verification.coupons.service.ReferentielService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
@Tag(name = "Referentiels", description = "Endpoints pour recuperer les pays, devises et types de recharge")
public class ReferentielController {

    private final ReferentielService referentielService;

    public ReferentielController(ReferentielService referentielService) {
        this.referentielService = referentielService;
    }

    @GetMapping("/health")
    @Operation(summary = "Verification de l'etat du backend")
    public Map<String, String> health() {
        return Map.of("status", "UP");
    }

    @GetMapping("/referentiels")
    @Operation(summary = "Recupere tous les referentiels en un seul appel")
    public ReferentielsResponse getAllReferentiels() {
        return new ReferentielsResponse(
                referentielService.listerPays(),
                referentielService.listerDevises(),
                referentielService.listerTypesRecharge()
        );
    }

    @GetMapping("/pays")
    @Operation(summary = "Liste des pays disponibles")
    public List<Pays> getPays() {
        return referentielService.listerPays();
    }

    @GetMapping("/devises")
    @Operation(summary = "Liste des devises disponibles")
    public List<Devise> getDevises() {
        return referentielService.listerDevises();
    }

    @GetMapping("/types-recharge")
    @Operation(summary = "Liste des types de recharge disponibles")
    public List<TypeRecharge> getTypesRecharge() {
        return referentielService.listerTypesRecharge();
    }
}
