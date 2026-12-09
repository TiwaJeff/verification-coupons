package com.verification.coupons.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.util.List;
import java.util.stream.Stream;

@Entity
@Table(name = "coupons")
public class Coupon {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Float montant;

    @Column(nullable = false, length = 100)
    private String code1;

    @Column(length = 100)
    private String code2;

    @Column(length = 100)
    private String code3;

    @Column(length = 100)
    private String code4;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "type_recharge_id", nullable = false)
    private TypeRecharge typeRecharge;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "pays_id", nullable = false)
    private Pays pays;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "devise_id", nullable = false)
    private Devise devise;

    public Coupon() {
    }

    /**
     * Retourne uniquement les codes renseignes (non nulls et non vides).
     */
    public List<String> getCodesNonVides() {
        return Stream.of(code1, code2, code3, code4)
                .filter(code -> code != null && !code.isBlank())
                .map(String::trim)
                .toList();
    }

    public Long getId() {
        return id;
    }

    public Float getMontant() {
        return montant;
    }

    public void setMontant(Float montant) {
        this.montant = montant;
    }

    public String getCode1() {
        return code1;
    }

    public void setCode1(String code1) {
        this.code1 = code1;
    }

    public String getCode2() {
        return code2;
    }

    public void setCode2(String code2) {
        this.code2 = code2;
    }

    public String getCode3() {
        return code3;
    }

    public void setCode3(String code3) {
        this.code3 = code3;
    }

    public String getCode4() {
        return code4;
    }

    public void setCode4(String code4) {
        this.code4 = code4;
    }

    public TypeRecharge getTypeRecharge() {
        return typeRecharge;
    }

    public void setTypeRecharge(TypeRecharge typeRecharge) {
        this.typeRecharge = typeRecharge;
    }

    public Pays getPays() {
        return pays;
    }

    public void setPays(Pays pays) {
        this.pays = pays;
    }

    public Devise getDevise() {
        return devise;
    }

    public void setDevise(Devise devise) {
        this.devise = devise;
    }
}
