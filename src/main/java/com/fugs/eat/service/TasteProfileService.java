package com.fugs.eat.service;

import com.fugs.eat.vo.TastePersonaDistVO;
import com.fugs.eat.vo.TasteProfileVO;

import java.util.List;

/**
 * M14 干饭画像：聚合、人格、六维雷达、趣味标签、隐私与刷新。
 */
public interface TasteProfileService {

    /** 画像详情；无快照时同步重算。viewerId 用于判断是否本人。 */
    TasteProfileVO getProfile(Long targetId, Long viewerId);

    /** 手动重算，每人每天 1 次，超出抛 42901。 */
    TasteProfileVO refresh(Long userId);

    void updateHidden(Long userId, int hidden);

    /** 行为变化时标脏，由定时任务每 5 分钟批量重算。 */
    void markDirty(Long userId);

    /** 重算脏用户，返回处理数。 */
    int flushDirty();

    /** 每日全量重算近 180 天有行为的用户，返回处理数。 */
    int recalcAll();

    /** 全校人格分布 Top N。 */
    List<TastePersonaDistVO> distribution(int limit);
}
