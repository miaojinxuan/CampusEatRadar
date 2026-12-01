package com.fugs.eat.service;

import com.fugs.eat.common.result.PageResult;
import com.fugs.eat.vo.AppealItemVO;
import com.fugs.eat.vo.LoginUserVO;
import com.fugs.eat.vo.ReportItemVO;

public interface ReportService {

    PageResult<ReportItemVO> reports(Integer status, int pageNum, int pageSize);

    PageResult<AppealItemVO> appeals(Integer status, int pageNum, int pageSize);

    /** action: fold 折叠 / delete 删除 / reject 驳回。 */
    void handleReport(Long id, String action, LoginUserVO operator, String ip);

    /** action: approve 恢复展示 / reject 驳回。 */
    void handleAppeal(Long id, String action, LoginUserVO operator, String ip);
}
