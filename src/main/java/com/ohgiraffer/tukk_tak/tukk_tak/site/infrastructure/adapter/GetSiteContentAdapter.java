package com.ohgiraffer.tukk_tak.tukk_tak.site.infrastructure.adapter;

import com.ohgiraffer.tukk_tak.tukk_tak.deployment.application.port.GetSiteContentPort;
import com.ohgiraffer.tukk_tak.tukk_tak.site.domain.repository.SiteContentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;

/*
 * comment.
 *  GetSiteContentPort 포트의 구현체 (배포 쪽에 사이트 편집본을 읽어서 넘긴다)
 *  기존 SiteContentRepository를 그대로 호출하는 얇은 어댑터라 사이트의 저장 흐름은 바뀌지 않는다.
 * */

@Component
@RequiredArgsConstructor
public class GetSiteContentAdapter implements GetSiteContentPort {

    private final SiteContentRepository siteContentRepository;

    @Override
    public Optional<SiteContent> getContent(Long siteId) {
        return siteContentRepository.findBySiteId(siteId)
                .map(content -> new SiteContent(content.theme(), content.rows()));
    }

}
