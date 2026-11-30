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

package cn.shopex.ecshopx.openapi.thirdapi.v2.kaquan;

import cn.shopex.ecshopx.common.annotation.OpenapiResponse;
import cn.shopex.ecshopx.common.openapi.OpenapiDiscountCardV2ListPort;
import cn.shopex.ecshopx.common.openapi.OpenapiDiscountCardV2SendPort;
import cn.shopex.ecshopx.common.openapi.OpenapiDiscountCardV2UserDiscountListPort;
import cn.shopex.ecshopx.common.openapi.OpenapiEnvelope;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.openapi.thirdapi.OpenapiBaseController;
import cn.shopex.ecshopx.openapi.thirdapi.v2.kaquan.doc.EcxDiscountcardSendBodyDoc;
import cn.shopex.ecshopx.openapi.thirdapi.v2.kaquan.doc.EcxDiscountcardSendSuccessEnvelopeDoc;
import cn.shopex.ecshopx.openapi.thirdapi.v2.kaquan.doc.EcxDiscountcardV2ListBodyDoc;
import cn.shopex.ecshopx.openapi.thirdapi.v2.kaquan.doc.EcxDiscountcardV2ListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.openapi.thirdapi.v2.kaquan.doc.EcxUserdiscountListBodyDoc;
import cn.shopex.ecshopx.openapi.thirdapi.v2.kaquan.doc.EcxUserdiscountListSuccessEnvelopeDoc;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import java.util.Map;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "开放接口-优惠券V2")
@OpenapiResponse
@RestController("openapiV2DiscountCard")
@RequestMapping("/api/openapi/internal/v2")
public class DiscountCardController extends OpenapiBaseController {

	private final OpenapiDiscountCardV2ListPort discountCardV2ListPort;
	private final OpenapiDiscountCardV2SendPort discountCardV2SendPort;
	private final OpenapiDiscountCardV2UserDiscountListPort userDiscountListPort;

	public DiscountCardController(
			OpenapiDiscountCardV2ListPort discountCardV2ListPort,
			OpenapiDiscountCardV2SendPort discountCardV2SendPort,
			OpenapiDiscountCardV2UserDiscountListPort userDiscountListPort) {
		this.discountCardV2ListPort = discountCardV2ListPort;
		this.discountCardV2SendPort = discountCardV2SendPort;
		this.userDiscountListPort = userDiscountListPort;
	}

	@Operation(
			summary = "开放接口获取优惠券列表",
			description =
					"按签名鉴权租户 company_id 分页返回全部卡券（kaquan_discount_cards，无类型/状态过滤，created 倒序）："
							+ " data 含 total_count、is_last_page（1/0）、pager 与 list（15 键/行，恒精简形态）。"
							+ " 行内金额 reduce_cost/least_cost/most_cost 为元（分÷100 HALF_UP 取整字符串）；"
							+ " begin_time/end_time 为 begin_date/end_date Unix 秒字符串化（不格式化日期，与 v1 不同）；"
							+ " use_all_items 由 use_bound 映射（0→true/1→false/2→category/3→tag/4→brand），"
							+ " rel_data 对应商品名列表/分类串（逗号段排序后 / 连接单元素）/标签品牌逗号拆分；"
							+ " left_quantity=max(quantity-已领取,0)；description null 回退 \"0\"（PHP 旧契约）。"
							+ " 分页：page 缺省 1（<1 归一 1）；page_size 缺省 20、<20 归一 20；解析后 ≥500 报"
							+ " E5002「每页的大小最大为500！」（500 本身也报错）。两参数双通道（body 含键取原始值）。"
							+ " 成功 message 固定「操作成功」。"
							+ " 鉴权面 openapi sign：公网经 /api/openapi/{method}（method=ecx.discountcard.list, version=2.0）"
							+ " 签名校验后转发；直连 internal 无鉴权上下文返回 E4004 未授权。"
							+ " 只读，无写库/异步/第三方副作用。",
			operationId = "ecx.discountcard.list.v2",
			requestBody =
					@RequestBody(
							description = "可选 JSON body；字段与 query 同名双通道（取原始值）；分页语义见 schema",
							required = false,
							content =
									@Content(
											mediaType = "application/json",
											schema =
													@Schema(
															implementation =
																	EcxDiscountcardV2ListBodyDoc.class),
											examples =
													@ExampleObject(
															name = "discountcard-list-v2",
															summary = "body 通道示例（值取自字段 example）",
															value = "{\"page\":\"1\",\"page_size\":\"20\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200，OpenapiEnvelope 形态。"
								+ " 成功：status=success, code=E0000, message=操作成功，data 见 EcxDiscountcardV2ListDataDoc"
								+ "（无卡券时 total_count=0、is_last_page=1、list=[]）；"
								+ " 分页失败：status=fail, code=E5002 每页的大小最大为500！，data=null；"
								+ " 鉴权失败：status=fail, code=E4004 未授权，data=null。见 EcxDiscountcardV2ListFailEnvelopeDoc。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												implementation =
														EcxDiscountcardV2ListSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "查询成功（全场通用代金券）",
											value =
													"{\"status\":\"success\",\"code\":\"E0000\",\"message\":\"操作成功\","
															+ "\"data\":{\"total_count\":1,\"is_last_page\":1,"
															+ "\"pager\":{\"page\":1,\"page_size\":20},"
															+ "\"list\":[{\"card_id\":3,\"card_type\":\"cash\",\"title\":\"满减券\","
															+ "\"description\":\"0\",\"discount\":\"0\",\"reduce_cost\":\"0\","
															+ "\"date_type\":\"DATE_TYPE_FIX_TERM\",\"begin_time\":\"\",\"end_time\":\"\","
															+ "\"fixed_term\":\"30\",\"least_cost\":\"0\",\"most_cost\":\"999999\","
															+ "\"use_all_items\":\"true\",\"rel_data\":[],\"left_quantity\":100}]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无卡券",
											value =
													"{\"status\":\"success\",\"code\":\"E0000\",\"message\":\"操作成功\","
															+ "\"data\":{\"total_count\":0,\"is_last_page\":1,"
															+ "\"pager\":{\"page\":1,\"page_size\":20},\"list\":[]}}"),
									@ExampleObject(
											name = "fail-page-size",
											summary = "page_size 解析后 ≥500",
											value =
													"{\"status\":\"fail\",\"code\":\"E5002\",\"message\":\"每页的大小最大为500！\",\"data\":null}"),
									@ExampleObject(
											name = "fail-unauthorized",
											summary = "鉴权失败（直连 internal 无鉴权上下文）",
											value =
													"{\"status\":\"fail\",\"code\":\"E4004\",\"message\":\"未授权\",\"data\":null}")
								}))
	})
	@SecurityRequirements
	@PostMapping(value = "/ecx.discountcard.list", name = "开放接口获取优惠券列表")
	public OpenapiEnvelope getDiscountCardList(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(description = "页码；缺省 1，<1 归一 1（PHP 整型解析，body 同名键优先）", example = "1")
					@RequestParam(name = "page", required = false)
					String pageParam,
			@Parameter(
							description = "每页条数；缺省 20，<20 归一 20；≥500 报「每页的大小最大为500！」（body 同名键优先）",
							example = "20")
					@RequestParam(name = "page_size", required = false)
					String pageSizeParam,
			@Parameter(hidden = true)
					@FlexibleBody(required = false)
					Map<String, Object> body) {
		long companyId = requireCompanyId(request);
		OpenapiThirdApiV2DiscountCardListParams.PageSpec pageSpec =
				OpenapiThirdApiV2DiscountCardListParams.resolve(pageParam, pageSizeParam, body);
		Map<String, Object> data = discountCardV2ListPort.getDiscountCardList(
				companyId, pageSpec.page(), pageSpec.pageSize());
		return new OpenapiEnvelope("success", "E0000", "操作成功", data);
	}

	@Operation(
			summary = "开放接口单张优惠券发放",
			description =
					"按签名鉴权租户 company_id 向指定会员发放一张优惠券："
							+ " plat_account（user_id>0）、card_id（>0）、source_type（中文来源文案）必填非空白，"
							+ " 缺失依次报「商派会员Id参数错误」「优惠券ID参数错误」「卡券来源参数错误」（均 E5001）；"
							+ " activity_name 可选缺省空串。四参数 mergeString 双通道（body 含键优先，null/空白不回退 query）。"
							+ " 校验链：会员按租户查手机号（查无 E5001）→券存在→未过期（end_date>0 且≤now 报已过期）→"
							+ " 库存（quantity≤已发放报库存不足）→kq_status 须正常→「商城本地领取」校验等级/付费等级可领性→"
							+ " 「商城本地领取」「大转盘中奖领取」应用每人限领 get_limit→券码查重。"
							+ " 来源非达摩事件且租户开启达摩 CRM 且券 source_type=dmcrm 时同步向达摩发券取 dm_card_code。"
							+ " 成功 data：code（12 位随机数字券码）、begin_date/end_date（Unix 秒）、status（新领取恒 unused）、"
							+ " 条件键 dm_card_code（达摩返回非空才出现）；Advice 包装 message 固定「成功」。"
							+ " 鉴权面 openapi sign：公网经 /api/openapi/{method}（method=ecx.discountcard.send, version=2.0）"
							+ " 签名校验后转发；直连 internal 无鉴权上下文返回 E4004 未授权。"
							+ " 副作用：@Transactional 内 INSERT kaquan_user_discount + 导购任务领券完成记录 +"
							+ " 微信小程序领券成功模板消息；条件性达摩 CRM 第三方发券调用。",
			operationId = "ecx.discountcard.send.v2",
			requestBody =
					@RequestBody(
							description = "可选 JSON body；字段与 query 同名双通道，body 含键时优先；来源语义见 schema",
							required = false,
							content =
									@Content(
											mediaType = "application/json",
											schema =
													@Schema(
															implementation =
																	EcxDiscountcardSendBodyDoc.class),
											examples =
													@ExampleObject(
															name = "discountcard-send",
															summary = "body 通道示例（值取自字段 example）",
															value =
																	"{\"plat_account\":\"5\",\"card_id\":\"3\","
																			+ "\"source_type\":\"商城本地领取\",\"activity_name\":\"\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200，OpenapiEnvelope 形态（Advice 自动包装）。"
								+ " 成功：status=success, code=E0000, message=成功，data 见 EcxDiscountcardSendDataDoc；"
								+ " 业务失败：status=fail, code=E5001（参数错误/会员ID错误，未查询到会员信息/领取的优惠券不存在/"
								+ "领取优惠券失败，优惠券已过期/领取的优惠券失败，库存不足了/不可领取！卡券状态非正常/不可领取！/"
								+ "您已经领过该券，请到个人中心中查看哦~/您已经领取该卡券/领取该卡券失败），data=null；"
								+ " 鉴权失败：status=fail, code=E4004 未授权，data=null。见 EcxDiscountcardSendFailEnvelopeDoc。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												implementation =
														EcxDiscountcardSendSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "发放成功（无达摩同步；code 为 12 位数字格式演示）",
											value =
													"{\"status\":\"success\",\"code\":\"E0000\",\"message\":\"成功\","
															+ "\"data\":{\"code\":\"000000000000\",\"begin_date\":0,\"end_date\":0,"
															+ "\"status\":\"unused\"}}"),
									@ExampleObject(
											name = "fail-out-of-stock",
											summary = "库存不足",
											value =
													"{\"status\":\"fail\",\"code\":\"E5001\","
															+ "\"message\":\"领取的优惠券失败，库存不足了\",\"data\":null}"),
									@ExampleObject(
											name = "fail-member-not-found",
											summary = "会员查无",
											value =
													"{\"status\":\"fail\",\"code\":\"E5001\","
															+ "\"message\":\"会员ID错误，未查询到会员信息\",\"data\":null}"),
									@ExampleObject(
											name = "fail-get-limit",
											summary = "每人限领已达上限",
											value =
													"{\"status\":\"fail\",\"code\":\"E5001\","
															+ "\"message\":\"您已经领过该券，请到个人中心中查看哦~\",\"data\":null}"),
									@ExampleObject(
											name = "fail-unauthorized",
											summary = "鉴权失败（直连 internal 无鉴权上下文）",
											value =
													"{\"status\":\"fail\",\"code\":\"E4004\",\"message\":\"未授权\",\"data\":null}")
								}))
	})
	@SecurityRequirements
	@PostMapping(value = "/ecx.discountcard.send", name = "开放接口单张优惠券发放")
	public Map<String, Object> userGetCard(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(
							description = "商派会员 ID（user_id 整数 >0）；必填（body 同名键优先）",
							required = true,
							example = "5")
					@RequestParam(name = "plat_account", required = false)
					String platAccountParam,
			@Parameter(
							description = "优惠券模板 ID（整数 >0）；必填（body 同名键优先）",
							required = true,
							example = "3")
					@RequestParam(name = "card_id", required = false)
					String cardIdParam,
			@Parameter(
							description =
									"卡券来源中文文案；必填；「商城本地领取」「大转盘中奖领取」应用限领，达摩事件跳过同步"
											+ "（body 同名键优先）",
							required = true,
							example = "商城本地领取")
					@RequestParam(name = "source_type", required = false)
					String sourceTypeParam,
			@Parameter(description = "活动名称；可选缺省空串（body 同名键优先）", example = "")
					@RequestParam(name = "activity_name", required = false)
					String activityNameParam,
			@Parameter(hidden = true)
					@FlexibleBody(required = false)
					Map<String, Object> body) {
		long companyId = requireCompanyId(request);
		OpenapiThirdApiV2DiscountCardSendParams.SendParams params =
				OpenapiThirdApiV2DiscountCardSendParams.validate(
						platAccountParam, cardIdParam, sourceTypeParam, activityNameParam, body);
		return discountCardV2SendPort.userSendDiscountCard(
				companyId,
				params.platAccount(),
				params.cardId(),
				params.sourceType(),
				params.activityName());
	}

	@Operation(
			summary = "开放接口会员优惠券列表",
			description =
					"按签名鉴权租户 company_id 分页返回指定会员已领取的平台券（kaquan_user_discount，"
							+ " rel_distributor_ids='all'，end_date 升序、id 降序）："
							+ " plat_account（商派会员 ID）必填非空白，缺失报 E5001「商派会员Id参数错误」；"
							+ " 先按租户查会员手机号预检，查无/无手机号报 E5501「商派会员Id错误，未查询到会员信息」"
							+ "（非整数 plat_account 按 -1 查会员，同样报 E5501）。"
							+ " code 可选券码精确过滤，PHP truthy（trim 后非空且不为 \"0\"）才生效。"
							+ " 分页：page 缺省 1（<1 归一 1）；page_size 缺省 20、<20 归一 20；解析后 ≥500 报"
							+ " E5002「每页的大小最大为500！」（500 本身也报错）。"
							+ " 四参数双通道（body 含键取原始值，null/空白不回退 query）。"
							+ " data 含 total_count、is_last_page（1/0）、pager 与 list（7 键/行精简形态）："
							+ " card_id 整型；code/plat_account/card_type/begin_date/end_date 字符串化"
							+ "（begin_date/end_date 为 Unix 秒字符串，不格式化日期）；"
							+ " status 映射 unused/redeemed/expired/空串（DB 1/4/10 未过期→unused，"
							+ " end_date>0 且已过→expired，2→redeemed，6→expired，其他→空串）。"
							+ " 成功 message 固定「成功」（Advice 包装）。"
							+ " 鉴权面 openapi sign：公网经 /api/openapi/{method}（method=ecx.userdiscount.list, version=2.0）"
							+ " 签名校验后转发；直连 internal 无鉴权上下文返回 E4004 未授权。"
							+ " 只读，无写库/异步/第三方副作用。",
			operationId = "ecx.userdiscount.list.v2",
			requestBody =
					@RequestBody(
							description = "可选 JSON body；字段与 query 同名双通道（body 含键取原始值）；语义见 schema",
							required = false,
							content =
									@Content(
											mediaType = "application/json",
											schema =
													@Schema(
															implementation =
																	EcxUserdiscountListBodyDoc.class),
											examples =
													@ExampleObject(
															name = "userdiscount-list",
															summary = "body 通道示例（值取自字段 example）",
															value =
																	"{\"plat_account\":\"5\",\"code\":\"000000000000\","
																			+ "\"page\":\"1\",\"page_size\":\"20\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200，OpenapiEnvelope 形态（Advice 自动包装）。"
								+ " 成功：status=success, code=E0000, message=成功，data 见 EcxUserdiscountListDataDoc"
								+ "（无券时 total_count=0、is_last_page=1、list=[]）；"
								+ " 业务失败：status=fail, code=E5001 商派会员Id参数错误 /"
								+ " E5002 每页的大小最大为500！ / E5501 商派会员Id错误，未查询到会员信息，data=null；"
								+ " 鉴权失败：status=fail, code=E4004 未授权，data=null。见 EcxUserdiscountListFailEnvelopeDoc。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												implementation =
														EcxUserdiscountListSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "查询成功（会员持一张未使用代金券；code 为 12 位数字格式演示）",
											value =
													"{\"status\":\"success\",\"code\":\"E0000\",\"message\":\"成功\","
															+ "\"data\":{\"total_count\":1,\"is_last_page\":1,"
															+ "\"pager\":{\"page\":1,\"page_size\":20},"
															+ "\"list\":[{\"card_id\":3,\"code\":\"000000000000\","
															+ "\"plat_account\":\"5\",\"card_type\":\"cash\","
															+ "\"begin_date\":\"1700000000\",\"end_date\":\"1800000000\","
															+ "\"status\":\"unused\"}]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "会员无平台券",
											value =
													"{\"status\":\"success\",\"code\":\"E0000\",\"message\":\"成功\","
															+ "\"data\":{\"total_count\":0,\"is_last_page\":1,"
															+ "\"pager\":{\"page\":1,\"page_size\":20},\"list\":[]}}"),
									@ExampleObject(
											name = "fail-member-not-found",
											summary = "会员查无/无手机号",
											value =
													"{\"status\":\"fail\",\"code\":\"E5501\","
															+ "\"message\":\"商派会员Id错误，未查询到会员信息\",\"data\":null}"),
									@ExampleObject(
											name = "fail-plat-account",
											summary = "plat_account 缺失/空白",
											value =
													"{\"status\":\"fail\",\"code\":\"E5001\","
															+ "\"message\":\"商派会员Id参数错误\",\"data\":null}"),
									@ExampleObject(
											name = "fail-page-size",
											summary = "page_size 解析后 ≥500",
											value =
													"{\"status\":\"fail\",\"code\":\"E5002\",\"message\":\"每页的大小最大为500！\",\"data\":null}"),
									@ExampleObject(
											name = "fail-unauthorized",
											summary = "鉴权失败（直连 internal 无鉴权上下文）",
											value =
													"{\"status\":\"fail\",\"code\":\"E4004\",\"message\":\"未授权\",\"data\":null}")
								}))
	})
	@SecurityRequirements
	@PostMapping(value = "/ecx.userdiscount.list", name = "开放接口会员优惠券列表")
	public Map<String, Object> getUserDiscountList(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(
							description =
									"商派会员 ID（user_id 整数）；必填非空白，缺失报「商派会员Id参数错误」；"
											+ "查无会员报「商派会员Id错误，未查询到会员信息」（body 同名键优先）",
							required = true,
							example = "5")
					@RequestParam(name = "plat_account", required = false)
					String platAccountParam,
			@Parameter(
							description =
									"券码精确过滤；可选；trim 后非空且不为 \"0\" 才生效（PHP truthy，body 同名键优先）",
							example = "000000000000")
					@RequestParam(name = "code", required = false)
					String codeParam,
			@Parameter(description = "页码；缺省 1，<1 归一 1（PHP 整型解析，body 同名键优先）", example = "1")
					@RequestParam(name = "page", required = false)
					String pageParam,
			@Parameter(
							description = "每页条数；缺省 20，<20 归一 20；≥500 报「每页的大小最大为500！」（body 同名键优先）",
							example = "20")
					@RequestParam(name = "page_size", required = false)
					String pageSizeParam,
			@Parameter(hidden = true)
					@FlexibleBody(required = false)
					Map<String, Object> body) {
		long companyId = requireCompanyId(request);
		OpenapiThirdApiV2DiscountCardUserDiscountListParams.QueryParams params =
				OpenapiThirdApiV2DiscountCardUserDiscountListParams.validate(
						platAccountParam, codeParam, pageParam, pageSizeParam, body);
		return userDiscountListPort.getUserDiscountList(
				companyId, params.platAccount(), params.code(), params.page(), params.pageSize());
	}
}
