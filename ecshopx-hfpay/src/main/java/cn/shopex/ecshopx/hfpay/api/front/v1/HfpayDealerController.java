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

package cn.shopex.ecshopx.hfpay.api.front.v1;

import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.FrontAuth;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.common.web.H5FrontAuthAttributes;
import cn.shopex.ecshopx.hfpay.service.enterapply.HfpayDealerEnterapplySaveService;
import cn.shopex.ecshopx.hfpay.service.enterapply.HfpayEnterapplyReadService;
import cn.shopex.ecshopx.hfpay.api.front.v1.doc.HfpayDealerApplysaveBodyDoc;
import cn.shopex.ecshopx.hfpay.api.front.v1.doc.HfpayDealerApplysaveSuccessEnvelopeDoc;
import cn.shopex.ecshopx.hfpay.api.front.v1.doc.HfpayFrontBizFailEnvelopeDoc;
import cn.shopex.ecshopx.hfpay.api.front.v1.doc.HfpayUserapplySuccessEnvelopeDoc;
import cn.shopex.ecshopx.hfpay.api.front.v1.doc.HfpayUserapplyEmptyEnvelopeDoc;
import cn.shopex.ecshopx.espier.api.front.v1.doc.EspierFrontUnauthorizedDingoEnvelopeDoc;
import cn.shopex.ecshopx.espier.api.front.v1.doc.EspierFrontDisabled403EnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_400,
		unauthorized = true,
		notFound = false)
@FrontAuth
@Tag(name = "H5-汇付经销员入驻", description = "经销员入驻信息查询/保存（hfpay dealer front）")
@RestController("hfpayDealerFrontV1")
@RequestMapping("/api/v1/h5app")
public class HfpayDealerController {

	private final HfpayDealerEnterapplySaveService hfpayDealerEnterapplySaveService;
	private final HfpayEnterapplyReadService hfpayEnterapplyReadService;

	public HfpayDealerController(
			HfpayDealerEnterapplySaveService hfpayDealerEnterapplySaveService,
			HfpayEnterapplyReadService hfpayEnterapplyReadService) {
		this.hfpayDealerEnterapplySaveService = hfpayDealerEnterapplySaveService;
		this.hfpayEnterapplyReadService = hfpayEnterapplyReadService;
	}

	@Operation(
			summary = "获取经销员入驻信息",
			description =
					"鉴权面 front：类级 @FrontAuth（拦截器 401 Dingo 401001 / disabled 403 Dingo 403001）；company 属性/claims.user_id 缺陷 → 真实 401（unauthorized=true → Dingo 401001，unauthorizedPassMessage 缺省 false → 固定文案 Unable to authenticate user.）。"
					+ "**无业务入参**（query/body 均不读取）；company_id/user_id 全部取 JWT 会话。"
					+ "查询：hfpay_enterapply WHERE company_id+user_id ORDER BY hfpay_enterapply_id DESC LIMIT 1（同用户多条取最新，不限 apply_type）。"
					+ "命中 → data=enterapplyDetail 84 键（72 列 + 9 个 *_full_url + 3 个控股股东展开键；created_at/updated_at 格式化 yyyy-MM-dd HH:mm:ss；"
					+ "*_full_url 依赖 ecshopx.filesystem.import-image-public-base 配置，未配置或本地路径空 → 恒空串；控股股东 JSON 非法 → 三展开键空串）。"
					+ "无命中 → **data=[]**（HTTP 200 成功空形态，非错误）。只读，无副作用；本方法无业务 400/422 分支。",
			operationId = "h5app.wxapp.hfpay.userapply")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功双形态：详情行 84 键（example 节选，完整键集见 HfpayEnterapplyApplyRow）或 **data=[]**（无命中）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													HfpayUserapplySuccessEnvelopeDoc.class,
													HfpayUserapplyEmptyEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "命中（经销员行节选）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"hfpay_enterapply_id\":1,\"company_id\":11,\"distributor_id\":null,\"user_id\":101,\"apply_type\":\"3\",\"id_card_type\":\"10\",\"user_name\":\"张三\",\"id_card\":\"310101199001011234\",\"user_mobile\":\"13800000000\",\"bank_acct_name\":\"张三\",\"bank_acct_num\":\"6222020000000000000\",\"bank_name\":\"工商银行\",\"status\":\"3\",\"user_cust_id\":\"6666000000000001\",\"acct_id\":\"6666000000000001\",\"resp_code\":\"C00000\",\"resp_desc\":\"成功\",\"business_code_img_full_url\":\"\",\"controlling_shareholder_cust_name\":\"\",\"controlling_shareholder_id_card_type\":\"\",\"controlling_shareholder_id_card\":\"\",\"created_at\":\"2026-12-06 10:00:00\",\"updated_at\":\"2026-12-06 10:00:00\"}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无命中（空数组）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuth 拦截器 JWT 缺失/非法或方法内 company/user_id 缺陷 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EspierFrontUnauthorizedDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（FrontAuth 拦截器直写）：JWT claims.disabled → Dingo {data:{message:该账号已被禁用.,code:403001,status_code:403}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EspierFrontDisabled403EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "disabled",
												value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":403001,\"status_code\":403}}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@GetMapping(value = "/wxapp/hfpay/userapply", name = "获取经销员入驻信息")
	public ResponseEntity<ApiResult<Object>> getInfo(
			@Parameter(hidden = true) HttpServletRequest request) {
		long companyId = parseCompanyIdFromRequest(request);
		long userId = parseUserIdFromRequest(request);
		Map<String, Object> row = hfpayEnterapplyReadService.getEnterapplyByCompanyAndUser(companyId, userId);
		if (row == null) {
			return ResponseEntity.ok(ApiResult.ok(List.of()));
		}
		return ResponseEntity.ok(ApiResult.ok(row));
	}

	@Operation(
			summary = "保存经销员入驻信息",
			description =
					"鉴权面 front：类级 @FrontAuth（拦截器 401 Dingo 401001 / disabled 403 Dingo 403001）；company 属性/claims.user_id 缺陷 → 真实 401（unauthorized=true → Dingo 401001）。"
					+ "@FlexibleBody Map（**仅 body，无 query 合并**）。控制器强制覆写 company_id/user_id（JWT）/apply_type=3/id_card_type=10。"
					+ "必填（嵌入 422）：user_name 用户姓名必填/id_card 身份证号必填/user_mobile 手机号必填/bank_acct_num 银行卡号必填（非空白校验在汇付开户后）。"
					+ "既有申请 status=2/3 → 422 请勿重复申请；user_cust_id 空/0 → **汇付 user01 第三方开户**（resp_code C00000→status 3+user_cust_id/acct_id；C00001/C00002→status 2；其余 → 422 resp_desc 原文）。"
					+ "其余可传键=applyColumnData 72 列白名单（null 忽略，白名单外忽略）。副作用：INSERT/UPDATE hfpay_enterapply + Redis hfpay_order_id 日序号 + 汇付调用。"
					+ "成功 data=回读行 72 列键（created_at/updated_at 格式化 yyyy-MM-dd HH:mm:ss）。",
			operationId = "h5app.wxapp.hfpay.applysave",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "入驻保存入参（@FlexibleBody；4 必填键 + 72 列白名单可选键；company_id/user_id/apply_type/id_card_type 服务端覆写）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = HfpayDealerApplysaveBodyDoc.class),
											examples =
													@ExampleObject(
															name = "body",
															value = "{\"user_name\":\"张三\",\"id_card\":\"310101199001011234\",\"user_mobile\":\"13800000000\",\"bank_acct_num\":\"6222020000000000000\",\"bank_acct_name\":\"张三\",\"bank_name\":\"工商银行\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data=72 列回读行（example 节选，完整键集见 HfpayFrontEnterapplyRow）。业务失败：嵌入 422（必填/重复申请/汇付 resp_desc/保存数据失败等，无 code 键）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													HfpayDealerApplysaveSuccessEnvelopeDoc.class,
													HfpayFrontBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "保存成功（行节选）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"hfpay_enterapply_id\":1,\"company_id\":11,\"user_id\":101,\"apply_type\":\"3\",\"id_card_type\":\"10\",\"user_name\":\"张三\",\"id_card\":\"310101199001011234\",\"user_mobile\":\"13800000000\",\"bank_acct_num\":\"6222020000000000000\",\"status\":\"3\",\"user_cust_id\":\"6666000000000001\",\"created_at\":\"2026-12-06 10:00:00\",\"updated_at\":\"2026-12-06 10:00:00\"}}"),
									@ExampleObject(
											name = "fail-duplicate",
											summary = "重复申请（嵌入 422）",
											value = "{\"data\":{\"message\":\"请勿重复申请\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-name",
											summary = "姓名缺失（嵌入 422）",
											value = "{\"data\":{\"message\":\"用户姓名必填\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuth 拦截器 JWT 缺失/非法或方法内 company/user_id 缺陷 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EspierFrontUnauthorizedDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（FrontAuth 拦截器直写）：JWT claims.disabled → Dingo {data:{message:该账号已被禁用.,code:403001,status_code:403}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EspierFrontDisabled403EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "disabled",
												value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":403001,\"status_code\":403}}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB/Redis/汇付网络异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@PostMapping(value = "/wxapp/hfpay/applysave", name = "保存经销员入驻信息")
	public ResponseEntity<ApiResult<Map<String, Object>>> save(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		long companyId = parseCompanyIdFromRequest(request);
		long userId = parseUserIdFromRequest(request);

		Map<String, Object> merged = body == null ? new LinkedHashMap<>() : new LinkedHashMap<>(body);
		merged.put("company_id", companyId);
		merged.put("user_id", userId);
		merged.put("apply_type", "3");
		merged.put("id_card_type", "10");

		Map<String, Object> data = hfpayDealerEnterapplySaveService.saveDealerApply(companyId, userId, merged);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	private static long parseCompanyIdFromRequest(HttpServletRequest request) {
		Object companyAttr = request.getAttribute(H5FrontAuthAttributes.H5_COMPANY_ID);
		long companyId;
		if (companyAttr instanceof Number n) {
			companyId = n.longValue();
		} else if (companyAttr instanceof String s && !s.isBlank()) {
			try {
				companyId = Long.parseLong(s.trim());
			} catch (NumberFormatException e) {
				throw new UnauthorizedException("无权访问该API,非法访问！");
			}
		} else {
			throw new UnauthorizedException("无权访问该API,非法访问！");
		}
		if (companyId <= 0L) {
			throw new UnauthorizedException("无权访问该API,非法访问！");
		}
		return companyId;
	}

	private static long parseUserIdFromRequest(HttpServletRequest request) {
		Object rawClaims = request.getAttribute(H5FrontAuthAttributes.H5_AUTH_CLAIMS);
		if (!(rawClaims instanceof Map<?, ?> rawMap)) {
			throw new UnauthorizedException("无权访问该API,非法访问！");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> claims = (Map<String, Object>) rawMap;
		return parseUserIdFromClaims(claims);
	}

	private static long parseUserIdFromClaims(Map<String, Object> claims) {
		Object claimUid = claims.get("user_id");
		if (claimUid == null || !authUserIdTruthy(claimUid)) {
			throw new UnauthorizedException("无权访问该API,非法访问！");
		}
		long userId = parseLongFlexible(claimUid, 0L);
		if (userId <= 0L) {
			throw new UnauthorizedException("无权访问该API,非法访问！");
		}
		return userId;
	}

	private static boolean authUserIdTruthy(Object raw) {
		if (raw == null) {
			return false;
		}
		if (raw instanceof Number n) {
			return n.longValue() > 0L;
		}
		String s = raw.toString().trim();
		if (!StringUtils.hasText(s) || "0".equals(s)) {
			return false;
		}
		try {
			return Long.parseLong(s) > 0L;
		} catch (NumberFormatException e) {
			return true;
		}
	}

	private static long parseLongFlexible(Object raw, long defaultVal) {
		if (raw == null) {
			return defaultVal;
		}
		if (raw instanceof Number n) {
			return n.longValue();
		}
		try {
			return Long.parseLong(raw.toString().trim());
		} catch (NumberFormatException e) {
			return defaultVal;
		}
	}
}
