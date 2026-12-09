package com.verification.coupons.service;

import com.verification.coupons.exception.ResourceNotFoundException;
import com.verification.coupons.model.Devise;
import com.verification.coupons.model.Pays;
import com.verification.coupons.model.TypeRecharge;
import com.verification.coupons.repository.DeviseRepository;
import com.verification.coupons.repository.PaysRepository;
import com.verification.coupons.repository.TypeRechargeRepository;
import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

@Service
public class ReferentielService {

    private final PaysRepository paysRepository;
    private final DeviseRepository deviseRepository;
    private final TypeRechargeRepository typeRechargeRepository;

    public ReferentielService(
            PaysRepository paysRepository,
            DeviseRepository deviseRepository,
            TypeRechargeRepository typeRechargeRepository) {
        this.paysRepository = paysRepository;
        this.deviseRepository = deviseRepository;
        this.typeRechargeRepository = typeRechargeRepository;
    }

    public List<Pays> listerPays() {
        return paysRepository.findAll(Sort.by("nom").ascending());
    }

    public List<Devise> listerDevises() {
        return deviseRepository.findAll(Sort.by("code").ascending());
    }

    public List<TypeRecharge> listerTypesRecharge() {
        return typeRechargeRepository.findAll(Sort.by("libelle").ascending());
    }

    public Pays getPays(Long id) {
        return paysRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Pays introuvable avec l'id : " + id));
    }

    public Devise getDevise(Long id) {
        return deviseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Devise introuvable avec l'id : " + id));
    }

    public TypeRecharge getTypeRecharge(Long id) {
        return typeRechargeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("TypeRecharge introuvable avec l'id : " + id));
    }
}
