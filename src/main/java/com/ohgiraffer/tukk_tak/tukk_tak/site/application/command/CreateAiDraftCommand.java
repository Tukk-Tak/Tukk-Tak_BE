package com.ohgiraffer.tukk_tak.tukk_tak.site.application.command;

import com.ohgiraffer.tukk_tak.tukk_tak.site.domain.model.*;

import java.util.List;

public record CreateAiDraftCommand(
        Long memberId,
        String storeName,
        Industry industry,
        String industryCustom,
        String location,
        List<MoodKeyword> moodKeywords,
        List<String> colors,
        String moodDescription,
        MenuCount menuCount,
        PhotoCount photoCount,
        List<FooterItem> footerItems,
        String businessHours,
        String businessPhone,
        String address,
        List<Highlight> highlights,
        List<String> customHighlights
) {
}
