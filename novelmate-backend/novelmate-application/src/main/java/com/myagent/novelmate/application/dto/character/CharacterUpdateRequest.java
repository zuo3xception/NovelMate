package com.myagent.novelmate.application.dto.character;

import com.myagent.novelmate.domain.character.Gender;
import jakarta.validation.constraints.Size;

public record CharacterUpdateRequest(
    @Size(max = 100)
    String name,

    @Size(max = 50)
    String age,

    Gender gender,

    @Size(max = 200)
    String identity,

    String personality,

    String appearance,

    String background,

    String avatar
) {}