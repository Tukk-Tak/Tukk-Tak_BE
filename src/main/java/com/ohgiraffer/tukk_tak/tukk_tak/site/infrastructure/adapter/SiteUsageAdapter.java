package com.ohgiraffer.tukk_tak.tukk_tak.site.infrastructure.adapter;

import com.ohgiraffer.tukk_tak.tukk_tak.site.domain.model.SiteStatus;
import com.ohgiraffer.tukk_tak.tukk_tak.site.domain.repository.SiteRepository;
import com.ohgiraffer.tukk_tak.tukk_tak.subscription.application.port.SiteUsagePort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class SiteUsageAdapter implements SiteUsagePort {

    private final SiteRepository siteRepository;

    // 저장된 초안 수
    @Override
    public int countSaved(Long memberId) {
        return siteRepository.countByMemberId(memberId);
    }

    // 배포한 사이트 수
    @Override
    public int countPublished(Long memberId) {
        return siteRepository.countByMemberIdAndStatus(memberId, SiteStatus.PUBLISHED);
    }

}