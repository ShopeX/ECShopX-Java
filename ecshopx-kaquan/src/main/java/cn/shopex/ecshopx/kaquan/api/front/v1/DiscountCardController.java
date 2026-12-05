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
import cn.shopex.ecshopx.common.annotation.FrontNoAuth;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.discount.DiscountCardKaquanDetailLoadService;
import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.common.web.H5FrontAuthAttributes;
import cn.shopex.ecshopx.kaquan.service.discount.DiscountCardDetailListService;
import cn.shopex.ecshopx.kaquan.service.discount.DiscountCardWxappGetCardListService;
import cn.shopex.ecshopx.kaquan.service.discount.dto.WxappGetCardListParams;
import cn.shopex.ecshopx.kaquan.api.front.v1.doc.KaquanFrontCardDetailSuccessEnvelopeDoc;
import cn.shopex.ecshopx.kaquan.api.front.v1.doc.KaquanFrontCardListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.kaquan.api.front.v1.doc.KaquanFrontCardDetailBizFailEnvelopeDoc;
import cn.shopex.ecshopx.kaquan.api.front.v1.doc.KaquanFrontCardDetailParam400EnvelopeDoc;
import cn.shopex.ecshopx.espier.api.front.v1.doc.EspierFrontUnauthorizedDingoEnvelopeDoc;
import cn.shopex.ecshopx.espier.api.front.v1.doc.EspierFrontDisabled403EnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_400,
		unauthorized = true,
		notFound = false)
@Tag(name = "H5-卡券模板", description = "卡券列表/详情（kaquan discount card front）")
@RestController("kaquanDiscountCardFrontV1")
@RequestMapping("/api/v1/h5app")
public class DiscountCardController {

	private static final String MSG_H5_COMPANY_CONTEXT_INVALID = "删除卡券失败，信息有误";

	private final DiscountCardKaquanDetailLoadService discountCardKaquanDetailLoadService;
	private final DiscountCardDetailListService discountCardDetailListService;
	private final DiscountCardWxappGetCardListService discountCardWxappGetCardListService;

	public DiscountCardController(
			DiscountCardKaquanDetailLoadService discountCardKaquanDetailLoadService,
			DiscountCardDetailListService discountCardDetailListService,
			DiscountCardWxappGetCardListService discountCardWxappGetCardListService) {
		this.discountCardKaquanDetailLoadService = discountCardKaquanDetailLoadService;
		this.discountCardDetailListService = discountCardDetailListService;
		this.discountCardWxappGetCardListService = discountCardWxappGetCardListService;
	}

	@Operation(
			summary = "卡券列表",
			description =
					"鉴权面公开：**方法级 @FrontNoAuth**（security=[]；匿名可访问但须解析 company_id）。公司解析链（FrontNoAuthInterceptor）："
							+ "Bearer H5 JWT（不检查 disabled，无效静默降级匿名）→ query appid / header authorizer-appid → 固定系统公司 → query company_id → Origin 域名；"
							+ "全失败或 company 属性非正 → UnauthorizedException → 类级 unauthorized=true → **真实 401 Dingo 401001**（固定文案）。"
							+ "登录态可选：claims.user_id>0 → 过滤定向券（grade_ids/vip_grade_ids LIKE 或不限会员券）+ 按已领取排序（过期/已领完排后）+ 行加 user_get_num/ifget/gameOver/numNull；"
							+ "claims.grade_id>0 参与会员等级匹配；付费会员 vip_grade_id 经 userVipGradeGet 查询。"
							+ "过滤：card_type 缺省 [cash,discount,new_gift,money]（单值透传）；end_date **任意非空值即加 end_date≥now 过滤**（值本身不解析）；"
							+ "distributor_id 空/undefined 忽略、all 不过滤、0 → 仅平台券（库 \",\"）、>0 → LIKE \",id,\"（非 platform 产品模式另含 use_all_shops=1；非整数忽略）；"
							+ "receive=1 恒过滤（card_id 命中时移除）；work_userid（缺省读 userWorkId）非空 → coupon_type=guide 否则 mall；"
							+ "item_id → 商品范围解析（SKU/SPU 展开 + 标签 ≤100 + 分类 + 品牌 + 反选剔除；解析空 → 空列表）；card_id CSV 宽松 Long（非法段忽略）。"
							+ "恒过滤 quantity≥0 + 有效期 OR（new_gift 按 kq_status/发放窗口；其余 end_date≥now 或 fixed_term>0 且 end_date=0）。"
							+ "分页 page_no≥1 归一；page_size≤0 → 空列表仍返回 total。**类型绑定失败（page_no/page_size/item_id 非数值）→ Spring 框架 400，非本契约信封**。"
							+ "行=基础 72 键（tag_ids/brand_ids CSV 原文；FIX_TERM/LONG 日期改写；金额分原值不布尔化）+ get_num/use_num/date_status/button_status/"
							+ "distributor_list/distributor_info（0 → 平台自营占位 73 键；>0 → 4 键简要或空）+ 登录/导购条件键。total_count/pagers.total 均**字符串**。只读，无副作用。",
			operationId = "h5app.wxapp.kaquan.cardlist.get",
			parameters = {
				@Parameter(name = "page_no", in = ParameterIn.QUERY,
						description = "页码（缺省 1；<1 归一为 1；非数值 → 框架 400）", example = "1",
						schema = @Schema(type = "integer", defaultValue = "1")),
				@Parameter(name = "page_size", in = ParameterIn.QUERY,
						description = "每页条数（缺省 8；≤0 → 空列表仍返回 total；非数值 → 框架 400）", example = "8",
						schema = @Schema(type = "integer", defaultValue = "8")),
				@Parameter(name = "card_type", in = ParameterIn.QUERY,
						description = "卡券类型单值（cash/discount/new_gift/money；缺省四类全查）", example = "cash",
						schema = @Schema(type = "string")),
				@Parameter(name = "end_date", in = ParameterIn.QUERY,
						description = "任意非空值即启用「未过期」过滤（end_date≥now；值本身不解析）", example = "1",
						schema = @Schema(type = "string")),
				@Parameter(name = "distributor_id", in = ParameterIn.QUERY,
						description = "店铺筛选（空/undefined 忽略；all 不过滤；0 仅平台券；>0 按 \",id,\" LIKE；非整数忽略）", example = "0",
						schema = @Schema(type = "string")),
				@Parameter(name = "item_id", in = ParameterIn.QUERY,
						description = "商品 id（SKU/SPU；触发商品范围解析：标签/分类/品牌/反选；解析空 → 空列表；非数值 → 框架 400）", example = "6938",
						schema = @Schema(type = "integer", format = "int64")),
				@Parameter(name = "card_id", in = ParameterIn.QUERY,
						description = "卡券 id CSV（宽松 Long，非法段忽略；命中时移除 receive=1 过滤，可查不可领取券）", example = "1,2",
						schema = @Schema(type = "string")),
				@Parameter(name = "work_userid", in = ParameterIn.QUERY,
						description = "导购企微 userid（非空 → coupon_type=guide + 行加 salesperson_get_num）", example = "WoShiXiaoShou",
						schema = @Schema(type = "string")),
				@Parameter(name = "userWorkId", in = ParameterIn.QUERY,
						description = "导购 userid 别名（work_userid 空白时读取）",
						schema = @Schema(type = "string")),
				@Parameter(name = "appid", in = ParameterIn.QUERY,
						description = "匿名公司解析①：小程序授权方 appid（缺省读 header authorizer-appid；有值查不到公司 → 401）",
						example = "wx1234567890abcdef", schema = @Schema(type = "string")),
				@Parameter(name = "company_id", in = ParameterIn.QUERY,
						description = "匿名公司解析③：公司 id 兜底（正整数；appid 与固定系统公司均未命中时读取）", example = "38",
						schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data={total_count(字符串),pagers:{total},list}（行键集见 KaquanFrontCardListRow；example 节选）。无命中 → total_count=\"0\",list=[]。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = KaquanFrontCardListSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success-anonymous",
											summary = "匿名列表（平台券行节选；无登录态条件键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":\"1\",\"pagers\":{\"total\":\"1\"},"
															+ "\"list\":[{\"card_id\":1,\"company_id\":38,\"card_type\":\"cash\",\"title\":\"满减券\","
															+ "\"date_type\":\"DATE_TYPE_FIX_TIME_RANGE\",\"begin_date\":1780848000,\"end_date\":1783526400,"
															+ "\"begin_time\":1780848000,\"end_time\":1783526400,\"discount\":0,"
															+ "\"least_cost\":10000,\"reduce_cost\":1000,\"most_cost\":99999900,\"quantity\":100,"
															+ "\"get_limit\":1,\"receive\":\"1\",\"can_share\":1,\"tag_ids\":\",1,2,\",\"brand_ids\":\"\","
															+ "\"time_limit\":null,\"get_num\":3,\"use_num\":1,\"date_status\":2,"
															+ "\"button_status\":{\"label\":\"get\",\"text\":\"领取\"},"
															+ "\"source_type\":\"admin\",\"source_id\":0,\"distributor_id\":0,"
															+ "\"distributor_list\":[{\"distributor_id\":0,\"company_id\":38,\"name\":\"平台自营\",\"logo\":\"\",\"store_name\":\"平台自营\"}],"
															+ "\"distributor_info\":{\"distributor_id\":0,\"company_id\":38,\"name\":\"平台自营\",\"logo\":\"\",\"store_name\":\"平台自营\"}}]}}"),
									@ExampleObject(
											name = "success-logged-in",
											summary = "登录态（行节选；已领完+过期标记）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":\"1\",\"pagers\":{\"total\":\"1\"},"
															+ "\"list\":[{\"card_id\":2,\"card_type\":\"cash\",\"title\":\"全场券\",\"quantity\":10,"
															+ "\"get_limit\":1,\"get_num\":10,\"use_num\":2,\"date_status\":3,"
															+ "\"end_date\":1780000000,\"user_get_num\":1,\"ifget\":1,\"gameOver\":1,\"numNull\":1,"
															+ "\"button_status\":{\"label\":\"get_invalid\",\"text\":\"已领取\"},"
															+ "\"source_type\":\"distributor\",\"source_id\":9,\"distributor_id\":9,"
															+ "\"distributor_list\":[{\"distributor_id\":\"9\",\"company_id\":\"38\",\"logo\":\"\",\"name\":\"旗舰店\"}],"
															+ "\"distributor_info\":{\"distributor_id\":\"9\",\"company_id\":\"38\",\"logo\":\"\",\"name\":\"旗舰店\"}}]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无命中（空列表）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":\"0\",\"pagers\":{\"total\":\"0\"},\"list\":[]}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：拦截器匿名公司解析全失败直写，或参数对象 company 属性缺陷 → 类级 unauthorized=true → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EspierFrontUnauthorizedDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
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
	@SecurityRequirements
	@FrontNoAuth
	@GetMapping(value = "/wxapp/getCardList", name = "卡券列表")
	public ResponseEntity<ApiResult<Map<String, Object>>> getDiscountCardList(
			HttpServletRequest request,
			@RequestParam(value = "page_no", required = false, defaultValue = "1") int pageNo,
			@RequestParam(value = "page_size", required = false, defaultValue = "8") int pageSize,
			@RequestParam(value = "card_type", required = false) String cardType,
			@RequestParam(value = "end_date", required = false) String endDate,
			@RequestParam(value = "distributor_id", required = false) String distributorId,
			@RequestParam(value = "item_id", required = false) Long itemId,
			@RequestParam(value = "card_id", required = false) String cardIdCsv,
			@RequestParam(value = "work_userid", required = false) String workUserid,
			@RequestParam(value = "userWorkId", required = false) String userWorkId) {
		WxappGetCardListParams params = WxappGetCardListParams.fromRequest(
				request, pageNo, pageSize, cardType, endDate, distributorId, itemId, cardIdCsv, workUserid, userWorkId);
		Map<String, Object> data = discountCardWxappGetCardListService.build(params);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "卡券详情",
			description =
					"鉴权面 front：**方法级 @FrontAuth**（拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；claims.disabled → 真实 403 Dingo 403001）；"
							+ "company 属性非 Number/非数字串/≤0 → ResourceException「删除卡券失败，信息有误」（源码原文文案）→ HTTP 200 嵌入 422。"
							+ "path cardId 必填整数串（正则 ^-?\\d+$，负数可通过；空白/非整数/超 Long 范围 → BadRequest「获取卡券的详细信息出错.」，"
							+ "类级 DINGO_400 → **HTTP 200 嵌入 400，无 errors 键**——专属 Advice 仅绑定 admin Controller，front 不适用）。"
							+ "查询：loadDetailForAdmin(companyId, cardId, \"\")——**不按店铺过滤**；查无 → Resource「该优惠券已失效」→ 嵌入 422。"
							+ "成功 data=加载器聚合 83 键（基础行 snake_case 移除 distributor_id + rel_distributor_ids/distributor_info/use_all_distributor/"
							+ "rel_item_ids/itemTreeLists(SKU 树)/use_all_items/rel_category_ids/item_category/rel_tag_ids/tag_list/rel_brand_ids/brand_list/is_active 等；"
							+ "title/description 多语言覆盖；can_share/can_give_friend/receive 布尔化、can_use_with_other_discount 字符串、use_all_shops 三态、use_scenes 多值归一 QUICK）；"
							+ "控制器**移除 user_tag_ids**；**无 admin 展示层转换**：discount/least_cost/reduce_cost/most_cost 库存原值（分/百分比，不转元不转折数）、"
							+ "time_limit 保留解码列表或 null、begin_time/end_time=begin_date/end_date 原值、无 days/time_limit_type/time_limit_date 派生键。只读，无副作用。",
			operationId = "h5app.wxapp.kaquan.carddetail.get",
			parameters = {
				@Parameter(name = "cardId", in = ParameterIn.PATH, required = true,
						description = "卡券模板 ID（整数串 ^-?\\d+$，负数可通过；空白/非整数/超 Long → 嵌入 400；查无 → 嵌入 422 该优惠券已失效）",
						example = "1", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 三形态：成功 → 标准 ApiResult data=83 键详情（example 节选，完整键集见 KaquanFrontCardDetailData）；"
								+ "cardId 校验失败 → {data:{message:获取卡券的详细信息出错.,status_code:400}}（无 errors）；"
								+ "查无卡券/company 属性缺陷 → {data:{message,status_code:422}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													KaquanFrontCardDetailSuccessEnvelopeDoc.class,
													KaquanFrontCardDetailParam400EnvelopeDoc.class,
													KaquanFrontCardDetailBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "查询成功（节选；金额分原值，无展示层转换）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{"
															+ "\"card_id\":1,\"company_id\":38,\"card_type\":\"cash\",\"title\":\"满减券\","
															+ "\"color\":\"Color010\",\"description\":\"满100减10，全场通用\","
															+ "\"date_type\":\"DATE_TYPE_FIX_TIME_RANGE\",\"begin_date\":1780848000,"
															+ "\"end_date\":1783526400,\"begin_time\":1780848000,\"end_time\":1783526400,"
															+ "\"fixed_term\":0,\"discount\":0,\"least_cost\":10000,"
															+ "\"reduce_cost\":1000,\"most_cost\":99999900,\"quantity\":100,"
															+ "\"use_platform\":\"mall\",\"use_all_shops\":\"false\",\"rel_shops_ids\":[],"
															+ "\"use_scenes\":\"ONLINE\",\"receive\":true,\"can_share\":false,"
															+ "\"can_give_friend\":false,\"can_use_with_other_discount\":\"false\","
															+ "\"time_limit\":[{\"type\":\"MONDAY\",\"begin_hour\":\"9\",\"begin_minute\":\"0\",\"end_hour\":\"18\",\"end_minute\":\"0\"}],"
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
															+ "\"use_all_items\":\"false\",\"is_active\":false,"
															+ "\"created\":1780848000,\"updated\":1780848000}}"),
									@ExampleObject(
											name = "success-all-shops",
											summary = "全店铺/全场商品券（节选；time_limit 空 → null）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"card_id\":2,\"company_id\":38,"
															+ "\"card_type\":\"cash\",\"title\":\"全场券\",\"rel_distributor_ids\":null,"
															+ "\"distributor_info\":[],\"use_all_distributor\":true,\"rel_item_ids\":[],"
															+ "\"use_all_items\":\"true\",\"is_active\":false,\"time_limit\":null,"
															+ "\"begin_time\":1780848000,\"end_time\":1783526400,"
															+ "\"discount\":0,\"least_cost\":0,\"reduce_cost\":0,\"most_cost\":0}}"),
									@ExampleObject(
											name = "fail-card-id",
											summary = "cardId 非整数（嵌入 400，无 errors 键）",
											value = "{\"data\":{\"message\":\"获取卡券的详细信息出错.\",\"status_code\":400}}"),
									@ExampleObject(
											name = "fail-coupon-invalid",
											summary = "查无卡券（嵌入 422）",
											value = "{\"data\":{\"message\":\"该优惠券已失效\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-company-context",
											summary = "company 属性缺陷（嵌入 422，源码原文文案）",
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
	@FrontAuth
	@GetMapping(value = "/wxapp/getCardDetail/{cardId}", name = "卡券详情")
	public ResponseEntity<ApiResult<Map<String, Object>>> getDiscountCardDetail(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @PathVariable("cardId") String cardId) {
		long companyId = parsePositiveCompanyIdFromRequestOrThrow(request);
		discountCardDetailListService.validateCardIdForAdminDetail(cardId);
		String cardIdTrimmed = cardId.trim();
		Map<String, Object> result =
				discountCardKaquanDetailLoadService.loadDetailForAdmin(companyId, cardIdTrimmed, "");
		result.remove("user_tag_ids");
		return ResponseEntity.ok(ApiResult.ok(result));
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
				throw new ResourceException(MSG_H5_COMPANY_CONTEXT_INVALID);
			}
		} else {
			throw new ResourceException(MSG_H5_COMPANY_CONTEXT_INVALID);
		}
		if (companyId <= 0L) {
			throw new ResourceException(MSG_H5_COMPANY_CONTEXT_INVALID);
		}
		return companyId;
	}
}
