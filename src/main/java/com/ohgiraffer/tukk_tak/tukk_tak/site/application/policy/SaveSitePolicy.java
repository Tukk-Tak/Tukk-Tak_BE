package com.ohgiraffer.tukk_tak.tukk_tak.site.application.policy;

import com.ohgiraffer.tukk_tak.tukk_tak.site.application.support.SiteImageUrlValidator;
import com.ohgiraffer.tukk_tak.tukk_tak.site.application.support.SiteRowsValidator;
import com.ohgiraffer.tukk_tak.tukk_tak.site.application.support.SiteThemeValidator;
import com.ohgiraffer.tukk_tak.tukk_tak.site.domain.exception.InvalidSiteImageException;
import com.ohgiraffer.tukk_tak.tukk_tak.site.domain.exception.InvalidSiteRowsException;
import com.ohgiraffer.tukk_tak.tukk_tak.site.domain.exception.InvalidSiteThemeException;
import com.ohgiraffer.tukk_tak.tukk_tak.site.domain.exception.SiteLimitExceededException;
import com.ohgiraffer.tukk_tak.tukk_tak.subscription.application.policy.PlanLimits;
import com.ohgiraffer.tukk_tak.tukk_tak.subscription.domain.model.PlanName;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class SaveSitePolicy {

    private final SiteThemeValidator siteThemeValidator;
    private final SiteRowsValidator siteRowsValidator;
    private final SiteImageUrlValidator siteImageUrlValidator;

    public void validateSaveLimit(long currentSavedCount, PlanName plan) {
        int saveLimit = PlanLimits.of(plan).saveLimit();
        if (currentSavedCount >= saveLimit) {
            throw new SiteLimitExceededException("저장할 수 있는 사이트는 최대 " + saveLimit + "개예요.");
        }
    }

    // 저장하려는 테마가 규칙에 맞는지 검사
    public void validateTheme(Map<String, Object> theme) {
        String error = siteThemeValidator.findError(theme);
        if (error != null) {
            throw new InvalidSiteThemeException(error);
        }
    }

    public void validateRows(List<Map<String, Object>> rows) {
        String error = siteRowsValidator.findError(rows);
        if (error != null) {
            throw new InvalidSiteRowsException(error);
        }
    }

    public void validateImages(Long memberId, List<Map<String, Object>> rows) {
        String error = siteImageUrlValidator.findError(memberId, rows);
        if (error != null) {
            throw new InvalidSiteImageException(error);
        }
    }
}