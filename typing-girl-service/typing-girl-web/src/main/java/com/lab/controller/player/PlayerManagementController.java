package com.lab.controller.player;

import com.lab.modules.players.constant.PlayerAdminApi;
import com.lab.modules.players.params.PlayerAccountParam;
import com.lab.modules.user.dto.SysSimpleUserDTO;
import com.lab.web.domain.Result;
import com.lab.web.page.*;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import javax.validation.Valid;
import com.lab.modules.players.service.PlayerAccountService;

@RestController
@RequiredArgsConstructor
@RequestMapping(PlayerAdminApi.INTERNAL)
public class PlayerManagementController {
    private final PlayerAccountService playerAccountService;

    @Operation(summary = "分页查询玩家")
    @PostMapping(PlayerAdminApi.PAGE)
    public Result<PageData<SysSimpleUserDTO>> page(@Valid @RequestBody PageParam param) {
        return Result.successful(playerAccountService.page(param));
    }

    @Operation(summary = "注册玩家")
    @PostMapping(PlayerAdminApi.REGISTER)
    public Result<Void> register(@Valid @RequestBody PlayerAccountParam param) {
        playerAccountService.register(param);
        return Result.successful();
    }

    @Operation(summary = "修改玩家")
    @PutMapping(PlayerAdminApi.UPDATE)
    public Result<Void> update(@PathVariable long id, @Valid @RequestBody PlayerAccountParam param) {
        playerAccountService.update(id, param);
        return Result.successful();
    }
}
