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

package cn.shopex.ecshopx.kaquan.api.admin.v1;

import cn.shopex.ecshopx.common.annotation.Activated;
import cn.shopex.ecshopx.common.annotation.AdminAuth;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.ShopLog;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.discount.DiscountCardKaquanDetailLoadService;
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.util.ValuePresence;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.espier.security.OperatorJwtAuthenticationFilter;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailWrappedEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.kaquan.api.admin.v1.doc.DiscountCardConsumeActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.kaquan.api.admin.v1.doc.DiscountCardConsumeBizFailEnvelopeDoc;
import cn.shopex.ecshopx.kaquan.api.admin.v1.doc.DiscountCardConsumeBodyDoc;
import cn.shopex.ecshopx.kaquan.api.admin.v1.doc.DiscountCardConsumeCodeFailDoc;
import cn.shopex.ecshopx.kaquan.api.admin.v1.doc.DiscountCardConsumeSoftFailDoc;
import cn.shopex.ecshopx.kaquan.api.admin.v1.doc.DiscountCardConsumeSuccessEnvelopeDoc;
import cn.shopex.ecshopx.kaquan.api.admin.v1.doc.DiscountCardCreateActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.kaquan.api.admin.v1.doc.DiscountCardCreateBizFailEnvelopeDoc;
import cn.shopex.ecshopx.kaquan.api.admin.v1.doc.DiscountCardCreateBodyDoc;
import cn.shopex.ecshopx.kaquan.api.admin.v1.doc.DiscountCardCreateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.kaquan.api.admin.v1.doc.DiscountCardDeleteActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.kaquan.api.admin.v1.doc.DiscountCardDeleteBizFailEnvelopeDoc;
import cn.shopex.ecshopx.kaquan.api.admin.v1.doc.DiscountCardDeleteBodyDoc;
import cn.shopex.ecshopx.kaquan.api.admin.v1.doc.DiscountCardDeleteSuccessEnvelopeDoc;
import cn.shopex.ecshopx.kaquan.api.admin.v1.doc.DiscountCardDeleteValidationFailDoc;
import cn.shopex.ecshopx.kaquan.api.admin.v1.doc.DiscountCardEasyListActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.kaquan.api.admin.v1.doc.DiscountCardEasyListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.kaquan.api.admin.v1.doc.DiscountCardEffectiveListActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.kaquan.api.admin.v1.doc.DiscountCardEffectiveListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.kaquan.api.admin.v1.doc.DiscountCardGetDetailActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.kaquan.api.admin.v1.doc.DiscountCardGetDetailBizFailEnvelopeDoc;
import cn.shopex.ecshopx.kaquan.api.admin.v1.doc.DiscountCardGetDetailEmptyStatusEnvelopeDoc;
import cn.shopex.ecshopx.kaquan.api.admin.v1.doc.DiscountCardGetDetailSuccessEnvelopeDoc;
import cn.shopex.ecshopx.kaquan.api.admin.v1.doc.DiscountCardGetDetailValidationFailDoc;
import cn.shopex.ecshopx.kaquan.api.admin.v1.doc.DiscountCardGrantSettingGetActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.kaquan.api.admin.v1.doc.DiscountCardGrantSettingGetSuccessEnvelopeDoc;
import cn.shopex.ecshopx.kaquan.api.admin.v1.doc.DiscountCardGrantSettingSetActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.kaquan.api.admin.v1.doc.DiscountCardGrantSettingSetBodyDoc;
import cn.shopex.ecshopx.kaquan.api.admin.v1.doc.DiscountCardGrantSettingSetSuccessEnvelopeDoc;
import cn.shopex.ecshopx.kaquan.api.admin.v1.doc.DiscountCardListActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.kaquan.api.admin.v1.doc.DiscountCardListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.kaquan.api.admin.v1.doc.DiscountCardStoreUpdateActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.kaquan.api.admin.v1.doc.DiscountCardStoreUpdateBizFailEnvelopeDoc;
import cn.shopex.ecshopx.kaquan.api.admin.v1.doc.DiscountCardStoreUpdateBodyDoc;
import cn.shopex.ecshopx.kaquan.api.admin.v1.doc.DiscountCardStoreUpdateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.kaquan.api.admin.v1.doc.DiscountCardStoreUpdateValidationFailDoc;
import cn.shopex.ecshopx.kaquan.api.admin.v1.doc.DiscountCardUpdateActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.kaquan.api.admin.v1.doc.DiscountCardUpdateBizFailEnvelopeDoc;
import cn.shopex.ecshopx.kaquan.api.admin.v1.doc.DiscountCardUpdateBodyDoc;
import cn.shopex.ecshopx.kaquan.api.admin.v1.doc.DiscountCardUpdateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.kaquan.api.admin.v1.doc.DiscountCardUpdateValidationFailDoc;
import cn.shopex.ecshopx.kaquan.api.admin.v1.doc.DiscountCardUploadWechatActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.kaquan.api.admin.v1.doc.DiscountCardUploadWechatBodyDoc;
import cn.shopex.ecshopx.kaquan.api.admin.v1.doc.DiscountCardUploadWechatSuccessEnvelopeDoc;
import cn.shopex.ecshopx.kaquan.api.admin.v1.doc.DiscountCardUploadWechatValidationFailDoc;
import cn.shopex.ecshopx.kaquan.service.discount.ConsumeExCardCodeParser;
import cn.shopex.ecshopx.kaquan.service.discount.DiscountCardConsumeExCardFacadeService;
import cn.shopex.ecshopx.kaquan.service.discount.DiscountCardConsumeExCardRequestMergeService;
import cn.shopex.ecshopx.kaquan.service.discount.CouponCardGrantSettingWriteService;
import cn.shopex.ecshopx.kaquan.service.discount.DiscountCardCreateFacadeService;
import cn.shopex.ecshopx.kaquan.service.discount.DiscountCardCreateRequestMergeService;
import cn.shopex.ecshopx.kaquan.service.discount.DiscountCardDeleteFacadeService;
import cn.shopex.ecshopx.kaquan.service.discount.DiscountCardAdminListService;
import cn.shopex.ecshopx.kaquan.service.discount.DiscountCardEasyListService;
import cn.shopex.ecshopx.kaquan.service.discount.DiscountCardEffectiveListService;
import cn.shopex.ecshopx.kaquan.service.discount.DiscountCardDetailListService;
import cn.shopex.ecshopx.kaquan.service.discount.DiscountCardParamNormalize;
import cn.shopex.ecshopx.kaquan.service.discount.DiscountCardUploadWechatFacadeService;
import cn.shopex.ecshopx.kaquan.service.discount.DiscountCardStoreUpdateService;
import cn.shopex.ecshopx.kaquan.service.discount.DiscountCardUpdateFacadeService;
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
import java.util.Arrays;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_422,
		unauthorized = true,
		notFound = false)
@AdminAuth
@ShopLog
@Tag(name = "管理端-卡券", description = "优惠券/卡券创建、修改、删除、列表与发放配置（kaquan discount card）")
@RestController("kaquanDiscountCardAdminV1")
@RequestMapping("/api/v1")
public class DiscountCardController {

	private final DiscountCardCreateRequestMergeService discountCardCreateRequestMergeService;
	private final DiscountCardCreateFacadeService discountCardCreateFacadeService;
	private final DiscountCardUpdateFacadeService discountCardUpdateFacadeService;
	private final DiscountCardConsumeExCardRequestMergeService discountCardConsumeExCardRequestMergeService;
	private final ConsumeExCardCodeParser consumeExCardCodeParser;
	private final DiscountCardConsumeExCardFacadeService discountCardConsumeExCardFacadeService;
	private final CouponCardGrantSettingWriteService couponCardGrantSettingWriteService;
	private final DiscountCardStoreUpdateService discountCardStoreUpdateService;
	private final DiscountCardUploadWechatFacadeService discountCardUploadWechatFacadeService;
	private final DiscountCardKaquanDetailLoadService discountCardKaquanDetailLoadService;
	private final DiscountCardDetailListService discountCardDetailListService;
	private final DiscountCardAdminListService discountCardAdminListService;
	private final DiscountCardEasyListService discountCardEasyListService;
	private final DiscountCardEffectiveListService discountCardEffectiveListService;
	private final DiscountCardDeleteFacadeService discountCardDeleteFacadeService;

	public DiscountCardController(DiscountCardCreateRequestMergeService discountCardCreateRequestMergeService,
			DiscountCardCreateFacadeService discountCardCreateFacadeService,
			DiscountCardUpdateFacadeService discountCardUpdateFacadeService,
			DiscountCardConsumeExCardRequestMergeService discountCardConsumeExCardRequestMergeService,
			ConsumeExCardCodeParser consumeExCardCodeParser,
			DiscountCardConsumeExCardFacadeService discountCardConsumeExCardFacadeService,
			CouponCardGrantSettingWriteService couponCardGrantSettingWriteService,
			DiscountCardStoreUpdateService discountCardStoreUpdateService,
			DiscountCardUploadWechatFacadeService discountCardUploadWechatFacadeService,
			DiscountCardKaquanDetailLoadService discountCardKaquanDetailLoadService,
			DiscountCardDetailListService discountCardDetailListService,
			DiscountCardAdminListService discountCardAdminListService,
			DiscountCardEasyListService discountCardEasyListService,
			DiscountCardEffectiveListService discountCardEffectiveListService,
			DiscountCardDeleteFacadeService discountCardDeleteFacadeService) {
		this.discountCardCreateRequestMergeService = discountCardCreateRequestMergeService;
		this.discountCardCreateFacadeService = discountCardCreateFacadeService;
		this.discountCardUpdateFacadeService = discountCardUpdateFacadeService;
		this.discountCardConsumeExCardRequestMergeService = discountCardConsumeExCardRequestMergeService;
		this.consumeExCardCodeParser = consumeExCardCodeParser;
		this.discountCardConsumeExCardFacadeService = discountCardConsumeExCardFacadeService;
		this.couponCardGrantSettingWriteService = couponCardGrantSettingWriteService;
		this.discountCardStoreUpdateService = discountCardStoreUpdateService;
		this.discountCardUploadWechatFacadeService = discountCardUploadWechatFacadeService;
		this.discountCardKaquanDetailLoadService = discountCardKaquanDetailLoadService;
		this.discountCardDetailListService = discountCardDetailListService;
		this.discountCardAdminListService = discountCardAdminListService;
		this.discountCardEasyListService = discountCardEasyListService;
		this.discountCardEffectiveListService = discountCardEffectiveListService;
		this.discountCardDeleteFacadeService = discountCardDeleteFacadeService;
	}

	@Operation(
			summary = "添加优惠券",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法/过期/黑名单 → 真实 401 Dingo 信封 {data:{message,status_code:401}}；"
							+ "checkUserAuth 失败 → 真实 403 plain）；方法内 JWT 属性缺失/空 map，或 company_id 非 Number/≤0 → UnauthorizedException「未登录」，"
							+ "类级 @DingoResponse(unauthorized=true) → 真实 401 包装信封 {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}（原文案不透出）。"
							+ "请求体 @FlexibleBody Map（操作级 requestBody 声明，参数 hidden）：query/form 全量 + JSON body 非 null 键覆盖 + Activated 选店 distributor_id 最后写回。"
							+ "**必填**：card_type/title/color/description/quantity(1..2147483647)/begin_time/date_type；least_cost/reduce_cost/discount 可选但须数值。"
							+ "**双分支**：card_type=new_gift → 新兑换券分支（date_type 必须 DATE_TYPE_LONG/DATE_TYPE_SHORT；LONG 另需 send_begin_time/begin_time/days 数值，"
							+ "SHORT 另需 send_begin_time/send_end_time/begin_time/end_time 数值；lock_time/receive 必填；**全量键生效、无白名单**；kq_status 强制 10 初始化）；"
							+ "否则标准分支（doParams 金额/时间/数量/查重校验；source_type/source_id 恒取 JWT operator_type(缺省 admin)/distributor_id；store_self 区分大小写 \"true\"）。"
							+ "company_id 恒取 JWT（请求同名键被覆盖）；authorizer_appid 取 JWT 但创建路径未使用（无微信同步）；card_id 仅影响标准分支校验（结束时间过期豁免、card_code 查重排除），不写库。"
							+ "**创建路径无 BadRequest**：全部校验/业务失败为 ResourceException（请填写卡券类型/标题/颜色/使用说明、填写的卡券数量范围超出范围、请填写卡券开始时间/日期类型、"
							+ "起用金额/减免金额/折扣只能填写数字、添加卡券出错,有效期数据填写有误,请仔细检查、添加卡券出错, 活动类型错误、添加卡券出错.、锁定时间不能大于券使用时间、"
							+ "金额交叉校验、适用门店/店铺必填、有效期校验、发放数量至少为1份、优惠券规则ID重复、请选择主分类/标签/品牌、数据创建失败，请稍后重试 等），"
							+ "经 GlobalExceptionHandler 类级 Dingo(resource=DINGO) 包装为 HTTP 200 {data:{message,status_code:422}}（**无 errors 键**，与修改端点不同）；"
							+ "@Activated(card.create) 失败保留嵌入 500 + 业务码 400002/42014/400500（后者需 common.check-superadmin-permission=true）；无真实 400/422。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data:{status:创建后重查的卡券完整行（72 固定键 snake_case Map）}}**。"
							+ "副作用（事务）：插入 kaquan_discount_cards 行（created/updated 写入）；rel_items 写入；new_gift 另写 rel_member_tags；"
							+ "title/description 同步多语言表切片（缺省写空串）；afterCommit 派发 EVENT_COUPON_ADD（标准，event:283）或 EVENT_COUPON_ADD_NEW_GIFT（new_gift，event:284）异步事件；"
							+ "类级 @ShopLog 于非 GET 完成后写操作员日志。",
			operationId = "card.create",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description =
									"添加优惠券入参（@FlexibleBody；query/form 与 JSON body 合并，body 覆盖；new_gift 分支全量键生效）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = DiscountCardCreateBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "standard-cash",
														summary = "标准分支：新建代金券（固定有效期区间）",
														value =
																"{\"card_type\":\"cash\",\"title\":\"满减券\",\"color\":\"Color010\","
																		+ "\"description\":\"满100减10，全场通用\",\"quantity\":100,"
																		+ "\"date_type\":\"DATE_TYPE_FIX_TIME_RANGE\",\"begin_time\":1780848000,"
																		+ "\"end_time\":1783526400,\"least_cost\":100,\"reduce_cost\":10,"
																		+ "\"useCondition\":2,\"use_all_items\":\"true\",\"receive\":true,"
																		+ "\"coupon_type\":\"mall\"}"),
												@ExampleObject(
														name = "new-gift-long",
														summary = "new_gift 分支：领取后 30 天有效的新兑换券（INIT）",
														value =
																"{\"card_type\":\"new_gift\",\"title\":\"新人兑换券\",\"color\":\"Color010\","
																		+ "\"description\":\"兑换说明\",\"quantity\":100,\"date_type\":\"DATE_TYPE_LONG\","
																		+ "\"send_begin_time\":1780848000,\"begin_time\":0,\"days\":30,"
																		+ "\"lock_time\":72,\"receive\":true,\"distributor_ids\":\"[]\","
																		+ "\"items\":\"[{\\\"id\\\":\\\"6938\\\",\\\"limit\\\":5785}]\"}")
											})))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 三形态：成功 → 标准 ApiResult data={status:创建后卡券行 Map}；"
								+ "校验/业务失败（全局 Dingo，无 errors 键）→ {data:{message,status_code:422}}；"
								+ "@Activated 失败 → {data:{message,status_code:500,code}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													DiscountCardCreateSuccessEnvelopeDoc.class,
													DiscountCardCreateBizFailEnvelopeDoc.class,
													DiscountCardCreateActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "创建成功（data.status 为创建后重查的完整行，72 固定键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":{"
															+ "\"card_id\":434,\"company_id\":38,\"card_type\":\"cash\",\"brand_name\":null,"
															+ "\"logo_url\":null,\"title\":\"满减券\",\"color\":\"Color010\",\"notice\":null,"
															+ "\"description\":\"满100减10，全场通用\",\"date_type\":\"DATE_TYPE_FIX_TIME_RANGE\","
															+ "\"begin_date\":1780848000,\"end_date\":1783526400,\"begin_time\":1780848000,"
															+ "\"end_time\":1783526400,\"fixed_term\":0,\"service_phone\":\"4000000000\","
															+ "\"center_title\":null,\"center_sub_title\":null,\"center_url\":null,"
															+ "\"custom_url_name\":\"更多优惠\",\"custom_url\":\"https://example.com/promo\","
															+ "\"custom_url_sub_title\":\"点击查看\",\"promotion_url_name\":null,\"promotion_url\":null,"
															+ "\"promotion_url_sub_title\":null,\"get_limit\":1,\"use_limit\":1,"
															+ "\"can_share\":\"false\",\"can_give_friend\":\"false\",\"abstract\":\"全场满减\","
															+ "\"icon_url_list\":\"[\\\"https://cdn.example.com/a.png\\\"]\",\"text_image_list\":null,"
															+ "\"time_limit\":\"[{\\\"type\\\":\\\"MONDAY\\\"}]\",\"gift\":null,"
															+ "\"default_detail\":\"满100减10\",\"discount\":0,\"least_cost\":10000,"
															+ "\"reduce_cost\":1000,\"deal_detail\":null,\"accept_category\":null,"
															+ "\"reject_category\":null,\"object_use_for\":null,"
															+ "\"can_use_with_other_discount\":\"false\",\"use_platform\":\"mall\",\"quantity\":100,"
															+ "\"use_all_shops\":\"false\",\"rel_shops_ids\":\",\",\"use_scenes\":\"ONLINE\","
															+ "\"self_consume_code\":0,\"receive\":\"1\",\"distributor_id\":\",1,2,\","
															+ "\"created\":1780848000,\"updated\":1780848000,\"most_cost\":99999900,"
															+ "\"use_bound\":0,\"tag_ids\":[],\"brand_ids\":[],\"apply_scope\":\"\","
															+ "\"card_code\":\"TPL001\",\"card_rule_code\":\"RULE001\",\"kq_status\":0,"
															+ "\"send_begin_time\":null,\"send_end_time\":null,\"lock_time\":0,\"source_type\":\"admin\","
															+ "\"source_id\":0,\"dm_card_id\":null,\"dm_use_channel\":null,\"grade_ids\":[],"
															+ "\"vip_grade_ids\":[],\"coupon_type\":\"mall\",\"guide_issue_quantity\":0}}}"),
									@ExampleObject(
											name = "biz-title-required",
											summary = "title 缺失（包装 422，无 errors）",
											value = "{\"data\":{\"message\":\"请填写卡券标题\",\"status_code\":422}}"),
									@ExampleObject(
											name = "biz-quantity-range",
											summary = "quantity 缺失/越界（包装 422）",
											value = "{\"data\":{\"message\":\"填写的卡券数量范围超出范围\",\"status_code\":422}}"),
									@ExampleObject(
											name = "biz-validity",
											summary = "new_gift 有效期字段缺失/非数值（包装 422）",
											value = "{\"data\":{\"message\":\"添加卡券出错,有效期数据填写有误,请仔细检查\",\"status_code\":422}}"),
									@ExampleObject(
											name = "biz-new-gift-date-type",
											summary = "new_gift date_type 非 LONG/SHORT（包装 422）",
											value = "{\"data\":{\"message\":\"添加卡券出错, 活动类型错误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "biz-create-failed",
											summary = "插入失败/重查无行（包装 422）",
											value = "{\"data\":{\"message\":\"数据创建失败，请稍后重试\",\"status_code\":422}}"),
									@ExampleObject(
											name = "activated-not-active",
											summary = "@Activated 未激活（包装 500+400002）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":500,\"code\":400002}}"),
									@ExampleObject(
											name = "activated-no-permission",
											summary = "@Activated 菜单权限（包装 500+400500，需开启 check-superadmin-permission）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【card.create】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器/拦截器缺失/非法 Authorization 或过期/黑名单 → Dingo 信封 {data:{message,status_code:401}}；"
								+ "方法内 JWT 属性缺失/空或 company_id 非 Number/≤0 → UnauthorizedException，unauthorized=true → 包装信封"
								+ " {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysAuthFailDingoEnvelopeDoc.class,
													CompanysAuthFailWrappedEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "bad-credentials",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "expired",
											value = "{\"data\":{\"message\":\"登录验证错误\",\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（过滤器/拦截器 writeForbidden，标准 ApiResult 无 data）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"用户信息错误，checkUserAuth\"}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案（事务回滚）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "card.create")
	@PostMapping(value = "/discountcard", name = "添加优惠券")
	public ResponseEntity<ApiResult<Map<String, Object>>> createDiscountCard(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> jwtMap) || jwtMap.isEmpty()) {
			throw new UnauthorizedException("未登录");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> operatorJwt = (Map<String, Object>) raw;
		Object companyIdRaw = operatorJwt.get("company_id");
		if (!(companyIdRaw instanceof Number) || ((Number) companyIdRaw).longValue() <= 0L) {
			throw new UnauthorizedException("未登录");
		}
		Map<String, Object> allParams = discountCardCreateRequestMergeService.merge(request, body);
		Map<String, Object> row = discountCardCreateFacadeService.create(allParams, operatorJwt);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", row)));
	}

	@Operation(
			summary = "删除卡券",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法/过期/黑名单 → 真实 401 Dingo 信封 {data:{message,status_code:401}}；"
							+ "checkUserAuth 失败 → 真实 403 plain）；方法内 JWT 属性缺失/空 map，或 company_id 非 Number/≤0 → UnauthorizedException「未登录」，"
							+ "类级 @DingoResponse(unauthorized=true) → 真实 401 包装信封 {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}（原文案不透出）。"
							+ "请求体 @FlexibleBody Map（操作级 requestBody 声明，参数 hidden）：query/form 全量 + JSON body 非 null 键覆盖 + Activated 选店 distributor_id 最后写回。"
							+ "**仅读取 card_id**（整数串，正则 ^-?\\d+$，负数可通过校验；null/空白 → 包装 422「删除卡券出错.」+ errors.card_id=[\"validation.required\"]；"
							+ "非整数/超 Long 范围 → errors.card_id=[\"validation.integer\"]）；authorizer_appid 取 JWT（微信映射清理用）。其余键不读取。"
							+ "**幂等**：行不存在亦成功；已有会员领取（user_discount 计数>0）→ Resource「删除优惠券失败,已有会员领取」→ 包装 422。"
							+ "**BadRequest 经专属 DiscountCardControllerExceptionAdvice（HIGHEST_PRECEDENCE，仅处理 BadRequest）包装为 HTTP 200 {data:{message,errors,status_code:422}}**；"
							+ "Resource（含 @Activated(card.delete) 失败）经 GlobalExceptionHandler 类级 Dingo(resource=DINGO) 包装为 HTTP 200"
							+ "（业务失败 422；激活失败保留嵌入 500 + 业务码 400002/42014/400500，后者需 common.check-superadmin-permission=true）；无真实 400/422。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data:{status:true}}**。"
							+ "副作用（事务）：discount_cards 按 company_id+card_id 删除，命中连带 rel_items 删除；afterCommit：命中且 authorizer_appid 非空 → 清理微信卡券映射；"
							+ "派发 EVENT_COUPON_DELETE 异步事件；类级 @ShopLog 于非 GET 完成后写操作员日志。",
			operationId = "card.delete",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "删除卡券入参（@FlexibleBody；仅 card_id 被读取；query/form 与 JSON body 合并，body 覆盖）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = DiscountCardDeleteBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "delete",
														summary = "按卡券 ID 删除",
														value = "{\"card_id\":1}"),
												@ExampleObject(
														name = "delete-string",
														summary = "ID 数字串形态",
														value = "{\"card_id\":\"1\"}")
											})))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 四形态：成功 → 标准 ApiResult data={status:true}（幂等）；"
								+ "参数校验失败（专属 Advice）→ {data:{message:\"删除卡券出错.\",status_code:422,errors}}；"
								+ "业务失败（全局 Dingo）→ {data:{message,status_code:422}}；"
								+ "@Activated 失败 → {data:{message,status_code:500,code}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													DiscountCardDeleteSuccessEnvelopeDoc.class,
													DiscountCardDeleteValidationFailDoc.class,
													DiscountCardDeleteBizFailEnvelopeDoc.class,
													DiscountCardDeleteActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "删除成功（行不存在亦此形态）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "validation-required",
											summary = "card_id 缺失（包装 422 + errors）",
											value =
													"{\"data\":{\"message\":\"删除卡券出错.\",\"status_code\":422,"
															+ "\"errors\":{\"card_id\":[\"validation.required\"]}}}"),
									@ExampleObject(
											name = "validation-integer",
											summary = "card_id 非整数（包装 422 + errors）",
											value =
													"{\"data\":{\"message\":\"删除卡券出错.\",\"status_code\":422,"
															+ "\"errors\":{\"card_id\":[\"validation.integer\"]}}}"),
									@ExampleObject(
											name = "biz-received",
											summary = "已有会员领取（包装 422）",
											value = "{\"data\":{\"message\":\"删除优惠券失败,已有会员领取\",\"status_code\":422}}"),
									@ExampleObject(
											name = "activated-not-active",
											summary = "@Activated 未激活（包装 500+400002）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":500,\"code\":400002}}"),
									@ExampleObject(
											name = "activated-no-permission",
											summary = "@Activated 菜单权限（包装 500+400500，需开启 check-superadmin-permission）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【card.delete】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器/拦截器缺失/非法 Authorization 或过期/黑名单 → Dingo 信封 {data:{message,status_code:401}}；"
								+ "方法内 JWT 属性缺失/空或 company_id 非 Number/≤0 → UnauthorizedException，unauthorized=true → 包装信封"
								+ " {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysAuthFailDingoEnvelopeDoc.class,
													CompanysAuthFailWrappedEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "bad-credentials",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "expired",
											value = "{\"data\":{\"message\":\"登录验证错误\",\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（过滤器/拦截器 writeForbidden，标准 ApiResult 无 data）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"用户信息错误，checkUserAuth\"}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案（事务回滚）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "card.delete")
	@DeleteMapping(value = "/discountcard", name = "删除卡券")
	public ResponseEntity<ApiResult<Map<String, Object>>> deleteDiscountCard(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> jwtMap) || jwtMap.isEmpty()) {
			throw new UnauthorizedException("未登录");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> operatorJwt = (Map<String, Object>) raw;
		Object companyIdRaw = operatorJwt.get("company_id");
		if (!(companyIdRaw instanceof Number) || ((Number) companyIdRaw).longValue() <= 0L) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = ((Number) companyIdRaw).longValue();
		Map<String, Object> merged = discountCardCreateRequestMergeService.merge(request, body);
		String authorizerAppid = DiscountCardParamNormalize.stringVal(operatorJwt.get("authorizer_appid"));
		discountCardDeleteFacadeService.deleteDiscountCard(merged, companyId, authorizerAppid);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", true)));
	}

	@Operation(
			summary = "修改卡券内容",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法/过期/黑名单 → 真实 401 Dingo 信封 {data:{message,status_code:401}}；"
							+ "checkUserAuth 失败 → 真实 403 plain）；方法内 JWT 属性缺失/空 map，或 company_id 非 Number/≤0 → UnauthorizedException「未登录」，"
							+ "类级 @DingoResponse(unauthorized=true) → 真实 401 包装信封 {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}（原文案不透出）。"
							+ "请求体 @FlexibleBody Map（操作级 requestBody 声明，参数 hidden）：query/form 全量 + JSON body 非 null 键覆盖 + Activated 选店 distributor_id 最后写回。"
							+ "**双分支**：card_type=new_gift → 新兑换券分支，仅白名单键生效（quantity/description/receive/grade_ids/vip_grade_ids/lock_time/kq_status/"
							+ "items/distributor_ids/user_tag_ids + card_id），其余键丢弃；否则标准分支（color/description/card_id 必填，quantity 解析后非 0）。"
							+ "company_id 恒取 JWT（请求同名键被覆盖）；authorizer_appid 取 JWT 但更新路径未使用（无微信同步）。"
							+ "**BadRequest 经专属 DiscountCardControllerExceptionAdvice（HIGHEST_PRECEDENCE，仅处理 BadRequest）包装为 HTTP 200 {data:{message,errors,status_code:422}}**"
							+ "（「修改卡券出错. 没有指定 card_id」/「修改卡券出错.」+ errors.color/description/card_id=[\"validation.required\"]）；"
							+ "Resource（该优惠券已失效/卡券类型错误/暂停的卡券不允许重新启用/减少数量不可少于目前剩余优惠券 N/指定会员只可扩大领用范围，不可缩小/"
							+ "锁定时间不能大于券使用时间/有效期区间校验/金额交叉校验/适用门店店铺必填/发放数量至少为1份/优惠券规则ID重复/请选择主分类・标签・品牌/"
							+ "数据更新失败，请稍后重试/未查询到更新数据 等，含 @Activated(card.update) 失败）经 GlobalExceptionHandler 类级 Dingo(resource=DINGO) 包装为 HTTP 200"
							+ "（业务失败 422；激活失败保留嵌入 500 + 业务码 400002/42014/400500，后者需 common.check-superadmin-permission=true）；无真实 400/422。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data:{status:更新后重查的卡券完整行（72 固定键 snake_case Map）}}**。"
							+ "副作用（事务）：更新 kaquan_discount_cards 行（仅请求出现的键写回，updated 刷新）；rel_items 先删后建；new_gift 另重建 rel_member_tags；"
							+ "title/description 同步多语言表切片；afterCommit 派发 EVENT_COUPON_EDIT（标准，event:285）或 EVENT_COUPON_EDIT_NEW_GIFT（new_gift，event:286）异步事件；"
							+ "类级 @ShopLog 于非 GET 完成后写操作员日志。",
			operationId = "card.update",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description =
									"修改卡券入参（@FlexibleBody；query/form 与 JSON body 合并，body 覆盖；card_type=new_gift 时仅白名单键生效）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = DiscountCardUpdateBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "standard-cash",
														summary = "标准分支：代金券改有效期/金额/数量",
														value =
																"{\"card_id\":1,\"card_type\":\"cash\",\"color\":\"Color010\","
																		+ "\"description\":\"满100减10，全场通用\",\"title\":\"满减券\","
																		+ "\"date_type\":\"DATE_TYPE_FIX_TIME_RANGE\",\"begin_time\":1780848000,"
																		+ "\"end_time\":1783526400,\"quantity\":100,\"least_cost\":100,"
																		+ "\"reduce_cost\":10,\"useCondition\":2,\"use_all_items\":\"true\","
																		+ "\"receive\":true,\"coupon_type\":\"mall\"}"),
												@ExampleObject(
														name = "new-gift-init-promote",
														summary = "new_gift 分支：INIT 补商品与店铺范围升正常（测试真实参数）",
														value =
																"{\"card_id\":433,\"card_type\":\"new_gift\",\"kq_status\":10,"
																		+ "\"distributor_ids\":\"[]\",\"items\":\"[{\\\"id\\\":\\\"6938\\\",\\\"limit\\\":5785}]\","
																		+ "\"quantity\":100,\"receive\":true,\"lock_time\":72}")
											})))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 四形态：成功 → 标准 ApiResult data={status:更新后卡券行 Map}；"
								+ "参数校验失败（专属 Advice）→ {data:{message:\"修改卡券出错. 没有指定 card_id\"/\"修改卡券出错.\",status_code:422,errors}}；"
								+ "业务失败（全局 Dingo）→ {data:{message,status_code:422}}；"
								+ "@Activated 失败 → {data:{message,status_code:500,code}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													DiscountCardUpdateSuccessEnvelopeDoc.class,
													DiscountCardUpdateValidationFailDoc.class,
													DiscountCardUpdateBizFailEnvelopeDoc.class,
													DiscountCardUpdateActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "更新成功（data.status 为更新后重查的完整行，72 固定键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":{"
															+ "\"card_id\":1,\"company_id\":38,\"card_type\":\"cash\",\"brand_name\":\"\","
															+ "\"logo_url\":\"\",\"title\":\"满减券\",\"color\":\"Color010\",\"notice\":\"\","
															+ "\"description\":\"满100减10，全场通用\",\"date_type\":\"DATE_TYPE_FIX_TIME_RANGE\","
															+ "\"begin_date\":1780848000,\"end_date\":1783526400,\"begin_time\":1780848000,"
															+ "\"end_time\":1783526400,\"fixed_term\":0,\"service_phone\":\"4000000000\","
															+ "\"center_title\":null,\"center_sub_title\":null,\"center_url\":null,"
															+ "\"custom_url_name\":\"更多优惠\",\"custom_url\":\"https://example.com/promo\","
															+ "\"custom_url_sub_title\":\"点击查看\",\"promotion_url_name\":null,\"promotion_url\":null,"
															+ "\"promotion_url_sub_title\":null,\"get_limit\":1,\"use_limit\":1,"
															+ "\"can_share\":\"false\",\"can_give_friend\":\"false\",\"abstract\":\"全场满减\","
															+ "\"icon_url_list\":\"[\\\"https://cdn.example.com/a.png\\\"]\",\"text_image_list\":null,"
															+ "\"time_limit\":\"[{\\\"type\\\":\\\"MONDAY\\\"}]\",\"gift\":null,"
															+ "\"default_detail\":\"满100减10\",\"discount\":0,\"least_cost\":10000,"
															+ "\"reduce_cost\":1000,\"deal_detail\":null,\"accept_category\":null,"
															+ "\"reject_category\":null,\"object_use_for\":null,"
															+ "\"can_use_with_other_discount\":\"false\",\"use_platform\":\"mall\",\"quantity\":100,"
															+ "\"use_all_shops\":\"false\",\"rel_shops_ids\":\",\",\"use_scenes\":\"ONLINE\","
															+ "\"self_consume_code\":0,\"receive\":\"1\",\"distributor_id\":\",1,2,\","
															+ "\"created\":1780848000,\"updated\":1780934400,\"most_cost\":99999900,"
															+ "\"use_bound\":0,\"tag_ids\":[],\"brand_ids\":[],\"apply_scope\":\"\","
															+ "\"card_code\":\"TPL001\",\"card_rule_code\":\"RULE001\",\"kq_status\":0,"
															+ "\"send_begin_time\":null,\"send_end_time\":null,\"lock_time\":0,\"source_type\":null,"
															+ "\"source_id\":0,\"dm_card_id\":null,\"dm_use_channel\":null,\"grade_ids\":[],"
															+ "\"vip_grade_ids\":[],\"coupon_type\":\"mall\",\"guide_issue_quantity\":0}}}"),
									@ExampleObject(
											name = "validation-no-id",
											summary = "card_id 缺失（包装 422 + errors）",
											value =
													"{\"data\":{\"message\":\"修改卡券出错. 没有指定 card_id\",\"status_code\":422,"
															+ "\"errors\":{\"card_id\":[\"validation.required\"]}}}"),
									@ExampleObject(
											name = "validation-fields",
											summary = "标准分支 color/description 缺失（包装 422 + errors）",
											value =
													"{\"data\":{\"message\":\"修改卡券出错.\",\"status_code\":422,"
															+ "\"errors\":{\"color\":[\"validation.required\"],\"description\":[\"validation.required\"]}}}"),
									@ExampleObject(
											name = "biz-coupon-invalid",
											summary = "卡券不存在/ID 非法（包装 422）",
											value = "{\"data\":{\"message\":\"该优惠券已失效\",\"status_code\":422}}"),
									@ExampleObject(
											name = "biz-quantity-min",
											summary = "标准分支 quantity 缺失/为 0（包装 422）",
											value = "{\"data\":{\"message\":\"发放数量至少为1份\",\"status_code\":422}}"),
									@ExampleObject(
											name = "biz-paused-reactivate",
											summary = "new_gift 已关闭卡券试图重新启用（包装 422）",
											value = "{\"data\":{\"message\":\"暂停的卡券不允许重新启用\",\"status_code\":422}}"),
									@ExampleObject(
											name = "biz-member-scope",
											summary = "new_gift 指定会员缩小范围（包装 422）",
											value = "{\"data\":{\"message\":\"指定会员只可扩大领用范围，不可缩小\",\"status_code\":422}}"),
									@ExampleObject(
											name = "activated-not-active",
											summary = "@Activated 未激活（包装 500+400002）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":500,\"code\":400002}}"),
									@ExampleObject(
											name = "activated-no-permission",
											summary = "@Activated 菜单权限（包装 500+400500，需开启 check-superadmin-permission）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【card.update】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器/拦截器缺失/非法 Authorization 或过期/黑名单 → Dingo 信封 {data:{message,status_code:401}}；"
								+ "方法内 JWT 属性缺失/空或 company_id 非 Number/≤0 → UnauthorizedException，unauthorized=true → 包装信封"
								+ " {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysAuthFailDingoEnvelopeDoc.class,
													CompanysAuthFailWrappedEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "bad-credentials",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "expired",
											value = "{\"data\":{\"message\":\"登录验证错误\",\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（过滤器/拦截器 writeForbidden，标准 ApiResult 无 data）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"用户信息错误，checkUserAuth\"}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案（事务回滚）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "card.update")
	@PatchMapping(value = "/discountcard", name = "修改卡券内容")
	public ResponseEntity<ApiResult<Map<String, Object>>> updateDiscountCard(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> jwtMap) || jwtMap.isEmpty()) {
			throw new UnauthorizedException("未登录");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> operatorJwt = (Map<String, Object>) raw;
		Object companyIdRaw = operatorJwt.get("company_id");
		if (!(companyIdRaw instanceof Number) || ((Number) companyIdRaw).longValue() <= 0L) {
			throw new UnauthorizedException("未登录");
		}
		Map<String, Object> allParams = discountCardCreateRequestMergeService.merge(request, body);
		Map<String, Object> row = discountCardUpdateFacadeService.update(allParams, operatorJwt);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", row)));
	}

	@Operation(
			summary = "获取卡券明细",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法/过期/黑名单 → 真实 401 Dingo 信封 {data:{message,status_code:401}}；"
							+ "checkUserAuth 失败 → 真实 403 plain）；方法内 JWT 属性缺失/空 map，或 company_id 非 Number/≤0 → UnauthorizedException「未登录」，"
							+ "类级 @DingoResponse(unauthorized=true) → 真实 401 包装信封 {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}（原文案不透出）。"
							+ "**入参仅 query/form**（merge(request,null)，不读 JSON body）：card_id 必填整数串（正则 ^-?\\d+$，负数可通过；"
							+ "缺失 → 包装 422 errors.card_id=[\"validation.required\"]，非整数/超 Long 范围 → [\"validation.integer\"]）；"
							+ "distributor_id 可选店铺筛选（与库中 \",id,\" 存储精确匹配；Activated 选店注入最后写回优先）。"
							+ "查无卡券（含店铺筛选不匹配）→ Resource「该优惠券已失效」经 GlobalExceptionHandler 类级 Dingo(resource=DINGO) 包装 HTTP 200"
							+ " {data:{message,status_code:422}}；BadRequest 经专属 DiscountCardControllerExceptionAdvice 包装 HTTP 200"
							+ " {data:{message:\"获取卡券的详细信息出错.\",errors,status_code:422}}；"
							+ "@Activated(card.get) 失败 → 包装 500 + 业务码 400002/42014/400500（后者需 common.check-superadmin-permission=true）；无真实 400/422。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data:详情聚合 Map}**：基础行 snake_case（移除 distributor_id）+ 关联聚合"
							+ "（rel_distributor_ids/distributor_info/use_all_distributor/rel_item_ids/itemTreeLists(SKU 树)/use_all_items/user_tag_ids/"
							+ "rel_category_ids/item_category/rel_tag_ids/tag_list/rel_brand_ids/brand_list/is_active）+ 展示层转换"
							+ "（time_limit 非空 → time_limit_type/time_limit_date；begin_time/end_time 整型化、days=fixed_term(null→30)、"
							+ "discount>0 → (100-值)/10 折数、least_cost/reduce_cost/most_cost 有效值 /100 转元；can_share/can_give_friend/receive 布尔化、"
							+ "use_all_shops 仅数值 1 → \"true\"（字面 \"true\" 映射 \"false\"）、use_scenes 多值归一 QUICK；title/description 多语言覆盖）。"
							+ "loadDetailForAdmin 返回 null/空时兜底 data={status:{}}（当前实现查无即抛错，此分支防御性）。"
							+ "副作用：无（只读；GET 不触发类级 @ShopLog 写日志）。",
			operationId = "card.get",
			parameters = {
				@Parameter(
						in = ParameterIn.QUERY,
						name = "card_id",
						description =
								"卡券模板 ID（必填；整数串，正则 ^-?\\d+$，负数可通过；缺失 → 包装 422 errors.card_id=[\"validation.required\"]，"
										+ "非整数/超 Long 范围 → [\"validation.integer\"]；查无 → 包装 422「该优惠券已失效」）",
						required = true,
						example = "1",
						schema = @Schema(type = "string")),
				@Parameter(
						in = ParameterIn.QUERY,
						name = "distributor_id",
						description =
								"可选店铺筛选（与库中 distributor_id \",id,\" 存储精确匹配；不匹配 → 包装 422「该优惠券已失效」；"
										+ "Activated 选店注入的 distributor_id 最后写回优先）",
						example = "1",
						schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 五形态：成功 → 标准 ApiResult data=详情聚合 Map；空结果兜底 → data={status:{}}（防御性）；"
								+ "card_id 校验失败（专属 Advice）→ {data:{message:\"获取卡券的详细信息出错.\",status_code:422,errors}}；"
								+ "查无卡券（全局 Dingo）→ {data:{message:\"该优惠券已失效\",status_code:422}}；"
								+ "@Activated 失败 → {data:{message,status_code:500,code}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													DiscountCardGetDetailSuccessEnvelopeDoc.class,
													DiscountCardGetDetailEmptyStatusEnvelopeDoc.class,
													DiscountCardGetDetailValidationFailDoc.class,
													DiscountCardGetDetailBizFailEnvelopeDoc.class,
													DiscountCardGetDetailActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "查询成功（字段节选，完整字段见 schema；itemTreeLists 行亦为节选）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{"
															+ "\"card_id\":1,\"company_id\":38,\"card_type\":\"cash\",\"title\":\"满减券\","
															+ "\"color\":\"Color010\",\"description\":\"满100减10，全场通用\","
															+ "\"date_type\":\"DATE_TYPE_FIX_TIME_RANGE\",\"begin_date\":1780848000,"
															+ "\"end_date\":1783526400,\"begin_time\":1780848000,\"end_time\":1783526400,"
															+ "\"days\":0,\"fixed_term\":0,\"discount\":0,\"least_cost\":100.0,"
															+ "\"reduce_cost\":10.0,\"most_cost\":999999.0,\"quantity\":100,"
															+ "\"use_platform\":\"mall\",\"use_all_shops\":\"false\",\"rel_shops_ids\":[],"
															+ "\"use_scenes\":\"ONLINE\",\"receive\":true,\"can_share\":false,"
															+ "\"can_give_friend\":false,\"can_use_with_other_discount\":\"false\","
															+ "\"kq_status\":0,\"coupon_type\":\"mall\",\"guide_issue_quantity\":0,"
															+ "\"grade_ids\":[],\"vip_grade_ids\":[],\"tag_ids\":[],\"brand_ids\":[],"
															+ "\"rel_tag_ids\":[],\"rel_brand_ids\":[],\"tag_list\":[],\"brand_list\":[],"
															+ "\"rel_distributor_ids\":[\"1\"],\"distributor_info\":[{"
															+ "\"distributor_id\":1,\"company_id\":38,\"name\":\"旗舰店\",\"mobile\":null,"
															+ "\"address\":null,\"logo\":null,\"province\":null,\"city\":null,\"area\":null,"
															+ "\"shop_id\":0,\"is_valid\":\"true\",\"created\":1780848000,\"updated\":1780848000}],"
															+ "\"use_all_distributor\":false,\"rel_item_ids\":[\"6938\"],"
															+ "\"itemTreeLists\":[{\"item_id\":\"6938\",\"goods_id\":\"500\","
															+ "\"item_name\":\"兑换商品\",\"price\":\"9900\",\"store\":\"10\",\"nospec\":true,"
															+ "\"item_type\":\"normal\",\"use_limit\":0,\"item_category\":\"12\","
															+ "\"item_main_cat_id\":\"12\",\"company_id\":\"38\",\"itemId\":\"6938\","
															+ "\"itemName\":\"兑换商品\",\"consumeType\":\"every\",\"itemBn\":\"\",\"companyId\":\"38\"}],"
															+ "\"use_all_items\":\"false\",\"user_tag_ids\":[],\"is_active\":false,"
															+ "\"time_limit_type\":[\"MONDAY\"],"
															+ "\"time_limit_date\":{\"1\":{\"begin_time\":\"9:0\",\"end_time\":\"18:0\"}},"
															+ "\"created\":1780848000,\"updated\":1780848000,\"card_code\":\"TPL001\","
															+ "\"card_rule_code\":\"RULE001\",\"apply_scope\":\"\",\"use_bound\":0,"
															+ "\"self_consume_code\":0,\"get_limit\":1,\"use_limit\":1,\"lock_time\":0,"
															+ "\"source_type\":\"admin\",\"source_id\":0}}"),
									@ExampleObject(
											name = "success-all-shops",
											summary = "全店铺/全场商品券（字段节选；time_limit 空 → null）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"card_id\":2,\"company_id\":38,"
															+ "\"card_type\":\"cash\",\"title\":\"全场券\",\"rel_distributor_ids\":null,"
															+ "\"distributor_info\":[],\"use_all_distributor\":true,\"rel_item_ids\":[],"
															+ "\"use_all_items\":\"true\",\"user_tag_ids\":[],\"is_active\":false,"
															+ "\"time_limit\":null,\"begin_time\":1780848000,\"end_time\":1783526400,"
															+ "\"days\":0,\"discount\":0,\"least_cost\":0,\"reduce_cost\":0,\"most_cost\":0}}"),
									@ExampleObject(
											name = "empty-status",
											summary = "空结果兜底（防御性分支；当前实现查无即抛错）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":{}}}"),
									@ExampleObject(
											name = "validation-card-id",
											summary = "card_id 缺失（包装 422 + errors）",
											value =
													"{\"data\":{\"message\":\"获取卡券的详细信息出错.\",\"status_code\":422,"
															+ "\"errors\":{\"card_id\":[\"validation.required\"]}}}"),
									@ExampleObject(
											name = "biz-coupon-invalid",
											summary = "查无卡券/店铺筛选不匹配（包装 422）",
											value = "{\"data\":{\"message\":\"该优惠券已失效\",\"status_code\":422}}"),
									@ExampleObject(
											name = "activated-not-active",
											summary = "@Activated 未激活（包装 500+400002）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":500,\"code\":400002}}"),
									@ExampleObject(
											name = "activated-no-permission",
											summary = "@Activated 菜单权限（包装 500+400500，需开启 check-superadmin-permission）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【card.get】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器/拦截器缺失/非法 Authorization 或过期/黑名单 → Dingo 信封 {data:{message,status_code:401}}；"
								+ "方法内 JWT 属性缺失/空或 company_id 非 Number/≤0 → UnauthorizedException，unauthorized=true → 包装信封"
								+ " {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysAuthFailDingoEnvelopeDoc.class,
													CompanysAuthFailWrappedEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "bad-credentials",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "expired",
											value = "{\"data\":{\"message\":\"登录验证错误\",\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（过滤器/拦截器 writeForbidden，标准 ApiResult 无 data）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"用户信息错误，checkUserAuth\"}"))),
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
	@Activated(routeAlias = "card.get")
	@GetMapping(value = "/discountcard/get", name = "获取卡券明细")
	public ResponseEntity<ApiResult<Map<String, Object>>> getDiscountCardDetail(
			@Parameter(hidden = true) HttpServletRequest request) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> jwtMap) || jwtMap.isEmpty()) {
			throw new UnauthorizedException("未登录");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> operatorJwt = (Map<String, Object>) raw;
		Object companyIdRaw = operatorJwt.get("company_id");
		if (!(companyIdRaw instanceof Number) || ((Number) companyIdRaw).longValue() <= 0L) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = ((Number) companyIdRaw).longValue();
		Map<String, Object> merged = discountCardCreateRequestMergeService.merge(request, null);
		Object cardIdObj = merged.get("card_id");
		String cardIdRaw = cardIdObj == null ? "" : String.valueOf(cardIdObj);
		discountCardDetailListService.validateCardIdForAdminDetail(cardIdRaw);
		String cardIdTrimmed = cardIdRaw.trim();
		String distributorIdOpt = DiscountCardParamNormalize.stringVal(merged.get("distributor_id"));
		Map<String, Object> result = discountCardKaquanDetailLoadService.loadDetailForAdmin(companyId, cardIdTrimmed, distributorIdOpt);
		if (result == null || result.isEmpty()) {
			Map<String, Object> statusOnly = new LinkedHashMap<>();
			statusOnly.put("status", result != null ? result : Map.of());
			return ResponseEntity.ok(ApiResult.ok(statusOnly));
		}
		applyDiscountCardDetailActionPresentation(result);
		return ResponseEntity.ok(ApiResult.ok(result));
	}

	@SuppressWarnings("unchecked")
	private static void applyDiscountCardDetailActionPresentation(Map<String, Object> result) {
		Object tlObj = result.remove("time_limit");
		if (tlObj instanceof List<?> timeLimit) {
			if (timeLimit.isEmpty()) {
				result.put("time_limit", null);
			} else {
			String begin = "";
			String end = "";
			List<String> typeSequence = new ArrayList<>();
			Map<String, Object> timeLimitDate = new LinkedHashMap<>();
			for (Object el : timeLimit) {
				if (!(el instanceof Map<?, ?> vm)) {
					continue;
				}
				Map<String, Object> value = (Map<String, Object>) vm;
				Object typeObj = value.get("type");
				if (typeObj != null) {
					typeSequence.add(String.valueOf(typeObj));
				}
				Object bh = value.get("begin_hour");
				Object bm = value.get("begin_minute");
				Object eh = value.get("end_hour");
				Object em = value.get("end_minute");
				if (bh != null && bm != null && eh != null && em != null) {
					String bStr = bh + ":" + bm;
					String eStr = eh + ":" + em;
					if (begin.isEmpty() && end.isEmpty()) {
						begin = bStr;
						end = eStr;
						Map<String, Object> slot = new LinkedHashMap<>();
						slot.put("begin_time", begin);
						slot.put("end_time", end);
						timeLimitDate.put("1", slot);
					} else if (!begin.equals(bStr)) {
						Map<String, Object> slot2 = new LinkedHashMap<>();
						slot2.put("begin_time", bStr);
						slot2.put("end_time", eStr);
						timeLimitDate.put("2", slot2);
					}
				}
			}
			if (!typeSequence.isEmpty()) {
				Set<String> seen = new LinkedHashSet<>();
				List<String> uniqueTypes = new ArrayList<>();
				for (String t : typeSequence) {
					if (seen.add(t)) {
						uniqueTypes.add(t);
					}
				}
				result.put("time_limit_type", uniqueTypes);
			}
			if (!timeLimitDate.isEmpty()) {
				result.put("time_limit_date", timeLimitDate);
			}
			}
		} else {
			result.put("time_limit", null);
		}
		result.put("begin_time", intValueFlexible(result.get("begin_date")));
		Object fixedTerm = result.get("fixed_term");
		result.put("days", fixedTerm != null ? intValueFlexible(fixedTerm) : 30);
		Object endDate = result.get("end_date");
		result.put("end_time", endDate != null ? intValueFlexible(endDate) : 0);
		Object disc = result.get("discount");
		if (disc instanceof Number n && n.intValue() > 0) {
			result.put("discount", (100.0 - n.doubleValue()) / 10.0);
		}
		if (ValuePresence.hasEffectiveValue(result.get("least_cost"))) {
			result.put("least_cost", divideBy100AsDouble(result.get("least_cost")));
		}
		if (ValuePresence.hasEffectiveValue(result.get("reduce_cost"))) {
			result.put("reduce_cost", divideBy100AsDouble(result.get("reduce_cost")));
		}
		if (ValuePresence.hasEffectiveValue(result.get("most_cost"))) {
			result.put("most_cost", divideBy100AsDouble(result.get("most_cost")));
		}
	}

	private static int intValueFlexible(Object o) {
		if (o instanceof Number n) {
			return n.intValue();
		}
		if (o == null) {
			return 0;
		}
		try {
			return Integer.parseInt(o.toString().trim());
		} catch (NumberFormatException e) {
			return 0;
		}
	}

	private static double divideBy100AsDouble(Object o) {
		if (o instanceof Number n) {
			return n.doubleValue() / 100.0;
		}
		if (o == null) {
			return 0.0;
		}
		try {
			return Double.parseDouble(o.toString().trim()) / 100.0;
		} catch (NumberFormatException e) {
			return 0.0;
		}
	}

	@Operation(
			summary = "获取卡券列表",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法/过期/黑名单 → 真实 401 Dingo 信封 {data:{message,status_code:401}}；"
							+ "checkUserAuth 失败 → 真实 403 plain）；方法内 JWT 属性缺失/空 map，或 company_id 非 Number/≤0 → UnauthorizedException「未登录」，"
							+ "类级 @DingoResponse(unauthorized=true) → 真实 401 包装信封 {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}（原文案不透出）。"
							+ "**入参仅 query/form**（merge(request,null)，不读 JSON body；Activated 选店 distributor_id 最后写回优先）；"
							+ "status 支持重复 query 键（多值 → 列表）或单值逗号串。"
							+ "过滤：status → kq_status IN（非整数忽略）；date_status 1 未开始/2 进行中/3 已结束（多值 OR）；"
							+ "card_type 缺省/all → IN(cash,discount,new_gift,money)，单值等值（小写化）、多值 IN；card_id 正整数等值；title LIKE；"
							+ "is_guide 缺省 100 不过滤、1 → coupon_type=guide、其他 → mall；store_self=\"true\"（区分大小写）→ (distributor_id LIKE \",0,\" OR \",\"/\"\"/NULL)，"
							+ "否则 distributor_id 非空 → LIKE \",id,\"；receive 等值；from 缺省 menu，btn → source_id=请求店铺(>0) 且未过期（end_date>now 或 0/null）。"
							+ "分页：page_no 缺省 1（<1 归一 1）、page_size 缺省 20（<1 归一 20，无上界钳制）；created DESC。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data:{pagers:{total},total_count,list}}**；行 = snake_case 基础 72 键 + "
							+ "get_num/use_num/date_status/source_name/operationType/storeValue/storePop/edit_btn，FIX_TERM/LONG 另含 begin_day_type/takeEffect "
							+ "且 begin_date/end_date 展示层重写；grade_ids/vip_grade_ids 空 → \"\"，tag_ids/brand_ids 空 → null；title/description 多语言覆盖。"
							+ "本方法无 BadRequest/Resource 路径（无 422 形态）；@Activated(card.list) 失败经 GlobalExceptionHandler 类级 Dingo(resource=DINGO)"
							+ " 包装为 HTTP 200 {data:{message,status_code:500,code}}（400002/42014/400500，后者需 common.check-superadmin-permission=true）；无真实 400/422。"
							+ "副作用：无（只读；GET 不触发类级 @ShopLog 写日志）。",
			operationId = "card.list",
			parameters = {
				@Parameter(in = ParameterIn.QUERY, name = "page_no",
						description = "页码（整数柔性解析；缺省 1，<1 归一 1）", example = "1",
						schema = @Schema(type = "string")),
				@Parameter(in = ParameterIn.QUERY, name = "page_size",
						description = "每页条数（整数柔性解析；缺省 20，<1 归一 20；无上界钳制）", example = "20",
						schema = @Schema(type = "string")),
				@Parameter(in = ParameterIn.QUERY, name = "status",
						description = "卡券状态过滤（kq_status IN：0 正常 / 2 关闭 / 10 初始化；重复 query 键多值或单值逗号串；非整数忽略）",
						example = "0", schema = @Schema(type = "string")),
				@Parameter(in = ParameterIn.QUERY, name = "date_status",
						description = "日期状态过滤（1 未开始 / 2 进行中 / 3 已结束；数组/逗号串/JSON 数组串多值 OR；其他值忽略）",
						example = "2", schema = @Schema(type = "string")),
				@Parameter(in = ParameterIn.QUERY, name = "card_type",
						description = "卡券类型过滤（缺省/all → cash,discount,new_gift,money；单值等值（小写化）；数组/逗号串多值 IN）",
						example = "cash", schema = @Schema(type = "string")),
				@Parameter(in = ParameterIn.QUERY, name = "card_id",
						description = "卡券 ID 等值过滤（long 柔性解析，>0 才生效）", example = "1",
						schema = @Schema(type = "string")),
				@Parameter(in = ParameterIn.QUERY, name = "title",
						description = "卡券名模糊过滤（LIKE %值%）", example = "满减",
						schema = @Schema(type = "string")),
				@Parameter(in = ParameterIn.QUERY, name = "is_guide",
						description = "导购券过滤（缺省 100 不过滤；1 → coupon_type=guide；其他值 → coupon_type=mall）",
						example = "100", schema = @Schema(type = "string")),
				@Parameter(in = ParameterIn.QUERY, name = "store_self",
						description = "自营/平台全店券过滤（区分大小写 \"true\" → distributor_id LIKE \",0,\" 或 \",\"/\"\"/NULL；优先于 distributor_id 过滤）",
						example = "false", schema = @Schema(type = "string")),
				@Parameter(in = ParameterIn.QUERY, name = "receive",
						description = "前台领取过滤（receive 列等值，原样字符串）", example = "1",
						schema = @Schema(type = "string")),
				@Parameter(in = ParameterIn.QUERY, name = "distributor_id",
						description = "店铺过滤（LIKE \",id,\"；同时解析为 sourceId 影响 edit_btn/from=btn；Activated 选店注入最后写回优先；非法解析按 0）",
						example = "1", schema = @Schema(type = "string")),
				@Parameter(in = ParameterIn.QUERY, name = "from",
						description = "来源（缺省 menu；btn → 追加 source_id=请求店铺(>0) 且未过期过滤）", example = "menu",
						schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 双形态：成功 → 标准 ApiResult data={pagers:{total},total_count,list}（total=0 时 list=[]）；"
								+ "@Activated 失败 → {data:{message,status_code:500,code}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													DiscountCardListSuccessEnvelopeDoc.class,
													DiscountCardListActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "查询成功（行字段节选，完整字段见 schema）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"pagers\":{\"total\":1},"
															+ "\"total_count\":1,\"list\":[{\"card_id\":1,\"company_id\":38,"
															+ "\"card_type\":\"cash\",\"title\":\"满减券\",\"color\":\"Color010\","
															+ "\"description\":\"满100减10，全场通用\",\"date_type\":\"DATE_TYPE_FIX_TIME_RANGE\","
															+ "\"begin_date\":1780848000,\"end_date\":1783526400,"
															+ "\"begin_time\":1780848000,\"end_time\":1783526400,\"fixed_term\":0,"
															+ "\"quantity\":100,\"kq_status\":0,\"coupon_type\":\"mall\","
															+ "\"guide_issue_quantity\":0,\"discount\":0,\"least_cost\":10000,"
															+ "\"reduce_cost\":1000,\"most_cost\":99999900,\"use_bound\":0,"
															+ "\"tag_ids\":null,\"brand_ids\":null,\"grade_ids\":\"\",\"vip_grade_ids\":\"\","
															+ "\"time_limit\":null,\"get_num\":10,\"use_num\":3,\"date_status\":2,"
															+ "\"source_type\":\"admin\",\"source_id\":0,\"source_name\":\"\","
															+ "\"operationType\":\"increase\",\"storeValue\":1,\"storePop\":false,"
															+ "\"edit_btn\":\"Y\",\"created\":1780848000,\"updated\":1780848000}]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无数据（total=0，list=[]）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"pagers\":{\"total\":0},"
															+ "\"total_count\":0,\"list\":[]}}"),
									@ExampleObject(
											name = "success-fix-term",
											summary = "FIX_TERM 券行节选（begin_day_type/takeEffect，begin/end_date 展示层重写）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"pagers\":{\"total\":1},"
															+ "\"total_count\":1,\"list\":[{\"card_id\":2,\"card_type\":\"cash\","
															+ "\"date_type\":\"DATE_TYPE_FIX_TERM\",\"begin_day_type\":0,"
															+ "\"begin_date\":1780934400,\"end_date\":1783526400,"
															+ "\"begin_time\":0,\"end_time\":0,\"fixed_term\":30,"
															+ "\"takeEffect\":\"领取后当天生效,30天有效\",\"date_status\":2,"
															+ "\"get_num\":0,\"use_num\":0,\"edit_btn\":\"Y\"}]}}"),
									@ExampleObject(
											name = "activated-not-active",
											summary = "@Activated 未激活（包装 500+400002）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":500,\"code\":400002}}"),
									@ExampleObject(
											name = "activated-no-permission",
											summary = "@Activated 菜单权限（包装 500+400500，需开启 check-superadmin-permission）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【card.list】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器/拦截器缺失/非法 Authorization 或过期/黑名单 → Dingo 信封 {data:{message,status_code:401}}；"
								+ "方法内 JWT 属性缺失/空或 company_id 非 Number/≤0 → UnauthorizedException，unauthorized=true → 包装信封"
								+ " {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysAuthFailDingoEnvelopeDoc.class,
													CompanysAuthFailWrappedEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "bad-credentials",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "expired",
											value = "{\"data\":{\"message\":\"登录验证错误\",\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（过滤器/拦截器 writeForbidden，标准 ApiResult 无 data）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"用户信息错误，checkUserAuth\"}"))),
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
	@Activated(routeAlias = "card.list")
	@GetMapping(value = "/discountcard/list", name = "获取卡券列表")
	public ResponseEntity<ApiResult<Map<String, Object>>> getDiscountCardList(
			@Parameter(hidden = true) HttpServletRequest request) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> jwtMap) || jwtMap.isEmpty()) {
			throw new UnauthorizedException("未登录");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> operatorJwt = (Map<String, Object>) raw;
		Object companyIdRaw = operatorJwt.get("company_id");
		if (!(companyIdRaw instanceof Number) || ((Number) companyIdRaw).longValue() <= 0L) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = ((Number) companyIdRaw).longValue();
		Map<String, Object> merged = discountCardCreateRequestMergeService.merge(request, null);
		String[] statusValues = request.getParameterValues("status");
		if (statusValues != null && statusValues.length > 0) {
			if (statusValues.length == 1) {
				merged.put("status", statusValues[0]);
			} else {
				merged.put("status", Arrays.asList(statusValues));
			}
		}
		Map<String, Object> data = discountCardAdminListService.query(companyId, merged, operatorJwt);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "获取有效卡券列表",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法/过期/黑名单 → 真实 401 Dingo 信封 {data:{message,status_code:401}}；"
							+ "checkUserAuth 失败 → 真实 403 plain）；方法内 JWT 属性缺失/空 map，或 company_id 非 Number/≤0 → UnauthorizedException「未登录」，"
							+ "类级 @DingoResponse(unauthorized=true) → 真实 401 包装信封 {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}（原文案不透出）。"
							+ "**入参仅 3 个 query**（page_no/page_size/card_type）；**source_id 恒取 JWT distributor_id**（缺省 0，精确匹配，非请求参数）。"
							+ "有效过滤：(date_type∈{DATE_TYPE_FIX_TERM,DATE_TYPE_LONG} 且 end_date=0) 或 end_date>now；"
							+ "card_type 缺省(null)/all → 不过滤，其他值等值（空串会等值匹配空类型，通常空结果）。"
							+ "分页：page_no 缺省 1（<1 归一 1）、page_size 缺省 20（<1 归一 20，无上界钳制）；created DESC。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data:{total_count,list}}**（无 pagers 包装）；行 = snake_case 基础 72 键 + "
							+ "text_image_list/time_limit 解码 + FIX_TIME_RANGE/SHORT 的 begin_time/end_time 取 begin/end_date、FIX_TERM/LONG 追加 takeEffect + "
							+ "operationType/storeValue/storePop 展示常量；title/description 多语言覆盖。"
							+ "与 card.list 不同：无 get_num/use_num/date_status/source_name/edit_btn/begin_day_type，不重写 begin_date/end_date。"
							+ "本方法无 BadRequest/Resource 路径（无 422 形态）；@Activated(effectiveCard.list) 失败经 GlobalExceptionHandler 类级 Dingo(resource=DINGO)"
							+ " 包装为 HTTP 200 {data:{message,status_code:500,code}}（400002/42014/400500，后者需 common.check-superadmin-permission=true）；无真实 400/422。"
							+ "副作用：无（只读；GET 不触发类级 @ShopLog 写日志）。",
			operationId = "effectiveCard.list")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 双形态：成功 → 标准 ApiResult data={total_count,list}（total=0 时 list=[]）；"
								+ "@Activated 失败 → {data:{message,status_code:500,code}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													DiscountCardEffectiveListSuccessEnvelopeDoc.class,
													DiscountCardEffectiveListActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "查询成功（行字段节选，完整字段见 schema）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,\"list\":[{"
															+ "\"card_id\":1,\"company_id\":38,\"card_type\":\"cash\",\"title\":\"满减券\","
															+ "\"color\":\"Color010\",\"description\":\"满100减10，全场通用\","
															+ "\"date_type\":\"DATE_TYPE_FIX_TIME_RANGE\",\"begin_date\":1780848000,"
															+ "\"end_date\":1783526400,\"begin_time\":1780848000,\"end_time\":1783526400,"
															+ "\"fixed_term\":0,\"quantity\":100,\"kq_status\":0,\"coupon_type\":\"mall\","
															+ "\"guide_issue_quantity\":0,\"discount\":0,\"least_cost\":10000,"
															+ "\"reduce_cost\":1000,\"most_cost\":99999900,\"use_bound\":0,"
															+ "\"tag_ids\":[],\"brand_ids\":[],\"grade_ids\":[],\"vip_grade_ids\":[],"
															+ "\"text_image_list\":null,\"time_limit\":null,\"source_type\":\"admin\","
															+ "\"source_id\":0,\"operationType\":\"increase\",\"storeValue\":1,"
															+ "\"storePop\":false,\"created\":1780848000,\"updated\":1780848000}]}}"),
									@ExampleObject(
											name = "success-fix-term",
											summary = "FIX_TERM 券行节选（takeEffect；end_date=0 视为有效）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,\"list\":[{"
															+ "\"card_id\":2,\"card_type\":\"cash\",\"date_type\":\"DATE_TYPE_FIX_TERM\","
															+ "\"begin_date\":0,\"end_date\":0,\"fixed_term\":30,"
															+ "\"takeEffect\":\"领取后当天生效,30天有效\",\"operationType\":\"increase\","
															+ "\"storeValue\":1,\"storePop\":false}]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无数据（total_count=0，list=[]）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":0,\"list\":[]}}"),
									@ExampleObject(
											name = "activated-not-active",
											summary = "@Activated 未激活（包装 500+400002）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":500,\"code\":400002}}"),
									@ExampleObject(
											name = "activated-no-permission",
											summary = "@Activated 菜单权限（包装 500+400500，需开启 check-superadmin-permission）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【effectiveCard.list】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器/拦截器缺失/非法 Authorization 或过期/黑名单 → Dingo 信封 {data:{message,status_code:401}}；"
								+ "方法内 JWT 属性缺失/空或 company_id 非 Number/≤0 → UnauthorizedException，unauthorized=true → 包装信封"
								+ " {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysAuthFailDingoEnvelopeDoc.class,
													CompanysAuthFailWrappedEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "bad-credentials",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "expired",
											value = "{\"data\":{\"message\":\"登录验证错误\",\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（过滤器/拦截器 writeForbidden，标准 ApiResult 无 data）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"用户信息错误，checkUserAuth\"}"))),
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
	@Activated(routeAlias = "effectiveCard.list")
	@GetMapping(value = "/effectiveDiscountcard/list", name = "获取有效卡券列表")
	public ResponseEntity<ApiResult<Map<String, Object>>> getEffectiveDiscountCardList(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(description = "页码（整数柔性解析；缺省 1，<1 归一 1）", example = "1", schema = @Schema(type = "string"))
			@RequestParam(value = "page_no", required = false) String pageNoRaw,
			@Parameter(description = "每页条数（整数柔性解析；缺省 20，<1 归一 20；无上界钳制）", example = "20", schema = @Schema(type = "string"))
			@RequestParam(value = "page_size", required = false) String pageSizeRaw,
			@Parameter(description = "卡券类型等值过滤（缺省/all → 不过滤；空串会等值匹配空类型，通常空结果）", example = "cash", schema = @Schema(type = "string"))
			@RequestParam(value = "card_type", required = false) String cardType) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> jwtMap) || jwtMap.isEmpty()) {
			throw new UnauthorizedException("未登录");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> operatorJwt = (Map<String, Object>) raw;
		Object companyIdRaw = operatorJwt.get("company_id");
		if (!(companyIdRaw instanceof Number) || ((Number) companyIdRaw).longValue() <= 0L) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = ((Number) companyIdRaw).longValue();
		long sourceId = DiscountCardParamNormalize.longFromObject(operatorJwt.get("distributor_id"), 0L);
		int pageNo = DiscountCardParamNormalize.parseIntFlexible(pageNoRaw, 1);
		int pageSize = DiscountCardParamNormalize.parseIntFlexible(pageSizeRaw, 20);
		if (pageSize < 1) {
			pageSize = 20;
		}
		Map<String, Object> data = discountCardEffectiveListService.query(companyId, sourceId, cardType, pageNo, pageSize);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "修改卡券库存",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法/过期/黑名单 → 真实 401 Dingo 信封 {data:{message,status_code:401}}；"
							+ "checkUserAuth 失败 → 真实 403 plain）；方法内 JWT 属性缺失/空 map，或 company_id 非 Number/≤0 → UnauthorizedException「未登录」，"
							+ "类级 @DingoResponse(unauthorized=true) → 真实 401 包装信封 {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}（原文案不透出）。"
							+ "请求体 @FlexibleBody Map（操作级 requestBody 声明，参数 hidden）：query/form 全量 + JSON body 非 null 键覆盖 + Activated 选店 distributor_id 最后写回。"
							+ "**仅读取 card_id/type/quantity 三键**；company_id 恒取 JWT。"
							+ "**幂等空操作**：card_id null/空白/非整数/查无行 → 服务直接返回，仍成功 {status:true}。"
							+ "type 必须 increase/reduce（trim；否则 BadRequest「type 仅支持 increase 或 reduce」）；"
							+ "quantity 前置校验可解析 long 且 <0 → BadRequest「修改库存出错,请输入大于0的整数」，null/空白/非整数不拦截（服务层按 0）；"
							+ "服务层取绝对值（Long.MIN_VALUE → BadRequest 同文案）；increase → 原库存+量；reduce → 原库存-量，结果 ≤ 已领取数时钳制为已领取数；"
							+ "最终 >2147483647 → Resource「库存字段超出最大值」。"
							+ "**BadRequest 经专属 DiscountCardControllerExceptionAdvice（HIGHEST_PRECEDENCE）包装为 HTTP 200 {data:{message,status_code:422}}（无 errors 键）**；"
							+ "Resource 经 GlobalExceptionHandler 类级 Dingo(resource=DINGO) 包装为 HTTP 200 {data:{message,status_code:422}}；"
							+ "@Activated(card.store) 失败 → 包装 500 + 业务码 400002/42014/400500（后者需 common.check-superadmin-permission=true）；无真实 400/422。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data:{status:true}}**。"
							+ "副作用（事务）：更新 kaquan_discount_cards.quantity；类级 @ShopLog 于非 GET 完成后写操作员日志；无异步/第三方调用。",
			operationId = "card.store",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "修改卡券库存入参（@FlexibleBody；仅 card_id/type/quantity 被读取；query/form 与 JSON body 合并，body 覆盖）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = DiscountCardStoreUpdateBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "increase",
														summary = "增加库存 10",
														value = "{\"card_id\":1,\"type\":\"increase\",\"quantity\":10}"),
												@ExampleObject(
														name = "reduce",
														summary = "减少库存 5（低于已领取数时钳制）",
														value = "{\"card_id\":1,\"type\":\"reduce\",\"quantity\":5}")
											})))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 四形态：成功 → 标准 ApiResult data={status:true}（含 card_id 缺失/非法/查无行的静默空操作）；"
								+ "参数校验失败（专属 Advice）→ {data:{message:\"type 仅支持 increase 或 reduce\"/\"修改库存出错,请输入大于0的整数\",status_code:422}}；"
								+ "库存超上限（全局 Dingo）→ {data:{message:\"库存字段超出最大值\",status_code:422}}；"
								+ "@Activated 失败 → {data:{message,status_code:500,code}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													DiscountCardStoreUpdateSuccessEnvelopeDoc.class,
													DiscountCardStoreUpdateValidationFailDoc.class,
													DiscountCardStoreUpdateBizFailEnvelopeDoc.class,
													DiscountCardStoreUpdateActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "修改成功（静默空操作亦此形态）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "validation-type",
											summary = "type 非法（包装 422，无 errors）",
											value = "{\"data\":{\"message\":\"type 仅支持 increase 或 reduce\",\"status_code\":422}}"),
									@ExampleObject(
											name = "validation-negative",
											summary = "quantity 负数（包装 422，无 errors）",
											value = "{\"data\":{\"message\":\"修改库存出错,请输入大于0的整数\",\"status_code\":422}}"),
									@ExampleObject(
											name = "biz-stock-max",
											summary = "调整后库存超 2147483647（包装 422）",
											value = "{\"data\":{\"message\":\"库存字段超出最大值\",\"status_code\":422}}"),
									@ExampleObject(
											name = "activated-not-active",
											summary = "@Activated 未激活（包装 500+400002）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":500,\"code\":400002}}"),
									@ExampleObject(
											name = "activated-no-permission",
											summary = "@Activated 菜单权限（包装 500+400500，需开启 check-superadmin-permission）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【card.store】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器/拦截器缺失/非法 Authorization 或过期/黑名单 → Dingo 信封 {data:{message,status_code:401}}；"
								+ "方法内 JWT 属性缺失/空或 company_id 非 Number/≤0 → UnauthorizedException，unauthorized=true → 包装信封"
								+ " {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysAuthFailDingoEnvelopeDoc.class,
													CompanysAuthFailWrappedEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "bad-credentials",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "expired",
											value = "{\"data\":{\"message\":\"登录验证错误\",\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（过滤器/拦截器 writeForbidden，标准 ApiResult 无 data）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"用户信息错误，checkUserAuth\"}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案（事务回滚）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "card.store")
	@PostMapping(value = "/discountcard/updatestore", name = "修改卡券库存")
	public ResponseEntity<ApiResult<Map<String, Object>>> updateCardStore(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> jwtMap) || jwtMap.isEmpty()) {
			throw new UnauthorizedException("未登录");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> operatorJwt = (Map<String, Object>) raw;
		Object companyIdRaw = operatorJwt.get("company_id");
		if (!(companyIdRaw instanceof Number) || ((Number) companyIdRaw).longValue() <= 0L) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = ((Number) companyIdRaw).longValue();
		Map<String, Object> merged = discountCardCreateRequestMergeService.merge(request, body);
		assertQuantityNotNegativeForStoreUpdate(merged.get("quantity"));
		discountCardStoreUpdateService.updateStore(merged, companyId);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", true)));
	}

	/**
	 * 修改库存时对数量做前置校验：仅当能解析为整数且小于 0 时拒绝；空值不拦截；无法解析为整数的输入交由服务层按业务规则处理；数量上界由服务层结合剩余库存等规则判定。
	 */
	private static void assertQuantityNotNegativeForStoreUpdate(Object raw) {
		if (raw == null) {
			return;
		}
		if (raw instanceof String s) {
			String t = s.trim();
			if (t.isEmpty()) {
				return;
			}
			try {
				long v = Long.parseLong(t);
				if (v < 0L) {
					throw new BadRequestException("修改库存出错,请输入大于0的整数");
				}
			} catch (NumberFormatException e) {
				// 无法解析则交给 Service 按 0/宽松逻辑处理
			}
			return;
		}
		if (raw instanceof Number n) {
			if (n.longValue() < 0L) {
				throw new BadRequestException("修改库存出错,请输入大于0的整数");
			}
			return;
		}
		String t = raw.toString().trim();
		if (t.isEmpty()) {
			return;
		}
		try {
			long v = Long.parseLong(t);
			if (v < 0L) {
				throw new BadRequestException("修改库存出错,请输入大于0的整数");
			}
		} catch (NumberFormatException e) {
			// ignore
		}
	}

	@Operation(
			summary = "卡券推送至微信",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法/过期/黑名单 → 真实 401 Dingo 信封 {data:{message,status_code:401}}；"
							+ "checkUserAuth 失败 → 真实 403 plain）；方法内 JWT 属性缺失/空 map，或 company_id 非 Number/≤0 → UnauthorizedException「未登录」，"
							+ "类级 @DingoResponse(unauthorized=true) → 真实 401 包装信封 {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}（原文案不透出）。"
							+ "请求体 @FlexibleBody Map（操作级 requestBody 声明，参数 hidden）：query/form 全量 + JSON body 非 null 键覆盖 + Activated 选店 distributor_id 最后写回。"
							+ "**仅读取 card_ids**（数组/JSON 数组串/逗号分隔串/单个数值；元素 long 柔性解析仅 >0 保留）；"
							+ "解析后为空 → BadRequest「请选择要同步至微信的卡券」经专属 DiscountCardControllerExceptionAdvice 包装 HTTP 200"
							+ " {data:{message,status_code:422}}（无 errors 键）。company_id 与 authorizer_appid 取 JWT。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data:{status:true}}——仅表示异步任务已入队**，非微信侧同步结果；"
							+ "JWT 无有效 authorizer_appid 时任务仍入队、接口立即成功（异步执行时微信侧创建会失败或仅落库）。"
							+ "@Activated(card.upload) 失败经 GlobalExceptionHandler 类级 Dingo(resource=DINGO) 包装为 HTTP 200"
							+ "（保留嵌入 500 + 业务码 400002/42014/400500，后者需 common.check-superadmin-permission=true）；无真实 400/422。"
							+ "副作用：派发 job:6:KaquanBundle\\Jobs\\UploadWechatCard 异步任务（Redis 队列，ASYNC，平台默认重试；"
							+ "payload authorizer_appid/company_id/card_ids）；类级 @ShopLog 于非 GET 完成后写操作员日志；无同步写库/第三方调用。",
			operationId = "card.upload",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "卡券推送至微信入参（@FlexibleBody；仅 card_ids 被读取；query/form 与 JSON body 合并，body 覆盖）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = DiscountCardUploadWechatBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "upload-array",
														summary = "数组形态",
														value = "{\"card_ids\":[1,2]}"),
												@ExampleObject(
														name = "upload-csv",
														summary = "逗号分隔串形态",
														value = "{\"card_ids\":\"1,2\"}")
											})))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 三形态：成功 → 标准 ApiResult data={status:true}（异步任务已入队）；"
								+ "card_ids 为空（专属 Advice）→ {data:{message:\"请选择要同步至微信的卡券\",status_code:422}}；"
								+ "@Activated 失败 → {data:{message,status_code:500,code}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													DiscountCardUploadWechatSuccessEnvelopeDoc.class,
													DiscountCardUploadWechatValidationFailDoc.class,
													DiscountCardUploadWechatActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "异步任务已入队（不代表微信侧同步成功）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "validation-empty",
											summary = "card_ids 缺失/解析后为空（包装 422，无 errors）",
											value = "{\"data\":{\"message\":\"请选择要同步至微信的卡券\",\"status_code\":422}}"),
									@ExampleObject(
											name = "activated-not-active",
											summary = "@Activated 未激活（包装 500+400002）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":500,\"code\":400002}}"),
									@ExampleObject(
											name = "activated-no-permission",
											summary = "@Activated 菜单权限（包装 500+400500，需开启 check-superadmin-permission）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【card.upload】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器/拦截器缺失/非法 Authorization 或过期/黑名单 → Dingo 信封 {data:{message,status_code:401}}；"
								+ "方法内 JWT 属性缺失/空或 company_id 非 Number/≤0 → UnauthorizedException，unauthorized=true → 包装信封"
								+ " {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysAuthFailDingoEnvelopeDoc.class,
													CompanysAuthFailWrappedEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "bad-credentials",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "expired",
											value = "{\"data\":{\"message\":\"登录验证错误\",\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（过滤器/拦截器 writeForbidden，标准 ApiResult 无 data）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"用户信息错误，checkUserAuth\"}"))),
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
	@Activated(routeAlias = "card.upload")
	@PostMapping(value = "/discountcard/uploadToWechat", name = "卡券推送至微信")
	public ResponseEntity<ApiResult<Map<String, Object>>> uploadToWechatCard(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> jwtMap) || jwtMap.isEmpty()) {
			throw new UnauthorizedException("未登录");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> operatorJwt = (Map<String, Object>) raw;
		Object companyIdRaw = operatorJwt.get("company_id");
		if (!(companyIdRaw instanceof Number) || ((Number) companyIdRaw).longValue() <= 0L) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = ((Number) companyIdRaw).longValue();
		Map<String, Object> merged = discountCardCreateRequestMergeService.merge(request, body);
		List<Long> cardIds = DiscountCardUploadWechatFacadeService.parseCardIdsFromMerged(merged.get("card_ids"));
		if (cardIds.isEmpty()) {
			throw new BadRequestException("请选择要同步至微信的卡券");
		}
		// 先校验所选卡券，再读取公众号授权 appid；无授权时异步任务仍会入队，接口立即返回成功。
		String authorizerAppid = DiscountCardParamNormalize.stringVal(operatorJwt.get("authorizer_appid"));
		discountCardUploadWechatFacadeService.submitUploadToWechat(authorizerAppid, companyId, cardIds);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", true)));
	}

	@Operation(
			summary = "获取优惠券列表",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法/过期/黑名单 → 真实 401 Dingo 信封 {data:{message,status_code:401}}；"
							+ "checkUserAuth 失败 → 真实 403 plain）；方法内 JWT 属性缺失/空 map，或 company_id 非 Number/≤0 → UnauthorizedException「未登录」，"
							+ "类级 @DingoResponse(unauthorized=true) → 真实 401 包装信封 {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}（原文案不透出）。"
							+ "**入参仅 query/form**（merge(request,null)，不读 JSON body；Activated 选店 distributor_id 写回但本端点不读取）："
							+ "card_type 非空 → 等值过滤（缺省返回全部券类型）；page 缺省 1（<1 归一 1）；pageSize 缺省 30（≤0 → 30，>500 → 500）。"
							+ "排序 end_date ASC, card_id DESC；行 = card_id/title/card_type + created>0 时 created_date（yyyy-MM-dd HH:mm:ss）；"
							+ "title 多语言覆盖，zh-CN 分表存在非空 description 时追加 description 键。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data:[行数组]}**（data 直接为数组，无 pagers/total_count 包装；无数据时空数组）。"
							+ "本方法无 BadRequest/Resource 路径（无 422 形态）；@Activated(card.easy.list) 失败经 GlobalExceptionHandler 类级 Dingo(resource=DINGO)"
							+ " 包装为 HTTP 200 {data:{message,status_code:500,code}}（400002/42014/400500，后者需 common.check-superadmin-permission=true）；无真实 400/422。"
							+ "副作用：无（只读；GET 不触发类级 @ShopLog 写日志）。",
			operationId = "card.easy.list",
			parameters = {
				@Parameter(in = ParameterIn.QUERY, name = "card_type",
						description = "卡券类型等值过滤（cash/discount/money/gift/new_gift；缺省/空白 → 全部券类型）",
						example = "cash", schema = @Schema(type = "string")),
				@Parameter(in = ParameterIn.QUERY, name = "page",
						description = "页码（整数柔性解析；缺省 1，<1 归一 1）", example = "1",
						schema = @Schema(type = "string")),
				@Parameter(in = ParameterIn.QUERY, name = "pageSize",
						description = "每页条数（整数柔性解析；缺省 30，≤0 → 30，>500 → 500）", example = "30",
						schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 双形态：成功 → 标准 ApiResult data=[行数组]（无数据时空数组）；"
								+ "@Activated 失败 → {data:{message,status_code:500,code}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													DiscountCardEasyListSuccessEnvelopeDoc.class,
													DiscountCardEasyListActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "查询成功（data 直接为行数组）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":[{\"card_id\":1,\"title\":\"满减券\","
															+ "\"card_type\":\"cash\",\"created_date\":\"2026-06-08 00:00:00\"}]}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无数据（空数组）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}"),
									@ExampleObject(
											name = "activated-not-active",
											summary = "@Activated 未激活（包装 500+400002）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":500,\"code\":400002}}"),
									@ExampleObject(
											name = "activated-no-permission",
											summary = "@Activated 菜单权限（包装 500+400500，需开启 check-superadmin-permission）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【card.easy.list】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器/拦截器缺失/非法 Authorization 或过期/黑名单 → Dingo 信封 {data:{message,status_code:401}}；"
								+ "方法内 JWT 属性缺失/空或 company_id 非 Number/≤0 → UnauthorizedException，unauthorized=true → 包装信封"
								+ " {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysAuthFailDingoEnvelopeDoc.class,
													CompanysAuthFailWrappedEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "bad-credentials",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "expired",
											value = "{\"data\":{\"message\":\"登录验证错误\",\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（过滤器/拦截器 writeForbidden，标准 ApiResult 无 data）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"用户信息错误，checkUserAuth\"}"))),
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
	@Activated(routeAlias = "card.easy.list")
	@GetMapping(value = "/discountcard/listdata", name = "获取优惠券列表")
	public ResponseEntity<ApiResult<List<Map<String, Object>>>> getEasyDiscountList(
			@Parameter(hidden = true) HttpServletRequest request) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> jwtMap) || jwtMap.isEmpty()) {
			throw new UnauthorizedException("未登录");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> operatorJwt = (Map<String, Object>) raw;
		Object companyIdRaw = operatorJwt.get("company_id");
		if (!(companyIdRaw instanceof Number) || ((Number) companyIdRaw).longValue() <= 0L) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = ((Number) companyIdRaw).longValue();
		Map<String, Object> merged = discountCardCreateRequestMergeService.merge(request, null);
		Object cardTypeObj = merged.get("card_type");
		String cardTypeRaw = cardTypeObj == null ? null : String.valueOf(cardTypeObj);
		int page = Math.max(1, DiscountCardParamNormalize.parseIntFlexible(merged.get("page"), 1));
		int pageSize = DiscountCardParamNormalize.parseIntFlexible(merged.get("pageSize"), 30);
		if (pageSize <= 0) {
			pageSize = 30;
		}
		if (pageSize > 500) {
			pageSize = 500;
		}
		List<Map<String, Object>> data = discountCardEasyListService.list(companyId, cardTypeRaw, page, pageSize);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "获取优惠券发放管理配置信息",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法/过期/黑名单 → 真实 401 Dingo 信封 {data:{message,status_code:401}}；"
							+ "checkUserAuth 失败 → 真实 403 plain）；方法内 JWT 属性缺失/空 map，或 company_id 非 Number/≤0 → UnauthorizedException「未登录」，"
							+ "类级 @DingoResponse(unauthorized=true) → 真实 401 包装信封 {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}（原文案不透出）。"
							+ "**无业务入参**（GET，无 query/path/body 读取；company_id 取 JWT）。"
							+ "读取 Redis Hash 全量字段（CouponCardGrantSettingWriteService.loadAll：HGETALL key=coupongrantset{company_id}，值一律 String）；"
							+ "写入方 save（POST 同路径）仅写 coupons/limit_cycle/grant_per_user_total/grant_total 四键，故 data 固定键即此 4 个；"
							+ "从未保存或 Redis 异常（loadAll 捕获 RuntimeException 返回空 Map）→ data={}（仍成功 200）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data:{coupons,limit_cycle,grant_per_user_total,grant_total}}**。"
							+ "本方法无 BadRequest/Resource 路径（无 422 形态）；@Activated(couponGrantSetting.list) 失败经 GlobalExceptionHandler 类级 Dingo(resource=DINGO)"
							+ " 包装为 HTTP 200 {data:{message,status_code:500,code}}（400002/42014/400500，后者需 common.check-superadmin-permission=true）；无真实 400/422。"
							+ "副作用：无（只读 Redis；GET 不触发类级 @ShopLog 写日志）。",
			operationId = "couponGrantSetting.list")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 双形态：成功 → 标准 ApiResult data=配置 Map（4 固定字符串键；从未保存/Redis 异常时 {}）；"
								+ "@Activated 失败 → {data:{message,status_code:500,code}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													DiscountCardGrantSettingGetSuccessEnvelopeDoc.class,
													DiscountCardGrantSettingGetActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "已保存配置（值为 save 端点原样字符串化的存储值）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"coupons\":\"1\","
															+ "\"limit_cycle\":\"1\",\"grant_per_user_total\":\"1\",\"grant_total\":\"100\"}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "从未保存/Redis 异常（data 为空对象，仍成功）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{}}"),
									@ExampleObject(
											name = "activated-not-active",
											summary = "@Activated 未激活（包装 500+400002）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":500,\"code\":400002}}"),
									@ExampleObject(
											name = "activated-no-permission",
											summary = "@Activated 菜单权限（包装 500+400500，需开启 check-superadmin-permission）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【couponGrantSetting.list】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器/拦截器缺失/非法 Authorization 或过期/黑名单 → Dingo 信封 {data:{message,status_code:401}}；"
								+ "方法内 JWT 属性缺失/空或 company_id 非 Number/≤0 → UnauthorizedException，unauthorized=true → 包装信封"
								+ " {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysAuthFailDingoEnvelopeDoc.class,
													CompanysAuthFailWrappedEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "bad-credentials",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "expired",
											value = "{\"data\":{\"message\":\"登录验证错误\",\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（过滤器/拦截器 writeForbidden，标准 ApiResult 无 data）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"用户信息错误，checkUserAuth\"}"))),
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
	@Activated(routeAlias = "couponGrantSetting.list")
	@GetMapping(value = "/discountcard/couponGrantSetting", name = "获取优惠券发放管理配置信息")
	public ResponseEntity<ApiResult<Map<String, Object>>> getCouponCardGrantSetting(
			@Parameter(hidden = true) HttpServletRequest request) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> jwtMap) || jwtMap.isEmpty()) {
			throw new UnauthorizedException("未登录");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> operatorJwt = (Map<String, Object>) raw;
		Object companyIdRaw = operatorJwt.get("company_id");
		if (!(companyIdRaw instanceof Number) || ((Number) companyIdRaw).longValue() <= 0L) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = ((Number) companyIdRaw).longValue();
		Map<String, String> rawFields = couponCardGrantSettingWriteService.loadAll(companyId);
		Map<String, Object> dataMap = new LinkedHashMap<>(rawFields.size());
		rawFields.forEach(dataMap::put);
		return ResponseEntity.ok(ApiResult.ok(dataMap));
	}

	@Operation(
			summary = "保存优惠券发放管理配置信息",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法/过期/黑名单 → 真实 401 Dingo 信封 {data:{message,status_code:401}}；"
							+ "checkUserAuth 失败 → 真实 403 plain）；方法内 JWT 属性缺失/空 map，或 company_id 非 Number/≤0 → UnauthorizedException「未登录」，"
							+ "类级 @DingoResponse(unauthorized=true) → 真实 401 包装信封 {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}（原文案不透出）。"
							+ "请求体 @FlexibleBody Map（操作级 requestBody 声明，参数 hidden）：query/form 全量 + JSON body 非 null 键覆盖 + Activated 选店 distributor_id 最后写回。"
							+ "**仅读取 coupons/limit_cycle/grant_per_user_total/grant_total 四键**（其余键含 Activated 注入的 distributor_id 不读取）；"
							+ "coupons PHP falsy（null/false/0/\"0\"/空串/空集合/空 Map）→ 存空串，否则 String.valueOf；其余三键 null → 空串，否则 String.valueOf。"
							+ "company_id 恒取 JWT。四键字符串化后 Redis putAll（key=coupongrantset{company_id}）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data:{result:\"ok\"}}**；Redis 异常被 save 捕获（log.warn）→ data={result:\"fail\"}（**仍 HTTP 200 业务码 200**）。"
							+ "本方法无 BadRequest/Resource 路径（无 422 形态）；@Activated(couponGrantSetting.set) 失败经 GlobalExceptionHandler 类级 Dingo(resource=DINGO)"
							+ " 包装为 HTTP 200 {data:{message,status_code:500,code}}（400002/42014/400500，后者需 common.check-superadmin-permission=true）；无真实 400/422。"
							+ "副作用：Redis Hash putAll 4 字段；类级 @ShopLog 于非 GET 完成后写操作员日志；无写库。",
			operationId = "couponGrantSetting.set",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description =
									"保存优惠券发放管理配置入参（@FlexibleBody；仅 4 键被读取；query/form 与 JSON body 合并，body 覆盖）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = DiscountCardGrantSettingSetBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "save",
														summary = "保存发放配置（值原样字符串化存储）",
														value =
																"{\"coupons\":\"1\",\"limit_cycle\":\"1\","
																		+ "\"grant_per_user_total\":\"1\",\"grant_total\":\"100\"}"),
												@ExampleObject(
														name = "save-coupons-falsy",
														summary = "coupons 传 PHP falsy 值（存空串）",
														value =
																"{\"coupons\":0,\"limit_cycle\":\"1\","
																		+ "\"grant_per_user_total\":\"1\",\"grant_total\":\"100\"}")
											})))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 双形态：保存成功 → 标准 ApiResult data={result:\"ok\"}（Redis 异常时 result:\"fail\"，业务码仍 200）；"
								+ "@Activated 失败 → {data:{message,status_code:500,code}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													DiscountCardGrantSettingSetSuccessEnvelopeDoc.class,
													DiscountCardGrantSettingSetActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-ok",
											summary = "Redis putAll 成功",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"result\":\"ok\"}}"),
									@ExampleObject(
											name = "success-fail",
											summary = "Redis 异常被捕获（仍 200）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"result\":\"fail\"}}"),
									@ExampleObject(
											name = "activated-not-active",
											summary = "@Activated 未激活（包装 500+400002）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":500,\"code\":400002}}"),
									@ExampleObject(
											name = "activated-no-permission",
											summary = "@Activated 菜单权限（包装 500+400500，需开启 check-superadmin-permission）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【couponGrantSetting.set】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器/拦截器缺失/非法 Authorization 或过期/黑名单 → Dingo 信封 {data:{message,status_code:401}}；"
								+ "方法内 JWT 属性缺失/空或 company_id 非 Number/≤0 → UnauthorizedException，unauthorized=true → 包装信封"
								+ " {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysAuthFailDingoEnvelopeDoc.class,
													CompanysAuthFailWrappedEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "bad-credentials",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "expired",
											value = "{\"data\":{\"message\":\"登录验证错误\",\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（过滤器/拦截器 writeForbidden，标准 ApiResult 无 data）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"用户信息错误，checkUserAuth\"}"))),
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
	@Activated(routeAlias = "couponGrantSetting.set")
	@PostMapping(value = "/discountcard/couponGrantSetting", name = "保存优惠券发放管理配置信息")
	public ResponseEntity<ApiResult<Map<String, Object>>> setCouponCardGrantSetting(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> jwtMap) || jwtMap.isEmpty()) {
			throw new UnauthorizedException("未登录");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> operatorJwt = (Map<String, Object>) raw;
		Object companyIdRaw = operatorJwt.get("company_id");
		if (!(companyIdRaw instanceof Number) || ((Number) companyIdRaw).longValue() <= 0L) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = ((Number) companyIdRaw).longValue();
		Map<String, Object> merged = discountCardCreateRequestMergeService.merge(request, body);
		boolean ok = couponCardGrantSettingWriteService.save(companyId, merged);
		String result = ok ? "ok" : "fail";
		return ResponseEntity.ok(ApiResult.ok(Map.of("result", result)));
	}

	@Operation(
			summary = "兑换券核销",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法/过期/黑名单 → 真实 401 Dingo 信封 {data:{message,status_code:401}}；"
							+ "checkUserAuth 失败 → 真实 403 plain）；方法内 JWT 属性缺失/空 map，或 company_id 非 Number/≤0 → UnauthorizedException「未登录」，"
							+ "类级 @DingoResponse(unauthorized=true) → 真实 401 包装信封 {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}（原文案不透出）。"
							+ "请求体 @FlexibleBody Map（操作级 requestBody 声明，参数 hidden）：query/form 每键取首值 + JSON body 非 null 键 toString 覆盖；"
							+ "**不合并 Activated 选店属性**（与创建/修改 merge 不同），distributor_id 须显式传参。仅读取 code 与 distributor_id。"
							+ "**code 格式**：\"{user_card_id}-{verify_segment}\"，头段正 Long，尾段 = CRC32(user_discount.code+rel_distributor_ids+rel_item_ids) 十进制 10 位前导零；"
							+ "缺失/空白/格式错误 → BadRequest「code 错误」经专属 DiscountCardControllerExceptionAdvice 包装 HTTP 200 {data:{message,status_code:422}}（无 errors 键）。"
							+ "**软失败机制**：consume 内 ResourceException 被控制器捕获 → 券行存在且 status=10 时返回 HTTP 200 标准 ApiResult"
							+ " {code:200,msg:success,data:{status:false,message:原文案,distributors:{list,total_count}}}（事务已回滚；distributors 为可选核销店铺："
							+ "券面 distributor_id 为空 → 全量店铺 + 首位平台自营占位行 is_center=true、total_count+1；非空 → 按 CSV 过滤；券模板不存在 → 空列表）；"
							+ "券行不存在或 status≠10 → buildSoftFailDistributors 重抛 Resource「核销码不存在或有误，请检查」→ 全局 Dingo 包装 HTTP 200 {data:{message,status_code:422}}。"
							+ "@Activated(card.consume) 失败 → 包装 500 + 业务码 400002/42014/400500（后者需 common.check-superadmin-permission=true）；无真实 400/422。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data:{status:true,order_info:{order_id,company_id,pay_type:\"\",items:[单行]}}}**。"
							+ "副作用（事务）：校验 CRC/有效期窗口/店铺匹配后，excardInventoryPort.minusItemStore(-1) 回补并在订单内扣减 num=1；"
							+ "插入 normal_orders（order_class=excard、receipt_type=ziti、total_fee=0，创建后置 DONE/PAYED）、order_associations、normal_orders_items；"
							+ "user_discount.status 10→2；插入 user_discount_logs（used_status=consume、used_order=order_id、shop_name）；"
							+ "延时 300s 调度 SendPayOrdersRemindRunner（当前为日志 stub）；发布 NormalOrderAddSpringEvent 与 OrderProcessLogSpringEvent（订单核销）；"
							+ "类级 @ShopLog 于非 GET 完成后写操作员日志。",
			operationId = "card.consume",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "兑换券核销入参（@FlexibleBody；仅 code 与 distributor_id 被读取；query/form 与 JSON body 合并，body 覆盖）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = DiscountCardConsumeBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "consume",
														summary = "按核销码 + 店铺核销",
														value = "{\"code\":\"123-0305419896\",\"distributor_id\":\"1\"}"),
												@ExampleObject(
														name = "consume-no-shop",
														summary = "不传店铺（券面 rel_distributor_ids 为空串时匹配 0/空）",
														value = "{\"code\":\"123-0305419896\"}")
											})))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 五形态：成功 → 标准 ApiResult data={status:true,order_info}；"
								+ "软失败 → 标准 ApiResult data={status:false,message,distributors}（业务码仍 200）；"
								+ "code 校验失败（专属 Advice）→ {data:{message:\"code 错误\",status_code:422}}；"
								+ "券行不存在/状态非 10（全局 Dingo）→ {data:{message:\"核销码不存在或有误，请检查\",status_code:422}}；"
								+ "@Activated 失败 → {data:{message,status_code:500,code}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													DiscountCardConsumeSuccessEnvelopeDoc.class,
													DiscountCardConsumeSoftFailDoc.class,
													DiscountCardConsumeCodeFailDoc.class,
													DiscountCardConsumeBizFailEnvelopeDoc.class,
													DiscountCardConsumeActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "核销成功（生成 excard 订单并置 DONE/PAYED）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true,\"order_info\":{"
															+ "\"order_id\":2026120200001,\"company_id\":38,\"pay_type\":\"\","
															+ "\"items\":[{\"item_id\":6938,\"item_name\":\"兑换商品\","
															+ "\"pic\":\"https://cdn.example.com/item.png\",\"item_spec_desc\":\"\",\"num\":1}]}}}"),
									@ExampleObject(
											name = "soft-fail-shop",
											summary = "店铺错误软失败（is_all 分支：首位平台自营占位行 + 普通店铺行）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":false,"
															+ "\"message\":\"兑换券核销失败，店铺错误\",\"distributors\":{\"list\":["
															+ "{\"distributor_id\":0,\"company_id\":38,\"name\":\"平台自营\",\"logo\":\"\","
															+ "\"shop_code\":\"\",\"hour\":\"\",\"mobile\":\"\",\"contract_phone\":\"\","
															+ "\"contact\":\"\",\"store_name\":\"平台自营\",\"store_address\":\"\",\"is_center\":true,"
															+ "\"shop_id\":0,\"is_distributor\":true,\"address\":null,\"house_number\":null,"
															+ "\"first_letter\":\"\",\"auto_sync_goods\":false,\"banner\":null,\"is_valid\":\"true\","
															+ "\"lng\":null,\"lat\":null,\"child_count\":0,\"is_default\":0,\"is_audit_goods\":false,"
															+ "\"is_ziti\":false,\"is_platform_store_buy\":false,\"regions_id\":null,\"regions\":null,"
															+ "\"is_domestic\":1,\"is_direct_store\":1,\"province\":null,\"is_delivery\":true,"
															+ "\"city\":null,\"area\":null,\"created\":null,\"updated\":null,"
															+ "\"wechat_work_department_id\":0,\"distributor_self\":0,\"regionauth_id\":0,"
															+ "\"is_open\":\"false\",\"rate\":null,\"is_dada\":null,\"business\":null,"
															+ "\"dada_shop_create\":null,\"shansong_shop_create\":null,\"shansong_store_id\":null,"
															+ "\"introduce\":null,\"merchant_id\":0,\"distribution_type\":0,"
															+ "\"is_require_subdistrict\":false,\"is_require_building\":false,\"delivery_distance\":0,"
															+ "\"offline_aftersales\":0,\"offline_aftersales_self\":0,"
															+ "\"offline_aftersales_distributor_id\":null,\"offline_aftersales_other\":0,"
															+ "\"is_self_delivery\":false,\"freight_time\":2,\"is_refund_freight\":0,"
															+ "\"wdt_shop_no\":null,\"wdt_shop_id\":0,\"jst_shop_id\":0,\"kuaizhen_store_id\":0,"
															+ "\"open_divided\":0,\"payment_subject\":0,\"distributor_category_id\":0,"
															+ "\"review_status\":false,\"dealer_id\":0,\"split_ledger_info\":null,"
															+ "\"bspay_split_ledger_info\":null,\"is_open_salesman\":false,\"show_salesperson\":1,"
															+ "\"fixed_salesperson_qrcode_url\":null},"
															+ "{\"address\":\"某某路1号\",\"name\":\"旗舰店\",\"shop_code\":\"S001\","
															+ "\"mobile\":\"13800000000\",\"contact\":\"张三\",\"distributor_id\":1,"
															+ "\"logo\":\"https://cdn.example.com/logo.png\",\"hour\":\"09:00-18:00\","
															+ "\"parent_distributor_id\":0,\"lng\":\"121.47\",\"lat\":\"31.23\","
															+ "\"is_distributor\":true,\"is_default\":false}],\"total_count\":2}}}"),
									@ExampleObject(
											name = "soft-fail-empty",
											summary = "兑换码错误软失败（券模板不存在 → 空店铺列表）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":false,\"message\":\"兑换码错误\","
															+ "\"distributors\":{\"list\":[],\"total_count\":0}}}"),
									@ExampleObject(
											name = "code-fail",
											summary = "code 缺失/格式错误（包装 422，无 errors）",
											value = "{\"data\":{\"message\":\"code 错误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "biz-code-not-found",
											summary = "券行不存在/状态非 10（软失败重抛，包装 422）",
											value = "{\"data\":{\"message\":\"核销码不存在或有误，请检查\",\"status_code\":422}}"),
									@ExampleObject(
											name = "activated-not-active",
											summary = "@Activated 未激活（包装 500+400002）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":500,\"code\":400002}}"),
									@ExampleObject(
											name = "activated-no-permission",
											summary = "@Activated 菜单权限（包装 500+400500，需开启 check-superadmin-permission）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【card.consume】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器/拦截器缺失/非法 Authorization 或过期/黑名单 → Dingo 信封 {data:{message,status_code:401}}；"
								+ "方法内 JWT 属性缺失/空或 company_id 非 Number/≤0 → UnauthorizedException，unauthorized=true → 包装信封"
								+ " {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysAuthFailDingoEnvelopeDoc.class,
													CompanysAuthFailWrappedEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "bad-credentials",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "expired",
											value = "{\"data\":{\"message\":\"登录验证错误\",\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（过滤器/拦截器 writeForbidden，标准 ApiResult 无 data）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"用户信息错误，checkUserAuth\"}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案（事务回滚）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "card.consume")
	@PostMapping(value = "/discountcard/consume", name = "兑换券核销")
	public ResponseEntity<ApiResult<Map<String, Object>>> consumeExCard(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> jwtMap) || jwtMap.isEmpty()) {
			throw new UnauthorizedException("未登录");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> operatorJwt = (Map<String, Object>) raw;
		Object companyIdRaw = operatorJwt.get("company_id");
		if (!(companyIdRaw instanceof Number) || ((Number) companyIdRaw).longValue() <= 0L) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = ((Number) companyIdRaw).longValue();
		Map<String, Object> merged = discountCardConsumeExCardRequestMergeService.merge(request, body);
		Object codeObj = merged.get("code");
		String rawCode = codeObj == null ? "" : codeObj.toString().trim();
		if (rawCode.isEmpty()) {
			throw new BadRequestException("code 错误");
		}
		ConsumeExCardCodeParser.Parsed parsed = consumeExCardCodeParser.parse(rawCode);
		Object distributorRaw = merged.get("distributor_id");
		try {
			Map<String, Object> orderData = discountCardConsumeExCardFacadeService.consume(
					request, companyId, parsed.userCardId(), parsed.verifySegment(), distributorRaw, operatorJwt);
			return ResponseEntity.ok(ApiResult.ok(Map.of("status", true, "order_info", orderData)));
		} catch (ResourceException e) {
			Map<String, Object> distributors = discountCardConsumeExCardFacadeService.buildSoftFailDistributors(
					request, companyId, parsed.userCardId(), operatorJwt, e);
			return ResponseEntity.ok(ApiResult.ok(Map.of(
					"status", false,
					"message", e.getMessage(),
					"distributors", distributors)));
		}
	}
}
