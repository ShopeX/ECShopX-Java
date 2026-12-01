/**
 * Copyright 2019-2026 ShopeX
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package cn.shopex.ecshopx.espier.api.admin.v1;

import cn.shopex.ecshopx.common.annotation.AdminLog;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.espier.api.admin.v1.doc.EspierOperatorGetLevelSuccessEnvelopeDoc;
import cn.shopex.ecshopx.espier.api.admin.v1.dto.OperatorLoginRequest;
import cn.shopex.ecshopx.espier.service.OperatorLoginFacade;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "管理端-登录认证", description = "运营端登录与登录验证等级（operator auth）")
@RestController("espierAdminV1Auth")
@RequestMapping("/api/v1/operator")
public class AuthController {

	private final OperatorLoginFacade operatorLoginFacade;

	public AuthController(OperatorLoginFacade operatorLoginFacade) {
		this.operatorLoginFacade = operatorLoginFacade;
	}

	@AdminLog
	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			unauthorizedHttpOk = true,
			notFound = true)
	@PostMapping(value = "/login", name = "登录")
	public ResponseEntity<ApiResult<Map<String, String>>> login(@FlexibleBody @Valid OperatorLoginRequest body) {
		String jwt = operatorLoginFacade.login(body);
		return ResponseEntity.ok(ApiResult.ok(Map.of("token", jwt)));
	}

	@Operation(
			summary = "获取登录验证等级",
			description =
					"**鉴权面：公开/匿名**（登录前调用）：方法/类均无 @AdminAuth（AdminAuthInterceptor 无注解即放行），"
							+ "OperatorJwtAuthenticationFilter.shouldNotFilter 显式豁免 POST /api/v1/operator/getLevel，无需 Authorization；无 @Activated 菜单校验。"
							+ "security 置空覆盖 admin 分组默认 AdminBearer（仅文档，不改运行期鉴权）。"
							+ "无请求字段。副作用：无（仅读配置 ADMIN_LOGIN_CHECK_LEVEL）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 1 键 level（string）："
							+ "配置 ADMIN_LOGIN_CHECK_LEVEL 值（缺省空串）；\"img_code\" → 登录须图形验证码（前端各登录页据此拉取验证码）；空串/其它值 → 不要求。"
							+ "本路径不抛业务异常；未捕获异常 → 真实 500 标准 ApiResult。",
			operationId = "espier.operator.getLevel")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 level"
								+ "（\"img_code\" 登录须图形验证码；空串/其它值不要求）。本端点匿名，无鉴权失败形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EspierOperatorGetLevelSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success-img-code",
											summary = "配置为图形验证码等级",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"level\":\"img_code\"}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "未配置（缺省空串，不要求验证码）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"level\":\"\"}}")
								})),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；其它未捕获运行时异常也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@SecurityRequirements
	@AdminLog
	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = true)
	@PostMapping(value = "/getLevel", name = "获取登录验证等级")
	public ResponseEntity<ApiResult<Map<String, String>>> getLevel() {
		return ResponseEntity.ok(ApiResult.ok(Map.of("level", operatorLoginFacade.getLoginCheckLevel())));
	}
}
