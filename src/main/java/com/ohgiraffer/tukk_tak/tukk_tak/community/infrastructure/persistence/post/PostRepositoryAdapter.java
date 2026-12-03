package com.ohgiraffer.tukk_tak.tukk_tak.community.infrastructure.persistence.post;

import com.ohgiraffer.tukk_tak.tukk_tak.community.domain.model.Post;
import com.ohgiraffer.tukk_tak.tukk_tak.community.domain.model.Sort;
import com.ohgiraffer.tukk_tak.tukk_tak.community.domain.repository.PostRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.*;

@Repository
@RequiredArgsConstructor
public class PostRepositoryAdapter implements PostRepository {

    private final SpringDataPostRepository springDataPostRepository;

    @Value("${cloud.aws.cloudfront.domain}")
    private String cloudFrontDomain;

    @Override
    public List<PostInfo> findPostInfo(String keyword, Sort sort, int page, int size) {
        SearchCondition cond = toSearchCondition(keyword);
        int offset = (page - 1) * size;

        List<SpringDataPostRepository.PostInfoProjection> rows = (sort == Sort.POPULAR)
                ? springDataPostRepository.findPostInfosPopular(cond.keyword(), cond.tagOnly(), size, offset)
                : springDataPostRepository.findPostInfosLatest(cond.keyword(), cond.tagOnly(), size, offset);

        return rows.stream()
                .map(p -> new PostInfo(
                        p.getId(), p.getMemberId(), p.getTitle(), toImageUrl(p.getImageUrl()),
                        splitTags(p.getTags()),
                        p.getLikeCount(), p.getCommentCount()))
                .toList();
    }

    @Override
    public long countPosts(String keyword) {
        SearchCondition cond = toSearchCondition(keyword);
        return springDataPostRepository.countPosts(cond.keyword(), cond.tagOnly());
    }

    // '#'으로 시작하면 태그만 검색 아니면 통합 검색 / 비었거나 공백이면 전체 조회
    private SearchCondition toSearchCondition(String keyword) {
        String trimmed = (keyword == null) ? "" : keyword.trim();

        boolean tagOnly = trimmed.startsWith("#");
        String searchKeyword = tagOnly ? trimmed.substring(1).trim() : trimmed;

        if (searchKeyword.isEmpty()) {
            return new SearchCondition(null, false);
        }
        return new SearchCondition(searchKeyword, tagOnly);
    }


    private record SearchCondition(String keyword, boolean tagOnly) {}

    @Override
    public Set<Long> findLikedPostIds(Long memberId, List<Long> postIds) {
        return new HashSet<>(springDataPostRepository.findLikedPostIds(memberId, postIds));
    }

    @Override
    public Set<Long> findBookmarkedPostIds(Long memberId, List<Long> postIds) {
        return new HashSet<>(springDataPostRepository.findBookmarkedPostIds(memberId, postIds));
    }

    @Override
    public Long save(Post post) {
        return springDataPostRepository.save(PostJpaEntity.fromDomain(post)).getId();
    }

    @Override
    public Optional<Post> findById(Long postId) {
        return springDataPostRepository.findByIdAndDeletedFalse(postId)
                .map(PostJpaEntity::toDomain);
    }

    @Override
    public void minusLikeCount(Long postId) {
        springDataPostRepository.minusLikeCount(postId);
    }

    @Override
    public void plusLikeCount(Long postId) {
        springDataPostRepository.plusLikeCount(postId);
    }

    @Override
    public Optional<PostDetail> getPostDetail(Long postId) {
        return springDataPostRepository.findByIdAndDeletedFalse(postId)
                .map(post -> new PostDetail(
                        post.getId(), post.getMemberId(), post.getTitle(), toImageUrl(post.getImageUrl()),
                        post.getContent(), splitTags(post.getTags()), post.getCreatedAt(),
                        post.getLikeCount(), post.getCommentCount()));
    }

    @Override
    public void plusCommentCount(Long postId) {
        springDataPostRepository.plusCommentCount(postId);
    }

    @Override
    public void minusCommentCount(Long postId) {
        springDataPostRepository.minusCommentCount(postId);
    }

    @Override
    public void softDeleteAllByMemberId(Long memberId, LocalDateTime deletedAt) {
        springDataPostRepository.softDeleteAllByMemberId(memberId, deletedAt);
    }

    @Override
    public int softDeleteAllByMemberIds(List<Long> memberIds, LocalDateTime deletedAt) {
        return springDataPostRepository.softDeleteAllByMemberIds(memberIds, deletedAt);
    }

    // CloudFront 도메인을 붙여 URL로
    private String toImageUrl(String key) {
        return (key == null || key.isBlank()) ? null : cloudFrontDomain + "/" + key;
    }

    // tags는 콤마로 구분되어 있어서 콤마 기준으로 쪼개고 목록으로 변환
    private List<String> splitTags(String tags) {
        if (tags == null || tags.isBlank()) {
            return List.of();
        }
        return Arrays.stream(tags.split(","))
                .map(String::trim)
                .filter(t -> !t.isEmpty())
                .toList();
    }
}