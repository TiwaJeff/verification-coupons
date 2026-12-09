package com.verification.coupons.config;

import com.verification.coupons.model.Devise;
import com.verification.coupons.model.Pays;
import com.verification.coupons.model.TypeRecharge;
import com.verification.coupons.repository.CouponRepository;
import com.verification.coupons.repository.DeviseRepository;
import com.verification.coupons.repository.PaysRepository;
import com.verification.coupons.repository.TypeRechargeRepository;
import java.util.List;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * Initialise les donnees de reference (Pays europeens, Devise, TypeRecharge) au
 * demarrage.
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private final PaysRepository paysRepository;
    private final DeviseRepository deviseRepository;
    private final TypeRechargeRepository typeRechargeRepository;
    private final CouponRepository couponRepository;

    public DataInitializer(
            PaysRepository paysRepository,
            DeviseRepository deviseRepository,
            TypeRechargeRepository typeRechargeRepository,
            CouponRepository couponRepository) {
        this.paysRepository = paysRepository;
        this.deviseRepository = deviseRepository;
        this.typeRechargeRepository = typeRechargeRepository;
        this.couponRepository = couponRepository;
    }

    @Override
    public void run(String... args) {
        List<Pays> europeanCountries = List.of(
                new Pays("US", "Amerique"),
                new Pays("DE", "Allemagne"),
                new Pays("AT", "Autriche"),
                new Pays("BE", "Belgique"),
                new Pays("BG", "Bulgarie"),
                new Pays("CA", "Canada"),
                new Pays("CY", "Chypre"),
                new Pays("HR", "Croatie"),
                new Pays("DK", "Danemark"),
                new Pays("ES", "Espagne"),
                new Pays("EE", "Estonie"),
                new Pays("FI", "Finlande"),
                new Pays("FR", "France"),
                new Pays("GR", "Grèce"),
                new Pays("HU", "Hongrie"),
                new Pays("IE", "Irlande"),
                new Pays("IT", "Italie"),
                new Pays("LV", "Lettonie"),
                new Pays("LT", "Lituanie"),
                new Pays("LU", "Luxembourg"),
                new Pays("MT", "Malte"),
                new Pays("NO", "Norvège"),
                new Pays("NL", "Pays-Bas"),
                new Pays("PL", "Pologne"),
                new Pays("PT", "Portugal"),
                new Pays("CZ", "République tchèque"),
                new Pays("RO", "Roumanie"),
                new Pays("GB", "Royaume-Uni"),
                new Pays("SK", "Slovaquie"),
                new Pays("SI", "Slovénie"),
                new Pays("SE", "Suède"),
                new Pays("CH", "Suisse"));

        for (Pays pays : europeanCountries) {
            if (paysRepository.findByCodeIgnoreCase(pays.getCode()).isEmpty()) {
                paysRepository.save(pays);
            }
        }

        List<String> africanCountryCodes = List.of("CM", "CI", "SN", "DZ", "MA", "TN", "NG", "GH", "KE", "ZA", "EG");
        for (String code : africanCountryCodes) {
            paysRepository.findByCodeIgnoreCase(code)
                    .filter(pays -> !couponRepository.existsByPaysId(pays.getId()))
                    .ifPresent(paysRepository::delete);
        }

        List<Devise> defaultDevises = List.of(
                new Devise("USD", "$"),
                new Devise("EUR", "€"),
                new Devise("CHF", "CHF"),
                new Devise("PLN","zł"),
                new Devise("SEK","kr"),
                new Devise("NOK", "kr"),
                new Devise("DKK","kr"),
                new Devise("GBP","£"));

        for (Devise devise : defaultDevises) {
            if (deviseRepository.findByCodeIgnoreCase(devise.getCode()).isEmpty()) {
                deviseRepository.save(devise);
            }
        }

        List<TypeRecharge> defaultTypes = List.of(
                new TypeRecharge("Amazon", "amazon"),
                new TypeRecharge("Google Play", "google-play"),
                new TypeRecharge("Neosurf", "neosurf"),
                new TypeRecharge("Paysafecard", "paysafecard"),
                new TypeRecharge("PCS", "pcs"),
                new TypeRecharge("Transcash", "transcash"),
                new TypeRecharge("Steam", "steam"),
                new TypeRecharge("Apple Gift Card", "apple"));

        for (TypeRecharge type : defaultTypes) {
            if (typeRechargeRepository.findByLibelleIgnoreCase(type.getLibelle()).isEmpty()) {
                typeRechargeRepository.save(type);
            }
        }

        typeRechargeRepository.findByLibelleIgnoreCase("Toneo First")
                .filter(type -> !couponRepository.existsByTypeRechargeId(type.getId()))
                .ifPresent(typeRechargeRepository::delete);
    }
}
