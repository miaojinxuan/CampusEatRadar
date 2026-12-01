package com.fugs.eat.service;

import com.fugs.eat.entity.Stall;
import com.fugs.eat.vo.LoginUserVO;

/**
 * 商家自助店铺：邀请码只限定食堂，商家审核通过后自行上传/维护店铺。
 */
public interface MerchantStallService {

    /** 当前商家的店铺；尚未上传时返回 null。 */
    Stall myStall(LoginUserVO operator);

    /**
     * 保存当前商家的店铺：新店铺强制归属登录账号的食堂且默认停用；
     * 已有店铺只能修改本食堂内的店铺。
     */
    Long saveMyStall(LoginUserVO operator, Stall form, String ip);
}
