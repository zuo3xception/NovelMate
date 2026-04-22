package com.myagent.novelmate.application.dto.system;

import com.myagent.novelmate.domain.cultivation.CultivationRealm;

public record CultivationRealmResponse(
    Long id,
    Long cultivationSystemId,
    String realmName,
    Integer realmOrder,
    String description,
    String requirements,
    String abilities,
    Integer lifespanBonus
) {
    public static CultivationRealmResponse fromEntity(CultivationRealm realm) {
        return new CultivationRealmResponse(
            realm.getId(),
            realm.getCultivationSystem().getId(),
            realm.getRealmName(),
            realm.getRealmOrder(),
            realm.getDescription(),
            realm.getRequirements(),
            realm.getAbilities(),
            realm.getLifespanBonus()
        );
    }
}