package com.competition.module.registration.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.competition.common.annotation.RequireRole;
import com.competition.common.result.R;
import com.competition.module.registration.dto.RegistrationQueryReq;
import com.competition.module.registration.dto.RegistrationVO;
import com.competition.module.registration.service.RegistrationService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 报名控制器
 */
@RestController
@RequestMapping("/api/registration")
@RequiredArgsConstructor
public class RegistrationController {

    private final RegistrationService registrationService;

    /**
     * 分页查询报名列表
     */
    @GetMapping
    @RequireRole("COMPETITION_MANAGER")
    public R<IPage<RegistrationVO>> page(RegistrationQueryReq req,
                                         HttpServletRequest request) {
        Long managerId = (Long) request.getAttribute("userId");
        return R.ok(registrationService.page(req, managerId));
    }

    /**
     * 导出报名名单
     */
    @GetMapping("/export/{competitionId}")
    @RequireRole("COMPETITION_MANAGER")
    public R<List<RegistrationVO>> export(@PathVariable Long competitionId,
                                          HttpServletRequest request) {
        Long managerId = (Long) request.getAttribute("userId");
        return R.ok(registrationService.exportList(competitionId, managerId));
    }
}
