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

package cn.shopex.ecshopx.kaquan.api.front.v1;

import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.FrontAuth;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.common.web.FlexibleHttpServletParameterMap;
import cn.shopex.ecshopx.common.web.H5FrontAuthAttributes;
import cn.shopex.ecshopx.kaquan.service.cardpackage.CardPackageReceivesPackageService;
import cn.shopex.ecshopx.kaquan.service.cardpackage.PackageReceivesCurrentGradeCardPackageService;
import cn.shopex.ecshopx.kaquan.service.cardpackage.PackageReceivesShowCardPackageService;
import cn.shopex.ecshopx.kaquan.service.discount.UserDiscountBindCardListQueryService;
import cn.shopex.ecshopx.kaquan.service.discount.UserDiscountConsumCardService;
import cn.shopex.ecshopx.kaquan.service.discount.UserDiscountGetCardDetailService;
import cn.shopex.ecshopx.kaquan.service.discount.UserDiscountMyUserCardListService;
import cn.shopex.ecshopx.kaquan.service.discount.UserDiscountNewGetCardListFacadeService;
import cn.shopex.ecshopx.kaquan.service.discount.UserDiscountWxappUserCardListService;
import cn.shopex.ecshopx.kaquan.service.discount.UserDiscountExchangeCardInfoService;
import cn.shopex.ecshopx.kaquan.service.discount.UserDiscountExchangeCardTransactionService;
import cn.shopex.ecshopx.kaquan.service.discount.KaquanDiscountCardMessages;
import cn.shopex.ecshopx.kaquan.service.discount.UserDiscountReceiveCardService;
import cn.shopex.ecshopx.kaquan.service.discount.UserDiscountUserRemoveCardService;
import cn.shopex.ecshopx.kaquan.service.discount.dto.UserDiscountNewGetCardListRequest;
import cn.shopex.ecshopx.members.service.account.MemberAccountService;
import cn.shopex.ecshopx.espier.api.front.v1.doc.EspierFrontUnauthorizedDingoEnvelopeDoc;
import cn.shopex.ecshopx.espier.api.front.v1.doc.EspierFrontDisabled403EnvelopeDoc;
import cn.shopex.ecshopx.kaquan.api.front.v1.doc.KaquanFrontConsumeCardSuccessEnvelopeDoc;
import cn.shopex.ecshopx.kaquan.api.front.v1.doc.KaquanFrontConsumeSoftFailEnvelopeDoc;
import cn.shopex.ecshopx.kaquan.api.front.v1.doc.KaquanFrontConsumeBizFailEnvelopeDoc;
import cn.shopex.ecshopx.kaquan.api.front.v1.doc.KaquanFrontCurrentGradePackageSuccessEnvelopeDoc;
import cn.shopex.ecshopx.kaquan.api.front.v1.doc.KaquanFrontUserAuthBizFailEnvelopeDoc;
import cn.shopex.ecshopx.kaquan.api.front.v1.doc.KaquanFrontExchangeCardBodyDoc;
import cn.shopex.ecshopx.kaquan.api.front.v1.doc.KaquanFrontExchangeCardSuccessEnvelopeDoc;
import cn.shopex.ecshopx.kaquan.api.front.v1.doc.KaquanFrontExchangeCardBizFailEnvelopeDoc;
import cn.shopex.ecshopx.kaquan.api.front.v1.doc.KaquanFrontExchangeCardInfoSuccessEnvelopeDoc;
import cn.shopex.ecshopx.kaquan.api.front.v1.doc.KaquanFrontExchangeCardInfoBizFailEnvelopeDoc;
import cn.shopex.ecshopx.kaquan.api.front.v1.doc.KaquanFrontBindCardListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.kaquan.api.front.v1.doc.KaquanFrontBindCardListParam400EnvelopeDoc;
import cn.shopex.ecshopx.kaquan.api.front.v1.doc.KaquanFrontBindCardListBizFailEnvelopeDoc;
import cn.shopex.ecshopx.kaquan.api.front.v1.doc.KaquanFrontUserCardDetailSuccessEnvelopeDoc;
import cn.shopex.ecshopx.kaquan.api.front.v1.doc.KaquanFrontUserCardDetailBizFailEnvelopeDoc;
import cn.shopex.ecshopx.kaquan.api.front.v1.doc.KaquanFrontUserCardListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.kaquan.api.front.v1.doc.KaquanFrontUserCardMobileBizFailEnvelopeDoc;
import cn.shopex.ecshopx.kaquan.api.front.v1.doc.KaquanFrontMyCardListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.kaquan.api.front.v1.doc.KaquanFrontNewCardDetailSuccessEnvelopeDoc;
import cn.shopex.ecshopx.kaquan.api.front.v1.doc.KaquanFrontNewCardListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.kaquan.api.front.v1.doc.KaquanFrontNewCardListCartEmptyEnvelopeDoc;
import cn.shopex.ecshopx.kaquan.api.front.v1.doc.KaquanFrontReceiveCardSuccessEnvelopeDoc;
import cn.shopex.ecshopx.kaquan.api.front.v1.doc.KaquanFrontReceiveCardBizFailEnvelopeDoc;
import cn.shopex.ecshopx.kaquan.api.front.v1.doc.KaquanFrontReceivePackageBodyDoc;
import cn.shopex.ecshopx.kaquan.api.front.v1.doc.KaquanFrontReceivePackageSuccessEnvelopeDoc;
import cn.shopex.ecshopx.kaquan.api.front.v1.doc.KaquanFrontReceivePackageBizFailEnvelopeDoc;
import cn.shopex.ecshopx.kaquan.api.front.v1.doc.KaquanFrontReceivePackageParam400EnvelopeDoc;
import cn.shopex.ecshopx.kaquan.api.front.v1.doc.KaquanFrontRemoveCardSuccessEnvelopeDoc;
import cn.shopex.ecshopx.kaquan.api.front.v1.doc.KaquanFrontRemoveCardBizFailEnvelopeDoc;
import cn.shopex.ecshopx.kaquan.api.front.v1.doc.KaquanFrontShowPackageSuccessEnvelopeDoc;
import cn.shopex.ecshopx.kaquan.api.front.v1.doc.KaquanFrontShowPackageBizFailEnvelopeDoc;
import cn.shopex.ecshopx.kaquan.api.front.v1.doc.KaquanFrontUsedCardBizFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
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
@Tag(name = "H5-用户卡券", description = "用户卡券领取/核销/兑换/列表与券包（kaquan user discount front）")
@RestController("kaquanUserDiscountFrontV1")
@RequestMapping("/api/v1/h5app")
public class UserDiscountController {

	private static final String MSG_REMOVE_AUTH_INVALID = "删除卡券失败，信息有误";
	private static final String MSG_CONSUM_CARD_AUTH_INVALID = "核销卡券失败，信息有误";
	private static final String MSG_GET_CARD_DETAIL_AUTH_INVALID = "获取优惠券失败，信息有误";

	private final UserDiscountUserRemoveCardService userDiscountUserRemoveCardService;
	private final PackageReceivesCurrentGradeCardPackageService packageReceivesCurrentGradeCardPackageService;
	private final UserDiscountExchangeCardTransactionService userDiscountExchangeCardTransactionService;
	private final CardPackageReceivesPackageService cardPackageReceivesPackageService;
	private final UserDiscountConsumCardService userDiscountConsumCardService;
	private final UserDiscountExchangeCardInfoService userDiscountExchangeCardInfoService;
	private final UserDiscountBindCardListQueryService userDiscountBindCardListQueryService;
	private final UserDiscountGetCardDetailService userDiscountGetCardDetailService;
	private final UserDiscountWxappUserCardListService userDiscountWxappUserCardListService;
	private final UserDiscountMyUserCardListService userDiscountMyUserCardListService;
	private final UserDiscountNewGetCardListFacadeService userDiscountNewGetCardListFacadeService;
	private final MemberAccountService memberAccountService;
	private final UserDiscountReceiveCardService userDiscountReceiveCardService;
	private final PackageReceivesShowCardPackageService packageReceivesShowCardPackageService;

	public UserDiscountController(UserDiscountUserRemoveCardService userDiscountUserRemoveCardService,
			PackageReceivesCurrentGradeCardPackageService packageReceivesCurrentGradeCardPackageService,
			UserDiscountExchangeCardTransactionService userDiscountExchangeCardTransactionService,
			CardPackageReceivesPackageService cardPackageReceivesPackageService,
			UserDiscountConsumCardService userDiscountConsumCardService,
			UserDiscountExchangeCardInfoService userDiscountExchangeCardInfoService,
			UserDiscountBindCardListQueryService userDiscountBindCardListQueryService,
			UserDiscountGetCardDetailService userDiscountGetCardDetailService,
			UserDiscountWxappUserCardListService userDiscountWxappUserCardListService,
			UserDiscountMyUserCardListService userDiscountMyUserCardListService,
			UserDiscountNewGetCardListFacadeService userDiscountNewGetCardListFacadeService,
			MemberAccountService memberAccountService,
			UserDiscountReceiveCardService userDiscountReceiveCardService,
			PackageReceivesShowCardPackageService packageReceivesShowCardPackageService) {
		this.userDiscountUserRemoveCardService = userDiscountUserRemoveCardService;
		this.packageReceivesCurrentGradeCardPackageService = packageReceivesCurrentGradeCardPackageService;
		this.userDiscountExchangeCardTransactionService = userDiscountExchangeCardTransactionService;
		this.cardPackageReceivesPackageService = cardPackageReceivesPackageService;
		this.userDiscountConsumCardService = userDiscountConsumCardService;
		this.userDiscountExchangeCardInfoService = userDiscountExchangeCardInfoService;
		this.userDiscountBindCardListQueryService = userDiscountBindCardListQueryService;
		this.userDiscountGetCardDetailService = userDiscountGetCardDetailService;
		this.userDiscountWxappUserCardListService = userDiscountWxappUserCardListService;
		this.userDiscountMyUserCardListService = userDiscountMyUserCardListService;
		this.userDiscountNewGetCardListFacadeService = userDiscountNewGetCardListFacadeService;
		this.memberAccountService = memberAccountService;
		this.userDiscountReceiveCardService = userDiscountReceiveCardService;
		this.packageReceivesShowCardPackageService = packageReceivesShowCardPackageService;
	}

	@Operation(
			summary = "领取优惠券",
			description =
					"鉴权面 front：类级 @FrontAuth（拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；disabled → 真实 403 Dingo 403001）；"
							+ "claims 缺失/claims.user_id 非正 → 嵌入 422 您还不是会员，无法领取优惠券；company 缺陷 → 422 删除卡券失败，信息有误；"
							+ "手机号三级解析（claims.mobile → 会员表 region_mobile → mobile）全空 → 422 获取优惠券失败，信息有误。"
							+ "card_id 宽松 Long（空白/非正/非法 → 视为不传 → 422 该优惠券已失效）；salesperson_id 宽松 Long 缺省 0；"
							+ "导购码 work_userid 优先，空白读 salesperson_code。"
							+ "领取（@Transactional READ_COMMITTED + 卡券行 **FOR UPDATE 锁**，ECX-10897 防并发超发）："
							+ "导购券限额（coupon_type=guide 且 guide_issue_quantity>0，导购已发≥限 → 422）→ 券查无 422 该优惠券已失效 → "
							+ "已过期 422 优惠券已过期 → 库存 quantity≤已领 422 优惠券已领完 → kq_status 非正常 422 优惠券状态异常 → "
							+ "会员等级/付费等级限定校验（422 三种文案）→ 个人限领 get_limit 422 已超过个人限领数量。"
							+ "副作用：source_type=dmcrm 且大润发 CRM 开启 → **第三方发券**取 dm_card_code；INSERT kaquan_user_discount（随机去重券码，"
							+ "source_from=商城本地领取；失败 → 422 数据创建失败，请稍后重试）；导购任务完成记录（coupons_user）；微信领取成功模板消息（内部吞异常）。"
							+ "成功 data={status:{code,dm_card_code,total_lastget_num,lastget_num}}（剩余量 max(0,…)）。",
			operationId = "h5app.wxapp.kaquan.user.receivecard",
			parameters = {
				@Parameter(name = "card_id", in = ParameterIn.QUERY, required = true,
						description = "券模板 ID（契约必填；空白/非正/非 Long → 嵌入 422 该优惠券已失效）",
						example = "1", schema = @Schema(type = "string")),
				@Parameter(name = "salesperson_id", in = ParameterIn.QUERY,
						description = "导购 ID（宽松 Long 缺省 0；>0 且绑定店铺时记导购任务）", example = "0",
						schema = @Schema(type = "string", defaultValue = "0")),
				@Parameter(name = "work_userid", in = ParameterIn.QUERY,
						description = "导购企微 userid（优先于 salesperson_code；导购券限额按此统计）",
						schema = @Schema(type = "string", defaultValue = "")),
				@Parameter(name = "salesperson_code", in = ParameterIn.QUERY,
						description = "导购码别名（work_userid 空白时读取）",
						schema = @Schema(type = "string", defaultValue = ""))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 双形态：成功 → 标准 ApiResult data={status:4 键}；业务失败 → {data:{message,status_code:422}}（文案见 KaquanFrontReceiveCardBizFailEnvelope）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													KaquanFrontReceiveCardSuccessEnvelopeDoc.class,
													KaquanFrontReceiveCardBizFailEnvelopeDoc.class,
													KaquanFrontUserAuthBizFailEnvelopeDoc.class,
													KaquanFrontUserCardMobileBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "领取成功",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":{\"code\":\"ABCD2345EFGH\",\"dm_card_code\":\"\",\"total_lastget_num\":96,\"lastget_num\":0}}}"),
									@ExampleObject(
											name = "fail-not-member",
											summary = "非会员（嵌入 422）",
											value = "{\"data\":{\"message\":\"您还不是会员，无法领取优惠券\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-out-of-stock",
											summary = "已领完（嵌入 422）",
											value = "{\"data\":{\"message\":\"优惠券已领完\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-user-limit",
											summary = "超个人限领（嵌入 422）",
											value = "{\"data\":{\"message\":\"已超过个人限领数量\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-grade",
											summary = "等级不符（嵌入 422）",
											value = "{\"data\":{\"message\":\"会员等级不符合领取条件\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-mobile",
											summary = "手机号缺失（嵌入 422）",
											value = "{\"data\":{\"message\":\"获取优惠券失败，信息有误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-company",
											summary = "company 缺陷（嵌入 422，共用文案）",
											value = "{\"data\":{\"message\":\"删除卡券失败，信息有误\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401（FrontAuth 拦截器直写）：JWT 缺失/非法 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB/第三方 CRM 异常未捕获走此形态（模板消息异常已内部吞掉）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@GetMapping("/wxapp/user/receiveCard")
	public ResponseEntity<ApiResult<Map<String, Object>>> receiveCard(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "card_id", required = false) String cardIdParam,
			@Parameter(hidden = true) @RequestParam(value = "salesperson_id", required = false, defaultValue = "0") String salespersonIdParam,
			@Parameter(hidden = true) @RequestParam(value = "work_userid", required = false, defaultValue = "") String workUserid,
			@Parameter(hidden = true) @RequestParam(value = "salesperson_code", required = false, defaultValue = "") String salespersonCodeParam) {
		Map<String, Object> claims = readH5ClaimsOrThrow(request);
		long userId = parsePositiveUserIdForReceiveCardOrThrow(claims);
		long companyId = parsePositiveCompanyIdFromRequestOrThrow(request);
		String mobile = resolveMobileForUserDiscountContextOrThrow(companyId, userId, claims);

		Long cardId = null;
		if (StringUtils.hasText(cardIdParam)) {
			try {
				long v = Long.parseLong(cardIdParam.trim());
				if (v > 0L) {
					cardId = v;
				}
			} catch (NumberFormatException ignored) {
				// treat as absent
			}
		}
		long salespersonId = parseLongFlexible(salespersonIdParam, 0L);
		String salespersonCode =
				StringUtils.hasText(workUserid)
						? workUserid.trim()
						: (salespersonCodeParam != null ? salespersonCodeParam.trim() : "");

		Map<String, Object> status =
				userDiscountReceiveCardService.receiveCard(companyId, userId, mobile, cardId, salespersonId, salespersonCode);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", status)));
	}

	@Operation(
			summary = "买单核销卡券",
			description =
					"鉴权面 front：类级 @FrontAuth（拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；disabled → 真实 403 Dingo 403001）。"
							+ "query code 必填（空白/字面 0 → 嵌入 422 核销卡券失败,code码必填.）；claims 缺失/claims.user_id 非正/**claims.mobile 空白**（本端点不回退会员表）→ 嵌入 422 核销卡券失败，信息有误；"
							+ "company 属性缺陷 → 嵌入 422 删除卡券失败，信息有误（源码原文文案）。"
							+ "核销（@Transactional）：kaquan_user_discount WHERE company+code+user_id LIMIT 1；无行/status null 或非 1/4 → 422 已被使用或无效；"
							+ "begin_date>now → 422 未到使用日期；end_date≤now → 422 已过期；card_id≤0 或券模板查无 → 422 该优惠券已失效。"
							+ "UPDATE 带 status IN (1,4) 守卫（ECX-10899 防并发双核销）：status=2、consume_outer_str=买单核销、consume_source=模板 use_scenes；"
							+ "未命中/复查无行 → **HTTP 200 软失败 data={status:{status:false}}**（不写日志/模板消息）。"
							+ "成功副作用：导购券统计 pay_num+1（券带 salesperson_id 且绑定店铺时，先于 UPDATE）；INSERT kaquan_user_discount_logs（used_status=consume，shop_name 缺省 微商城）；"
							+ "微信卡券已使用模板消息（cardUsedSucc，内部吞异常不影响响应）。成功 data={status:{status:true}}（双层包裹）。",
			operationId = "h5app.wxapp.kaquan.user.consumcard",
			parameters = {
				@Parameter(name = "code", in = ParameterIn.QUERY, required = true,
						description = "券码（必填；空白/字面 0 → 嵌入 422；查无/已用/过期 → 嵌入 422）",
						example = "900123456789", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 三形态：核销成功 → data={status:{status:true}}；软失败（并发已核销/复查无行）→ data={status:{status:false}}；"
								+ "业务失败 → {data:{message,status_code:422}}（code 缺失/会话缺陷/券状态/日期/模板失效）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													KaquanFrontConsumeCardSuccessEnvelopeDoc.class,
													KaquanFrontConsumeSoftFailEnvelopeDoc.class,
													KaquanFrontConsumeBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "核销成功（双层 status）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":{\"status\":true}}}"),
									@ExampleObject(
											name = "soft-fail",
											summary = "并发已核销（软失败，仍 200 成功包装）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":{\"status\":false}}}"),
									@ExampleObject(
											name = "fail-code-required",
											summary = "code 缺失（嵌入 422）",
											value = "{\"data\":{\"message\":\"核销卡券失败,code码必填.\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-used",
											summary = "券已用/无效（嵌入 422）",
											value = "{\"data\":{\"message\":\"优惠券使用失败，该优惠券已被使用或无效\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-expired",
											summary = "券已过期（嵌入 422）",
											value = "{\"data\":{\"message\":\"优惠券使用失败，该优惠券已过期\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-session",
											summary = "会话/mobile 缺陷（嵌入 422）",
											value = "{\"data\":{\"message\":\"核销卡券失败，信息有误\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401（FrontAuth 拦截器直写）：JWT 缺失/非法 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获走此形态（模板消息异常已内部吞掉）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@GetMapping("/wxapp/user/consumCard")
	public ResponseEntity<ApiResult<Map<String, Object>>> ConsumCard(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "code", required = false) String codeParam) {
		if (isBlankOrZeroQueryParam(codeParam)) {
			throw new ResourceException("核销卡券失败,code码必填.");
		}
		Map<String, Object> claims = readH5ClaimsOrThrow(request);
		long userId = parsePositiveUserIdForConsumCardOrThrow(claims);
		String mobile = parseMobileFromClaimsForConsumCardOrThrow(claims);
		long companyId = parsePositiveCompanyIdFromRequestOrThrow(request);
		Map<String, Object> result = userDiscountConsumCardService.consumePayBillCard(companyId, userId, mobile, codeParam.trim());
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", result)));
	}

	@Operation(
			summary = "删除用户券",
			description =
					"鉴权面 front：类级 @FrontAuth（拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；disabled → 真实 403 Dingo 403001）；"
							+ "claims 缺失/user_id 非正/company 缺陷 → 嵌入 422 删除卡券失败，信息有误（共用文案）。"
							+ "**id 与 code 二选一必填**（均空白/字面 0 → 嵌入 422 核销卡券失败,code码 和 卡券id 二选一必填.，源码原文）；"
							+ "id 有效正 Long 时按主键过滤（**非 Long → 直接 HTTP 200 data={status:false} 软失败**；≤0 视为不传）；code trim 等值。"
							+ "删除（@Transactional）：company+user_id[+id][+code] selectOne → 无行 false；deleteById 命中 true。"
							+ "**单层 data={status:Boolean}**（区别核销端点双层包裹）；false 均为 HTTP 200 软失败。"
							+ "副作用：物理 DELETE kaquan_user_discount 单行。多行匹配时 selectOne 抛 DB 异常 → 500。",
			operationId = "h5app.wxapp.kaquan.user.removecard",
			parameters = {
				@Parameter(name = "id", in = ParameterIn.QUERY,
						description = "用户券记录 ID（与 code 二选一；正 Long 按主键过滤；非 Long → 软失败 status:false；空白/0 视为不传）",
						example = "1001", schema = @Schema(type = "string")),
				@Parameter(name = "code", in = ParameterIn.QUERY,
						description = "券码（与 id 二选一；trim 等值；空白/0 视为不传）",
						example = "900123456789", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 双形态：成功/软失败 → 标准 ApiResult data={status:Boolean}（false=id 非法/查无/删除未命中）；"
								+ "参数/会话失败 → {data:{message,status_code:422}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													KaquanFrontRemoveCardSuccessEnvelopeDoc.class,
													KaquanFrontRemoveCardBizFailEnvelopeDoc.class,
													KaquanFrontUserAuthBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "删除成功",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "soft-fail",
											summary = "id 非法/查无（软失败，仍 200）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":false}}"),
									@ExampleObject(
											name = "fail-required",
											summary = "id/code 均缺（嵌入 422，源码原文）",
											value = "{\"data\":{\"message\":\"核销卡券失败,code码 和 卡券id 二选一必填.\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-session",
											summary = "会话/company 缺陷（嵌入 422，共用文案）",
											value = "{\"data\":{\"message\":\"删除卡券失败，信息有误\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401（FrontAuth 拦截器直写）：JWT 缺失/非法 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常（含仅 code 匹配多行时 selectOne 异常）走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@GetMapping("/wxapp/user/removeCard")
	public ResponseEntity<ApiResult<Map<String, Object>>> DeleteUserCard(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "id", required = false) String idParam,
			@Parameter(hidden = true) @RequestParam(value = "code", required = false) String codeParam) {
		if (isBlankOrZeroQueryParam(idParam) && isBlankOrZeroQueryParam(codeParam)) {
			throw new ResourceException("核销卡券失败,code码 和 卡券id 二选一必填.");
		}
		Map<String, Object> claims = readH5ClaimsOrThrow(request);
		long userId = parsePositiveUserIdFromClaimsOrThrow(claims);
		long companyId = parsePositiveCompanyIdFromRequestOrThrow(request);

		Long recordId = null;
		if (!isBlankOrZeroQueryParam(idParam)) {
			String trimmedId = idParam.trim();
			try {
				long parsed = Long.parseLong(trimmedId);
				if (parsed > 0L) {
					recordId = parsed;
				}
			} catch (NumberFormatException e) {
				return ResponseEntity.ok(ApiResult.ok(Map.of("status", false)));
			}
		}
		String code = null;
		if (!isBlankOrZeroQueryParam(codeParam)) {
			code = codeParam.trim();
		}

		boolean ok = userDiscountUserRemoveCardService.removeUserReceivedCard(companyId, userId, recordId, code);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", ok)));
	}

	@Operation(
			summary = "兑换券锁定商品",
			description =
					"鉴权面 front：类级 @FrontAuth（拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；disabled → 真实 403 Dingo 403001）；"
							+ "claims 缺失/user_id 非正/company 属性缺陷 → 嵌入 422 删除卡券失败，信息有误（共用文案）。"
							+ "@FlexibleBody Map：**JSON 时 query 铺底、body 同名覆盖；非 JSON 仅 body（form）**。"
							+ "三键必填（缺失/非法 → 嵌入 422 参数错误）：user_card_id/item_id 正整数；distributor_id ≥0（0=平台）。"
							+ "校验链（嵌入 422）：券记录查无 → 兑换券不存在；status 非 1/10 → 已被使用或无效；card_type≠new_gift → 兑换券类型错误；"
							+ "begin_date>now → 未到使用日期；end_date≤now → 已过期；distributor_id>0 查无店铺 → 店铺不存在；模板查无 → 兑换券模板不存在；"
							+ "模板店铺白名单（\",id,\" 串）不含 → 不适用的门店；use_bound≠0 时商品不在适用范围（normal 行/分类树/标签/品牌）→ 不适用的商品。"
							+ "**幂等**：券已锁定同一 item+distributor → 直接成功不再扣库存。"
							+ "副作用（@Transactional + Redis 锁 lock:discount:item:{company}:{item}，6s TTL 3 次重试失败 → 422 请稍后重试..）："
							+ "use_limit>0 时同模板同商品已兑换数达上限 → 422 兑换已达上限；原子扣减商品库存 1（失败 → 422 库存已用尽）；"
							+ "换绑（原 status=10）回补原商品库存 1；UPDATE 券 rel_item_ids/rel_distributor_ids/status=10/used_time=now/expired_time=min(now+lock_time 小时, end_date)。"
							+ "成功恒 data={status:true}。",
			operationId = "h5app.wxapp.kaquan.user.exchangecard",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "兑换锁定入参（@FlexibleBody；3 必填键；JSON 时同名 query 被 body 覆盖，非 JSON 仅 body）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = KaquanFrontExchangeCardBodyDoc.class),
											examples =
													@ExampleObject(
															name = "body",
															value = "{\"user_card_id\":1001,\"item_id\":6938,\"distributor_id\":0}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 双形态：成功（含幂等重复锁定）→ 标准 ApiResult data={status:true}；业务失败 → {data:{message,status_code:422}}（文案见 KaquanFrontExchangeCardBizFailEnvelope）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													KaquanFrontExchangeCardSuccessEnvelopeDoc.class,
													KaquanFrontExchangeCardBizFailEnvelopeDoc.class,
													KaquanFrontUserAuthBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "锁定成功",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-param",
											summary = "参数缺失/非法（嵌入 422）",
											value = "{\"data\":{\"message\":\"参数错误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-used",
											summary = "券已用/无效（嵌入 422）",
											value = "{\"data\":{\"message\":\"兑换券使用失败，该兑换券已被使用或无效\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-stock",
											summary = "库存已用尽（嵌入 422）",
											value = "{\"data\":{\"message\":\"兑换券使用失败，该商品库存已用尽\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-limit",
											summary = "商品兑换达上限（嵌入 422）",
											value = "{\"data\":{\"message\":\"兑换券使用失败，该商品兑换已达到上限\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-lock",
											summary = "并发锁未获取（嵌入 422）",
											value = "{\"data\":{\"message\":\"兑换券使用失败，请稍后重试..\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-session",
											summary = "会话/company 缺陷（嵌入 422，共用文案）",
											value = "{\"data\":{\"message\":\"删除卡券失败，信息有误\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401（FrontAuth 拦截器直写）：JWT 缺失/非法 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB/Redis 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@PostMapping("/wxapp/user/exchangeCard")
	public ResponseEntity<ApiResult<Map<String, Object>>> exchangeCard(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Map<String, Object> claims = readH5ClaimsOrThrow(request);
		long userId = parsePositiveUserIdFromClaimsOrThrow(claims);
		long companyId = parsePositiveCompanyIdFromRequestOrThrow(request);
		Map<String, Object> merged = mergeExchangeCardInput(request, body);
		long userCardRecordId = parseRequiredPositiveLongParam(merged, "user_card_id");
		long itemId = parseRequiredPositiveLongParam(merged, "item_id");
		if (!merged.containsKey("distributor_id") || merged.get("distributor_id") == null) {
			throw new ResourceException("参数错误");
		}
		long distributorId = parseLongFlexible(merged.get("distributor_id"), -1L);
		if (distributorId < 0L) {
			throw new ResourceException("参数错误");
		}
		userDiscountExchangeCardTransactionService.exchangeCard(companyId, userId, userCardRecordId, itemId, distributorId);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", true)));
	}

	@Operation(
			summary = "获取兑换券码信息",
			description =
					"鉴权面 front：类级 @FrontAuth（拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；disabled → 真实 403 Dingo 403001）；"
							+ "claims 缺失/user_id 非正/company 属性缺陷 → 嵌入 422 删除卡券失败，信息有误（共用文案）。"
							+ "query user_card_id 必填（空白/字面 0 → 嵌入 422 user_card_id 必填；非 Long → 422 兑换券不存在）。"
							+ "校验（嵌入 422）：券记录（id+company+user）查无 → 兑换券不存在；card_type≠new_gift → 兑换券类型错误；"
							+ "**status≠10（尚未锁定商品）→ 兑换券状态错误**（须先调 /wxapp/user/exchangeCard 锁定）。"
							+ "成功 data 4 键：distributor_info（锁定店铺 73 键行或 []）、code（crcCode10(券 code+店铺+商品) 10 位校验码）、"
							+ "barcode_url/qrcode_url（payload excode:{user_card_id}-{code} 的 PNG Base64 data URI，前缀恒 data:image/jpg;base64,）。只读，无副作用。",
			operationId = "h5app.wxapp.kaquan.user.exchangecardinfo",
			parameters = {
				@Parameter(name = "user_card_id", in = ParameterIn.QUERY, required = true,
						description = "用户券记录 ID（必填；空白/0 → 422 user_card_id 必填；非 Long/查无 → 422 兑换券不存在；须已锁定商品 status=10）",
						example = "1001", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 三形态：成功 → 标准 ApiResult data=4 键券码信息；业务失败 → {data:{message,status_code:422}}（参数/券状态）；会话缺陷 → 共用 422 文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													KaquanFrontExchangeCardInfoSuccessEnvelopeDoc.class,
													KaquanFrontExchangeCardInfoBizFailEnvelopeDoc.class,
													KaquanFrontUserAuthBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "已锁定店铺（行节选）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{"
															+ "\"distributor_info\":{\"distributor_id\":9,\"company_id\":38,\"name\":\"旗舰店\",\"logo\":\"\","
															+ "\"shop_code\":\"SH001\",\"is_valid\":\"true\",\"source_from\":1,\"merchant_name\":\"\"},"
															+ "\"code\":\"1234567890\","
															+ "\"barcode_url\":\"data:image/jpg;base64,iVBORw0KGgo=\","
															+ "\"qrcode_url\":\"data:image/jpg;base64,iVBORw0KGgo=\"}}"),
									@ExampleObject(
											name = "success-platform",
											summary = "平台兑换（distributor_info=[]）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"distributor_info\":[],"
															+ "\"code\":\"1234567890\","
															+ "\"barcode_url\":\"data:image/jpg;base64,iVBORw0KGgo=\","
															+ "\"qrcode_url\":\"data:image/jpg;base64,iVBORw0KGgo=\"}}"),
									@ExampleObject(
											name = "fail-required",
											summary = "user_card_id 缺失（嵌入 422）",
											value = "{\"data\":{\"message\":\"user_card_id 必填\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-status",
											summary = "未锁定商品（嵌入 422）",
											value = "{\"data\":{\"message\":\"兑换券状态错误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-not-found",
											summary = "券不存在（嵌入 422）",
											value = "{\"data\":{\"message\":\"兑换券不存在\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-session",
											summary = "会话/company 缺陷（嵌入 422，共用文案）",
											value = "{\"data\":{\"message\":\"删除卡券失败，信息有误\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401（FrontAuth 拦截器直写）：JWT 缺失/非法 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB/条码生成异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@GetMapping("/wxapp/user/exchangeCardInfo")
	public ResponseEntity<ApiResult<Map<String, Object>>> exchangeCardInfo(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "user_card_id", required = false) String userCardIdParam) {
		if (isBlankOrZeroQueryParam(userCardIdParam)) {
			throw new ResourceException("user_card_id 必填");
		}
		long userCardId;
		try {
			userCardId = Long.parseLong(userCardIdParam.trim());
		} catch (NumberFormatException e) {
			throw new ResourceException("兑换券不存在");
		}
		Map<String, Object> claims = readH5ClaimsOrThrow(request);
		long userId = parsePositiveUserIdFromClaimsOrThrow(claims);
		long companyId = parsePositiveCompanyIdFromRequestOrThrow(request);
		Map<String, Object> data = userDiscountExchangeCardInfoService.buildExchangeCardInfo(companyId, userCardId, userId);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "获取用户券列表",
			description =
					"鉴权面 front：类级 @FrontAuth（拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；disabled → 真实 403 Dingo 403001）；"
							+ "claims 缺失/user_id 非正/company 属性缺陷 → 嵌入 422 删除卡券失败，信息有误；"
							+ "手机号三级解析（claims.mobile → 会员表 region_mobile → mobile）全空白 → 嵌入 422 获取优惠券失败，信息有误。"
							+ "分页：page_no<1 归一 1；page_size>50 截 50、≤0 回落 20（**类型绑定失败 → Spring 框架 400**）。"
							+ "过滤（空白/字面 0 均视为不传）：恒 end_date>now（仅未过期）；amount 有效 Long → least_cost≤amount + begin_date≤now + 排除 gift；"
							+ "code 等值；card_id 正 Long 等值（非法忽略）；use_scenes/use_platform 等值；status 有效 Int 等值（非法忽略）；"
							+ "shop_id **分页后**按 rel_shops_ids 包含过滤（all 恒通过）。排序 status ASC, end_date ASC。"
							+ "行=用户券记录 19 键 + description（券模板 zh-CN 覆盖，模板缺失空串）/use_all_items 布尔/distributor_info（73 键店铺行数组）/"
							+ "coupon 摘要（cash 加金额分、discount 加折扣字符串）/begin_date/end_date **yyyy-MM-dd（上海时区）字符串，≤0 → 空串**/"
							+ "storeList/ifall（仅本页有券记录时）。**count=过滤后本页行数，非总条数**。只读，无副作用。",
			operationId = "h5app.wxapp.kaquan.user.cardlist.get",
			parameters = {
				@Parameter(name = "page_no", in = ParameterIn.QUERY,
						description = "页码（缺省 1；<1 归一 1；非数值 → 框架 400）", example = "1",
						schema = @Schema(type = "integer", defaultValue = "1")),
				@Parameter(name = "page_size", in = ParameterIn.QUERY,
						description = "每页条数（缺省 20；>50 截 50、≤0 回落 20；非数值 → 框架 400）", example = "20",
						schema = @Schema(type = "integer", defaultValue = "20")),
				@Parameter(name = "shop_id", in = ParameterIn.QUERY,
						description = "微信门店 ID 过滤（缺省 0=不过滤；分页后按 rel_shops_ids 包含判断；all 券恒通过）", example = "0",
						schema = @Schema(type = "string", defaultValue = "0")),
				@Parameter(name = "amount", in = ParameterIn.QUERY,
						description = "订单金额（分；有效 Long → least_cost≤amount + 已生效 + 排除兑换券 gift；非法忽略）", example = "10000",
						schema = @Schema(type = "string")),
				@Parameter(name = "code", in = ParameterIn.QUERY,
						description = "券码等值过滤", example = "900123456789", schema = @Schema(type = "string")),
				@Parameter(name = "card_id", in = ParameterIn.QUERY,
						description = "券模板 ID（正 Long 等值；非法忽略）", example = "1", schema = @Schema(type = "string")),
				@Parameter(name = "use_scenes", in = ParameterIn.QUERY,
						description = "使用场景等值（SELF/SWEEP/ONLINE 等）", example = "ONLINE", schema = @Schema(type = "string")),
				@Parameter(name = "use_platform", in = ParameterIn.QUERY,
						description = "适用平台等值（库值，如 mall）", example = "mall", schema = @Schema(type = "string")),
				@Parameter(name = "status", in = ParameterIn.QUERY,
						description = "券状态（有效 Int 等值：1 未使用/2 已核销/10 兑换锁定；非法忽略）", example = "1",
						schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 双形态：成功 → 标准 ApiResult data={list,count}（count=本页行数；行键集见 KaquanFrontUserCardListRow，example 节选）；"
								+ "会话/手机号失败 → {data:{message,status_code:422}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													KaquanFrontUserCardListSuccessEnvelopeDoc.class,
													KaquanFrontUserAuthBizFailEnvelopeDoc.class,
													KaquanFrontUserCardMobileBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "命中（cash 券行节选）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":[{"
															+ "\"id\":1001,\"user_id\":101,\"company_id\":38,\"card_id\":1,\"code\":\"900123456789\","
															+ "\"status\":1,\"card_type\":\"cash\",\"begin_date\":\"2026-06-08\",\"end_date\":\"2026-07-08\","
															+ "\"title\":\"满减券\",\"description\":\"满100减10\",\"discount\":0,\"least_cost\":10000,"
															+ "\"reduce_cost\":1000,\"use_scenes\":\"ONLINE\",\"rel_shops_ids\":\"all\","
															+ "\"rel_distributor_ids\":[],\"rel_item_ids\":\"all\",\"use_condition\":null,\"is_valid\":true,"
															+ "\"use_all_items\":true,\"distributor_info\":[],"
															+ "\"coupon\":{\"card_id\":1,\"title\":\"满减券\",\"code\":\"900123456789\",\"card_type\":\"cash\","
															+ "\"least_cost\":10000,\"reduce_cost\":1000},"
															+ "\"storeList\":[],\"ifall\":true}],\"count\":1}}"),
									@ExampleObject(
											name = "success-discount",
											summary = "折扣券（coupon.discount 字符串；店铺行节选）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":[{"
															+ "\"id\":1002,\"card_id\":2,\"code\":\"900123456790\",\"status\":1,\"card_type\":\"discount\","
															+ "\"begin_date\":\"2026-06-08\",\"end_date\":\"2026-07-08\",\"title\":\"8.5折券\",\"description\":\"\","
															+ "\"rel_shops_ids\":[12345],\"rel_distributor_ids\":[\"9\"],\"rel_item_ids\":[\"6938\"],"
															+ "\"is_valid\":true,\"use_all_items\":false,"
															+ "\"distributor_info\":[{\"distributor_id\":9,\"company_id\":38,\"name\":\"旗舰店\",\"source_from\":1}],"
															+ "\"coupon\":{\"card_id\":2,\"title\":\"8.5折券\",\"code\":\"900123456790\",\"card_type\":\"discount\",\"discount\":\"15\"},"
															+ "\"storeList\":[\"某某门店\"],\"ifall\":false}],\"count\":1}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无未过期券（空列表）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":[],\"count\":0}}"),
									@ExampleObject(
											name = "fail-mobile",
											summary = "手机号缺失（嵌入 422）",
											value = "{\"data\":{\"message\":\"获取优惠券失败，信息有误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-session",
											summary = "会话/company 缺陷（嵌入 422，共用文案）",
											value = "{\"data\":{\"message\":\"删除卡券失败，信息有误\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401（FrontAuth 拦截器直写）：JWT 缺失/非法 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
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
	@GetMapping("/wxapp/user/getCardList")
	public ResponseEntity<ApiResult<Map<String, Object>>> getUserCardList(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "page_no", defaultValue = "1") int pageNo,
			@Parameter(hidden = true) @RequestParam(value = "page_size", defaultValue = "20") int pageSize,
			@Parameter(hidden = true) @RequestParam(value = "shop_id", required = false, defaultValue = "0") String shopIdParam,
			@Parameter(hidden = true) @RequestParam(value = "amount", required = false) String amountParam,
			@Parameter(hidden = true) @RequestParam(value = "code", required = false) String codeParam,
			@Parameter(hidden = true) @RequestParam(value = "card_id", required = false) String cardIdParam,
			@Parameter(hidden = true) @RequestParam(value = "use_scenes", required = false) String useScenesParam,
			@Parameter(hidden = true) @RequestParam(value = "use_platform", required = false) String usePlatformParam,
			@Parameter(hidden = true) @RequestParam(value = "status", required = false) String statusParam) {
		Map<String, Object> claims = readH5ClaimsOrThrow(request);
		Object claimUid = claims.get("user_id");
		if (claimUid == null || !h5UserIdTruthy(claimUid)) {
			throw new ResourceException(MSG_GET_CARD_DETAIL_AUTH_INVALID);
		}
		long userId = parseLongFlexible(claimUid, 0L);
		if (userId <= 0L) {
			throw new ResourceException(MSG_GET_CARD_DETAIL_AUTH_INVALID);
		}
		long companyId = parsePositiveCompanyIdFromRequestOrThrow(request);
		String mobile = resolveMobileForUserDiscountContextOrThrow(companyId, userId, claims);
		Map<String, Object> data = userDiscountWxappUserCardListService.build(
				companyId,
				userId,
				mobile,
				pageNo,
				pageSize,
				shopIdParam,
				amountParam,
				codeParam,
				cardIdParam,
				useScenesParam,
				usePlatformParam,
				statusParam);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "获取结算选券列表",
			description =
					"鉴权面 front：类级 @FrontAuth（拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；disabled → 真实 403 Dingo 403001）。"
							+ "**本端点专属校验链**：claims 缺失/company 属性缺陷/claims.user_id 非正 → UnauthorizedException「未授权或登录已过期」"
							+ "→ 类级 unauthorized=true → **真实 401 Dingo 401001**（固定文案，区别其他端点的嵌入 422）。"
							+ "SQL 恒 card_type IN (discount,cash) + use_platform（缺省 mall）；**valid 缺省 true** → status IN (1,4) 且在有效期（可用券）；"
							+ "valid=false/0 → status=2 或未开始或已过期（不可用券）；code/card_id（正 Long）/amount（Int，least_cost≤amount）等值过滤；"
							+ "distributor_id 空/0/undefined 忽略 → 缺省仅平台券 rel_distributor_ids='all'，>0 → all 或 LIKE；page_size>50 截 50、≤0 回落 20。"
							+ "商品范围（valid=true 时）：items JSON 数组（元素 item_id/num/price 或 total_fee，price*num*100 转分）优先；"
							+ "否则 is_checkout 非 false/0 → 加载购物车（cart_type=cxd 且 cxdid>0 → 导购购物车；否则普通购物车，"
							+ "iscrossborder/isShopScreen 透传购物车查询；**空 → 嵌入 422 购物车为空**）；否则 item_id 单品。"
							+ "评估器逐行判定 valid（金额门槛/店铺/门店），invalid_desc 固定文案；valid=true 时**剔除不可用行并减 total**。"
							+ "行=formatter 白名单字符串化（详见 KaquanFrontNewCardRow）+ valid/tagClass/invalid_desc/coupon/itemIfall/itemList/storeList（29 键门店对象）/ifall。"
							+ "**total_count 字符串**；cur id/company_id 字符串化。**point_use 参数服务端未读取**。只读。",
			operationId = "h5app.wxapp.kaquan.user.newcardlist.get",
			parameters = {
				@Parameter(name = "amount", in = ParameterIn.QUERY,
						description = "订单金额（分；有效 Int → least_cost≤amount 过滤 + 门槛判定；非法忽略）", example = "10000",
						schema = @Schema(type = "string")),
				@Parameter(name = "items", in = ParameterIn.QUERY,
						description = "商品行 JSON 数组（元素 item_id 必填、num 缺省 1、price/item_fee 元或 total_fee；优先于购物车/单品）",
						example = "[{\"item_id\":6938,\"num\":1,\"price\":99}]", schema = @Schema(type = "string")),
				@Parameter(name = "code", in = ParameterIn.QUERY,
						description = "券码等值过滤", example = "900123456789", schema = @Schema(type = "string")),
				@Parameter(name = "card_id", in = ParameterIn.QUERY,
						description = "券模板 ID（正 Long 等值；非法忽略）", example = "1", schema = @Schema(type = "string")),
				@Parameter(name = "shop_id", in = ParameterIn.QUERY,
						description = "微信门店 ID（>0 时行级门店排除判定 → invalid_desc 不适用于该门店）", example = "12345",
						schema = @Schema(type = "string")),
				@Parameter(name = "item_id", in = ParameterIn.QUERY,
						description = "单品 SKU ID（items 未传且非 checkout 时生效）", example = "6938", schema = @Schema(type = "string")),
				@Parameter(name = "page_no", in = ParameterIn.QUERY,
						description = "页码（缺省 1；<1 归一 1；非数值 → 框架 400）", example = "1",
						schema = @Schema(type = "integer", defaultValue = "1")),
				@Parameter(name = "page_size", in = ParameterIn.QUERY,
						description = "每页条数（缺省 20；>50 截 50、≤0 回落 20；非数值 → 框架 400）", example = "20",
						schema = @Schema(type = "integer", defaultValue = "20")),
				@Parameter(name = "use_platform", in = ParameterIn.QUERY,
						description = "适用平台等值（**缺省 mall**）", example = "mall", schema = @Schema(type = "string")),
				@Parameter(name = "page_type", in = ParameterIn.QUERY,
						description = "页面类型（picker → 显式 discount/cash 二类；其余同缺省）", example = "picker",
						schema = @Schema(type = "string")),
				@Parameter(name = "use_scenes", in = ParameterIn.QUERY,
						description = "使用场景等值", example = "ONLINE", schema = @Schema(type = "string")),
				@Parameter(name = "distributor_id", in = ParameterIn.QUERY,
						description = "店铺 ID（空/0/undefined → 仅平台券；>0 → all 或 LIKE 匹配 + 行级店铺适用判定）", example = "9",
						schema = @Schema(type = "string")),
				@Parameter(name = "is_checkout", in = ParameterIn.QUERY,
						description = "结算模式（非 false/0 且 items 未传 → 加载购物车；空购物车 → 422）", example = "true",
						schema = @Schema(type = "string")),
				@Parameter(name = "cart_type", in = ParameterIn.QUERY,
						description = "购物车类型（cxd+cxdid>0 → 导购购物车；缺省 cart）", example = "cart",
						schema = @Schema(type = "string")),
				@Parameter(name = "cxdid", in = ParameterIn.QUERY,
						description = "导购促销单 ID（cart_type=cxd 时正 Long 生效）", example = "0",
						schema = @Schema(type = "string")),
				@Parameter(name = "point_use", in = ParameterIn.QUERY,
						description = "**服务端未读取**（保留参数，无效果）", schema = @Schema(type = "string")),
				@Parameter(name = "iscrossborder", in = ParameterIn.QUERY,
						description = "跨境标记（透传普通购物车查询）", example = "0", schema = @Schema(type = "string")),
				@Parameter(name = "isShopScreen", in = ParameterIn.QUERY,
						description = "店铺筛选标记（透传普通购物车查询）", example = "0", schema = @Schema(type = "string")),
				@Parameter(name = "valid", in = ParameterIn.QUERY,
						description = "可用过滤（**缺省 true**=可用券并剔除不可用行；false/0 → 已用/未开始/过期券）", example = "true",
						schema = @Schema(type = "string", defaultValue = "true"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 双形态：成功 → 标准 ApiResult data={list,total_count(字符串),cur}（行键集见 KaquanFrontNewCardRow，example 节选）；"
								+ "购物车为空 → {data:{message:购物车为空,status_code:422}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													KaquanFrontNewCardListSuccessEnvelopeDoc.class,
													KaquanFrontNewCardListCartEmptyEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "可用券（行节选；字符串化）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":[{"
															+ "\"id\":\"1001\",\"user_id\":\"101\",\"company_id\":\"38\",\"card_id\":\"1\","
															+ "\"code\":\"900123456789\",\"source_type\":\"admin\",\"status\":\"1\",\"card_type\":\"cash\","
															+ "\"use_platform\":\"mall\",\"begin_date\":\"2026-06-08\",\"end_date\":\"2026-07-08\","
															+ "\"get_date\":\"1780848000\",\"title\":\"满减券\",\"discount\":\"0\",\"least_cost\":\"10000\","
															+ "\"reduce_cost\":\"1000\",\"rel_shops_ids\":\"all\",\"rel_item_ids\":[\"all\"],"
															+ "\"rel_distributor_ids\":\"all\",\"consume_source\":null,\"trans_id\":null,"
															+ "\"is_give_by_friend\":\"0\",\"is_return_back\":\"0\",\"is_chat_room\":\"0\","
															+ "\"use_bound\":\"0\",\"description\":\"满100减10\",\"source_id\":\"0\","
															+ "\"valid\":true,\"coupon\":{\"card_id\":\"1\",\"title\":\"满减券\",\"code\":\"900123456789\","
															+ "\"card_type\":\"cash\",\"valid\":true,\"least_cost\":\"10000\",\"reduce_cost\":\"1000\"},"
															+ "\"itemIfall\":true,\"itemList\":[],\"storeList\":[],\"ifall\":true}],"
															+ "\"total_count\":\"1\","
															+ "\"cur\":{\"id\":\"1\",\"company_id\":\"38\",\"currency\":\"CNY\",\"title\":\"中国人民币\","
															+ "\"symbol\":\"￥\",\"rate\":1,\"is_default\":true,\"use_platform\":\"normal\"}}}"),
									@ExampleObject(
											name = "success-invalid",
											summary = "valid=false（不可用券；invalid_desc）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":[{"
															+ "\"id\":\"1002\",\"card_id\":\"2\",\"status\":\"2\",\"card_type\":\"discount\","
															+ "\"begin_date\":\"2026-06-08\",\"end_date\":\"2026-07-08\",\"title\":\"8.5折券\","
															+ "\"rel_item_ids\":[\"all\"],\"valid\":false,\"tagClass\":\"used\",\"invalid_desc\":\"已使用\","
															+ "\"coupon\":{\"card_id\":\"2\",\"title\":\"8.5折券\",\"card_type\":\"discount\",\"valid\":false,\"discount\":\"15\"},"
															+ "\"itemIfall\":true,\"itemList\":[],\"storeList\":[],\"ifall\":true}],"
															+ "\"total_count\":\"1\",\"cur\":{\"company_id\":\"38\",\"currency\":\"CNY\",\"rate\":1,\"is_default\":true}}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无命中（空列表）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":[],\"total_count\":\"0\",\"cur\":{\"company_id\":\"38\",\"currency\":\"CNY\",\"rate\":1,\"is_default\":true}}}"),
									@ExampleObject(
											name = "fail-cart-empty",
											summary = "checkout 购物车为空（嵌入 422）",
											value = "{\"data\":{\"message\":\"购物车为空\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuth 拦截器直写，或**本端点专属校验链**（claims 缺失/company 缺陷/user_id 非正 → UnauthorizedException「未授权或登录已过期」，"
								+ "unauthorizedPassMessage=false → 固定文案）→ Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB/购物车端口异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@GetMapping("/wxapp/user/newGetCardList")
	public ResponseEntity<ApiResult<Map<String, Object>>> newGetCardList(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "amount", required = false) String amount,
			@Parameter(hidden = true) @RequestParam(value = "items", required = false) String items,
			@Parameter(hidden = true) @RequestParam(value = "code", required = false) String code,
			@Parameter(hidden = true) @RequestParam(value = "card_id", required = false) String cardId,
			@Parameter(hidden = true) @RequestParam(value = "shop_id", required = false) String shopId,
			@Parameter(hidden = true) @RequestParam(value = "item_id", required = false) String itemId,
			@Parameter(hidden = true) @RequestParam(value = "page_no", required = false, defaultValue = "1") int pageNo,
			@Parameter(hidden = true) @RequestParam(value = "page_size", required = false, defaultValue = "20") int pageSize,
			@Parameter(hidden = true) @RequestParam(value = "use_platform", required = false) String usePlatform,
			@Parameter(hidden = true) @RequestParam(value = "page_type", required = false) String pageType,
			@Parameter(hidden = true) @RequestParam(value = "use_scenes", required = false) String useScenes,
			@Parameter(hidden = true) @RequestParam(value = "distributor_id", required = false) String distributorId,
			@Parameter(hidden = true) @RequestParam(value = "is_checkout", required = false) String isCheckout,
			@Parameter(hidden = true) @RequestParam(value = "cart_type", required = false) String cartType,
			@Parameter(hidden = true) @RequestParam(value = "cxdid", required = false) String cxdid,
			@Parameter(hidden = true) @RequestParam(value = "point_use", required = false) String pointUse,
			@Parameter(hidden = true) @RequestParam(value = "iscrossborder", required = false) String iscrossborder,
			@Parameter(hidden = true) @RequestParam(value = "isShopScreen", required = false) String isShopScreen,
			@Parameter(hidden = true) @RequestParam(value = "valid", required = false, defaultValue = "true") String valid) {
		Map<String, Object> claims = readH5ClaimsForNewGetCardListOrThrow(request);
		long companyId = parsePositiveCompanyIdFromRequestForNewGetCardListOrThrow(request);
		long userId = parsePositiveUserIdForNewGetCardListOrThrow(claims);
		UserDiscountNewGetCardListRequest req = new UserDiscountNewGetCardListRequest(
				amount,
				items,
				code,
				cardId,
				shopId,
				itemId,
				pageNo,
				pageSize,
				usePlatform,
				pageType,
				useScenes,
				distributorId,
				isCheckout,
				cartType,
				cxdid,
				pointUse,
				iscrossborder,
				isShopScreen,
				valid);
		Map<String, Object> data = userDiscountNewGetCardListFacadeService.build(companyId, userId, req);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "获取我的卡券列表",
			description =
					"鉴权面 front：类级 @FrontAuth（拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；disabled → 真实 403 Dingo 403001）；"
							+ "claims 缺失/user_id 非正/company 属性缺陷 → 嵌入 422 删除卡券失败，信息有误；手机号三级解析全空白 → 嵌入 422 获取优惠券失败，信息有误。"
							+ "分页：page<1 归一 1；pageSize>50 截 50、≤0 回落 20（类型绑定失败 → Spring 框架 400）。"
							+ "status 页签语义（缺省 1）：1 → status IN (1,4,10) 且 end_date>now（可用）；2 → status=2（已用）；"
							+ "3 → status IN (1,5,6) 且 end_date<now（过期）；**其他值 → 无状态过滤**。"
							+ "scope_type=all → 不限店铺；**缺省/其他 → 仅 rel_distributor_ids='all' 平台券**；"
							+ "card_type 等值（空白/0 忽略）；source_type/source_id 按**券模板** kdc.source_type/source_id 过滤（source_id 正 Long，非法忽略）。"
							+ "SQL：DISTINCT 用户券 49 列 + 模板 description/source_id，**source_type 取模板值**；ORDER BY end_date ASC, id DESC。"
							+ "行装饰：begin/end_date → yyyy-MM-dd（上海）字符串；tagClass used/notstarted/overdue（进行中无键）；coupon 摘要（discount 为 Integer）；"
							+ "distributor_id 按模板 source_type 推导 + distributor_info（0 → 平台自营占位 73 键；>0 → 4 键简要或 {}）。"
							+ "**data 双形态**：无命中仅 {list:[],total_count:0}；命中另附 count（4 键分类计数，忽略 card_type 过滤）+ cur（默认币种 camelCase）。只读。",
			operationId = "h5app.wxapp.kaquan.user.mycardlist.get",
			parameters = {
				@Parameter(name = "status", in = ParameterIn.QUERY,
						description = "页签（缺省 1：1 可用/2 已用/3 过期；其他值 → 无状态过滤）", example = "1",
						schema = @Schema(type = "string", defaultValue = "1")),
				@Parameter(name = "card_type", in = ParameterIn.QUERY,
						description = "卡券类型等值（cash/discount/new_gift 等；空白/0 忽略）", example = "cash",
						schema = @Schema(type = "string")),
				@Parameter(name = "scope_type", in = ParameterIn.QUERY,
						description = "范围（all=不限店铺；缺省/其他 → 仅平台券 rel_distributor_ids='all'）", example = "all",
						schema = @Schema(type = "string")),
				@Parameter(name = "source_type", in = ParameterIn.QUERY,
						description = "券模板来源类型等值（admin/distributor；空白/0 忽略）", example = "admin",
						schema = @Schema(type = "string")),
				@Parameter(name = "source_id", in = ParameterIn.QUERY,
						description = "券模板来源 ID（正 Long 等值；非法忽略）", example = "9",
						schema = @Schema(type = "string")),
				@Parameter(name = "page", in = ParameterIn.QUERY,
						description = "页码（缺省 1；<1 归一 1；非数值 → 框架 400）", example = "1",
						schema = @Schema(type = "integer", defaultValue = "1")),
				@Parameter(name = "pageSize", in = ParameterIn.QUERY,
						description = "每页条数（缺省 20；>50 截 50、≤0 回落 20；非数值 → 框架 400）", example = "20",
						schema = @Schema(type = "integer", defaultValue = "20"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 双形态：命中 → data={list,total_count,count,cur}（行键集见 KaquanFrontMyCardRow，example 节选）；"
								+ "无命中 → data={list:[],total_count:0}（无 count/cur）；会话/手机号失败 → {data:{message,status_code:422}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													KaquanFrontMyCardListSuccessEnvelopeDoc.class,
													KaquanFrontUserAuthBizFailEnvelopeDoc.class,
													KaquanFrontUserCardMobileBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "命中（cash 券行节选）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":[{"
															+ "\"id\":1001,\"user_id\":101,\"company_id\":38,\"card_id\":1,\"code\":\"900123456789\","
															+ "\"source_type\":\"admin\",\"source_id\":0,\"status\":1,\"card_type\":\"cash\","
															+ "\"use_platform\":\"mall\",\"begin_date\":\"2026-06-08\",\"end_date\":\"2026-07-08\","
															+ "\"get_date\":1780848000,\"title\":\"满减券\",\"description\":\"满100减10\","
															+ "\"discount\":0,\"least_cost\":10000,\"reduce_cost\":1000,\"most_cost\":99999900,"
															+ "\"rel_shops_ids\":\"all\",\"rel_item_ids\":\"all\",\"rel_distributor_ids\":\"all\","
															+ "\"use_scenes\":\"ONLINE\",\"use_bound\":0,\"is_give_by_friend\":false,"
															+ "\"coupon\":{\"card_id\":1,\"title\":\"满减券\",\"code\":\"900123456789\",\"card_type\":\"cash\","
															+ "\"least_cost\":10000,\"reduce_cost\":1000},"
															+ "\"distributor_id\":0,"
															+ "\"distributor_info\":{\"distributor_id\":0,\"company_id\":38,\"name\":\"平台自营\",\"store_name\":\"平台自营\"}}],"
															+ "\"total_count\":1,\"count\":{\"total\":1,\"discount\":0,\"cash\":1,\"new_gift\":0},"
															+ "\"cur\":{\"id\":1,\"companyId\":38,\"title\":\"中国人民币\",\"currency\":\"CNY\",\"symbol\":\"￥\",\"rate\":1.0,\"isDefault\":true,\"usePlatform\":\"normal\"}}}"),
									@ExampleObject(
											name = "success-used",
											summary = "已用页签（tagClass=used；节选）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":[{"
															+ "\"id\":1002,\"card_id\":2,\"code\":\"900123456790\",\"source_type\":\"distributor\",\"source_id\":9,"
															+ "\"status\":2,\"card_type\":\"discount\",\"begin_date\":\"2026-06-08\",\"end_date\":\"2026-07-08\","
															+ "\"title\":\"8.5折券\",\"tagClass\":\"used\","
															+ "\"coupon\":{\"card_id\":2,\"title\":\"8.5折券\",\"code\":\"900123456790\",\"card_type\":\"discount\",\"discount\":15},"
															+ "\"distributor_id\":9,"
															+ "\"distributor_info\":{\"distributor_id\":\"9\",\"company_id\":\"38\",\"logo\":\"\",\"name\":\"旗舰店\"}}],"
															+ "\"total_count\":1,\"count\":{\"total\":1,\"discount\":1,\"cash\":0,\"new_gift\":0},"
															+ "\"cur\":{\"companyId\":38,\"currency\":\"CNY\",\"symbol\":\"￥\",\"rate\":1.0,\"isDefault\":true}}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无命中（仅 2 键，无 count/cur）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":[],\"total_count\":0}}"),
									@ExampleObject(
											name = "fail-mobile",
											summary = "手机号缺失（嵌入 422）",
											value = "{\"data\":{\"message\":\"获取优惠券失败，信息有误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-session",
											summary = "会话/company 缺陷（嵌入 422，共用文案）",
											value = "{\"data\":{\"message\":\"删除卡券失败，信息有误\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401（FrontAuth 拦截器直写）：JWT 缺失/非法 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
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
	@GetMapping("/wxapp/user/getUserCardList")
	public ResponseEntity<ApiResult<Map<String, Object>>> getMyUserCardList(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "status", required = false, defaultValue = "1") String status,
			@Parameter(hidden = true) @RequestParam(value = "card_type", required = false) String cardType,
			@Parameter(hidden = true) @RequestParam(value = "scope_type", required = false) String scopeType,
			@Parameter(hidden = true) @RequestParam(value = "source_type", required = false) String sourceType,
			@Parameter(hidden = true) @RequestParam(value = "source_id", required = false) String sourceIdParam,
			@Parameter(hidden = true) @RequestParam(value = "page", required = false, defaultValue = "1") int page,
			@Parameter(hidden = true) @RequestParam(value = "pageSize", required = false, defaultValue = "20") int pageSize) {
		Map<String, Object> claims = readH5ClaimsOrThrow(request);
		Object claimUid = claims.get("user_id");
		if (claimUid == null || !h5UserIdTruthy(claimUid)) {
			throw new ResourceException(MSG_GET_CARD_DETAIL_AUTH_INVALID);
		}
		long userId = parseLongFlexible(claimUid, 0L);
		if (userId <= 0L) {
			throw new ResourceException(MSG_GET_CARD_DETAIL_AUTH_INVALID);
		}
		long companyId = parsePositiveCompanyIdFromRequestOrThrow(request);
		String mobile = resolveMobileForUserDiscountContextOrThrow(companyId, userId, claims);
		Map<String, Object> data = userDiscountMyUserCardListService.build(
				companyId,
				userId,
				mobile,
				status,
				cardType,
				scopeType,
				sourceType,
				sourceIdParam,
				page,
				pageSize);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "获取用户券详情",
			description =
					"鉴权面 front：类级 @FrontAuth（拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；disabled → 真实 403 Dingo 403001）；"
							+ "claims 缺失/user_id 非正/company 属性缺陷 → 嵌入 422 删除卡券失败，信息有误；"
							+ "手机号解析（claims.mobile → 会员表 region_mobile → mobile）全空白 → 嵌入 422 获取优惠券失败，信息有误。"
							+ "query code/card_id 均可选（card_id 非正/非 Long 视为不传）；查询 company+user_id[+code][+card_id] "
							+ "ORDER BY status ASC, end_date ASC LIMIT 100 **取首条**。"
							+ "**无命中 → data 四键全部 []（HTTP 200 成功空形态）**。命中：detail=用户券记录 19 键"
							+ "（rel_shops_ids/rel_item_ids 空白或 all → 字符串 \"all\" 否则数组；is_valid=status1 且在有效期）；"
							+ "shop_list=微信门店分页 5 键（expired_at>now，rel_shops_ids all/IN 过滤，wxShopId DESC 前 50；"
							+ "claims.wxapp_appid 命中微信授权主体名时覆写行 companyName）；"
							+ "card_info=券模板 83 键（同 /wxapp/getCardDetail 加载器，**保留 user_tag_ids**；模板查无 → 422 该优惠券已失效；card_id≤0 → {}）；"
							+ "card_code=use_scenes SWEEP 时 3 键（条码/二维码 payload CQ_{券码}，生成失败 → 422 兑换券信息生成失败），非 SWEEP → {}。只读。",
			operationId = "h5app.wxapp.kaquan.user.carddetail.get",
			parameters = {
				@Parameter(name = "code", in = ParameterIn.QUERY,
						description = "券码（可选；trim 后等值过滤）", example = "900123456789", schema = @Schema(type = "string")),
				@Parameter(name = "card_id", in = ParameterIn.QUERY,
						description = "券模板 ID（可选；非正/非 Long 视为不传）", example = "1", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 双形态：成功 → 标准 ApiResult data=4 键（example 节选；无命中四键 []）；失败 → {data:{message,status_code:422}}（会话/手机号/模板/条码）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													KaquanFrontUserCardDetailSuccessEnvelopeDoc.class,
													KaquanFrontUserCardDetailBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "命中（SWEEP 券；各层节选）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{"
															+ "\"detail\":{\"id\":1001,\"user_id\":101,\"company_id\":38,\"card_id\":1,"
															+ "\"code\":\"900123456789\",\"status\":1,\"card_type\":\"cash\",\"begin_date\":1780848000,"
															+ "\"end_date\":1783526400,\"title\":\"满减券\",\"discount\":0,\"least_cost\":10000,"
															+ "\"reduce_cost\":1000,\"use_scenes\":\"SWEEP\",\"rel_shops_ids\":\"all\","
															+ "\"rel_distributor_ids\":[],\"rel_item_ids\":\"all\",\"use_condition\":null,\"is_valid\":true},"
															+ "\"shop_list\":{\"list\":[{\"wxShopId\":12345,\"companyName\":\"某某公司\",\"storeName\":\"某某门店\","
															+ "\"picList\":[],\"is_valid\":true,\"expiredAt\":1783526400,\"distributorId\":0,\"addType\":3,"
															+ "\"status\":5,\"companyId\":38,\"isDefault\":false,\"isDomestic\":1,\"isDirectStore\":1,"
															+ "\"isOpen\":true,\"created\":1780848000,\"updated\":1780848000}],"
															+ "\"total\":1,\"page\":1,\"pageSize\":50,\"total_count\":1},"
															+ "\"card_info\":{\"card_id\":1,\"company_id\":38,\"card_type\":\"cash\",\"title\":\"满减券\","
															+ "\"use_scenes\":\"SWEEP\",\"receive\":true,\"can_share\":false,\"user_tag_ids\":[],"
															+ "\"rel_item_ids\":[],\"use_all_items\":\"true\",\"is_active\":false,\"time_limit\":null},"
															+ "\"card_code\":{\"barcode_url\":\"data:image/jpg;base64,iVBORw0KGgo=\","
															+ "\"qrcode_url\":\"data:image/jpg;base64,iVBORw0KGgo=\",\"code\":\"900123456789\"}}}"),
									@ExampleObject(
											name = "success-non-sweep",
											summary = "非 SWEEP（card_code={}；节选）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{"
															+ "\"detail\":{\"id\":1002,\"code\":\"900123456790\",\"status\":1,\"use_scenes\":\"ONLINE\",\"is_valid\":true},"
															+ "\"shop_list\":{\"list\":[],\"total\":0,\"page\":1,\"pageSize\":50,\"total_count\":0},"
															+ "\"card_info\":{\"card_id\":2,\"use_scenes\":\"ONLINE\"},\"card_code\":{}}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无命中（四键空数组）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"detail\":[],\"shop_list\":[],\"card_info\":[],\"card_code\":[]}}"),
									@ExampleObject(
											name = "fail-mobile",
											summary = "手机号缺失（嵌入 422）",
											value = "{\"data\":{\"message\":\"获取优惠券失败，信息有误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-template",
											summary = "券模板查无（嵌入 422）",
											value = "{\"data\":{\"message\":\"该优惠券已失效\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-session",
											summary = "会话/company 缺陷（嵌入 422，共用文案）",
											value = "{\"data\":{\"message\":\"删除卡券失败，信息有误\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401（FrontAuth 拦截器直写）：JWT 缺失/非法 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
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
	@GetMapping("/wxapp/user/getCardDetail")
	public ResponseEntity<ApiResult<Map<String, Object>>> getUserDiscountDetail(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "code", required = false) String code,
			@Parameter(hidden = true) @RequestParam(value = "card_id", required = false) String cardIdParam) {
		Map<String, Object> claims = readH5ClaimsOrThrow(request);
		Object claimUid = claims.get("user_id");
		if (claimUid == null || !h5UserIdTruthy(claimUid)) {
			throw new ResourceException(MSG_GET_CARD_DETAIL_AUTH_INVALID);
		}
		long userId = parseLongFlexible(claimUid, 0L);
		if (userId <= 0L) {
			throw new ResourceException(MSG_GET_CARD_DETAIL_AUTH_INVALID);
		}
		long companyId = parsePositiveCompanyIdFromRequestOrThrow(request);
		resolveMobileForUserDiscountContextOrThrow(companyId, userId, claims);
		Long parsedCardId = null;
		if (StringUtils.hasText(cardIdParam)) {
			try {
				long v = Long.parseLong(cardIdParam.trim());
				if (v > 0L) {
					parsedCardId = v;
				}
			} catch (NumberFormatException ignored) {
				// omit card_id filter (invalid string treated as absent)
			}
		}
		String wxappAppid = null;
		if (claims.containsKey("wxapp_appid") && claims.get("wxapp_appid") != null) {
			wxappAppid = String.valueOf(claims.get("wxapp_appid")).trim();
		}
		Map<String, Object> data =
				userDiscountGetCardDetailService.build(companyId, userId, code, parsedCardId, wxappAppid);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "获取用户券详情(含币种)",
			description =
					"鉴权面 front：类级 @FrontAuth（拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；disabled → 真实 403 Dingo 403001）；"
							+ "claims 缺失/company 属性缺陷 → 嵌入 422 删除卡券失败，信息有误。"
							+ "**与 /wxapp/user/getCardDetail 差异**：不校验 claims.user_id 正数（宽松 Long，0 → 查 user_id=0 通常无命中）、"
							+ "**不解析手机号**（无「获取优惠券失败，信息有误」分支）；data 另附 **cur 恒在**（默认币种 snake_case 8 键，null 省略，无币种行 → {}）。"
							+ "query code/card_id 可选（card_id 非正/非 Long 视为不传）；查询 company+user_id[+code][+card_id] status ASC,end_date ASC LIMIT 100 取首条；"
							+ "无命中 → detail/shop_list/card_info/card_code 四键 []（cur 仍返回）。"
							+ "命中四键语义同 getCardDetail：detail 19 键、shop_list 微信门店分页 5 键（wxapp_appid 主体名覆写 companyName）、"
							+ "card_info 券模板 83 键（保留 user_tag_ids；查无 → 422 该优惠券已失效）、card_code SWEEP 3 键（CQ_ payload；生成失败 → 422 兑换券信息生成失败）否则 {}。只读。",
			operationId = "h5app.wxapp.kaquan.user.newcarddetail.get",
			parameters = {
				@Parameter(name = "code", in = ParameterIn.QUERY,
						description = "券码（可选；trim 后等值过滤）", example = "900123456789", schema = @Schema(type = "string")),
				@Parameter(name = "card_id", in = ParameterIn.QUERY,
						description = "券模板 ID（可选；非正/非 Long 视为不传）", example = "1", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 双形态：成功 → 标准 ApiResult data=5 键（example 节选；无命中前四键 []、cur 仍返回）；失败 → {data:{message,status_code:422}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													KaquanFrontNewCardDetailSuccessEnvelopeDoc.class,
													KaquanFrontUserCardDetailBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "命中（SWEEP 券；节选）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{"
															+ "\"detail\":{\"id\":1001,\"user_id\":101,\"company_id\":38,\"card_id\":1,"
															+ "\"code\":\"900123456789\",\"status\":1,\"card_type\":\"cash\",\"use_scenes\":\"SWEEP\","
															+ "\"rel_shops_ids\":\"all\",\"rel_item_ids\":\"all\",\"is_valid\":true},"
															+ "\"shop_list\":{\"list\":[],\"total\":0,\"page\":1,\"pageSize\":50,\"total_count\":0},"
															+ "\"card_info\":{\"card_id\":1,\"use_scenes\":\"SWEEP\",\"user_tag_ids\":[]},"
															+ "\"card_code\":{\"barcode_url\":\"data:image/jpg;base64,iVBORw0KGgo=\","
															+ "\"qrcode_url\":\"data:image/jpg;base64,iVBORw0KGgo=\",\"code\":\"900123456789\"},"
															+ "\"cur\":{\"id\":1,\"company_id\":38,\"currency\":\"CNY\",\"title\":\"中国人民币\","
															+ "\"symbol\":\"￥\",\"rate\":1,\"is_default\":true,\"use_platform\":\"normal\"}}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无命中（四键 []，cur 仍返回）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"detail\":[],\"shop_list\":[],\"card_info\":[],\"card_code\":[],"
															+ "\"cur\":{\"company_id\":38,\"currency\":\"CNY\",\"symbol\":\"￥\",\"rate\":1,\"is_default\":true}}}"),
									@ExampleObject(
											name = "fail-template",
											summary = "券模板查无（嵌入 422）",
											value = "{\"data\":{\"message\":\"该优惠券已失效\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-session",
											summary = "claims/company 缺陷（嵌入 422，共用文案）",
											value = "{\"data\":{\"message\":\"删除卡券失败，信息有误\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401（FrontAuth 拦截器直写）：JWT 缺失/非法 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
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
	@GetMapping("/wxapp/user/newGetCardDetail")
	public ResponseEntity<ApiResult<Map<String, Object>>> newGetCardDetail(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "code", required = false) String code,
			@Parameter(hidden = true) @RequestParam(value = "card_id", required = false) String cardIdParam) {
		Map<String, Object> claims = readH5ClaimsOrThrow(request);
		long companyId = parsePositiveCompanyIdFromRequestOrThrow(request);
		long userId = parseLongFlexible(claims.get("user_id"), 0L);
		Long parsedCardId = null;
		if (StringUtils.hasText(cardIdParam)) {
			try {
				long v = Long.parseLong(cardIdParam.trim());
				if (v > 0L) {
					parsedCardId = v;
				}
			} catch (NumberFormatException ignored) {
				// omit card_id filter (invalid string treated as absent)
			}
		}
		String wxappAppid = null;
		if (claims.containsKey("wxapp_appid") && claims.get("wxapp_appid") != null) {
			wxappAppid = String.valueOf(claims.get("wxapp_appid")).trim();
		}
		Map<String, Object> data = userDiscountGetCardDetailService.buildWithCur(
				companyId, userId, code, parsedCardId, wxappAppid);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "自助核销卡券",
			description =
					"鉴权面 front：类级 @FrontAuth（拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；disabled → 真实 403 Dingo 403001）；"
							+ "claims 缺失/claims.user_id 非正 → 嵌入 422 使用失败，信息有误；company 缺陷 → 422 删除卡券失败，信息有误。"
							+ "**code 与 shop_id 均必填**（空白/字面 0 → 嵌入 422 核销卡券失败,提交卡券信息有误.）。"
							+ "verify_code：模板 use_scenes=SELF 且传入时与 self_consume_code 严格比对（不符 → 422 您的验证码错误）；"
							+ "remark_amount/consume_outer_str 可选（后者非空覆写核销说明，缺省 用户自助核销）。"
							+ "核销（@Transactional）：company+code+user_id LIMIT 1；查无/status 非 1/4 → 422 已被使用或无效；未到期/已过期 → 422；"
							+ "card_id≤0 或模板查无 → 422 该优惠券已失效；shop_id 命中适用门店 → location_name=**公司名(门店名) 组合**（区别买单核销仅门店名）。"
							+ "UPDATE 带 status IN (1,4) 守卫（ECX-10899）：status=2/consume_outer_str/verify_code/remark_amount/location；"
							+ "未命中 → **HTTP 200 软失败 data={status:{status:false}}**。"
							+ "成功副作用：导购券统计 pay_num+1（先于 UPDATE）；INSERT 核销日志（used_status=consume）；微信已使用模板消息（**无论成败均尝试**，内部吞异常）。"
							+ "成功 data={status:{status:true}}（双层包裹）。",
			operationId = "h5app.wxapp.kaquan.user.usedcard",
			parameters = {
				@Parameter(name = "code", in = ParameterIn.QUERY, required = true,
						description = "券码（必填；空白/字面 0 → 嵌入 422）", example = "900123456789", schema = @Schema(type = "string")),
				@Parameter(name = "shop_id", in = ParameterIn.QUERY, required = true,
						description = "微信门店 ID（必填；空白/0 → 嵌入 422；命中适用门店写 location_name/id）", example = "12345",
						schema = @Schema(type = "string")),
				@Parameter(name = "verify_code", in = ParameterIn.QUERY,
						description = "自助核销验证码（模板 use_scenes=SELF 且传入时严格比对 self_consume_code）", example = "1234",
						schema = @Schema(type = "string")),
				@Parameter(name = "remark_amount", in = ParameterIn.QUERY,
						description = "核销备注金额（可选；非空写入券记录）", example = "100.00", schema = @Schema(type = "string")),
				@Parameter(name = "consume_outer_str", in = ParameterIn.QUERY,
						description = "核销说明覆写（可选；缺省 用户自助核销）", example = "用户自助核销", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 三形态：成功 → data={status:{status:true}}；软失败（并发已核销）→ data={status:{status:false}}；"
								+ "业务失败 → {data:{message,status_code:422}}（文案见 KaquanFrontUsedCardBizFailEnvelope）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													KaquanFrontConsumeCardSuccessEnvelopeDoc.class,
													KaquanFrontConsumeSoftFailEnvelopeDoc.class,
													KaquanFrontUsedCardBizFailEnvelopeDoc.class,
													KaquanFrontUserAuthBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "核销成功（双层 status）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":{\"status\":true}}}"),
									@ExampleObject(
											name = "soft-fail",
											summary = "并发已核销（软失败，仍 200）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":{\"status\":false}}}"),
									@ExampleObject(
											name = "fail-param",
											summary = "code/shop_id 缺失（嵌入 422）",
											value = "{\"data\":{\"message\":\"核销卡券失败,提交卡券信息有误.\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-verify",
											summary = "验证码错误（嵌入 422）",
											value = "{\"data\":{\"message\":\"优惠券使用失败，您的验证码错误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-used",
											summary = "券已用/无效（嵌入 422）",
											value = "{\"data\":{\"message\":\"优惠券使用失败，该优惠券已被使用或无效\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-session",
											summary = "user_id 缺陷（嵌入 422，专属文案）",
											value = "{\"data\":{\"message\":\"使用失败，信息有误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-company",
											summary = "company 缺陷（嵌入 422，共用文案）",
											value = "{\"data\":{\"message\":\"删除卡券失败，信息有误\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401（FrontAuth 拦截器直写）：JWT 缺失/非法 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获走此形态（模板消息异常已内部吞掉）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@GetMapping("/wxapp/user/usedCard")
	public ResponseEntity<ApiResult<Map<String, Object>>> userUsedCard(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "code", required = false) String codeParam,
			@Parameter(hidden = true) @RequestParam(value = "shop_id", required = false) String shopIdParam,
			@Parameter(hidden = true) @RequestParam(value = "verify_code", required = false) String verifyCodeParam,
			@Parameter(hidden = true) @RequestParam(value = "remark_amount", required = false) String remarkAmountParam,
			@Parameter(hidden = true) @RequestParam(value = "consume_outer_str", required = false) String consumeOuterStrParam) {
		if (isBlankOrZeroQueryParam(codeParam) || isBlankOrZeroQueryParam(shopIdParam)) {
			throw new ResourceException("核销卡券失败,提交卡券信息有误.");
		}
		Map<String, Object> claims = readH5ClaimsOrThrow(request);
		Object claimUid = claims.get("user_id");
		if (claimUid == null || !h5UserIdTruthy(claimUid)) {
			throw new ResourceException("使用失败，信息有误");
		}
		long userId = parseLongFlexible(claims.get("user_id"), 0L);
		if (userId <= 0L) {
			throw new ResourceException("使用失败，信息有误");
		}
		long companyId = parsePositiveCompanyIdFromRequestOrThrow(request);
		Map<String, Object> result =
				userDiscountConsumCardService.userUsedCardSelfConsume(
						companyId,
						userId,
						codeParam.trim(),
						shopIdParam.trim(),
						verifyCodeParam,
						remarkAmountParam,
						consumeOuterStrParam);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", result)));
	}

	@Operation(
			summary = "触发当前等级券包",
			description =
					"鉴权面 front：类级 @FrontAuth（拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；disabled → 真实 403 Dingo 403001）。"
							+ "**无业务入参**（不读 query/body）；claims 缺失/claims.user_id 非正/company 属性缺陷 → 嵌入 422 删除卡券失败，信息有误（共用校验文案）。"
							+ "判定：userVipGradeGet(companyId,userId).is_vip=Boolean.TRUE → type=vip_grade（取 vip_grade_id）；"
							+ "否则查会员表 grade_id>0 → type=grade；会员信息空/grade_id≤0 → 嵌入 422 会员信息异常。"
							+ "副作用（triggerPackage）：去重表（company+user+grade+type）命中 → **幂等直接返回**；"
							+ "未命中 → 按等级绑定逐券包 receivesPackage 发券（INSERT 领取记录/明细 + 逐券发放；**单包异常吞掉仅 debug 日志，不影响响应**）+ INSERT 去重记录。"
							+ "成功 data={type:vip_grade|grade}（无论是否实际发券）。",
			operationId = "h5app.wxapp.kaquan.user.currentgradepackage")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 双形态：成功 → 标准 ApiResult data={type}（vip_grade/grade）；业务失败 → {data:{message,status_code:422}}（会话缺陷/会员信息异常）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													KaquanFrontCurrentGradePackageSuccessEnvelopeDoc.class,
													KaquanFrontUserAuthBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-grade",
											summary = "普通会员等级触发",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"type\":\"grade\"}}"),
									@ExampleObject(
											name = "success-vip",
											summary = "付费会员等级触发",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"type\":\"vip_grade\"}}"),
									@ExampleObject(
											name = "fail-member",
											summary = "会员信息异常（嵌入 422）",
											value = "{\"data\":{\"message\":\"会员信息异常\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-session",
											summary = "会话/company 缺陷（嵌入 422，共用文案）",
											value = "{\"data\":{\"message\":\"删除卡券失败，信息有误\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401（FrontAuth 拦截器直写）：JWT 缺失/非法 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获走此形态（单包发放异常已内部吞掉）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@PostMapping("/wxapp/user/currentGardCardPackage")
	public ResponseEntity<ApiResult<Map<String, Object>>> currentGardCardPackage(
			@Parameter(hidden = true) HttpServletRequest request) {
		Map<String, Object> claims = readH5ClaimsOrThrow(request);
		long userId = parsePositiveUserIdFromClaimsOrThrow(claims);
		long companyId = parsePositiveCompanyIdFromRequestOrThrow(request);
		String type = packageReceivesCurrentGradeCardPackageService.currentGardCardPackage(companyId, userId);
		return ResponseEntity.ok(ApiResult.ok(Map.of("type", type)));
	}

	@Operation(
			summary = "领取券包",
			description =
					"鉴权面 front：类级 @FrontAuth（拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；disabled → 真实 403 Dingo 403001）；"
							+ "claims 缺失/user_id 非正/company 缺陷 → 嵌入 422 删除卡券失败，信息有误（共用文案）。"
							+ "@FlexibleBody Map：JSON 时 query 铺底、body 同名覆盖；非 JSON 仅 body（form）。"
							+ "package_id 必填（键缺失/null/空白串 → 嵌入 422 「 卡券包ID必填」**前导空格系源码原文**；"
							+ "宽松 Long ≤0 → BadRequest → **嵌入 400 卡券包ID必须为大于0的整数**）；sales_person_id 优先、salesperson_id 别名（宽松 Long 缺省 0）。"
							+ "领取（from 固定 template）：券包查无 → 422 未找到该卡券包信息；已领次数≥limit_count → 422 已超过限领次数；"
							+ "逐券预检（过期/领完/不可前台领取/状态异常/等级不符/个人限领 → 失败明细）；"
							+ "副作用：INSERT 领取记录（receive_status 进行中）+ 逐券明细 → 逐券发放（INSERT 用户券 + 导购任务/模板消息等领取链副作用）→ "
							+ "回写成功/失败状态；最终 receive_status 非成功 → 422 首条失败明细 message（兜底 数据创建失败，请稍后重试）。"
							+ "全部成功才返回 data={status:true}。",
			operationId = "h5app.wxapp.kaquan.user.receivepackage",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "领取券包入参（@FlexibleBody；package_id 必填；JSON 时同名 query 被 body 覆盖，非 JSON 仅 body）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = KaquanFrontReceivePackageBodyDoc.class),
											examples =
													@ExampleObject(
															name = "body",
															value = "{\"package_id\":5,\"sales_person_id\":0}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 三形态：成功 → 标准 ApiResult data={status:true}；package_id 非法 → {data:{message,status_code:400}}；"
								+ "业务失败 → {data:{message,status_code:422}}（文案见 KaquanFrontReceivePackageBizFailEnvelope）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													KaquanFrontReceivePackageSuccessEnvelopeDoc.class,
													KaquanFrontReceivePackageParam400EnvelopeDoc.class,
													KaquanFrontReceivePackageBizFailEnvelopeDoc.class,
													KaquanFrontUserAuthBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "领取成功",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-id-required",
											summary = "package_id 缺失（嵌入 422，前导空格原文）",
											value = "{\"data\":{\"message\":\" 卡券包ID必填\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-id-invalid",
											summary = "package_id 非正整数（嵌入 400）",
											value = "{\"data\":{\"message\":\"卡券包ID必须为大于0的整数\",\"status_code\":400}}"),
									@ExampleObject(
											name = "fail-not-found",
											summary = "券包查无（嵌入 422）",
											value = "{\"data\":{\"message\":\"未找到该卡券包信息\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-limit",
											summary = "超限领次数（嵌入 422）",
											value = "{\"data\":{\"message\":\"已超过限领次数\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-detail",
											summary = "逐券失败明细透出（嵌入 422）",
											value = "{\"data\":{\"message\":\"优惠券已领完\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-session",
											summary = "会话/company 缺陷（嵌入 422，共用文案）",
											value = "{\"data\":{\"message\":\"删除卡券失败，信息有误\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401（FrontAuth 拦截器直写）：JWT 缺失/非法 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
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
	@PostMapping("/wxapp/user/receiveCardPackage")
	public ResponseEntity<ApiResult<Map<String, Object>>> receivesPackage(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Map<String, Object> claims = readH5ClaimsOrThrow(request);
		long userId = parsePositiveUserIdFromClaimsOrThrow(claims);
		long companyId = parsePositiveCompanyIdFromRequestOrThrow(request);
		Map<String, Object> merged = mergeReceiveCardPackageInput(request, body);
		if (!merged.containsKey("package_id")) {
			throw new ResourceException(" 卡券包ID必填");
		}
		Object packageIdRaw = merged.get("package_id");
		if (packageIdRaw == null) {
			throw new ResourceException(" 卡券包ID必填");
		}
		if (packageIdRaw instanceof String s && s.trim().isEmpty()) {
			throw new ResourceException(" 卡券包ID必填");
		}
		long packageId = parseLongFlexible(packageIdRaw, 0L);
		if (packageId <= 0L) {
			throw new BadRequestException("卡券包ID必须为大于0的整数");
		}
		Object salespersonRaw =
				merged.containsKey("sales_person_id") && merged.get("sales_person_id") != null
						? merged.get("sales_person_id")
						: merged.get("salesperson_id");
		long salespersonId = parseLongFlexible(salespersonRaw, 0L);
		cardPackageReceivesPackageService.receivesPackage(companyId, packageId, userId, "template", salespersonId);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", true)));
	}

	@Operation(
			summary = "获取券包弹窗展示",
			description =
					"鉴权面 front：类级 @FrontAuth（拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；disabled → 真实 403 Dingo 403001）。"
							+ "**本端点会话校验走 UnauthorizedException**（claims 缺失/user_id 非正/company 缺陷 →「删除卡券失败，信息有误」"
							+ "→ 类级 unauthorized=true → **真实 401 Dingo 401001 固定文案**，区别多数端点的嵌入 422）。"
							+ "receive_type 必填枚举 template/grade/vip_grade（空白/其他 → 嵌入 422 显示类型必传）。"
							+ "查询：card_package_receive WHERE company+user+front_show=0+receive_type+receive_status IN (1,2)；"
							+ "无记录/无明细/无券 id → data 两键 []（HTTP 200 空形态）；明细券模板缺失 → 422 卡券数据异常，请稍后重试。"
							+ "**副作用：命中后 UPDATE front_show=1（一次性弹窗；重复调用返回空形态）**。"
							+ "data 2 键：receive_record_list（8 键记录：receive_time yyyy-MM-dd HH:mm:ss、receive_status in_progress/success、"
							+ "receive_card_list 券行）+ all_card_list（券行平铺）。券行=toCardSubset 白名单 21 键"
							+ "（FIX_TERM/LONG 日期改写+takeEffect；日期 yyyy-MM-dd 字符串；grade_ids/vip_grade_ids 逗号串；金额分整型；zh-CN 覆盖）。",
			operationId = "h5app.wxapp.kaquan.user.showpackage",
			parameters = {
				@Parameter(name = "receive_type", in = ParameterIn.QUERY, required = true,
						description = "领取类型（必填枚举；空白/其他 → 嵌入 422 显示类型必传）",
						example = "template", schema = @Schema(type = "string", allowableValues = {"template", "grade", "vip_grade"}))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 双形态：成功 → 标准 ApiResult data={receive_record_list,all_card_list}（example 节选；无未展示记录两键 []）；"
								+ "参数/数据失败 → {data:{message,status_code:422}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													KaquanFrontShowPackageSuccessEnvelopeDoc.class,
													KaquanFrontShowPackageBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "命中未展示记录（券行节选）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"receive_record_list\":[{"
															+ "\"receive_id\":10,\"package_id\":5,\"receive_type\":\"template\",\"receive_status\":\"success\","
															+ "\"front_show\":0,\"receive_time\":\"2026-12-06 10:00:00\",\"success_count\":1,"
															+ "\"receive_card_list\":[{\"takeEffect\":\"\",\"card_id\":1,\"card_type\":\"cash\","
															+ "\"date_type\":\"DATE_TYPE_FIX_TIME_RANGE\",\"description\":\"满100减10\","
															+ "\"begin_date\":\"2026-06-08\",\"end_date\":\"2026-07-08\",\"fixed_term\":0,\"quantity\":100,"
															+ "\"receive\":\"1\",\"title\":\"满减券\",\"kq_status\":\"0\",\"grade_ids\":\"\",\"vip_grade_ids\":\"\","
															+ "\"get_limit\":1,\"gift\":\"\",\"default_detail\":\"\",\"discount\":0,\"least_cost\":10000,"
															+ "\"reduce_cost\":1000,\"receive_status\":\"success\"}]}],"
															+ "\"all_card_list\":[{\"takeEffect\":\"\",\"card_id\":1,\"card_type\":\"cash\","
															+ "\"date_type\":\"DATE_TYPE_FIX_TIME_RANGE\",\"description\":\"满100减10\","
															+ "\"begin_date\":\"2026-06-08\",\"end_date\":\"2026-07-08\",\"fixed_term\":0,\"quantity\":100,"
															+ "\"receive\":\"1\",\"title\":\"满减券\",\"kq_status\":\"0\",\"grade_ids\":\"\",\"vip_grade_ids\":\"\","
															+ "\"get_limit\":1,\"gift\":\"\",\"default_detail\":\"\",\"discount\":0,\"least_cost\":10000,"
															+ "\"reduce_cost\":1000,\"receive_status\":\"success\"}]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无未展示记录（两键空数组；重复调用即此形态）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"receive_record_list\":[],\"all_card_list\":[]}}"),
									@ExampleObject(
											name = "fail-type",
											summary = "receive_type 缺失/非法（嵌入 422）",
											value = "{\"data\":{\"message\":\"显示类型必传\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-card-data",
											summary = "券模板缺失（嵌入 422）",
											value = "{\"data\":{\"message\":\"卡券数据异常，请稍后重试\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuth 拦截器直写，或**本端点会话校验**（claims 缺失/user_id 非正/company 缺陷 → UnauthorizedException，"
								+ "unauthorizedPassMessage=false → 固定文案）→ Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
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
	@GetMapping("/wxapp/user/showCardPackage")
	public ResponseEntity<ApiResult<Map<String, Object>>> showCardPackage(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "receive_type", required = false) String receiveTypeParam) {
		Object rawClaims = request.getAttribute(H5FrontAuthAttributes.H5_AUTH_CLAIMS);
		if (!(rawClaims instanceof Map<?, ?>)) {
			throw new UnauthorizedException(MSG_REMOVE_AUTH_INVALID);
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> claims = (Map<String, Object>) rawClaims;
		Object claimUid = claims.get("user_id");
		if (claimUid == null || !h5UserIdTruthy(claimUid)) {
			throw new UnauthorizedException(MSG_REMOVE_AUTH_INVALID);
		}
		long userId = parseLongFlexible(claimUid, 0L);
		if (userId <= 0L) {
			throw new UnauthorizedException(MSG_REMOVE_AUTH_INVALID);
		}
		Object companyAttr = request.getAttribute(H5FrontAuthAttributes.H5_COMPANY_ID);
		long companyId;
		if (companyAttr instanceof Number n) {
			companyId = n.longValue();
		} else if (companyAttr instanceof String s && !s.isBlank()) {
			try {
				companyId = Long.parseLong(s.trim());
			} catch (NumberFormatException e) {
				throw new UnauthorizedException(MSG_REMOVE_AUTH_INVALID);
			}
		} else {
			throw new UnauthorizedException(MSG_REMOVE_AUTH_INVALID);
		}
		if (companyId <= 0L) {
			throw new UnauthorizedException(MSG_REMOVE_AUTH_INVALID);
		}
		if (receiveTypeParam == null || receiveTypeParam.isBlank()) {
			throw new ResourceException("显示类型必传");
		}
		String trimmedType = receiveTypeParam.trim();
		if (!"template".equals(trimmedType) && !"grade".equals(trimmedType) && !"vip_grade".equals(trimmedType)) {
			throw new ResourceException("显示类型必传");
		}
		Map<String, Object> data =
				packageReceivesShowCardPackageService.showCardPackage(companyId, userId, trimmedType);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "确认券包弹窗已展示",
			description =
					"鉴权面 front：类级 @FrontAuth（分组默认 FrontToken；拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；claims.disabled → 真实 403 Dingo 403001）。"
							+ "**空实现占位端点**：方法无参数、不读取任何 query/body/header 业务键、不访问 DB/Redis、无任何副作用，"
							+ "鉴权通过后恒返回 **HTTP 200 空响应体**（ResponseEntity<Void> ok().build()，无 ApiResult 包装、无 Content-Type 载荷）。"
							+ "无业务失败分支（无 400/422）。",
			operationId = "h5app.wxapp.kaquan.user.confirmpackageshow")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description = "HTTP 200，**空响应体**（无 JSON 载荷；鉴权通过即成功）。"),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401（FrontAuth 拦截器直写）：JWT 缺失/非法 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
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
												value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":403001,\"status_code\":403}}")))
	})
	@PostMapping("/wxapp/user/confirmPackageShow")
	public ResponseEntity<Void> confirmPackageReceivesShow() {
		return ResponseEntity.ok().build();
	}

	@Operation(
			summary = "获取等级绑定券列表",
			description =
					"鉴权面 front：类级 @FrontAuth（拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；disabled → 真实 403 Dingo 403001）；"
							+ "company 属性缺陷 → 嵌入 422 删除卡券失败，信息有误（**本端点不读 claims.user_id**）。"
							+ "grade_id 必填 Long ≥1（空白/非法/<1 → 嵌入 422 等级设置ID必传）；type 必填 vip_grade/grade（空白 → 422 类型必传；"
							+ "非空非法 → BadRequest → 类级 DINGO_400 → **嵌入 400 The selected type is invalid.**）。"
							+ "查询：card_package_trigger（company+association_id=grade_id+trigger_type）→ 券包 row_status=1 → "
							+ "card_package_items give_num 按券聚合 → 券模板行（card_id 升序）。"
							+ "行=基础 72 键+5 追加键（get_num/use_num/date_status/takeEffect/give_num）；绑定列表专属转换："
							+ "begin_date/end_date **yyyy-MM-dd HH:mm:ss 字符串**（FIX_TERM/LONG 先 epoch 改写）、begin_time/end_time epoch 字符串、"
							+ "grade_ids/vip_grade_ids 空列表 → 空串（双形态）、kq_status/receive/card_type/date_type 字符串化、"
							+ "**send_end_time 被 send_begin_time 覆写（源码行为）**、distributor_id 库逗号串原值、title/description zh-CN 覆盖。"
							+ "total_count=**各行 give_num 之和**（Integer，非行数）。只读，无副作用。",
			operationId = "h5app.wxapp.kaquan.user.bindcardlist",
			parameters = {
				@Parameter(name = "grade_id", in = ParameterIn.QUERY, required = true,
						description = "等级设置 ID（Long ≥1；空白/非法/<1 → 嵌入 422 等级设置ID必传）",
						example = "1", schema = @Schema(type = "string")),
				@Parameter(name = "type", in = ParameterIn.QUERY, required = true,
						description = "等级类型（vip_grade/grade；空白 → 422 类型必传；其他值 → 嵌入 400）",
						example = "grade", schema = @Schema(type = "string", allowableValues = {"vip_grade", "grade"}))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 三形态：成功 → 标准 ApiResult data={list,total_count}（行 77 键，example 节选）；"
								+ "type 非法 → {data:{message:The selected type is invalid.,status_code:400}}；参数/会话失败 → {data:{message,status_code:422}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													KaquanFrontBindCardListSuccessEnvelopeDoc.class,
													KaquanFrontBindCardListParam400EnvelopeDoc.class,
													KaquanFrontBindCardListBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "命中（行节选；total_count=give_num 之和）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":[{"
															+ "\"give_num\":1,\"takeEffect\":\"\",\"card_id\":1,\"title\":\"满减券\",\"card_type\":\"cash\","
															+ "\"date_type\":\"DATE_TYPE_FIX_TIME_RANGE\",\"description\":\"满100减10\","
															+ "\"begin_date\":\"2026-06-08 00:00:00\",\"end_date\":\"2026-07-08 00:00:00\","
															+ "\"begin_time\":\"1780848000\",\"end_time\":\"1783526400\",\"fixed_term\":0,"
															+ "\"discount\":0,\"least_cost\":10000,\"reduce_cost\":1000,\"quantity\":100,"
															+ "\"get_limit\":1,\"receive\":\"1\",\"kq_status\":\"0\",\"tag_ids\":[],\"brand_ids\":[],"
															+ "\"grade_ids\":\"\",\"vip_grade_ids\":\"\",\"distributor_id\":\",9,\","
															+ "\"send_begin_time\":1780848000,\"send_end_time\":1780848000,"
															+ "\"time_limit\":null,\"get_num\":3,\"use_num\":1,\"date_status\":2}],"
															+ "\"total_count\":1}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无绑定（空列表）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":[],\"total_count\":0}}"),
									@ExampleObject(
											name = "fail-type-invalid",
											summary = "type 非法（嵌入 400）",
											value = "{\"data\":{\"message\":\"The selected type is invalid.\",\"status_code\":400}}"),
									@ExampleObject(
											name = "fail-grade",
											summary = "grade_id 缺失（嵌入 422）",
											value = "{\"data\":{\"message\":\"等级设置ID必传\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-type-blank",
											summary = "type 空白（嵌入 422）",
											value = "{\"data\":{\"message\":\"类型必传\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-company",
											summary = "company 缺陷（嵌入 422，共用文案）",
											value = "{\"data\":{\"message\":\"删除卡券失败，信息有误\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401（FrontAuth 拦截器直写）：JWT 缺失/非法 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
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
	@GetMapping("/wxapp/user/getBindCardList")
	public ResponseEntity<ApiResult<Map<String, Object>>> getCardListByBindType(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "grade_id", required = false) String gradeIdParam,
			@Parameter(hidden = true) @RequestParam(value = "type", required = false) String typeParam) {
		long companyId = parsePositiveCompanyIdFromRequestOrThrow(request);
		long gradeId = parseGradeIdForBindCardListOrThrow(gradeIdParam);
		String type = parseBindCardListTypeParamOrThrow(typeParam);
		Map<String, Object> result = userDiscountBindCardListQueryService.buildBindCardList(companyId, gradeId, type);
		return ResponseEntity.ok(ApiResult.ok(result));
	}

	private String resolveMobileForUserDiscountContextOrThrow(long companyId, long userId, Map<String, Object> claims) {
		Object mobileRaw = claims.get("mobile");
		if (mobileRaw != null) {
			String fromClaim = mobileRaw instanceof Number n ? n.toString() : mobileRaw.toString().trim();
			if (StringUtils.hasText(fromClaim)) {
				return fromClaim;
			}
		}
		Map<String, Object> info = memberAccountService.getMemberInfo(userId, companyId);
		if (info == null || info.isEmpty()) {
			throw new ResourceException(MSG_GET_CARD_DETAIL_AUTH_INVALID);
		}
		Object region = info.get("region_mobile");
		if (region != null) {
			String s = region instanceof Number n ? n.toString() : region.toString().trim();
			if (StringUtils.hasText(s)) {
				return s;
			}
		}
		Object mob = info.get("mobile");
		if (mob != null) {
			String s = mob instanceof Number n ? n.toString() : mob.toString().trim();
			if (StringUtils.hasText(s)) {
				return s;
			}
		}
		throw new ResourceException(MSG_GET_CARD_DETAIL_AUTH_INVALID);
	}

	private static boolean isBlankOrZeroQueryParam(String v) {
		return v == null || v.isBlank() || "0".equals(v.trim());
	}

	private static long parseGradeIdForBindCardListOrThrow(String gradeIdParam) {
		if (gradeIdParam == null || gradeIdParam.isBlank()) {
			throw new ResourceException("等级设置ID必传");
		}
		try {
			long v = Long.parseLong(gradeIdParam.trim());
			if (v < 1L) {
				throw new ResourceException("等级设置ID必传");
			}
			return v;
		} catch (NumberFormatException e) {
			throw new ResourceException("等级设置ID必传");
		}
	}

	private static String parseBindCardListTypeParamOrThrow(String typeParam) {
		if (typeParam == null || typeParam.isBlank()) {
			throw new ResourceException("类型必传");
		}
		String t = typeParam.trim();
		if (!"vip_grade".equals(t) && !"grade".equals(t)) {
			throw new BadRequestException("The selected type is invalid.");
		}
		return t;
	}

	@SuppressWarnings("unchecked")
	private static Map<String, Object> readH5ClaimsOrThrow(HttpServletRequest request) {
		Object rawClaims = request.getAttribute(H5FrontAuthAttributes.H5_AUTH_CLAIMS);
		if (!(rawClaims instanceof Map<?, ?>)) {
			throw new ResourceException(MSG_REMOVE_AUTH_INVALID);
		}
		return (Map<String, Object>) rawClaims;
	}

	private static long parsePositiveUserIdForReceiveCardOrThrow(Map<String, Object> claims) {
		Object claimUid = claims.get("user_id");
		if (claimUid == null || !h5UserIdTruthy(claimUid)) {
			throw new ResourceException(KaquanDiscountCardMessages.NOT_MEMBER_CANNOT_RECEIVE);
		}
		long userId = parseLongFlexible(claimUid, 0L);
		if (userId <= 0L) {
			throw new ResourceException(KaquanDiscountCardMessages.NOT_MEMBER_CANNOT_RECEIVE);
		}
		return userId;
	}

	private static long parsePositiveUserIdFromClaimsOrThrow(Map<String, Object> claims) {
		Object claimUid = claims.get("user_id");
		if (claimUid == null || !h5UserIdTruthy(claimUid)) {
			throw new ResourceException(MSG_REMOVE_AUTH_INVALID);
		}
		long userId = parseLongFlexible(claimUid, 0L);
		if (userId <= 0L) {
			throw new ResourceException(MSG_REMOVE_AUTH_INVALID);
		}
		return userId;
	}

	private static long parsePositiveUserIdForConsumCardOrThrow(Map<String, Object> claims) {
		Object claimUid = claims.get("user_id");
		if (claimUid == null || !h5UserIdTruthy(claimUid)) {
			throw new ResourceException(MSG_CONSUM_CARD_AUTH_INVALID);
		}
		long userId = parseLongFlexible(claimUid, 0L);
		if (userId <= 0L) {
			throw new ResourceException(MSG_CONSUM_CARD_AUTH_INVALID);
		}
		return userId;
	}

	private static String parseMobileFromClaimsForConsumCardOrThrow(Map<String, Object> claims) {
		Object raw = claims.get("mobile");
		if (raw == null) {
			throw new ResourceException(MSG_CONSUM_CARD_AUTH_INVALID);
		}
		String s = raw instanceof Number n ? n.toString() : raw.toString().trim();
		if (!StringUtils.hasText(s)) {
			throw new ResourceException(MSG_CONSUM_CARD_AUTH_INVALID);
		}
		return s.trim();
	}

	private static long parsePositiveCompanyIdFromRequestOrThrow(HttpServletRequest request) {
		Object companyAttr = request.getAttribute(H5FrontAuthAttributes.H5_COMPANY_ID);
		long companyId;
		if (companyAttr instanceof Number n) {
			companyId = n.longValue();
		} else if (companyAttr instanceof String s && !s.isBlank()) {
			try {
				companyId = Long.parseLong(s.trim());
			} catch (NumberFormatException e) {
				throw new ResourceException(MSG_REMOVE_AUTH_INVALID);
			}
		} else {
			throw new ResourceException(MSG_REMOVE_AUTH_INVALID);
		}
		if (companyId <= 0L) {
			throw new ResourceException(MSG_REMOVE_AUTH_INVALID);
		}
		return companyId;
	}

	private static boolean h5UserIdTruthy(Object raw) {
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

	@SuppressWarnings("unchecked")
	private static Map<String, Object> readH5ClaimsForNewGetCardListOrThrow(HttpServletRequest request) {
		Object rawClaims = request.getAttribute(H5FrontAuthAttributes.H5_AUTH_CLAIMS);
		if (!(rawClaims instanceof Map<?, ?> claims)) {
			throw new UnauthorizedException("未授权或登录已过期");
		}
		return (Map<String, Object>) claims;
	}

	private static long parsePositiveCompanyIdFromRequestForNewGetCardListOrThrow(HttpServletRequest request) {
		Object companyAttr = request.getAttribute(H5FrontAuthAttributes.H5_COMPANY_ID);
		long companyId;
		if (companyAttr instanceof Number n) {
			companyId = n.longValue();
		} else if (companyAttr instanceof String s && !s.isBlank()) {
			try {
				companyId = Long.parseLong(s.trim());
			} catch (NumberFormatException e) {
				throw new UnauthorizedException("未授权或登录已过期");
			}
		} else {
			throw new UnauthorizedException("未授权或登录已过期");
		}
		if (companyId <= 0L) {
			throw new UnauthorizedException("未授权或登录已过期");
		}
		return companyId;
	}

	private static long parsePositiveUserIdForNewGetCardListOrThrow(Map<String, Object> claims) {
		Object raw = claims.get("user_id");
		long userId = parseLongFlexible(raw, 0L);
		if (userId <= 0L) {
			throw new UnauthorizedException("未授权或登录已过期");
		}
		return userId;
	}

	private static Map<String, Object> mergeExchangeCardInput(HttpServletRequest request, Map<String, Object> body) {
		String ct = request.getContentType();
		boolean jsonLike = ct != null && ct.toLowerCase().contains("application/json");
		if (jsonLike) {
			LinkedHashMap<String, Object> input = new LinkedHashMap<>(FlexibleHttpServletParameterMap.toObjectMap(request));
			if (body != null) {
				input.putAll(body);
			}
			return input;
		}
		return body != null ? body : new LinkedHashMap<>();
	}

	private static Map<String, Object> mergeReceiveCardPackageInput(HttpServletRequest request, Map<String, Object> body) {
		String ct = request.getContentType();
		boolean jsonLike = ct != null && ct.toLowerCase().contains("application/json");
		if (jsonLike) {
			LinkedHashMap<String, Object> input = new LinkedHashMap<>(FlexibleHttpServletParameterMap.toObjectMap(request));
			if (body != null) {
				input.putAll(body);
			}
			return input;
		}
		return body != null ? body : new LinkedHashMap<>();
	}

	private static long parseRequiredPositiveLongParam(Map<String, Object> merged, String key) {
		if (!merged.containsKey(key) || merged.get(key) == null) {
			throw new ResourceException("参数错误");
		}
		long v = parseLongFlexible(merged.get(key), 0L);
		if (v <= 0L) {
			throw new ResourceException("参数错误");
		}
		return v;
	}
}
