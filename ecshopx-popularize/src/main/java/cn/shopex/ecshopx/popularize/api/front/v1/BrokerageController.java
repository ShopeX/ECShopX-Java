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

package cn.shopex.ecshopx.popularize.api.front.v1;

import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.FrontAuth;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.common.web.FlexibleHttpServletParameterMap;
import cn.shopex.ecshopx.common.web.H5FrontAuthAttributes;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.espier.api.front.v1.doc.EspierFrontDisabled403EnvelopeDoc;
import cn.shopex.ecshopx.espier.api.front.v1.doc.EspierFrontUnauthorizedDingoEnvelopeDoc;
import cn.shopex.ecshopx.popularize.api.front.v1.doc.PopularizeFrontBrokerageCountSuccessEnvelopeDoc;
import cn.shopex.ecshopx.popularize.api.front.v1.doc.PopularizeFrontBrokerageListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.popularize.api.front.v1.doc.PopularizeFrontBrokeragePointCountSuccessEnvelopeDoc;
import cn.shopex.ecshopx.popularize.api.front.v1.doc.PopularizeFrontBrokerageQrcodeBizFailEnvelopeDoc;
import cn.shopex.ecshopx.popularize.api.front.v1.doc.PopularizeFrontBrokerageQrcodeSuccessEnvelopeDoc;
import cn.shopex.ecshopx.popularize.api.front.v1.doc.PopularizeFrontCashWithdrawalApplyBizFailEnvelopeDoc;
import cn.shopex.ecshopx.popularize.api.front.v1.doc.PopularizeFrontCashWithdrawalApplyBodyDoc;
import cn.shopex.ecshopx.popularize.api.front.v1.doc.PopularizeFrontCashWithdrawalApplySuccessEnvelopeDoc;
import cn.shopex.ecshopx.popularize.api.front.v1.doc.PopularizeFrontCashWithdrawalListBizFailEnvelopeDoc;
import cn.shopex.ecshopx.popularize.api.front.v1.doc.PopularizeFrontCashWithdrawalListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.popularize.api.front.v1.doc.PopularizeFrontSecondBrokerageListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.popularize.api.front.v1.doc.PopularizeFrontSecondBrokerageParamFailEnvelopeDoc;
import cn.shopex.ecshopx.popularize.api.front.v1.doc.PopularizeFrontTaskBrokerageCountParamFailEnvelopeDoc;
import cn.shopex.ecshopx.popularize.api.front.v1.doc.PopularizeFrontTaskBrokerageCountSuccessEnvelopeDoc;
import cn.shopex.ecshopx.popularize.api.front.v1.doc.PopularizeFrontTaskBrokerageLogsParamFailEnvelopeDoc;
import cn.shopex.ecshopx.popularize.api.front.v1.doc.PopularizeFrontTaskBrokerageLogsSuccessEnvelopeDoc;
import cn.shopex.ecshopx.popularize.mapper.PromoterWithdrawalHfpayGateMapper;
import cn.shopex.ecshopx.popularize.service.BrokerageShareQrcodeService;
import cn.shopex.ecshopx.popularize.service.PopularizeH5BrokerageCountReadService;
import cn.shopex.ecshopx.popularize.service.PopularizeCashWithdrawalListReadService;
import cn.shopex.ecshopx.popularize.service.PopularizeH5BrokerageListReadService;
import cn.shopex.ecshopx.popularize.service.PopularizeH5SecondBrokerageReadService;
import cn.shopex.ecshopx.popularize.service.PopularizePromoterCashWithdrawalApplyService;
import cn.shopex.ecshopx.popularize.service.PopularizeH5TaskBrokerageLogsBuyerWechatEnrichService;
import cn.shopex.ecshopx.popularize.service.PopularizeTaskBrokerageCountListQueryService;
import cn.shopex.ecshopx.popularize.service.PopularizeTaskBrokerageLogsListReadService;
import jakarta.servlet.http.HttpServletRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.regex.Pattern;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "H5-推广佣金", description = "H5/wxapp 推广员佣金列表、统计、提现与推广二维码")
@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_400,
		unauthorized = true,
		notFound = false)
@FrontAuth
@RestController("popularizeFrontV1Brokerage")
@RequestMapping("/api/v1/h5app/wxapp")
public class BrokerageController {

	private static final Pattern STRICT_UNSIGNED_INT = Pattern.compile("^[0-9]+$");

	private final PopularizePromoterCashWithdrawalApplyService popularizePromoterCashWithdrawalApplyService;

	private final PromoterWithdrawalHfpayGateMapper promoterWithdrawalHfpayGateMapper;

	private final BrokerageShareQrcodeService brokerageShareQrcodeService;

	private final PopularizeH5BrokerageCountReadService popularizeH5BrokerageCountReadService;

	private final PopularizeH5BrokerageListReadService popularizeH5BrokerageListReadService;

	private final PopularizeH5SecondBrokerageReadService popularizeH5SecondBrokerageReadService;

	private final PopularizeCashWithdrawalListReadService popularizeCashWithdrawalListReadService;

	private final PopularizeTaskBrokerageCountListQueryService popularizeTaskBrokerageCountListQueryService;

	private final PopularizeTaskBrokerageLogsListReadService popularizeTaskBrokerageLogsListReadService;

	private final PopularizeH5TaskBrokerageLogsBuyerWechatEnrichService
			popularizeH5TaskBrokerageLogsBuyerWechatEnrichService;

	public BrokerageController(
			PopularizePromoterCashWithdrawalApplyService popularizePromoterCashWithdrawalApplyService,
			PromoterWithdrawalHfpayGateMapper promoterWithdrawalHfpayGateMapper,
			BrokerageShareQrcodeService brokerageShareQrcodeService,
			PopularizeH5BrokerageCountReadService popularizeH5BrokerageCountReadService,
			PopularizeH5BrokerageListReadService popularizeH5BrokerageListReadService,
			PopularizeH5SecondBrokerageReadService popularizeH5SecondBrokerageReadService,
			PopularizeCashWithdrawalListReadService popularizeCashWithdrawalListReadService,
			PopularizeTaskBrokerageCountListQueryService popularizeTaskBrokerageCountListQueryService,
			PopularizeTaskBrokerageLogsListReadService popularizeTaskBrokerageLogsListReadService,
			PopularizeH5TaskBrokerageLogsBuyerWechatEnrichService popularizeH5TaskBrokerageLogsBuyerWechatEnrichService) {
		this.popularizePromoterCashWithdrawalApplyService = popularizePromoterCashWithdrawalApplyService;
		this.promoterWithdrawalHfpayGateMapper = promoterWithdrawalHfpayGateMapper;
		this.brokerageShareQrcodeService = brokerageShareQrcodeService;
		this.popularizeH5BrokerageCountReadService = popularizeH5BrokerageCountReadService;
		this.popularizeH5BrokerageListReadService = popularizeH5BrokerageListReadService;
		this.popularizeH5SecondBrokerageReadService = popularizeH5SecondBrokerageReadService;
		this.popularizeCashWithdrawalListReadService = popularizeCashWithdrawalListReadService;
		this.popularizeTaskBrokerageCountListQueryService = popularizeTaskBrokerageCountListQueryService;
		this.popularizeTaskBrokerageLogsListReadService = popularizeTaskBrokerageLogsListReadService;
		this.popularizeH5TaskBrokerageLogsBuyerWechatEnrichService = popularizeH5TaskBrokerageLogsBuyerWechatEnrichService;
	}

	@Operation(
			summary = "佣金列表",
			description =
					"鉴权面 front：类级 @FrontAuth（分组默认 FrontToken；拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；claims.disabled → 真实 403 Dingo 403001）；"
							+ "company 属性/claims.company_id 均非正，或 claims.user_id 非正 → 真实 401（固定英文文案）。无 body。"
							+ "**分页宽松解析**：page/pageSize 空白或非整数 → 分别回落 1/10；否则 Math.max(1, parseInt)，"
							+ "**pageSize 无上限**（不校验 50，也不抛分页错误）。"
							+ "**shopName / mobile / order_id 三个筛选键被服务忽略**：仅写入内部 filter Map，"
							+ "查询条件只有 company_id+user_id+source+is_close，取值不影响结果。"
							+ "brokerage_source 空白回落 order，否则 trim 后作为 source 等值条件。"
							+ "**close_type 决定外层形状**：close → data 直接为已结算段；noClose → 直接为未结算段；"
							+ "其余（含缺省）→ data={close,noClose} 双段（**两段始终都会查询**）。"
							+ "每段 created DESC 分页，行 17 基础键；total_count>0 且列表非空时追加 created_date，"
							+ "当页存在 buy_user_id>0 时再追加 username/mobile/nickname/headimgurl（**买家资料解密后脱敏**，头像不脱敏）。"
							+ "副作用：无（只读 SELECT + 敏感字段解密）；无业务 400/422 分支。",
			operationId = "h5app.wxapp.promoter.brokerages",
			parameters = {
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "brokerage_source", required = false,
						description = "佣金来源（可选，缺省 order；空白回落 order，否则 trim 后等值匹配 source 列）",
						schema = @Schema(type = "string", defaultValue = "order"), example = "order"),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "page", required = false,
						description = "页码（可选，缺省 1；空白/非整数 → 1，负数或 0 → 1）",
						schema = @Schema(type = "string", defaultValue = "1"), example = "1"),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "pageSize", required = false,
						description = "每页条数（可选，缺省 10；空白/非整数 → 10，小于 1 → 1；**无上限校验**）",
						schema = @Schema(type = "string", defaultValue = "10"), example = "10"),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "shopName", required = false,
						description = "店铺名筛选（可选，缺省 \"0\"；**服务层忽略**，不参与查询条件）",
						schema = @Schema(type = "string", defaultValue = "0"), example = "0"),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "mobile", required = false,
						description = "手机号筛选（可选，缺省 \"0\"；**服务层忽略**，不参与查询条件）",
						schema = @Schema(type = "string", defaultValue = "0"), example = "0"),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "order_id", required = false,
						description = "订单号筛选（可选，缺省 \"0\"；**服务层忽略**，不参与查询条件）",
						schema = @Schema(type = "string", defaultValue = "0"), example = "0"),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "close_type", required = false,
						description = "结算段选择（可选，无缺省；close → 仅已结算段；noClose → 仅未结算段；其余 → {close,noClose} 双段）",
						schema = @Schema(type = "string", allowableValues = {"close", "noClose"}), example = "close")
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult；data 缺省为 {close,noClose} 双段，close_type=close|noClose 时为对应单段 "
								+ "{total_count,list}（行 17 基础键 + 条件富化键；无数据 → list=[]）。无业务失败分支。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = PopularizeFrontBrokerageListSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success-both",
											summary = "缺省双段（行节选富化键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{"
															+ "\"close\":{\"total_count\":0,\"list\":[]},"
															+ "\"noClose\":{\"total_count\":1,\"list\":[{"
															+ "\"id\":1001,\"brokerage_type\":\"first_level\",\"order_id\":\"2026120712345678\","
															+ "\"user_id\":102,\"buy_user_id\":101,\"source\":\"order\",\"order_type\":\"normal\","
															+ "\"company_id\":38,\"price\":19900,\"is_close\":false,"
															+ "\"plan_close_time\":1765728000,\"plan_close_date\":\"2026-12-14 12:00:00\","
															+ "\"commission_type\":\"money\",\"rebate\":1990,\"rebate_point\":\"money\","
															+ "\"detail\":{\"ratio_type\":\"order_money\",\"ratio\":10.0,\"total_fee\":19900,"
															+ "\"cost_fee\":0,\"rebate_detail\":{\"1001\":{\"item_id\":1001,\"cost_fee\":0,"
															+ "\"total_fee\":19900,\"item_num\":1,\"rebate\":1990,\"item_ratio\":10.0,"
															+ "\"desc\":\"单品通用配置返佣\"}}},"
															+ "\"created\":1765123200,\"created_date\":\"2026-12-07 12:00:00\","
															+ "\"username\":\"*三\",\"mobile\":\"138******0000\",\"nickname\":\"**昵称\","
															+ "\"headimgurl\":\"https://cdn.example.com/h.jpg\"}]}}}"),
									@ExampleObject(
											name = "success-close-only",
											summary = "close_type=close（单段；无买家富化键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,\"list\":[{"
															+ "\"id\":1002,\"brokerage_type\":\"first_level\",\"order_id\":\"2026120712345679\","
															+ "\"user_id\":102,\"buy_user_id\":0,\"source\":\"order\",\"order_type\":\"normal\","
															+ "\"company_id\":38,\"price\":9900,\"is_close\":true,"
															+ "\"plan_close_time\":null,\"plan_close_date\":null,"
															+ "\"commission_type\":\"money\",\"rebate\":990,\"rebate_point\":\"money\","
															+ "\"detail\":{\"ratio_type\":\"order_money\",\"ratio\":10.0,\"total_fee\":9900,"
															+ "\"cost_fee\":0,\"rebate_detail\":{},\"remarks\":\"取消订单生成\"},"
															+ "\"created\":1765123200,\"created_date\":\"2026-12-07 12:00:00\"}]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无佣金（双段均空）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"close\":{\"total_count\":0,\"list\":[]},"
															+ "\"noClose\":{\"total_count\":0,\"list\":[]}}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuth 拦截器直写（401001），或 company 均非正 / claims.user_id 非正 → "
								+ "Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}（固定文案）。",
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
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案；DB/解密异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@GetMapping(value = "/promoter/brokerages", name = "佣金列表", produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Object> getBrokerageList(
			@Parameter(hidden = true) HttpServletRequest request,
			@RequestParam(value = "brokerage_source", required = false, defaultValue = "order") String brokerageSource,
			@RequestParam(value = "page", required = false, defaultValue = "1") String page,
			@RequestParam(value = "pageSize", required = false, defaultValue = "10") String pageSize,
			@RequestParam(value = "shopName", required = false, defaultValue = "0") String shopName,
			@RequestParam(value = "mobile", required = false, defaultValue = "0") String mobile,
			@RequestParam(value = "order_id", required = false, defaultValue = "0") String orderId,
			@RequestParam(value = "close_type", required = false) String closeType) {
		Map<String, Object> claims = readH5AuthClaimsMap(request);
		long companyId = resolveCompanyId(request, claims);
		long userId = parsePositiveLongOrZero(claims.get("user_id"));
		if (userId <= 0L) {
			throw new UnauthorizedException("Unable to authenticate user.");
		}
		return ApiResult.ok(
				popularizeH5BrokerageListReadService.getBrokerageList(
						companyId,
						userId,
						brokerageSource,
						page,
						pageSize,
						shopName,
						mobile,
						orderId,
						closeType));
	}

	@Operation(
			summary = "B级业绩",
			description =
					"鉴权面 front：类级 @FrontAuth（分组默认 FrontToken；拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；claims.disabled → 真实 403 Dingo 403001）；"
							+ "company 均非正或 claims.user_id 非正 → 真实 401（固定英文文案）。无 body。"
							+ "**严格分页校验**（与 /promoter/brokerages 的宽松解析相反）：page/pageSize **必填**，"
							+ "须匹配 ^[0-9]+$；page<1 → 嵌入 422「分页参数错误」；pageSize<1 或 >50 → 嵌入 422「每页最多查询50条数据」。"
							+ "**promoter_user_id 必填**：空白/非纯数字/**多位前导 0**/<1 → 嵌入 422「推广员的会员ID错误」。"
							+ "**两段归属不同会员**：已结算段按 promoter_user_id，未结算段按 claims.user_id（当前登录会员）；"
							+ "brokerage_source 空白回落 order，两段共用 page/pageSize。"
							+ "**close_type 决定外层**：close → 仅已结算段；noClose → 仅未结算段；其余 → {close,noClose,info}（**两段始终都查询**）。"
							+ "info 恒 8 键（按目标推广员统计）：**promoter_mobile 解密后明文不脱敏**；"
							+ "hasbeenCashWithdrawalRebate 为计算值（rebateTotal 减可提现/冻结/未结算，**可为负**）。"
							+ "段内行 17 基础键 + 条件富化键（买家资料脱敏）。副作用：无（只读 SELECT + 解密）。",
			operationId = "h5app.wxapp.promoter.second.brokerages",
			parameters = {
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "promoter_user_id", required = true,
						description = "目标推广员会员 ID（**必填**；纯数字、无多位前导 0、≥1，否则嵌入 422「推广员的会员ID错误」）",
						schema = @Schema(type = "string"), example = "105"),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "page", required = true,
						description = "页码（**必填**；纯数字且 ≥1，否则嵌入 422「分页参数错误」）",
						schema = @Schema(type = "string"), example = "1"),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "pageSize", required = true,
						description = "每页条数（**必填**；纯数字 1–50，否则嵌入 422「每页最多查询50条数据」）",
						schema = @Schema(type = "string", minimum = "1", maximum = "50"), example = "10"),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "brokerage_source", required = false,
						description = "佣金来源（可选，缺省 order；空白回落 order，否则 trim 后等值匹配 source 列）",
						schema = @Schema(type = "string", defaultValue = "order"), example = "order"),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "close_type", required = false,
						description = "结算段选择（可选；close → 仅已结算段；noClose → 仅未结算段；其余 → {close,noClose,info}）",
						schema = @Schema(type = "string", allowableValues = {"close", "noClose"}), example = "close")
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult；data 缺省为 {close,noClose,info}，close_type=close|noClose 时为对应单段 "
								+ "{total_count,list}。参数失败同 200：{data:{message,status_code:422}}"
								+ "（分页参数错误 / 每页最多查询50条数据 / 推广员的会员ID错误）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									PopularizeFrontSecondBrokerageListSuccessEnvelopeDoc.class,
									PopularizeFrontSecondBrokerageParamFailEnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success-both",
											summary = "缺省三段（行节选）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{"
															+ "\"close\":{\"total_count\":0,\"list\":[]},"
															+ "\"noClose\":{\"total_count\":1,\"list\":[{"
															+ "\"id\":1001,\"brokerage_type\":\"first_level\",\"order_id\":\"2026120712345678\","
															+ "\"user_id\":102,\"buy_user_id\":101,\"source\":\"order\",\"order_type\":\"normal\","
															+ "\"company_id\":38,\"price\":19900,\"is_close\":false,"
															+ "\"plan_close_time\":1765728000,\"plan_close_date\":\"2026-12-14 12:00:00\","
															+ "\"commission_type\":\"money\",\"rebate\":1990,\"rebate_point\":\"money\","
															+ "\"detail\":{\"ratio_type\":\"order_money\",\"ratio\":10.0,\"total_fee\":19900,"
															+ "\"cost_fee\":0,\"rebate_detail\":{}},"
															+ "\"created\":1765123200,\"created_date\":\"2026-12-07 12:00:00\","
															+ "\"username\":\"*三\",\"mobile\":\"138******0000\",\"nickname\":\"**昵称\","
															+ "\"headimgurl\":\"https://cdn.example.com/h.jpg\"}]},"
															+ "\"info\":{\"promoter_mobile\":\"13800000000\",\"itemTotalPrice\":19900,"
															+ "\"rebateTotal\":2000,\"cashWithdrawalRebate\":1500,"
															+ "\"freezeCashWithdrawalRebate\":0,\"hasbeenCashWithdrawalRebate\":0,"
															+ "\"noCloseRebate\":500,\"pointTotal\":0}}}"),
									@ExampleObject(
											name = "success-close-only",
											summary = "close_type=close（单段）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":0,\"list\":[]}}"),
									@ExampleObject(
											name = "fail-promoter-id",
											summary = "promoter_user_id 非法（嵌入 422）",
											value = "{\"data\":{\"message\":\"推广员的会员ID错误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-pagesize",
											summary = "pageSize 超过 50（嵌入 422）",
											value = "{\"data\":{\"message\":\"每页最多查询50条数据\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuth 拦截器直写（401001），或 company 均非正 / claims.user_id 非正 → "
								+ "Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}（固定文案）。",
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
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案；DB/解密异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@SuppressWarnings("unused")
	@GetMapping(value = "/promoter/second/brokerages", name = "B级业绩", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Object>> getSecondBrokerageList(
			@Parameter(hidden = true) HttpServletRequest request,
			@RequestParam(value = "brokerage_source", required = false, defaultValue = "order") String brokerageSource,
			@RequestParam(value = "page", required = false) String page,
			@RequestParam(value = "pageSize", required = false) String pageSize,
			@RequestParam(value = "promoter_user_id", required = false) String promoterUserIdRaw,
			@RequestParam(value = "close_type", required = false) String closeType) {
		Map<String, Object> claims = readH5AuthClaimsMap(request);
		long companyId = resolveCompanyId(request, claims);
		long authUserId = parsePositiveLongOrZero(claims.get("user_id"));
		if (authUserId <= 0L) {
			throw new UnauthorizedException("Unable to authenticate user.");
		}

		String pageRaw = request.getParameter("page");
		if (pageRaw == null || !StringUtils.hasText(pageRaw.trim())) {
			throw new ResourceException("分页参数错误");
		}
		String pageTrimmed = pageRaw.trim();
		if (!STRICT_UNSIGNED_INT.matcher(pageTrimmed).matches()) {
			throw new ResourceException("分页参数错误");
		}
		int pageNum;
		try {
			pageNum = Integer.parseInt(pageTrimmed);
		} catch (NumberFormatException e) {
			throw new ResourceException("分页参数错误");
		}
		if (pageNum < 1) {
			throw new ResourceException("分页参数错误");
		}

		String pageSizeRaw = request.getParameter("pageSize");
		if (pageSizeRaw == null || !StringUtils.hasText(pageSizeRaw.trim())) {
			throw new ResourceException("每页最多查询50条数据");
		}
		String pageSizeTrimmed = pageSizeRaw.trim();
		if (!STRICT_UNSIGNED_INT.matcher(pageSizeTrimmed).matches()) {
			throw new ResourceException("每页最多查询50条数据");
		}
		int pageSizeNum;
		try {
			pageSizeNum = Integer.parseInt(pageSizeTrimmed);
		} catch (NumberFormatException e) {
			throw new ResourceException("每页最多查询50条数据");
		}
		if (pageSizeNum < 1 || pageSizeNum > 50) {
			throw new ResourceException("每页最多查询50条数据");
		}

		if (promoterUserIdRaw == null || !StringUtils.hasText(promoterUserIdRaw.trim())) {
			throw new ResourceException("推广员的会员ID错误");
		}
		String promoterTrimmed = promoterUserIdRaw.trim();
		if (!STRICT_UNSIGNED_INT.matcher(promoterTrimmed).matches()
				|| (promoterTrimmed.length() > 1 && promoterTrimmed.charAt(0) == '0')) {
			throw new ResourceException("推广员的会员ID错误");
		}
		long promoterUserId;
		try {
			promoterUserId = Long.parseLong(promoterTrimmed);
		} catch (NumberFormatException e) {
			throw new ResourceException("推广员的会员ID错误");
		}
		if (promoterUserId < 1L) {
			throw new ResourceException("推广员的会员ID错误");
		}

		Object payload =
				popularizeH5SecondBrokerageReadService.getSecondBrokerageList(
						companyId,
						promoterUserId,
						authUserId,
						brokerageSource,
						pageNum,
						pageSizeNum,
						closeType);
		return ResponseEntity.ok()
				.contentType(MediaType.APPLICATION_JSON)
				.body(ApiResult.ok(payload));
	}

	@Operation(
			summary = "佣金统计",
			description =
					"鉴权面 front：类级 @FrontAuth（分组默认 FrontToken；拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；claims.disabled → 真实 403 Dingo 403001）；"
							+ "company 属性/claims.company_id 均非正，或 claims.user_id 非正 → 真实 401（固定英文文案）。无 body。"
							+ "**distributor_id 被服务忽略**：brokerageCount 收到该参数后直接走推广员分支，取值不影响结果。"
							+ "查询（只读）：popularize_brokerage_statistics 单行（无行/null → 0）+ task_brokerage_count SUM(rebate_money) "
							+ "+ brokerage SUM(rebate) 四次聚合（commission_type=money，source=order|order_team × is_close=false|true）"
							+ "+ Redis popularizeConfig:{companyId} 的 limit_time。"
							+ "data 恒 14 键（**camelCase，仅 limit_time 为 snake_case**），金额单位**分**；"
							+ "统计表字段与聚合值均 (int) 窄化，合计为 int 相加。副作用：无；无业务 400/422 分支。",
			operationId = "h5app.wxapp.promoter.brokerage.count",
			parameters = {
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "distributor_id", required = false,
						description = "门店 ID（可选，缺省 \"0\"；**服务层忽略该参数**，不影响统计结果）",
						schema = @Schema(type = "string", defaultValue = "0"), example = "0")
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description = "HTTP 200。成功：标准 ApiResult data 恒 14 键（金额单位分；无统计行时各金额为 0）。无业务失败分支。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = PopularizeFrontBrokerageCountSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "有佣金数据",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"payedRebate\":0,\"itemTotalPrice\":19900,"
															+ "\"cashWithdrawalRebate\":1500,\"noCloseRebate\":500,\"rebateTotal\":2000,"
															+ "\"freezeCashWithdrawalRebate\":0,\"taskBrokerageItemTotalFee\":0,"
															+ "\"orderNoCloseRebate\":300,\"orderCloseRebate\":1200,\"orderRebate\":1500,"
															+ "\"orderTeamNoCloseRebate\":200,\"orderTeamCloseRebate\":300,\"orderTeamRebate\":500,"
															+ "\"limit_time\":0}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无统计行/无佣金（全 0）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"payedRebate\":0,\"itemTotalPrice\":0,"
															+ "\"cashWithdrawalRebate\":0,\"noCloseRebate\":0,\"rebateTotal\":0,"
															+ "\"freezeCashWithdrawalRebate\":0,\"taskBrokerageItemTotalFee\":0,"
															+ "\"orderNoCloseRebate\":0,\"orderCloseRebate\":0,\"orderRebate\":0,"
															+ "\"orderTeamNoCloseRebate\":0,\"orderTeamCloseRebate\":0,\"orderTeamRebate\":0,"
															+ "\"limit_time\":0}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuth 拦截器直写（401001），或 company 均非正 / claims.user_id 非正 → "
								+ "Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}（固定文案）。",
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
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案；DB/Redis 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@GetMapping(value = "/promoter/brokerage/count", name = "佣金统计", produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Map<String, Object>> brokerageCount(
			@Parameter(hidden = true) HttpServletRequest request,
			@RequestParam(value = "distributor_id", required = false, defaultValue = "0") String distributorId) {
		Map<String, Object> claims = readH5AuthClaimsMap(request);
		long companyId = resolveCompanyId(request, claims);
		long userId = parsePositiveLongOrZero(claims.get("user_id"));
		if (userId <= 0L) {
			throw new UnauthorizedException("Unable to authenticate user.");
		}
		return ApiResult.ok(
				popularizeH5BrokerageCountReadService.brokerageCount(companyId, userId, distributorId));
	}

	@Operation(
			summary = "积分佣金",
			description =
					"鉴权面 front：类级 @FrontAuth（分组默认 FrontToken；拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；claims.disabled → 真实 403 Dingo 403001）；"
							+ "company 属性/claims.company_id 均非正，或 claims.user_id 非正 → 真实 401（固定英文文案）。**无入参**（无 query/body 业务键）。"
							+ "查询（只读）：popularize_brokerage_statistics 的 point_total（无行/null → 0）"
							+ "+ popularize_brokerage 中 commission_type=point 的行，按 source=order|order_team × is_close 分四桶累加 rebate_point"
							+ "（字符串列，非数字/空白 → 0；**其他 source 的行被丢弃**）。"
							+ "data 恒 9 键（**snake_case，与 /promoter/brokerage/count 的 camelCase 相反**）；"
							+ "**grand_point_total / order_total / order_team_total 为字符串**（bcaddInt → Long.toString），其余 6 键为整数；"
							+ "**rebate_point 服务写死 0**。单位为积分。副作用：无；无业务 400/422 分支。",
			operationId = "h5app.wxapp.promoter.brokerage.point_count")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data 恒 9 键（3 个合计键为字符串，6 个为整数；无数据时全 0）。无业务失败分支。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = PopularizeFrontBrokeragePointCountSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "有积分佣金",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"grand_point_total\":\"1500\","
															+ "\"point_total\":2000,\"rebate_point\":0,\"order_no_close_rebate\":300,"
															+ "\"order_close_rebate\":1200,\"order_total\":\"1500\","
															+ "\"order_team_no_close_rebate\":200,\"order_team_close_rebate\":300,"
															+ "\"order_team_total\":\"500\"}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无统计行/无积分佣金（全 0，合计键仍为字符串）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"grand_point_total\":\"0\","
															+ "\"point_total\":0,\"rebate_point\":0,\"order_no_close_rebate\":0,"
															+ "\"order_close_rebate\":0,\"order_total\":\"0\","
															+ "\"order_team_no_close_rebate\":0,\"order_team_close_rebate\":0,"
															+ "\"order_team_total\":\"0\"}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuth 拦截器直写（401001），或 company 均非正 / claims.user_id 非正 → "
								+ "Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}（固定文案）。",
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
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@GetMapping(value = "/promoter/brokerage/point_count", name = "积分佣金", produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Map<String, Object>> brokeragePointCount(@Parameter(hidden = true) HttpServletRequest request) {
		Map<String, Object> claims = readH5AuthClaimsMap(request);
		long companyId = resolveCompanyId(request, claims);
		long userId = parsePositiveLongOrZero(claims.get("user_id"));
		if (userId <= 0L) {
			throw new UnauthorizedException("Unable to authenticate user.");
		}
		return ApiResult.ok(popularizeH5BrokerageCountReadService.brokeragePointCount(companyId, userId));
	}

	@Operation(
			summary = "任务佣金日志",
			description =
					"鉴权面 front：类级 @FrontAuth（分组默认 FrontToken；拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；claims.disabled → 真实 403 Dingo 403001）；"
							+ "company 均非正或 claims.user_id 非正 → 真实 401（固定英文文案）。无 body。"
							+ "**page/pageSize 必填**：page 缺失/空白/非整数/<1 → 嵌入 422「分页参数错误」；pageSize 同上或 >50 → 嵌入 422「每页最多查询50条数据」。"
							+ "status 可选（非空白则 trim 后等值过滤 wait/finish/close）；"
							+ "plan_date 可选（yyyy-MM-dd 或 yyyy-MM → 归一月末；解析失败则不加该条件；**本端点无缺省月末兜底**，区别于 taskBrokerage/count）。"
							+ "time_start/time_end **两者都判真**时才尝试解析；**解析失败由控制器 try/catch 降级为不加时间过滤**"
							+ "（故服务内「时间筛选格式错误」在本端点不可达）；order_id/item_name 过滤本端点不开放。"
							+ "查询：popularize_task_brokerage created DESC 分页，行 14 基础键 + promoter_mobile/buy_mobile；"
							+ "**列表非空时**再追加 username/avatar（买家微信昵称解密明文 + 头像）。"
							+ "**promoter_mobile/buy_mobile/username 均为解密明文，本端点无 @DataPass 不脱敏**。副作用：无（只读）。",
			operationId = "h5app.wxapp.promoter.taskbrokerage.logs",
			parameters = {
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "page", required = true,
						description = "页码（**必填**；整数 ≥1，否则嵌入 422「分页参数错误」）",
						schema = @Schema(type = "string"), example = "1"),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "pageSize", required = true,
						description = "每页条数（**必填**；整数 1–50，否则嵌入 422「每页最多查询50条数据」）",
						schema = @Schema(type = "string", minimum = "1", maximum = "50"), example = "10"),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "status", required = false,
						description = "任务状态过滤（可选；非空白则 trim 后等值匹配）",
						schema = @Schema(type = "string", allowableValues = {"wait", "finish", "close"}), example = "finish"),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "plan_date", required = false,
						description = "计划结算月（可选；yyyy-MM-dd 或 yyyy-MM，归一到月末；解析失败则不加该条件；**无缺省兜底**）",
						example = "2026-12", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "time_start", required = false,
						description = "更新时间起（可选；须与 time_end 同时判真且可解析，否则整体忽略时间过滤）",
						example = "2026-12-01", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "time_end", required = false,
						description = "更新时间止（可选；同上）",
						example = "2026-12-07", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data={total_count,list}（行 16 基础键；列表非空时另含 username/avatar）。"
								+ "参数失败同 200：{data:{message,status_code:422}}（分页参数错误 / 每页最多查询50条数据）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									PopularizeFrontTaskBrokerageLogsSuccessEnvelopeDoc.class,
									PopularizeFrontTaskBrokerageLogsParamFailEnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,\"list\":[{"
															+ "\"id\":1,\"item_id\":1001,\"user_id\":102,\"order_id\":\"2026120712345678\","
															+ "\"buy_user_id\":101,\"company_id\":38,\"item_name\":\"示例商品\","
															+ "\"item_spec_desc\":\"\",\"price\":19900,\"num\":1,\"status\":\"finish\","
															+ "\"plan_date\":\"2026-12-31\",\"created\":1765123200,\"updated\":1765123200,"
															+ "\"promoter_mobile\":\"13800000000\",\"buy_mobile\":\"13900000000\","
															+ "\"username\":\"微信昵称\",\"avatar\":\"https://cdn.example.com/h.jpg\"}]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无日志（list=[]，无 username/avatar）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":0,\"list\":[]}}"),
									@ExampleObject(
											name = "fail-pagesize",
											summary = "pageSize 超过 50（嵌入 422）",
											value = "{\"data\":{\"message\":\"每页最多查询50条数据\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuth 拦截器直写（401001），或 company 均非正 / claims.user_id 非正 → "
								+ "Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}（固定文案）。",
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
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案；DB/解密异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@GetMapping(
			value = "/promoter/taskBrokerage/logs",
			name = "任务佣金日志",
			produces = MediaType.APPLICATION_JSON_VALUE)
	@SuppressWarnings("unchecked")
	public ApiResult<Map<String, Object>> getTaskBrokerageList(@Parameter(hidden = true) HttpServletRequest request) {
		Map<String, Object> claims = readH5AuthClaimsMap(request);
		long companyId = resolveCompanyId(request, claims);
		long userId = parsePositiveLongOrZero(claims.get("user_id"));
		if (userId <= 0L) {
			throw new UnauthorizedException("Unable to authenticate user.");
		}

		String pageRaw = request.getParameter("page");
		if (pageRaw == null || !StringUtils.hasText(pageRaw.trim())) {
			throw new ResourceException("分页参数错误");
		}
		String pageTrimmed = pageRaw.trim();
		int page;
		try {
			page = Integer.parseInt(pageTrimmed);
		} catch (NumberFormatException e) {
			throw new ResourceException("分页参数错误");
		}
		if (page < 1) {
			throw new ResourceException("分页参数错误");
		}

		String pageSizeRaw = request.getParameter("pageSize");
		if (pageSizeRaw == null || !StringUtils.hasText(pageSizeRaw.trim())) {
			throw new ResourceException("每页最多查询50条数据");
		}
		String pageSizeTrimmed = pageSizeRaw.trim();
		int pageSize;
		try {
			pageSize = Integer.parseInt(pageSizeTrimmed);
		} catch (NumberFormatException e) {
			throw new ResourceException("每页最多查询50条数据");
		}
		if (pageSize < 1 || pageSize > 50) {
			throw new ResourceException("每页最多查询50条数据");
		}

		String timeStartRaw = request.getParameter("time_start");
		String timeEndRaw = request.getParameter("time_end");
		boolean timeStartTruthy = PopularizeTaskBrokerageCountListQueryService.nonEmptyFilterObject(timeStartRaw);
		boolean timeEndTruthy = PopularizeTaskBrokerageCountListQueryService.nonEmptyFilterObject(timeEndRaw);
		String timeStartForFilter;
		String timeEndForFilter;
		if (!timeStartTruthy || !timeEndTruthy) {
			timeStartForFilter = null;
			timeEndForFilter = null;
		} else {
			try {
				PopularizeTaskBrokerageCountListQueryService.parseUpdatedRange(
						timeStartRaw.trim(), timeEndRaw.trim());
				timeStartForFilter = timeStartRaw.trim();
				timeEndForFilter = timeEndRaw.trim();
			} catch (Throwable t) {
				timeStartForFilter = null;
				timeEndForFilter = null;
			}
		}

		Map<String, Object> filter =
				popularizeTaskBrokerageLogsListReadService.buildLogsListFilter(
						companyId,
						Long.valueOf(userId),
						null,
						null,
						request.getParameter("status"),
						timeStartForFilter,
						timeEndForFilter,
						request.getParameter("plan_date"));
		Map<String, Object> data =
				popularizeTaskBrokerageLogsListReadService.getTaskBrokerageList(filter, page, pageSize);
		List<Map<String, Object>> list = (List<Map<String, Object>>) data.get("list");
		if (list != null && !list.isEmpty()) {
			popularizeH5TaskBrokerageLogsBuyerWechatEnrichService.attachBuyerUsernameAndAvatar(companyId, list);
		}
		return ApiResult.ok(data);
	}

	@Operation(
			summary = "任务佣金统计",
			description =
					"鉴权面 front：类级 @FrontAuth（分组默认 FrontToken；拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；claims.disabled → 真实 403 Dingo 403001）；"
							+ "company 均非正或 claims.user_id 非正 → 真实 401（固定英文文案）。无 body。"
							+ "**page/pageSize 必填**：page 缺失/空白/非整数/<1 → 嵌入 422「分页参数错误」；pageSize 同上或 >50 → 嵌入 422「每页最多查询50条数据」。"
							+ "**plan_date 决定两件事**：缺省 → 过滤取「当前 Asia/Shanghai 日期所在月的月末」且 **data 无 total_rebate 键**；"
							+ "显式非空白 → 按 endOfMonthYmd（yyyy-MM-dd 或 yyyy-MM）归一到月末过滤，且 **data 追加 total_rebate**（该条件下 rebate_money 合计，分）；"
							+ "显式但解析失败 → 不加 plan_date 过滤（仍追加 total_rebate）。"
							+ "time_start/time_end **两者都非空白**时才追加 updated 区间（按日起止秒）；item_name 过滤本端点不开放。"
							+ "查询：popularize_task_brokerage_count created DESC 分页；再按 item_id+user_id 关联 task_brokerage、"
							+ "orders_normal_orders 与 aftersales/aftersales_detail（售后已完成 status=2 progress=4 视为关闭）。"
							+ "行 20 基础键 + 条件 limit_desc；**total_fee/finish_num/wait_num/close_num/rebate_money 由订单聚合重算覆盖 DB 值**；"
							+ "rebate_conf 解析为对象；**promoter_mobile 解密明文、本端点无 @DataPass 不脱敏**。副作用：无（只读）。",
			operationId = "h5app.wxapp.promoter.taskbrokerage.count",
			parameters = {
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "page", required = true,
						description = "页码（**必填**；整数 ≥1，否则嵌入 422「分页参数错误」）",
						schema = @Schema(type = "string"), example = "1"),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "pageSize", required = true,
						description = "每页条数（**必填**；整数 1–50，否则嵌入 422「每页最多查询50条数据」）",
						schema = @Schema(type = "string", minimum = "1", maximum = "50"), example = "10"),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "plan_date", required = false,
						description = "计划结算月（可选；yyyy-MM-dd 或 yyyy-MM，归一到月末；缺省取当前月月末。**显式传值时 data 才有 total_rebate**）",
						example = "2026-12", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "time_start", required = false,
						description = "更新时间起（可选；**须与 time_end 同时非空白**才生效，按当日 00:00:00 秒过滤 updated）",
						example = "2026-12-01", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "time_end", required = false,
						description = "更新时间止（可选；须与 time_start 同时非空白，按当日 23:59:59 秒过滤 updated）",
						example = "2026-12-07", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data={total_count,list}（显式 plan_date 时追加 total_rebate）。"
								+ "参数失败同 200：{data:{message,status_code:422}}（分页参数错误 / 每页最多查询50条数据）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									PopularizeFrontTaskBrokerageCountSuccessEnvelopeDoc.class,
									PopularizeFrontTaskBrokerageCountParamFailEnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success-explicit-plan",
											summary = "显式 plan_date（含 total_rebate）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,\"list\":[{"
															+ "\"id\":1,\"rebate_type\":\"total_money\",\"item_id\":1001,\"item_bn\":\"BN1001\","
															+ "\"user_id\":102,\"company_id\":38,\"total_fee\":19900,\"item_name\":\"示例商品\","
															+ "\"item_spec_desc\":\"\",\"rebate_conf\":{\"rebate_task_type\":\"money\","
															+ "\"rebate_task\":[{\"filter\":\"10\",\"money\":\"1\"}]},"
															+ "\"finish_num\":1,\"wait_num\":0,\"close_num\":0,\"plan_date\":\"2026-12-31\","
															+ "\"created\":1765123200,\"updated\":1765123200,\"rebate_money\":100,"
															+ "\"orders\":[{\"order_id\":\"2026120712345678\",\"mobile\":\"13800000000\","
															+ "\"total_fee\":199.00,\"order_status\":\"DONE\",\"order_status_msg\":\"已完成\","
															+ "\"status\":\"finish\",\"status_msg\":\"已完成\"}],"
															+ "\"status\":1,\"promoter_mobile\":\"13800000000\"}],\"total_rebate\":100}}"),
									@ExampleObject(
											name = "success-default-plan",
											summary = "缺省 plan_date（无 total_rebate；未达标带 limit_desc）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,\"list\":[{"
															+ "\"id\":2,\"rebate_type\":\"total_num\",\"item_id\":1002,\"item_bn\":\"BN1002\","
															+ "\"user_id\":102,\"company_id\":38,\"total_fee\":0,\"item_name\":\"示例商品2\","
															+ "\"item_spec_desc\":\"\",\"rebate_conf\":{\"rebate_task_type\":\"money\","
															+ "\"rebate_task\":[{\"filter\":\"3\",\"money\":\"2\"}]},"
															+ "\"finish_num\":0,\"wait_num\":1,\"close_num\":0,\"plan_date\":\"2026-12-31\","
															+ "\"created\":1765123200,\"updated\":1765123200,\"rebate_money\":0,"
															+ "\"orders\":[{\"order_id\":\"2026120712345679\",\"mobile\":null,"
															+ "\"total_fee\":null,\"order_status\":null,\"order_status_msg\":null,"
															+ "\"status\":\"wait\",\"status_msg\":\"待统计\"}],"
															+ "\"status\":0,\"promoter_mobile\":\"13800000000\",\"limit_desc\":\"还差 3 件达标\"}]}}"),
									@ExampleObject(
											name = "fail-page",
											summary = "page 缺失/非法（嵌入 422）",
											value = "{\"data\":{\"message\":\"分页参数错误\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuth 拦截器直写（401001），或 company 均非正 / claims.user_id 非正 → "
								+ "Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}（固定文案）。",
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
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案；DB/解密异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@GetMapping(
			value = "/promoter/taskBrokerage/count",
			name = "任务佣金统计",
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> getTaskBrokerageCountList(
			@Parameter(hidden = true) HttpServletRequest request) {
		Map<String, Object> claims = readH5AuthClaimsMap(request);
		long companyId = resolveCompanyId(request, claims);
		long userId = parsePositiveLongOrZero(claims.get("user_id"));
		if (userId <= 0L) {
			throw new UnauthorizedException("Unable to authenticate user.");
		}

		String pageRaw = request.getParameter("page");
		if (pageRaw == null || !StringUtils.hasText(pageRaw.trim())) {
			throw new ResourceException("分页参数错误");
		}
		String pageTrimmed = pageRaw.trim();
		int page;
		try {
			page = Integer.parseInt(pageTrimmed);
		} catch (NumberFormatException e) {
			throw new ResourceException("分页参数错误");
		}
		if (page < 1) {
			throw new ResourceException("分页参数错误");
		}

		String pageSizeRaw = request.getParameter("pageSize");
		if (pageSizeRaw == null || !StringUtils.hasText(pageSizeRaw.trim())) {
			throw new ResourceException("每页最多查询50条数据");
		}
		String pageSizeTrimmed = pageSizeRaw.trim();
		int pageSize;
		try {
			pageSize = Integer.parseInt(pageSizeTrimmed);
		} catch (NumberFormatException e) {
			throw new ResourceException("每页最多查询50条数据");
		}
		if (pageSize < 1 || pageSize > 50) {
			throw new ResourceException("每页最多查询50条数据");
		}

		String timeStart = request.getParameter("time_start");
		String timeEnd = request.getParameter("time_end");
		boolean explicitPlanDate =
				PopularizeTaskBrokerageCountListQueryService.nonEmptyFilterString(request.getParameter("plan_date"));
		Map<String, Object> filter =
				popularizeTaskBrokerageCountListQueryService.buildCountListFilter(
						companyId,
						userId,
						null,
						timeStart,
						timeEnd,
						explicitPlanDate ? request.getParameter("plan_date").trim() : null);
		if (!explicitPlanDate) {
			filter.put(
					"plan_date",
					PopularizeTaskBrokerageCountListQueryService.endOfMonthYmd(
							LocalDate.now(ZoneId.of("Asia/Shanghai")).format(DateTimeFormatter.ISO_LOCAL_DATE)));
		}

		Map<String, Object> data =
				popularizeTaskBrokerageCountListQueryService.getTaskBrokerageCountList(
						filter, "*", page, pageSize);
		if (explicitPlanDate) {
			data.put("total_rebate", popularizeTaskBrokerageCountListQueryService.sumRebateMoney(filter));
		}

		return ResponseEntity.ok()
				.contentType(MediaType.APPLICATION_JSON)
				.body(ApiResult.ok(data));
	}

	@Operation(
			summary = "佣金提现",
			description =
					"鉴权面 front：类级 @FrontAuth（分组默认 FrontToken；拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；claims.disabled → 真实 403 Dingo 403001）；"
							+ "company 属性/claims 均非正 → 真实 401「Unable to authenticate user.」；claims.user_id 空白/非正 → 真实 401（固定英文文案）。"
							+ "**双通道**：merged = toObjectMap(request) 后 putAll(body) —— **同名 body 覆盖 query**；"
							+ "非 JSON CT 走 form/multipart（required=false，空体/非法 JSON 回落 null）。"
							+ "**只读 money / pay_type 两键**；提现账号、姓名、手机号、appid **一律取自 JWT claims**"
							+ "（open_id 缺失回退 openid；wxapp_appid 缺失回退 authorizer_appid → wxa_appid → \"\"），入参不可覆盖。"
							+ "校验顺序：claims 视图 open_id/wxapp_appid 为 null → 422「缺少参数」；money<100 分 → 422「佣金提现最少为1元」；"
							+ "pay_type=wechat 且 money>80000 分 → 422「佣金单次最多提现800元」；pay_type=hfpay → 未实名 422「请先完成实名认证」、"
							+ "未绑卡 422「请绑定提现银行卡」；服务：非推广员/已禁用/支付宝未设置/低于 limit_rebate 门槛/额度不足 → 各自 422。"
							+ "**副作用（事务）**：INSERT popularize_cash_withdrawal（status=apply、remarks=null、mobile 加密）→ "
							+ "Redis 计数器 promoterPopularizeCount/companyPopularizeCount 可提现额减、冻结额增 → "
							+ "UPDATE popularize_brokerage_statistics 同额调整；额度不足抛 422 并回滚（Redis 已回补）。"
							+ "成功 data **直接为 13 键提现行**（无 created_date；**mobile 为加密密文，本端不解密**）。",
			operationId = "h5app.wxapp.promoter.cash_withdrawal.post",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "提现入参（money/pay_type 两键；同名 body 覆盖 query；账号信息取自 JWT）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = PopularizeFrontCashWithdrawalApplyBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "body-wechat",
														summary = "微信提现 10 元（1000 分）",
														value = "{\"money\":1000,\"pay_type\":\"wechat\"}"),
												@ExampleObject(
														name = "body-alipay",
														summary = "支付宝提现（账号取推广员表）",
														value = "{\"money\":\"5000\",\"pay_type\":\"alipay\"}"),
												@ExampleObject(
														name = "body-default",
														summary = "省略 pay_type（回落 wechat）",
														value = "{\"money\":100}")
											})))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data=13 键新建提现行（status=apply，mobile 为密文）。"
								+ "业务失败同 200：{data:{message,status_code:422}}（缺少参数 / 佣金提现最少为1元 / 佣金单次最多提现800元 / "
								+ "请先完成实名认证 / 请绑定提现银行卡 / 不是推广员，不可以申请 / 推广员已被商家禁用，请联系商家 / "
								+ "请先设置提现支付宝账号 / 最少申请提现{元}元 / 申请提现金额额度超出限制 / 系统错误）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									PopularizeFrontCashWithdrawalApplySuccessEnvelopeDoc.class,
									PopularizeFrontCashWithdrawalApplyBizFailEnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "提现申请已受理（mobile 为密文）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"id\":501,\"company_id\":38,"
															+ "\"user_id\":\"102\",\"account_name\":\"张三\",\"pay_account\":\"oABC1234567890\","
															+ "\"mobile\":\"enc:9f2c1a7b4e\",\"money\":1000,\"status\":\"apply\","
															+ "\"remarks\":null,\"pay_type\":\"wechat\",\"wxa_appid\":\"wx1234567890abcdef\","
															+ "\"created\":1765123200,\"updated\":1765123200}}"),
									@ExampleObject(
											name = "fail-min",
											summary = "金额低于 1 元（嵌入 422）",
											value = "{\"data\":{\"message\":\"佣金提现最少为1元\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-max",
											summary = "微信单次超过 800 元（嵌入 422）",
											value = "{\"data\":{\"message\":\"佣金单次最多提现800元\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-quota",
											summary = "可提现额度不足（嵌入 422，事务回滚）",
											value = "{\"data\":{\"message\":\"申请提现金额额度超出限制\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-not-promoter",
											summary = "非推广员（嵌入 422）",
											value = "{\"data\":{\"message\":\"不是推广员，不可以申请\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuth 拦截器直写（401001），或 company 均非正 / claims.user_id 空白或非正 → "
								+ "Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}"
								+ "（类级 unauthorizedPassMessage=false，「还未授权，请授权手机号」不透出）。",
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
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案；服务已把事务内异常归一为 422。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@PostMapping(value = "/promoter/cash_withdrawal", name = "佣金提现", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> applyCashWithdrawal(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Map<String, Object> merged = new LinkedHashMap<>(FlexibleHttpServletParameterMap.toObjectMap(request));
		if (body != null) {
			merged.putAll(body);
		}
		Map<String, Object> claims = cashWithdrawalAuthClaimsView(readH5AuthClaimsMap(request));
		if (!hasNonNullMapKey(claims, "open_id") || !hasNonNullMapKey(claims, "wxapp_appid")) {
			throw new ResourceException("缺少参数");
		}
		double moneyNum = parseMoneyDoubleLoose(merged.get("money"));
		if (moneyNum < 100.0d) {
			throw new ResourceException("佣金提现最少为1元");
		}
		Object payTypeRaw = merged.get("pay_type");
		String payTypeNorm;
		if (payTypeRaw == null) {
			payTypeNorm = "wechat";
		} else {
			String payTypeStr = String.valueOf(payTypeRaw).trim();
			payTypeNorm = payTypeStr.isEmpty() ? "wechat" : payTypeStr;
		}
		if ("wechat".equals(payTypeNorm) && moneyNum > 80000.0d) {
			throw new ResourceException("佣金单次最多提现800元");
		}
		if ("hfpay".equals(payTypeNorm)) {
			String userIdStr = Objects.toString(claims.get("user_id"), "").trim();
			if (userIdStr.isEmpty()) {
				throw new UnauthorizedException("还未授权，请授权手机号");
			}
			long hfpayUserId = parsePositiveLongOrZero(userIdStr);
			if (hfpayUserId <= 0L) {
				throw new UnauthorizedException("还未授权，请授权手机号");
			}
			Long enterId = promoterWithdrawalHfpayGateMapper.selectVerifiedEnterapplyId(hfpayUserId);
			if (enterId == null) {
				throw new ResourceException("请先完成实名认证");
			}
			Long bankId = promoterWithdrawalHfpayGateMapper.selectCashBankCardId(hfpayUserId);
			if (bankId == null) {
				throw new ResourceException("请绑定提现银行卡");
			}
		}
		Map<String, Object> row =
				popularizePromoterCashWithdrawalApplyService.applyCashWithdrawal(
						request, claims, merged, payTypeNorm, moneyNum);
		return ResponseEntity.ok(ApiResult.ok(row));
	}

	@SuppressWarnings("unchecked")
	private static Map<String, Object> readH5AuthClaimsMap(HttpServletRequest request) {
		Object raw = request.getAttribute(H5FrontAuthAttributes.H5_AUTH_CLAIMS);
		if (raw instanceof Map<?, ?> m) {
			return (Map<String, Object>) m;
		}
		return Collections.emptyMap();
	}

	private static long resolveCompanyId(HttpServletRequest request, Map<String, Object> claims) {
		Object companyAttr = request.getAttribute(H5FrontAuthAttributes.H5_COMPANY_ID);
		long fromAttr = parsePositiveLongOrZero(companyAttr);
		if (fromAttr > 0L) {
			return fromAttr;
		}
		long fromClaims = parsePositiveLongOrZero(claims != null ? claims.get("company_id") : null);
		if (fromClaims > 0L) {
			return fromClaims;
		}
		throw new UnauthorizedException("Unable to authenticate user.");
	}

	private static long parsePositiveLongOrZero(Object v) {
		if (v == null) {
			return 0L;
		}
		if (v instanceof Number n) {
			return n.longValue();
		}
		if (v instanceof String s && StringUtils.hasText(s)) {
			try {
				return Long.parseLong(s.trim());
			} catch (NumberFormatException e) {
				return 0L;
			}
		}
		try {
			return Long.parseLong(String.valueOf(v).trim());
		} catch (NumberFormatException e) {
			return 0L;
		}
	}

	/**
	 * Builds a mutable view of H5 JWT claims with stable keys for cash-withdrawal checks: some login
	 * paths only expose {@code openid} or omit appid fields while the authenticated session still
	 * carries empty string placeholders in the guard payload.
	 */
	private static Map<String, Object> cashWithdrawalAuthClaimsView(Map<String, Object> raw) {
		LinkedHashMap<String, Object> out = new LinkedHashMap<>(raw != null ? raw : Map.of());
		if (!out.containsKey("open_id")) {
			out.put("open_id", out.containsKey("openid") ? out.get("openid") : "");
		}
		if (!out.containsKey("wxapp_appid")) {
			out.put(
					"wxapp_appid",
					out.containsKey("authorizer_appid")
							? out.get("authorizer_appid")
							: (out.containsKey("wxa_appid") ? out.get("wxa_appid") : ""));
		}
		return out;
	}

	private static boolean hasNonNullMapKey(Map<String, Object> map, String key) {
		return map != null && map.containsKey(key) && map.get(key) != null;
	}

	private static double parseMoneyDoubleLoose(Object moneyRaw) {
		if (moneyRaw == null) {
			return 0.0d;
		}
		if (moneyRaw instanceof Number n) {
			double d = n.doubleValue();
			if (Double.isNaN(d) || Double.isInfinite(d)) {
				return 0.0d;
			}
			return d;
		}
		String s = String.valueOf(moneyRaw).trim();
		if (s.isEmpty()) {
			return 0.0d;
		}
		try {
			double d = Double.parseDouble(s);
			if (Double.isNaN(d) || Double.isInfinite(d)) {
				return 0.0d;
			}
			return d;
		} catch (NumberFormatException e) {
			return 0.0d;
		}
	}

	@Operation(
			summary = "提现列表",
			description =
					"鉴权面 front：类级 @FrontAuth（分组默认 FrontToken；拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；claims.disabled → 真实 403 Dingo 403001）；"
							+ "company 属性/claims.company_id 均非正，或 claims.user_id 空白/非正 → 真实 401（固定英文文案）。无 body。"
							+ "**page 与 pageSize 均为必填**（无 @RequestParam，直接读 query）："
							+ "page 缺失/空白/非整数/<1 → 嵌入 422「分页参数错误」；"
							+ "pageSize 缺失/空白/非整数/<1/>50 → 嵌入 422「每页最多查询50条数据」（**上限 50**）。"
							+ "查询：popularize_cash_withdrawal 按 company_id + user_id（字符串列）created DESC 分页，仅本人记录。"
							+ "data 恒 2 键 {total_count,list}（**无 admin 端的 count 汇总块**）；行 14 键，"
							+ "**mobile 解密后原样返回不脱敏**，pay_account/account_name 亦不脱敏；"
							+ "created_date 按 Asia/Shanghai 格式化。副作用：无（只读 SELECT + 解密）。",
			operationId = "h5app.wxapp.promoter.cash_withdrawal",
			parameters = {
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "page", required = true,
						description = "页码（**必填**；整数且 ≥1，否则嵌入 422「分页参数错误」）",
						schema = @Schema(type = "string"), example = "1"),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "pageSize", required = true,
						description = "每页条数（**必填**；整数 1–50，否则嵌入 422「每页最多查询50条数据」）",
						schema = @Schema(type = "string", minimum = "1", maximum = "50"), example = "10")
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data={total_count,list}（行 14 键；无记录 → list=[]）。"
								+ "业务失败同 200：{data:{message,status_code:422}}（分页参数错误 / 每页最多查询50条数据）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									PopularizeFrontCashWithdrawalListSuccessEnvelopeDoc.class,
									PopularizeFrontCashWithdrawalListBizFailEnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "有提现记录（mobile 未脱敏）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,\"list\":[{"
															+ "\"id\":501,\"company_id\":38,\"user_id\":\"102\","
															+ "\"pay_account\":\"oABC1234567890\",\"account_name\":\"张三\","
															+ "\"mobile\":\"13800000000\",\"money\":1000,\"status\":\"apply\","
															+ "\"remarks\":null,\"pay_type\":\"wechat\",\"wxa_appid\":\"wx1234567890abcdef\","
															+ "\"created\":1765123200,\"updated\":1765123200,"
															+ "\"created_date\":\"2026-12-07 20:00:00\"}]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无提现记录",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":0,\"list\":[]}}"),
									@ExampleObject(
											name = "fail-page",
											summary = "page 缺失/非法（嵌入 422）",
											value = "{\"data\":{\"message\":\"分页参数错误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-pagesize",
											summary = "pageSize 缺失/超过 50（嵌入 422）",
											value = "{\"data\":{\"message\":\"每页最多查询50条数据\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuth 拦截器直写（401001），或 company 均非正 / claims.user_id 空白或非正 → "
								+ "Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}（固定文案）。",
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
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案；DB/解密异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@GetMapping(value = "/promoter/cash_withdrawal", name = "提现列表", produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Map<String, Object>> getCashWithdrawalList(@Parameter(hidden = true) HttpServletRequest request) {
		Map<String, Object> claims = readH5AuthClaimsMap(request);
		long companyId = resolveCompanyId(request, claims);
		String promoterUserIdStr = Objects.toString(claims.get("user_id"), "").trim();
		if (!StringUtils.hasText(promoterUserIdStr) || parsePositiveLongOrZero(promoterUserIdStr) <= 0L) {
			throw new UnauthorizedException("Unable to authenticate user.");
		}
		long promoterUserId = parsePositiveLongOrZero(promoterUserIdStr);

		String pageRaw = request.getParameter("page");
		if (pageRaw == null || !StringUtils.hasText(pageRaw.trim())) {
			throw new ResourceException("分页参数错误");
		}
		String pageTrimmed = pageRaw.trim();
		int page;
		try {
			page = Integer.parseInt(pageTrimmed);
		} catch (NumberFormatException e) {
			throw new ResourceException("分页参数错误");
		}
		if (page < 1) {
			throw new ResourceException("分页参数错误");
		}

		String pageSizeRaw = request.getParameter("pageSize");
		if (pageSizeRaw == null || !StringUtils.hasText(pageSizeRaw.trim())) {
			throw new ResourceException("每页最多查询50条数据");
		}
		String pageSizeTrimmed = pageSizeRaw.trim();
		int pageSize;
		try {
			pageSize = Integer.parseInt(pageSizeTrimmed);
		} catch (NumberFormatException e) {
			throw new ResourceException("每页最多查询50条数据");
		}
		if (pageSize < 1 || pageSize > 50) {
			throw new ResourceException("每页最多查询50条数据");
		}

		return ApiResult.ok(
				popularizeCashWithdrawalListReadService.getCashWithdrawalList(
						companyId, promoterUserId, page, pageSize));
	}

	@Operation(
			summary = "推广二维码",
			description =
					"鉴权面 front：类级 @FrontAuth（分组默认 FrontToken；拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；claims.disabled → 真实 403 Dingo 403001）；"
							+ "本方法 claims 缺失回退空 Map（user_id 空串进链接，不抛 401）。无 body。"
							+ "brokerage_type 可选（=item → 商品分享基址 uriItem，否则店铺基址 uri，环境配置）；"
							+ "**其余任意 query 参数全量透传进推广链接**（键序保留、数组/Map 展开、布尔 true→1/false→空串——动态键无固定契约）。"
							+ "data 恒 2 键 {share_qrcode,share_uir}（**share_uir 源码拼写**）：二维码 data:image/png;base64 200x200；"
							+ "链接=基址?user_id={claims.user_id}&{透传参数}&scene={urlencode}。"
							+ "生成失败 → 嵌入 422 二维码生成失败。副作用：无（内存生成）。",
			operationId = "h5app.wxapp.brokerage.qrcode",
			parameters = {
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "brokerage_type", required = false,
						description = "分享类型（可选；=item → 商品分享基址；其余 → 店铺基址；同时透传进链接）",
						schema = @Schema(type = "string"), example = "item"),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "item_id", required = false,
						description = "商品 ID（可选；透传键示例——任意其他 query 参数同样全量透传进推广链接）",
						schema = @Schema(type = "string"), example = "1001")
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description = "HTTP 200。data 恒 {share_qrcode,share_uir}。失败同 200：嵌入 422 二维码生成失败。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									PopularizeFrontBrokerageQrcodeSuccessEnvelopeDoc.class,
									PopularizeFrontBrokerageQrcodeBizFailEnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"share_qrcode\":\"data:image/png;base64,iVBORw0KGgo=\","
													+ "\"share_uir\":\"https://m.example.com/pages/share?user_id=101&brokerage_type=item&item_id=1001"
													+ "&scene=user_id%3D101%26brokerage_type%3Ditem%26item_id%3D1001\"}}"),
									@ExampleObject(
											name = "fail-generate",
											summary = "二维码生成失败（嵌入 422）",
											value = "{\"data\":{\"message\":\"二维码生成失败\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuth 拦截器直写（401001）→ Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}（固定文案；本方法体不另抛 401）。",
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
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@GetMapping(value = "/brokerage/qrcode", name = "推广二维码", produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Map<String, Object>> getBrokerageQrcode(
			@Parameter(hidden = true) HttpServletRequest request) {
		Map<String, Object> claims = readH5AuthClaimsMap(request);
		Map<String, Object> data = brokerageShareQrcodeService.getBrokerageQrcode(request, null, claims);
		return ApiResult.ok(data);
	}
}
