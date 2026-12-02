package com.ohgiraffer.tukk_tak.tukk_tak.site.application.service.draft;

import com.ohgiraffer.tukk_tak.tukk_tak.site.application.command.CreateAiDraftCommand;
import com.ohgiraffer.tukk_tak.tukk_tak.site.application.policy.AiDraftPolicy;
import com.ohgiraffer.tukk_tak.tukk_tak.site.application.port.GetMemberPlanPort;
import com.ohgiraffer.tukk_tak.tukk_tak.site.application.port.UpdateAiUsagePort;
import com.ohgiraffer.tukk_tak.tukk_tak.site.application.usecase.draft.AiDraftCommandUsecase;
import com.ohgiraffer.tukk_tak.tukk_tak.site.domain.event.AiDraftCreatedEvent;
import com.ohgiraffer.tukk_tak.tukk_tak.site.domain.exception.AiDraftAlreadyGeneratingException;
import com.ohgiraffer.tukk_tak.tukk_tak.site.domain.model.AiDraft;
import com.ohgiraffer.tukk_tak.tukk_tak.site.domain.model.AiDraftStatus;
import com.ohgiraffer.tukk_tak.tukk_tak.site.domain.model.FooterItem;
import com.ohgiraffer.tukk_tak.tukk_tak.site.domain.model.Industry;
import com.ohgiraffer.tukk_tak.tukk_tak.site.domain.repository.AiDraftRepository;
import com.ohgiraffer.tukk_tak.tukk_tak.subscription.domain.model.PlanName;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.ohgiraffer.tukk_tak.tukk_tak.site.application.port.UpdateAiUsagePort.AiUsageCharge;
import java.util.Optional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Transactional
public class AiDraftCommandService implements AiDraftCommandUsecase {

    private final AiDraftPolicy aiDraftPolicy;
    private final AiDraftRepository aiDraftRepository;
    private final GetMemberPlanPort getMemberPlanPort;
    private final UpdateAiUsagePort updateAiUsagePort;
    private final ApplicationEventPublisher eventPublisher;

    @Override
    public CreateAiDraftResult createAiDraft(CreateAiDraftCommand command) {
        Long memberId = command.memberId();

        aiDraftPolicy.validateInput(command);
        aiDraftPolicy.validateNotGenerating(
                aiDraftRepository.existsByMemberIdAndStatus(memberId, AiDraftStatus.PENDING));

        // 요청할 때 먼저 횟수를 올리고 실패하면 롤백이나 되돌리기로 복구
        Optional<AiUsageCharge> charge = updateAiUsagePort.increaseAiUsage(memberId);
        PlanName plan = getMemberPlanPort.getPlan(memberId);
        aiDraftPolicy.validateUsageIncreased(charge.isPresent(), plan);

        AiDraft saved;
        try {
            saved = aiDraftRepository.save(AiDraft.create(
                    memberId,
                    charge.get().subscriptionId(),
                    charge.get().cycleStart(),
                    toInput(command)));
        } catch (DuplicateKeyException e) {
            // 동시에 두 번 요청 들어간 경우
            throw new AiDraftAlreadyGeneratingException("이미 AI 초안을 만들고 있어요. 완료된 뒤에 다시 시도해 주세요.");
        }

        // 커밋된 뒤에 백그라운드 생성을 시작 (리스너는 AFTER_COMMIT)
        eventPublisher.publishEvent(new AiDraftCreatedEvent(saved.getId()));
        return new CreateAiDraftResult(saved.getId(), saved.getStatus());
    }

    // 토글이 꺼진 푸터 항목의 값은 프롬프트에 안 들어가게 비워서 저장
    private Map<String, Object> toInput(CreateAiDraftCommand command) {
        List<FooterItem> footerItems = command.footerItems();

        Map<String, Object> input = new LinkedHashMap<>();
        input.put("storeName", command.storeName());
        input.put("industry", command.industry().name());
        input.put("industryCustom", command.industry() == Industry.CUSTOM ? command.industryCustom() : null);
        input.put("location", command.location());
        input.put("moodKeywords", names(command.moodKeywords()));
        input.put("colors", command.colors());
        input.put("moodDescription", command.moodDescription());
        input.put("menuCount", command.menuCount().name());
        input.put("photoCount", command.photoCount().name());
        input.put("footerItems", names(footerItems));
        input.put("businessHours", footerItems.contains(FooterItem.HOURS) ? command.businessHours() : null);
        input.put("businessPhone", footerItems.contains(FooterItem.PHONE) ? command.businessPhone() : null);
        input.put("address", footerItems.contains(FooterItem.ADDRESS) ? command.address() : null);
        input.put("highlights", names(command.highlights()));
        input.put("customHighlights", command.customHighlights());
        return input;
    }

    private List<String> names(List<? extends Enum<?>> items) {
        if (items == null) {
            return List.of();
        }
        return items.stream().map(Enum::name).toList();
    }
}
