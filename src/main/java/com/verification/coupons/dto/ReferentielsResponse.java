package com.verification.coupons.dto;

import com.verification.coupons.model.Devise;
import com.verification.coupons.model.Pays;
import com.verification.coupons.model.TypeRecharge;
import java.util.List;

public record ReferentielsResponse(
        List<Pays> pays,
        List<Devise> devises,
        List<TypeRecharge> typesRecharge
) {
}
