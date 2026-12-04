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

package cn.shopex.ecshopx.community.api.front.v1.chief;

import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.FrontAuth;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.H5FrontAuthAttributes;
import cn.shopex.ecshopx.community.service.CommunityChiefCashWithdrawalApplyService;
import cn.shopex.ecshopx.community.service.CommunityChiefCashWithdrawalFrontQueryService;
import cn.shopex.ecshopx.community.service.CommunityChiefService;
import cn.shopex.ecshopx.community.api.front.v1.chief.doc.CommunityWithdrawalListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.community.api.front.v1.chief.doc.CommunityWithdrawalListParamFailEnvelopeDoc;
import cn.shopex.ecshopx.community.api.front.v1.chief.doc.CommunityWithdrawalApplySuccessEnvelopeDoc;
import cn.shopex.ecshopx.community.api.front.v1.chief.doc.CommunityWithdrawalApplyBizFailEnvelopeDoc;
import cn.shopex.ecshopx.community.api.front.v1.chief.doc.CommunityWithdrawalApplyMoney400EnvelopeDoc;
import cn.shopex.ecshopx.community.api.front.v1.chief.doc.CommunityWithdrawalAccountSuccessEnvelopeDoc;
import cn.shopex.ecshopx.community.api.front.v1.chief.doc.CommunityWithdrawalAccountBizFailEnvelopeDoc;
import cn.shopex.ecshopx.community.api.front.v1.chief.doc.CommunityWithdrawalAccountUpdateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.community.api.front.v1.chief.doc.CommunityWithdrawalCountSuccessEnvelopeDoc;
import cn.shopex.ecshopx.community.api.front.v1.chief.doc.CommunityChiefDenied403EnvelopeDoc;
import cn.shopex.ecshopx.community.api.front.v1.chief.doc.CommunityFrontUnauthorizedDingoEnvelopeDoc;
import cn.shopex.ecshopx.community.api.front.v1.chief.doc.CommunityFrontDisabled403EnvelopeDoc;
import cn.shopex.ecshopx.community.api.front.v1.chief.doc.CommunityFrontServerErrorEnvelopeDoc;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.LinkedHashMap;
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
@Tag(name = "H5-社区团购提现", description = "团长佣金提现（community chief cash withdrawal）")
@RestController("communityFrontChiefV1CashWithdrawal")
@RequestMapping("/api/v1/h5app")
public class CommunityChiefCashWithdrawalController {

	private final CommunityChiefCashWithdrawalFrontQueryService communityChiefCashWithdrawalFrontQueryService;
	private final CommunityChiefService communityChiefService;
	private final CommunityChiefCashWithdrawalApplyService communityChiefCashWithdrawalApplyService;

	public CommunityChiefCashWithdrawalController(
			CommunityChiefCashWithdrawalFrontQueryService communityChiefCashWithdrawalFrontQueryService,
			CommunityChiefService communityChiefService,
			CommunityChiefCashWithdrawalApplyService communityChiefCashWithdrawalApplyService) {
		this.communityChiefCashWithdrawalFrontQueryService = communityChiefCashWithdrawalFrontQueryService;
		this.communityChiefService = communityChiefService;
		this.communityChiefCashWithdrawalApplyService = communityChiefCashWithdrawalApplyService;
	}

	@Operation(
			summary = "团长提现申请",
			description =
					"鉴权面 front：类级 @FrontAuth（拦截器 401 Dingo 401001 / 403 disabled 403001）；company_id/claims 缺陷"
					+ " → 401。**团长解析拒绝为 ResourceException → 嵌入 422 只有团长才能操作**（resolveChiefIdForCashWithdrawalAp"
					+ "ply，与列表端点 Forbidden 403 不同）。query money：**BigDecimal FLOOR 取整分**（空白 → 0 → 422 最少1元；非数字/超"
					+ " long → 嵌入 400 提现金额格式错误；超 int → 同 400）；pay_type 缺省 wechat（trim 小写；wechat/alipay/bankcard"
					+ "，其他值不校验预设）。守卫（422）：无绑定店铺 → 当前团长没有配置店铺；<100 分 → 佣金提现最少为1元；wechat >80000 分 → 佣金单次最多提现800元；"
					+ "锁行无 → 不是团长，不可以申请；alipay 未设账号/姓名 → 请先设置提现支付宝账号信息；bankcard 未设银行/卡号 → 请先设置提现银行卡信息；可提现佣金不足 →"
					+ " 申请提现金额额度超出限制。副作用（事务 READ_COMMITTED + 团长行 FOR UPDATE 锁防并发透支）：INSERT 提现单 status=apply（mob"
					+ "ile 加密；wechat pay_account=claims.open_id；alipay 预设账号姓名；bankcard 预设卡号银行，account_name=clai"
					+ "ms.username；wxa_appid=claims.wxapp_appid 兜底 wxa_appid）。成功 data=新提现单恒 16 键（同列表行）。",
			operationId = "h5app.wxapp.community.chief.cash_withdrawal.apply",
			parameters = {
				@Parameter(name = "money", in = ParameterIn.QUERY, required = true,
						description = "提现金额（**按分处理**：BigDecimal setScale(0,FLOOR) 取整；≥100 分即 1 元；wechat ≤80000 分即 800 元）", example = "100", schema = @Schema(type = "string")),
				@Parameter(name = "pay_type", in = ParameterIn.QUERY,
						description = "支付方式（缺省 wechat；trim 小写；wechat/alipay/bankcard）", example = "wechat", schema = @Schema(type = "string", defaultValue = "wechat"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data=新提现单恒 16 键（status=apply）。失败：data.status_code=422（九种文案）或 400（提现金额格式错误，DINGO_400）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CommunityWithdrawalApplySuccessEnvelopeDoc.class,
													CommunityWithdrawalApplyBizFailEnvelopeDoc.class,
													CommunityWithdrawalApplyMoney400EnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "微信提现成功（16 键；pay_account=open_id）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"id\":1,\"company_id\":1,\"distributor_id\""
					+ ":0,\"chief_id\":10,\"pay_account\":\"oX1234567890\",\"account_name\":\"用户A\",\"bank_name"
					+ "\":null,\"mobile\":\"13800138000\",\"money\":100,\"status\":\"apply\",\"remarks\":null,"
					+ "\"pay_type\":\"wechat\",\"wxa_appid\":\"wx1234567890abcdef\",\"created\":1767225600,\"up"
					+ "dated\":1767225600,\"created_date\":\"2026-01-01 00:00:00\"}}"),
									@ExampleObject(
											name = "fail-min",
											summary = "低于 1 元（嵌入 422）",
											value = "{\"data\":{\"message\":\"佣金提现最少为1元\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-max",
											summary = "wechat 超 800 元（嵌入 422）",
											value = "{\"data\":{\"message\":\"佣金单次最多提现800元\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-balance",
											summary = "佣金不足（嵌入 422）",
											value = "{\"data\":{\"message\":\"申请提现金额额度超出限制\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-money-format",
											summary = "金额非数字（嵌入 400）",
											value = "{\"data\":{\"message\":\"提现金额格式错误\",\"status_code\":400}}"),
									@ExampleObject(
											name = "fail-not-chief",
											summary = "非团长（**嵌入 422**，与列表端点 403 不同）",
											value = "{\"data\":{\"message\":\"只有团长才能操作\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuth 拦截器或方法内 company_id/claims 缺陷。均为 Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CommunityFrontUnauthorizedDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（FrontAuth 拦截器）：JWT claims.disabled → Dingo {data:{message:该账号已被禁用.,code:403001,status_code:403}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CommunityFrontDisabled403EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "disabled",
												value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":403001,\"status_code\":403}}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常事务回滚后走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CommunityFrontServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@PostMapping(value = "/wxapp/community/chief/cash_withdrawal", name = "团长提现申请")
	public ResponseEntity<ApiResult<Map<String, Object>>> applyCashWithdrawal(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(name = "money", required = false) String moneyParam,
			@Parameter(hidden = true) @RequestParam(name = "pay_type", required = false) String payTypeParam) {
		long companyId = parseCompanyIdFromRequest(request);
		@SuppressWarnings("unchecked")
		Map<String, Object> claims = requireClaims(request);
		long moneyCentsFloor = parseMoneyCentsFloor(moneyParam);
		Object un = claims.get("username");
		String accountNameFromAuth = un == null ? null : String.valueOf(un);
		Map<String, Object> data =
				communityChiefCashWithdrawalApplyService.applyForH5(
						companyId, claims, moneyCentsFloor, payTypeParam, accountNameFromAuth);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = false)
	@Operation(
			summary = "团长提现列表",
			description =
					"鉴权面 front：类级 @FrontAuth（拦截器 401 Dingo 401001 / 403 disabled 403001）；company_id/claims 缺陷"
					+ " → 401；非团长 → 嵌入 403 只有团长才能操作。**方法级 DINGO_422 覆盖类级 DINGO_400**：page 必填正整数（缺失/非数字/<1 → 422"
					+ " 分页参数错误）；pageSize 必填 1..50（缺失/非数字/越界 → 422 每页最多查询50条数据）。查询本租户+本团长提现单 created DESC；行恒 16 "
					+ "键（**mobile 解密明文**；status 5 枚举 apply/reject/success/process/failed；created_date 文本 null 按"
					+ " 0）。只读无副作用。",
			operationId = "h5app.wxapp.community.chief.cash_withdrawal.list",
			parameters = {
				@Parameter(name = "page", in = ParameterIn.QUERY, required = true,
						description = "页码（必填正整数；否则 422 分页参数错误）", example = "1", schema = @Schema(type = "string")),
				@Parameter(name = "pageSize", in = ParameterIn.QUERY, required = true,
						description = "每页条数（必填 1..50；否则 422 每页最多查询50条数据）", example = "20", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data={total_count,list}（行 16 键）。失败：data.status_code=422（分页参数错误 / 每页最多查询50条数据，方法级 DINGO_422）或 403（只有团长才能操作）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CommunityWithdrawalListSuccessEnvelopeDoc.class,
													CommunityWithdrawalListParamFailEnvelopeDoc.class,
													CommunityChiefDenied403EnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "命中（16 键行；mobile 解密明文）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,\"list\":[{\"id\":1,\"comp"
					+ "any_id\":1,\"distributor_id\":0,\"chief_id\":10,\"pay_account\":\"6222020200112233445\","
					+ "\"account_name\":\"张三\",\"bank_name\":\"工商银行\",\"mobile\":\"13800138000\",\"money\":100,"
					+ "\"status\":\"apply\",\"remarks\":null,\"pay_type\":\"bank\",\"wxa_appid\":null,\"created"
					+ "\":1767225600,\"updated\":null,\"created_date\":\"2026-01-01 00:00:00\"}]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无提现单（list=[]）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":0,\"list\":[]}}"),
									@ExampleObject(
											name = "fail-page",
											summary = "page 缺失/非法（嵌入 422）",
											value = "{\"data\":{\"message\":\"分页参数错误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-pagesize",
											summary = "pageSize 越界（嵌入 422）",
											value = "{\"data\":{\"message\":\"每页最多查询50条数据\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-not-chief",
											summary = "非团长（嵌入 403）",
											value = "{\"data\":{\"message\":\"只有团长才能操作\",\"status_code\":403}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuth 拦截器或方法内 company_id/claims 缺陷。均为 Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CommunityFrontUnauthorizedDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（FrontAuth 拦截器）：JWT claims.disabled → Dingo {data:{message:该账号已被禁用.,code:403001,status_code:403}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CommunityFrontDisabled403EnvelopeDoc.class),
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
								schema = @Schema(implementation = CommunityFrontServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@GetMapping(value = "/wxapp/community/chief/cash_withdrawal", name = "团长提现列表")
	public ResponseEntity<ApiResult<Map<String, Object>>> getCashWithdrawalList(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(name = "page", required = false) String pageParam,
			@Parameter(hidden = true) @RequestParam(name = "pageSize", required = false) String pageSizeParam) {
		long companyId = parseCompanyIdFromRequest(request);
		@SuppressWarnings("unchecked")
		Map<String, Object> claims = requireClaims(request);
		long chiefId = communityChiefService.resolveChiefIdForH5(companyId, claims);
		int page = parsePageParam(pageParam);
		int pageSize = parsePageSizeParam(pageSizeParam);
		Map<String, Object> data =
				communityChiefCashWithdrawalFrontQueryService.listForChiefH5(companyId, chiefId, page, pageSize);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "提现账户",
			description =
					"鉴权面 front：类级 @FrontAuth（拦截器 401 Dingo 401001 / 403 disabled 403001）；company_id/claims 缺陷"
					+ " → 401；非团长 → 嵌入 403 只有团长才能操作。无入参。守卫：chiefId≤0/团长行无/他租户 → 422 团长信息获取失败。data 恒 4 键（alipay_"
					+ "name/alipay_account/bank_name/bankcard_no，**DB 原值明文**，可 null）。只读无副作用。",
			operationId = "h5app.wxapp.community.chief.cash_withdrawal.account.get")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data=账户 4 键（明文）。失败：data.status_code=422（团长信息获取失败）或 403（只有团长才能操作）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CommunityWithdrawalAccountSuccessEnvelopeDoc.class,
													CommunityWithdrawalAccountBizFailEnvelopeDoc.class,
													CommunityChiefDenied403EnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "已设置账户（4 键明文）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"alipay_name\":\"张三\",\"alipay_account\":\"zhangsan@example.com\",\"bank_name\":\"工商银行\",\"bankcard_no\":\"6222020200112233445\"}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "未设置（4 键全 null）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"alipay_name\":null,\"alipay_account\":null,\"bank_name\":null,\"bankcard_no\":null}}"),
									@ExampleObject(
											name = "fail-chief",
											summary = "团长行缺失/他租户（嵌入 422）",
											value = "{\"data\":{\"message\":\"团长信息获取失败\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-not-chief",
											summary = "非团长（嵌入 403）",
											value = "{\"data\":{\"message\":\"只有团长才能操作\",\"status_code\":403}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuth 拦截器或方法内 company_id/claims 缺陷。均为 Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CommunityFrontUnauthorizedDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（FrontAuth 拦截器）：JWT claims.disabled → Dingo {data:{message:该账号已被禁用.,code:403001,status_code:403}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CommunityFrontDisabled403EnvelopeDoc.class),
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
								schema = @Schema(implementation = CommunityFrontServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@GetMapping(value = "/wxapp/community/chief/cash_withdrawal/account", name = "提现账户")
	public ResponseEntity<ApiResult<Map<String, Object>>> getCashWithdrawalAccount(@Parameter(hidden = true) HttpServletRequest request) {
		long companyId = parseCompanyIdFromRequest(request);
		@SuppressWarnings("unchecked")
		Map<String, Object> claims = requireClaims(request);
		long chiefId = communityChiefService.resolveChiefIdForH5(companyId, claims);
		Map<String, Object> data = communityChiefService.getCashWithdrawalAccountPayloadForH5(companyId, chiefId);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "更新提现账户",
			description =
					"鉴权面 front：类级 @FrontAuth（拦截器 401 Dingo 401001 / 403 disabled 403001）；company_id/claims 缺陷"
					+ " → 401；非团长 → 嵌入 403 只有团长才能操作。query/form 四字段全部可选：alipay_name/alipay_account/bank_name/ban"
					+ "kcard_no；**truthy 判定（null/空串/trim 后 0 忽略）**，提供值 trim 落库。**全空提交也返回 {status:true}（不访问 DB）*"
					+ "*。副作用：UPDATE community_chief 提供字段 + updated_at（仅 chief_id 条件）。无格式校验、无业务失败分支。",
			operationId = "h5app.wxapp.community.chief.cash_withdrawal.account.update",
			parameters = {
				@Parameter(name = "alipay_name", in = ParameterIn.QUERY,
						description = "支付宝姓名（可选；null/空/0 忽略；trim 落库）", example = "张三", schema = @Schema(type = "string")),
				@Parameter(name = "alipay_account", in = ParameterIn.QUERY,
						description = "支付宝账号（可选；同上）", example = "zhangsan@example.com", schema = @Schema(type = "string")),
				@Parameter(name = "bank_name", in = ParameterIn.QUERY,
						description = "银行名（可选；同上）", example = "工商银行", schema = @Schema(type = "string")),
				@Parameter(name = "bankcard_no", in = ParameterIn.QUERY,
						description = "银行卡号（可选；同上）", example = "6222020200112233445", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data={status:true}（全空提交也 true）。失败：data.status_code=403（只有团长才能操作）。无其他业务失败分支。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CommunityWithdrawalAccountUpdateSuccessEnvelopeDoc.class,
													CommunityChiefDenied403EnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "更新成功（status=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-not-chief",
											summary = "非团长（嵌入 403）",
											value = "{\"data\":{\"message\":\"只有团长才能操作\",\"status_code\":403}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuth 拦截器或方法内 company_id/claims 缺陷。均为 Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CommunityFrontUnauthorizedDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（FrontAuth 拦截器）：JWT claims.disabled → Dingo {data:{message:该账号已被禁用.,code:403001,status_code:403}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CommunityFrontDisabled403EnvelopeDoc.class),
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
								schema = @Schema(implementation = CommunityFrontServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@PostMapping(value = "/wxapp/community/chief/cash_withdrawal/account", name = "更新提现账户")
	public ResponseEntity<ApiResult<Map<String, Object>>> updateCashWithdrawalAccount(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(name = "alipay_name", required = false) String alipayName,
			@Parameter(hidden = true) @RequestParam(name = "alipay_account", required = false) String alipayAccount,
			@Parameter(hidden = true) @RequestParam(name = "bank_name", required = false) String bankName,
			@Parameter(hidden = true) @RequestParam(name = "bankcard_no", required = false) String bankcardNo) {
		long companyId = parseCompanyIdFromRequest(request);
		@SuppressWarnings("unchecked")
		Map<String, Object> claims = requireClaims(request);
		long chiefId = communityChiefService.resolveChiefIdForH5(companyId, claims);
		Map<String, String> updates = new LinkedHashMap<>();
		if (isTruthyRequestValue(alipayName)) {
			updates.put("alipay_name", alipayName == null ? "" : alipayName.trim());
		}
		if (isTruthyRequestValue(alipayAccount)) {
			updates.put("alipay_account", alipayAccount == null ? "" : alipayAccount.trim());
		}
		if (isTruthyRequestValue(bankName)) {
			updates.put("bank_name", bankName == null ? "" : bankName.trim());
		}
		if (isTruthyRequestValue(bankcardNo)) {
			updates.put("bankcard_no", bankcardNo == null ? "" : bankcardNo.trim());
		}
		communityChiefService.updateCashWithdrawalAccountFieldsForH5(chiefId, updates);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", Boolean.TRUE)));
	}

	@Operation(
			summary = "提现统计",
			description =
					"鉴权面 front：类级 @FrontAuth（拦截器 401 Dingo 401001 / 403 disabled 403001）；company_id/claims 缺陷"
					+ " → 401；非团长 → 嵌入 403 只有团长才能操作。无入参。data 恒 4 键（total_fee/rebate_total/cash_withdrawal_rebat"
					+ "e/payed_rebate，long 分；buildChiefRebateAggregateByChiefIds 聚合无行 → 全 0）。只读无其他业务失败分支。",
			operationId = "h5app.wxapp.community.chief.cash_withdrawal.count")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data=统计恒 4 键（分）。失败：data.status_code=403（只有团长才能操作）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CommunityWithdrawalCountSuccessEnvelopeDoc.class,
													CommunityChiefDenied403EnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "有佣金记录",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_fee\":10000,\"rebate_total\":1000,\"cash_withdrawal_rebate\":900,\"payed_rebate\":100}}"),
									@ExampleObject(
											name = "success-zero",
											summary = "无记录（全 0）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_fee\":0,\"rebate_total\":0,\"cash_withdrawal_rebate\":0,\"payed_rebate\":0}}"),
									@ExampleObject(
											name = "fail-not-chief",
											summary = "非团长（嵌入 403）",
											value = "{\"data\":{\"message\":\"只有团长才能操作\",\"status_code\":403}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuth 拦截器或方法内 company_id/claims 缺陷。均为 Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CommunityFrontUnauthorizedDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（FrontAuth 拦截器）：JWT claims.disabled → Dingo {data:{message:该账号已被禁用.,code:403001,status_code:403}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CommunityFrontDisabled403EnvelopeDoc.class),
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
								schema = @Schema(implementation = CommunityFrontServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@GetMapping(value = "/wxapp/community/chief/cash_withdrawal/count", name = "提现统计")
	public ResponseEntity<ApiResult<Map<String, Object>>> cashWithdrawalCount(@Parameter(hidden = true) HttpServletRequest request) {
		long companyId = parseCompanyIdFromRequest(request);
		@SuppressWarnings("unchecked")
		Map<String, Object> claims = requireClaims(request);
		long chiefId = communityChiefService.resolveChiefIdForH5(companyId, claims);
		Map<String, Object> data =
				communityChiefCashWithdrawalFrontQueryService.buildCashWithdrawalCountForChiefH5(companyId, chiefId);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	private static long parseCompanyIdFromRequest(HttpServletRequest request) {
		Object companyAttr = request.getAttribute(H5FrontAuthAttributes.H5_COMPANY_ID);
		long cid;
		if (companyAttr instanceof Number n) {
			cid = n.longValue();
		} else if (companyAttr instanceof String s && StringUtils.hasText(s)) {
			try {
				cid = Long.parseLong(s.trim());
			} catch (NumberFormatException e) {
				throw new UnauthorizedException("无权访问该API,非法访问！");
			}
		} else {
			throw new UnauthorizedException("无权访问该API,非法访问！");
		}
		if (cid <= 0L) {
			throw new UnauthorizedException("无权访问该API,非法访问！");
		}
		return cid;
	}

	@SuppressWarnings("unchecked")
	/**
	 * 与 H5 请求 {@code input('key', null)} 真值一致：{@code null}、字面量空串、trim 后为 {@code "0"} 为假；
	 * 含非空白字符的串在 trim 前为真；仅空白字符的串 trim 前非空故为真，写入值为 trim 后（可为空串）。
	 */
	private static boolean isTruthyRequestValue(String raw) {
		if (raw == null || raw.isEmpty()) {
			return false;
		}
		String trimmed = raw.trim();
		if ("0".equals(trimmed)) {
			return false;
		}
		return true;
	}

	private static Map<String, Object> requireClaims(HttpServletRequest request) {
		Object raw = request.getAttribute(H5FrontAuthAttributes.H5_AUTH_CLAIMS);
		if (!(raw instanceof Map<?, ?> m)) {
			throw new UnauthorizedException("无权访问该API,非法访问！");
		}
		return (Map<String, Object>) m;
	}

	private static int parsePageParam(String pageParam) {
		if (!StringUtils.hasText(pageParam) || !StringUtils.hasText(pageParam.trim())) {
			throw new BadRequestException("分页参数错误");
		}
		int page;
		try {
			page = Integer.parseInt(pageParam.trim());
		} catch (NumberFormatException e) {
			throw new BadRequestException("分页参数错误");
		}
		if (page < 1) {
			throw new BadRequestException("分页参数错误");
		}
		return page;
	}

	private static long parseMoneyCentsFloor(String moneyParam) {
		if (!StringUtils.hasText(moneyParam) || !StringUtils.hasText(moneyParam.trim())) {
			return 0L;
		}
		try {
			BigDecimal bd = new BigDecimal(moneyParam.trim()).setScale(0, RoundingMode.FLOOR);
			return bd.longValueExact();
		} catch (NumberFormatException | ArithmeticException e) {
			throw new BadRequestException("提现金额格式错误");
		}
	}

	private static int parsePageSizeParam(String pageSizeParam) {
		if (!StringUtils.hasText(pageSizeParam) || !StringUtils.hasText(pageSizeParam.trim())) {
			throw new BadRequestException("每页最多查询50条数据");
		}
		int pageSize;
		try {
			pageSize = Integer.parseInt(pageSizeParam.trim());
		} catch (NumberFormatException e) {
			throw new BadRequestException("每页最多查询50条数据");
		}
		if (pageSize < 1) {
			throw new BadRequestException("每页最多查询50条数据");
		}
		if (pageSize > 50) {
			throw new BadRequestException("每页最多查询50条数据");
		}
		return pageSize;
	}
}
