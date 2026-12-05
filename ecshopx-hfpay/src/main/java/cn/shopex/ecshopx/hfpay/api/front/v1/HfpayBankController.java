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
import cn.shopex.ecshopx.hfpay.service.bank.HfpayBankGetInfoService;
import cn.shopex.ecshopx.hfpay.service.bank.HfpayBankListService;
import cn.shopex.ecshopx.hfpay.service.bank.HfpayBankSaveService;
import cn.shopex.ecshopx.hfpay.service.bank.HfpayBankUnbindService;
import cn.shopex.ecshopx.hfpay.service.enterapply.HfpayHfFileRequestMergeService;
import cn.shopex.ecshopx.hfpay.api.front.v1.doc.HfpayBankdelBodyDoc;
import cn.shopex.ecshopx.hfpay.api.front.v1.doc.HfpayBankinfoSuccessEnvelopeDoc;
import cn.shopex.ecshopx.hfpay.api.front.v1.doc.HfpayBanklistSuccessEnvelopeDoc;
import cn.shopex.ecshopx.hfpay.api.front.v1.doc.HfpayBanksaveBodyDoc;
import cn.shopex.ecshopx.hfpay.api.front.v1.doc.HfpayBanksaveSuccessEnvelopeDoc;
import cn.shopex.ecshopx.hfpay.api.front.v1.doc.HfpayBankdelSuccessEnvelopeDoc;
import cn.shopex.ecshopx.hfpay.api.front.v1.doc.HfpayFrontParam400EnvelopeDoc;
import cn.shopex.ecshopx.hfpay.api.front.v1.doc.HfpayFrontBizFailEnvelopeDoc;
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
import java.util.List;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_400,
		unauthorized = true,
		notFound = false)
@FrontAuth
@Tag(name = "H5-汇付银行卡", description = "提现银行卡查询/保存/解绑（hfpay bank front）")
@RestController("hfpayBankFrontV1")
@RequestMapping("/api/v1/h5app")
public class HfpayBankController {

	private final HfpayBankUnbindService hfpayBankUnbindService;
	private final HfpayBankSaveService hfpayBankSaveService;
	private final HfpayHfFileRequestMergeService hfpayHfFileRequestMergeService;
	private final HfpayBankGetInfoService hfpayBankGetInfoService;
	private final HfpayBankListService hfpayBankListService;

	public HfpayBankController(
			HfpayBankUnbindService hfpayBankUnbindService,
			HfpayBankSaveService hfpayBankSaveService,
			HfpayHfFileRequestMergeService hfpayHfFileRequestMergeService,
			HfpayBankGetInfoService hfpayBankGetInfoService,
			HfpayBankListService hfpayBankListService) {
		this.hfpayBankUnbindService = hfpayBankUnbindService;
		this.hfpayBankSaveService = hfpayBankSaveService;
		this.hfpayHfFileRequestMergeService = hfpayHfFileRequestMergeService;
		this.hfpayBankGetInfoService = hfpayBankGetInfoService;
		this.hfpayBankListService = hfpayBankListService;
	}

	@Operation(
			summary = "获取单条银行卡信息",
			description =
					"鉴权面 front：类级 @FrontAuth（拦截器 401 Dingo 401001 / disabled 403 Dingo 403001）；company 属性缺陷 → 真实 401；user_id 可选（有则等值过滤）。"
					+ "distributor_id 可选（trim 非空白须 Long，否则嵌入 400 distributor_id 参数格式错误；等值过滤）。"
					+ "updated_at DESC, id DESC LIMIT 1；无行 → **data=[]（空数组）**。data 命中为 13 固定键行（toDetailMap；created_at/updated_at 格式化；card_num DB 原样明文）。只读。",
			operationId = "h5app.wxapp.hfpay.bankinfo",
			parameters = {
				@Parameter(name = "distributor_id", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "店铺 id（可选；非空白须 Long 否则嵌入 400；等值过滤）", example = "0", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description = "HTTP 200。成功双形态：银行卡行 13 键或 data=[]（无匹配）。业务失败：嵌入 400 distributor_id 参数格式错误（无 code 键）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													HfpayBankinfoSuccessEnvelopeDoc.class,
													HfpayFrontParam400EnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"hfpay_bank_card_id\":1,\"company_id\":11,\"distributor_id\":0,\"user_id\":101,\"user_cust_id\":\"6666000000000001\",\"card_type\":null,\"bank_id\":\"01020000\",\"bank_name\":\"工商银行\",\"card_num\":\"6222020000000000000\",\"bind_card_id\":\"BC001\",\"is_cash\":\"1\",\"created_at\":\"2026-12-06 10:00:00\",\"updated_at\":\"2026-12-06 10:00:00\"}}"),
									@ExampleObject(
											name = "success-empty",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}"),
									@ExampleObject(
											name = "fail-distributor",
											summary = "distributor_id 非数字（嵌入 400）",
											value = "{\"data\":{\"message\":\"distributor_id 参数格式错误\",\"status_code\":400}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuth 拦截器 JWT 缺失/非法或方法内 company 属性缺陷 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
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
	@GetMapping(value = "/wxapp/hfpay/bankinfo", name = "获取单条银行卡信息")
	public ResponseEntity<ApiResult<Object>> getInfo(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "distributor_id", required = false) String distributorId) {
		long companyId = parseCompanyIdFromRequest(request);
		Long optionalUserId = parseOptionalAuthUserIdFromRequest(request);
		Object data = hfpayBankGetInfoService.getBankCardAsResponseData(companyId, optionalUserId, distributorId);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "获取多条银行卡信息",
			description =
					"鉴权面 front：类级 @FrontAuth（拦截器 401 Dingo 401001 / disabled 403 Dingo 403001）；company 属性缺陷 → 真实 401；user_id 可选（有则等值过滤）。"
					+ "distributor_id 可选（trim 非空白非数字 → **1=0 空结果不报错**，区别 bankinfo 的 400；数字等值过滤）。"
					+ "**data 为行数组**（复用 HfpayFrontBankCardRow 13 键；updated_at DESC,id DESC 全量；无匹配 []）。只读。",
			operationId = "h5app.wxapp.hfpay.banklist",
			parameters = {
				@Parameter(name = "distributor_id", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "店铺 id（可选；非数字 → 空列表不报错；数字等值过滤）", example = "0", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description = "HTTP 200。成功：标准 ApiResult data=行数组（13 键；无匹配/非法 distributor_id → []）。本方法无业务失败分支。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = HfpayBanklistSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[{\"hfpay_bank_card_id\":1,\"company_id\":11,\"distributor_id\":0,\"user_id\":101,\"user_cust_id\":\"6666000000000001\",\"card_type\":null,\"bank_id\":\"01020000\",\"bank_name\":\"工商银行\",\"card_num\":\"6222020000000000000\",\"bind_card_id\":\"BC001\",\"is_cash\":\"1\",\"created_at\":\"2026-12-06 10:00:00\",\"updated_at\":\"2026-12-06 10:00:00\"}]}"),
									@ExampleObject(
											name = "success-empty",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuth 拦截器 JWT 缺失/非法或方法内 company 属性缺陷 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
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
	@GetMapping(value = "/wxapp/hfpay/banklist", name = "获取多条银行卡信息")
	public ResponseEntity<ApiResult<List<Map<String, Object>>>> getList(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "distributor_id", required = false) String distributorId) {
		long companyId = parseCompanyIdFromRequest(request);
		Long optionalUserId = parseOptionalAuthUserIdFromRequest(request);
		List<Map<String, Object>> data = hfpayBankListService.listBankCardsAsMaps(companyId, optionalUserId, distributorId);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "保存提现银行卡",
			description =
					"鉴权面 front：类级 @FrontAuth（拦截器 401 Dingo 401001 / disabled 403 Dingo 403001）；company 属性/claims.user_id 缺陷 → 真实 401。"
					+ "@FlexibleBody Map + query/form 首值合并后 body 非 null 键覆盖。服务端强制覆写 company_id/user_id/card_type=1/is_cash=1/user_cust_id（入驻行）。"
					+ "前置：入驻行缺失或 user_cust_id 空 → 嵌入 422 您还未开通汇付天下商户号，无法进行银行卡绑定；既有同卡 bind_card_id 非空 → 422 请勿重复绑定。"
					+ "**汇付 bind01 第三方绑卡**（resp_code C00000/A51003 且 bind_card_id 非空才成功；否则 422 resp_desc/绑卡失败）。"
					+ "校验（422）：绑卡类型必填·不正确（恒 1 恒过）/用户客户号必填/银行卡号必填；distributor_id 非空白非整数 → 嵌入 400。"
					+ "@Transactional INSERT/UPDATE hfpay_bank_card；成功 data=回读行 13 键（复用 HfpayFrontBankCardRow）。副作用另含 Redis 日序号。",
			operationId = "h5app.wxapp.hfpay.banksave",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "保存入参（@FlexibleBody；query/form 等价，body 优先；card_num 必填；card_type/is_cash/user_cust_id 服务端覆写）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = HfpayBanksaveBodyDoc.class),
											examples =
													@ExampleObject(
															name = "body",
															value = "{\"card_num\":\"6222020000000000000\",\"bank_name\":\"工商银行\",\"distributor_id\":0}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data=13 键回读行。业务失败同 200：嵌入 422（未开通/重复绑定/必填/汇付 resp_desc）或嵌入 400（distributor_id 格式），无 code 键。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													HfpayBanksaveSuccessEnvelopeDoc.class,
													HfpayFrontBizFailEnvelopeDoc.class,
													HfpayFrontParam400EnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"hfpay_bank_card_id\":1,\"company_id\":11,\"distributor_id\":0,\"user_id\":101,\"user_cust_id\":\"6666000000000001\",\"card_type\":\"1\",\"bank_id\":null,\"bank_name\":\"工商银行\",\"card_num\":\"6222020000000000000\",\"bind_card_id\":\"BC001\",\"is_cash\":\"1\",\"created_at\":\"2026-12-06 10:00:00\",\"updated_at\":\"2026-12-06 10:00:00\"}}"),
									@ExampleObject(
											name = "fail-no-merchant",
											summary = "未开通商户号（嵌入 422）",
											value = "{\"data\":{\"message\":\"您还未开通汇付天下商户号，无法进行银行卡绑定\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-duplicate",
											summary = "重复绑定（嵌入 422）",
											value = "{\"data\":{\"message\":\"请勿重复绑定\",\"status_code\":422}}")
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB/汇付网络异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@PostMapping(value = "/wxapp/hfpay/banksave", name = "保存提现银行卡")
	public ResponseEntity<ApiResult<Map<String, Object>>> save(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		long companyId = parseCompanyIdFromRequest(request);
		long userId = parseRequiredAuthUserIdFromRequest(request);
		Map<String, Object> merged = hfpayHfFileRequestMergeService.merge(request, body);
		Map<String, Object> data = hfpayBankSaveService.saveWithdrawBankCard(companyId, userId, merged);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "解除并删除绑定银行卡",
			description =
					"鉴权面 front：类级 @FrontAuth（拦截器 401 Dingo 401001 / disabled 403 Dingo 403001）；company 属性缺陷 → 真实 401；user_id 可选（有则加等值过滤）。"
					+ "@FlexibleBody Map + query/form 首值合并后 body 非 null 键覆盖。"
					+ "card_num 必填非空白（→ 嵌入 400 缺少必填参数: card_num）；distributor_id 可选非空白须有效整数（→ 嵌入 400 distributor_id 格式错误，须为有效整数）。"
					+ "定位 company+card_num（+user_id/distributor_id）selectOne；无卡 → data={result:false} 不报错。"
					+ "bind_card_id 非空 → **汇付 unbd01 第三方解绑**（resp_code 非 C00000/C00001/C00002 → 嵌入 422 resp_desc 原文）；随后 **DELETE hfpay_bank_card**（行数>0 → result true）。副作用另含 Redis 日序号。",
			operationId = "h5app.wxapp.hfpay.bankdel",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "解绑入参（@FlexibleBody；query/form 等价，body 优先；card_num 必填）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = HfpayBankdelBodyDoc.class),
											examples =
													@ExampleObject(
															name = "body",
															value = "{\"card_num\":\"6222020000000000000\",\"distributor_id\":0}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data={result:Boolean}（无卡 false）。业务失败同 200：嵌入 400（card_num/distributor_id）或嵌入 422（汇付 resp_desc），无 code 键。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													HfpayBankdelSuccessEnvelopeDoc.class,
													HfpayFrontParam400EnvelopeDoc.class,
													HfpayFrontBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"result\":true}}"),
									@ExampleObject(
											name = "success-no-card",
											summary = "无匹配卡（result false）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"result\":false}}"),
									@ExampleObject(
											name = "fail-card-num",
											summary = "card_num 缺失（嵌入 400）",
											value = "{\"data\":{\"message\":\"缺少必填参数: card_num\",\"status_code\":400}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuth 拦截器 JWT 缺失/非法或方法内 company 属性缺陷 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB/汇付网络异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@PostMapping(value = "/wxapp/hfpay/bankdel", name = "解除并删除绑定银行卡")
	public ResponseEntity<ApiResult<Map<String, Object>>> unBindBank(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		long companyId = parseCompanyIdFromRequest(request);
		Long optionalUserId = parseOptionalAuthUserIdFromRequest(request);
		Map<String, Object> merged = hfpayHfFileRequestMergeService.merge(request, body);
		boolean result = hfpayBankUnbindService.unbindBank(companyId, optionalUserId, merged);
		return ResponseEntity.ok(ApiResult.ok(Map.of("result", result)));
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

	private static long parseRequiredAuthUserIdFromRequest(HttpServletRequest request) {
		Object rawClaims = request.getAttribute(H5FrontAuthAttributes.H5_AUTH_CLAIMS);
		if (!(rawClaims instanceof Map<?, ?> rawMap)) {
			throw new UnauthorizedException("无权访问该API,非法访问！");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> claims = (Map<String, Object>) rawMap;
		Object claimUid = claims.get("user_id");
		if (claimUid == null) {
			throw new UnauthorizedException("无权访问该API,非法访问！");
		}
		long userId = parseLongFlexible(claimUid, 0L);
		if (userId <= 0L) {
			throw new UnauthorizedException("无权访问该API,非法访问！");
		}
		return userId;
	}

	private static Long parseOptionalAuthUserIdFromRequest(HttpServletRequest request) {
		Object rawClaims = request.getAttribute(H5FrontAuthAttributes.H5_AUTH_CLAIMS);
		if (!(rawClaims instanceof Map<?, ?> rawMap)) {
			return null;
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> claims = (Map<String, Object>) rawMap;
		Object claimUid = claims.get("user_id");
		if (claimUid == null || !authUserIdTruthy(claimUid)) {
			return null;
		}
		long userId = parseLongFlexible(claimUid, 0L);
		if (userId <= 0L) {
			return null;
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
