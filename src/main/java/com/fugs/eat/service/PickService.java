package com.fugs.eat.service;

import com.fugs.eat.dto.PickDTO;
import com.fugs.eat.vo.LoginUserVO;
import com.fugs.eat.vo.PickResultVO;
import com.fugs.eat.vo.TodayPickVO;

public interface PickService {

    /** 摇一摇：候选过滤 → 加权随机 → 落库 → 理由。 */
    PickResultVO pick(PickDTO dto, LoginUserVO user);

    /** 今日食签（含连续天数）。 */
    TodayPickVO today(LoginUserVO user);

    /** 连续天数：今天没摇则从昨天往前算。 */
    int streak(LoginUserVO user);

    /** 确认吃过，仅限摇中后 24 小时内。 */
    void markEaten(Long pickId, LoginUserVO user);

    /** 喜欢 1 / 不喜欢 2。 */
    void feedback(Long pickId, Integer feedback, LoginUserVO user);
}
