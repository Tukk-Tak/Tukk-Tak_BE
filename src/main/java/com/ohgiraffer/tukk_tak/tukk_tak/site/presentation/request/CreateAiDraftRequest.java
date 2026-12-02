package com.ohgiraffer.tukk_tak.tukk_tak.site.presentation.request;

import com.ohgiraffer.tukk_tak.tukk_tak.site.domain.model.FooterItem;
import com.ohgiraffer.tukk_tak.tukk_tak.site.domain.model.Highlight;
import com.ohgiraffer.tukk_tak.tukk_tak.site.domain.model.Industry;
import com.ohgiraffer.tukk_tak.tukk_tak.site.domain.model.MenuCount;
import com.ohgiraffer.tukk_tak.tukk_tak.site.domain.model.MoodKeyword;
import com.ohgiraffer.tukk_tak.tukk_tak.site.domain.model.PhotoCount;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public record CreateAiDraftRequest(
        @NotBlank @Size(max = 20)
        String storeName,

        @NotNull
        Industry industry,

        @Size(max = 10)
        String industryCustom,

        @Size(max = 20)
        String location,

        @NotEmpty @Size(max = 3)
        List<@NotNull MoodKeyword> moodKeywords,

        @NotEmpty @Size(max = 3)
        List<String> colors,

        @Size(max = 150)
        String moodDescription,

        @NotNull
        MenuCount menuCount,

        @NotNull
        PhotoCount photoCount,

        @NotEmpty
        List<@NotNull FooterItem> footerItems,

        String businessHours,
        @Size(max = 20) String businessPhone,
        @Size(max = 100) String address,

        @Size(max = 3)
        List<@NotNull Highlight> highlights,

        @Size(max = 3)
        List<@NotBlank @Size(max = 12) String> customHighlights
) {
}
