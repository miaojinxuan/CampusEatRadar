package com.fugs.eat.service.highlight;

import com.fugs.eat.algorithm.ReviewTrustFunction;
import com.fugs.eat.mapper.HighlightMapper;
import com.fugs.eat.vo.AuditItemVO;
import com.fugs.eat.vo.ReviewTrustRowVO;
import com.fugs.eat.vo.ReviewVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 评价可信度：批量补充 trustScore / trustLevel / trustLabel，避免 N+1。
 *
 * <p>评分公式在 {@link ReviewTrustFunction} 中；本类只负责按评价 id 批量取数、
 * 计算阈值并回填 VO。功能关闭时不改变任何字段。</p>
 */
@Service
public class ReviewTrustService {

    @Autowired
    private HighlightMapper highlightMapper;

    @Value("${highlight.review-trust.enabled:true}")
    private boolean enabled;

    @Value("${highlight.review-trust.trusted-threshold:80}")
    private int trustedThreshold;

    @Value("${highlight.review-trust.disputed-threshold:60}")
    private int disputedThreshold;

    @Value("${highlight.review-trust.new-user-days:7}")
    private int newUserDays;

    /** 详情页 / 我的评价共用。 */
    public void enrichReviews(List<ReviewVO> reviews) {
        if (!enabled || reviews == null || reviews.isEmpty()) {
            return;
        }
        List<Long> ids = new ArrayList<>(reviews.size());
        for (ReviewVO review : reviews) {
            if (review.getId() != null) {
                ids.add(review.getId());
            }
        }
        Map<Long, ReviewTrustRowVO> rows = load(ids);
        for (ReviewVO review : reviews) {
            ReviewTrustRowVO row = rows.get(review.getId());
            if (row == null) {
                continue;
            }
            apply(row.getRiskScore(), row.getReportCnt(), row.getUsefulCnt(),
                    row.getCredit(), row.getRegisterDays(),
                    review::setTrustScore, review::setTrustLevel, review::setTrustLabel);
        }
    }

    /** 后台评价审核队列。 */
    public void enrichAudit(List<AuditItemVO> items) {
        if (!enabled || items == null || items.isEmpty()) {
            return;
        }
        List<Long> ids = new ArrayList<>(items.size());
        for (AuditItemVO item : items) {
            if (item.getId() != null) {
                ids.add(item.getId());
            }
        }
        Map<Long, ReviewTrustRowVO> rows = load(ids);
        for (AuditItemVO item : items) {
            ReviewTrustRowVO row = rows.get(item.getId());
            if (row == null) {
                continue;
            }
            apply(row.getRiskScore(), row.getReportCnt(), row.getUsefulCnt(),
                    row.getCredit(), row.getRegisterDays(),
                    item::setTrustScore, item::setTrustLevel, item::setTrustLabel);
        }
    }

    private Map<Long, ReviewTrustRowVO> load(List<Long> ids) {
        if (ids.isEmpty()) {
            return Collections.emptyMap();
        }
        Map<Long, ReviewTrustRowVO> map = new HashMap<>();
        for (ReviewTrustRowVO row : highlightMapper.selectReviewTrustRows(ids)) {
            map.put(row.getReviewId(), row);
        }
        return map;
    }

    private void apply(Integer riskScore, Integer reportCnt, Integer usefulCnt,
                       Integer credit, Integer registerDays,
                       java.util.function.IntConsumer scoreSetter,
                       java.util.function.Consumer<String> levelSetter,
                       java.util.function.Consumer<String> labelSetter) {
        int score = ReviewTrustFunction.score(riskScore,
                reportCnt == null ? 0 : reportCnt,
                usefulCnt == null ? 0 : usefulCnt,
                credit == null ? 100 : credit);
        String level = ReviewTrustFunction.level(score, registerDays, newUserDays,
                trustedThreshold, disputedThreshold);
        scoreSetter.accept(score);
        levelSetter.accept(level);
        labelSetter.accept(ReviewTrustFunction.label(level));
    }
}
