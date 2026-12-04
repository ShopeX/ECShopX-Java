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

package cn.shopex.ecshopx.shuyun.api.admin.v1;

import cn.shopex.ecshopx.common.annotation.Activated;
import cn.shopex.ecshopx.common.annotation.AdminAuth;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.ShopLog;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.shuyun.service.openplatform.LoyaltyGradeSyncService;
import jakarta.servlet.http.HttpServletRequest;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import cn.shopex.ecshopx.shuyun.api.admin.v1.doc.ShuyunAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.shuyun.api.admin.v1.doc.ShuyunAuthFailWrappedEnvelopeDoc;
import cn.shopex.ecshopx.shuyun.api.admin.v1.doc.ShuyunForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.shuyun.api.admin.v1.doc.ShuyunServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.shuyun.api.admin.v1.doc.ShuyunLoyaltyGradeSyncSuccessEnvelopeDoc;
import cn.shopex.ecshopx.shuyun.api.admin.v1.doc.ShuyunLoyaltyGradeSyncBizFailEnvelopeDoc;
import cn.shopex.ecshopx.shuyun.api.admin.v1.doc.ShuyunLoyaltyGradeSyncActivatedFailEnvelopeDoc;

/** B3：手动同步数云会员等级档案。 */
@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_422,
		unauthorized = true,
		notFound = true)
@AdminAuth
@ShopLog
@Tag(name = "管理端-数云等级同步", description = "数云会员等级档案手动同步（shuyun loyalty grade）")
@RestController("shuyunOpenPlatformLoyaltyGradeSyncAdminV1")
@RequestMapping("/api/v1")
public class ShuyunOpenPlatformLoyaltyGradeSyncController {

	private static final String OPERATOR_JWT_USER_DATA =
			"cn.shopex.ecshopx.espier.security.OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA";

	private final LoyaltyGradeSyncService loyaltyGradeSyncService;

	public ShuyunOpenPlatformLoyaltyGradeSyncController(LoyaltyGradeSyncService loyaltyGradeSyncService) {
		this.loyaltyGradeSyncService = loyaltyGradeSyncService;
	}

	@Operation(
			summary = "数云开放网关-等级手动同步",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性非 Map / company"
					+ "_id 缺失或非数字 → **unauthorized=true → 真实 401 包装 code=401001**）。无业务入参。前置：配置须就绪（auth_value/is"
					+ "_enabled=1/app_id/app_secret/access_token 齐全且未过期，否则 422「数云开放网关未就绪或未完成授权，暂无法同步等级」）；须存在自营虚"
					+ "拟店铺（distribution_distributor.distributor_self=1，否则 422 英文句）。**同步 HTTP 调数云网关 shuyun.loyal"
					+ "ty.card.grade.query**（shopId=虚拟店铺ID+后缀（默认 -off）、platCode=OFFLINE）；grades 行映射 gradeId→gra"
					+ "de_id/name→grade_name/id→grade_level（须>0/非空）；**任一行非法 → HTTP 200 code=200 data={ok:false,"
					+ "error_code:LOYALTY_GRADE_SYNC_VALIDATION_FAILED,message,failures}**（行级明细 3 或 6 键）；全部合法 →"
					+ " 会员卡等级批量 UPSERT（kaquan，按 external_id 非默认等级）→ data={ok:true,synced_count}。网关/保存等运行时异常 → 控"
					+ "制器包装 ResourceException → 200 嵌入 422（原文案或「等级同步失败」）。POST 触发 @ShopLog。@Activated(shuyun.ope"
					+ "n_platform.loyalty.grade.sync) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/4"
					+ "00002/42014）。",
			operationId = "shuyun.open_platform.loyalty.grade.sync")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200，data={ok:true,synced_count}；"
								+ "**行级校验失败亦 code=200**，data={ok:false,error_code,message,failures}。"
								+ "前置/网关/保存失败：data.status_code=422（文案清单见 ShuyunLoyaltyGradeSyncBizFailData）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													ShuyunLoyaltyGradeSyncSuccessEnvelopeDoc.class,
													ShuyunLoyaltyGradeSyncBizFailEnvelopeDoc.class,
													ShuyunLoyaltyGradeSyncActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "同步成功（3 个等级）",
													value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"ok\":true,\"synced_count\":3}}"),
									@ExampleObject(
											name = "validation-failed",
											summary = "行级校验失败（仍 code=200，ok=false）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"ok\":false,\"error_code\":\"LOYALTY_GRADE_"
											+ "SYNC_VALIDATION_FAILED\",\"message\":\"Loyalty grade sync failed with row-level validati"
											+ "on errors.\",\"failures\":[{\"index\":1,\"reason\":\"invalid_grade_row\",\"message\":\"g"
											+ "radeId/name/id invalid\",\"gradeId\":\"0\",\"name\":\"\",\"id\":\"-1\"}]}}"),
									@ExampleObject(
											name = "fail-notready",
											summary = "网关未就绪（嵌入 422）",
											value = "{\"data\":{\"message\":\"数云开放网关未就绪或未完成授权，暂无法同步等级\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【shuyun.open_platform.loyalty.grade.sync】\",\"status_cod"
													+ "e\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 JWT 属性非 Map/company_id 无效 → unauthorized=true 包装 "
								+ "{data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													ShuyunAuthFailDingoEnvelopeDoc.class,
													ShuyunAuthFailWrappedEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "unauthorized-dingo",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid"
													+ " authorization header.\",\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":"
											+ "401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败 →"
								+ " 标准 ApiResult {code:403,msg:异常文案}（NON_NULL，data 省略；空文案时「未登录」）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = ShuyunForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"用户信息错误，checkUserAuth\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案（控制器已包装大多数运行时异常为 422 嵌入）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = ShuyunServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "shuyun.open_platform.loyalty.grade.sync")
	@PostMapping(value = "/shuyun/open-platform/loyalty/grade/sync", name = "数云开放网关-等级手动同步")
	public ResponseEntity<ApiResult<Map<String, Object>>> postManualSync(
			@Parameter(hidden = true) HttpServletRequest request) {
		long companyId = companyId(request);
		try {
			Map<String, Object> report = loyaltyGradeSyncService.syncByCompanyIdWithReport(companyId);
			return ResponseEntity.ok(ApiResult.ok(report));
		} catch (ResourceException e) {
			throw e;
		} catch (RuntimeException e) {
			throw new ResourceException(
					e.getMessage() == null || e.getMessage().isBlank() ? "等级同步失败" : e.getMessage());
		}
	}

	private static long companyId(HttpServletRequest request) {
		Object raw = request.getAttribute(OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> map)) {
			throw new UnauthorizedException("未登录");
		}
		Object cid = map.get("company_id");
		if (cid instanceof Number n) {
			return n.longValue();
		}
		if (cid != null) {
			try {
				return Long.parseLong(String.valueOf(cid).trim());
			} catch (NumberFormatException ignored) {
				// fall through
			}
		}
		throw new UnauthorizedException("未登录");
	}
}
