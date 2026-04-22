package com.myagent.novelmate.application.dto.system;

import com.myagent.novelmate.domain.cultivation.CultivationSystem;

import java.time.Instant;
import java.util.List;

public record CultivationSystemResponse(
    Long id,
    Long novelId,
    String name,
    String description,
    List<CultivationRealmResponse> realms,
    Instant createdAt
) {
    public static CultivationSystemResponse fromEntity(CultivationSystem system) {
        List<CultivationRealmResponse> realmResponses = system.getRealms().stream()
            .map(CultivationRealmResponse::fromEntity)
            .sorted((r1, r2) -> r1.realmOrder().compareTo(r2.realmOrder()))
            .toList();

        return new CultivationSystemResponse(
            system.getId(),
            system.getNovel().getId(),
            system.getName(),
            system.getDescription(),
            realmResponses,
            system.getCreatedAt()
        );
    }
}