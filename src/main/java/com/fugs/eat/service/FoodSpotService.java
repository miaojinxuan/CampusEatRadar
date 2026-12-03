package com.fugs.eat.service;

import com.fugs.eat.common.result.PageResult;
import com.fugs.eat.dto.SpotSubmitDTO;
import com.fugs.eat.vo.LoginUserVO;
import com.fugs.eat.vo.SpotVO;

import java.util.List;

/**
 * 校外宝藏前台服务接口：投稿、搜索、列表与投票。
 */
public interface FoodSpotService {

    Long submit(SpotSubmitDTO dto, LoginUserVO user);

    PageResult<SpotVO> listPublished(Integer category, Integer areaType, String keyword,
                                     int pageNum, int pageSize);

    SpotVO detail(Long id, Long userId);

    List<SpotVO> search(String keyword, int limit);

    SpotVO vote(Long spotId, int voteType, LoginUserVO user);

    List<SpotVO> mine(Long userId);
}
