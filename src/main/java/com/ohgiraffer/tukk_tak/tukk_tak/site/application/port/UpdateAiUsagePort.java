package com.ohgiraffer.tukk_tak.tukk_tak.site.application.port;

public interface UpdateAiUsagePort {

    // ai 초안 생성요청할 때 일단 사용량을 +1하고서
    // 초안 생성 실패하면 -1

    boolean increaseAiUsage(Long memberId);

    void decreaseAiUsage(Long memberId);
}