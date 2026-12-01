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

package cn.shopex.ecshopx.goods.api.admin.v1;

import cn.shopex.ecshopx.common.annotation.Activated;
import cn.shopex.ecshopx.common.annotation.AdminAuth;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.ShopLog;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.common.config.LangueProperties;
import cn.shopex.ecshopx.common.web.locale.RequestLangTag;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailWrappedEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.espier.security.OperatorJwtAuthenticationFilter;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsMemberPriceListActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsMemberPriceListBizFailEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsMemberPriceListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsMemberPriceSaveActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsMemberPriceSaveBizFailEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsMemberPriceSaveBodyDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsMemberPriceSaveSuccessEnvelopeDoc;
import cn.shopex.ecshopx.goods.service.memberprice.MemberPriceListQueryService;
import cn.shopex.ecshopx.goods.service.memberprice.MemberPriceSaveService;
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
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_422,
		unauthorized = true,
		notFound = true
)
@AdminAuth
@ShopLog
@Tag(name = "管理端-会员价", description = "商品会员价列表与保存（goods memberprice）")
@RestController("goodsAdminV1MemberPrice")
@RequestMapping("/api/v1/goods/memberprice")
public class MemberPriceController {

	private final MemberPriceSaveService memberPriceSaveService;
	private final MemberPriceListQueryService memberPriceListQueryService;
	private final LangueProperties langueProperties;

	public MemberPriceController(MemberPriceSaveService memberPriceSaveService,
			MemberPriceListQueryService memberPriceListQueryService,
			LangueProperties langueProperties) {
		this.memberPriceSaveService = memberPriceSaveService;
		this.memberPriceListQueryService = memberPriceListQueryService;
		this.langueProperties = langueProperties;
	}

	@Operation(
			summary = "保存会员价",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封 {data:{message,status_code:401}}；"
							+ "checkUserAuth 失败 → 真实 403 plain）；方法内 JWT 属性缺失或 company_id 缺失/非数字"
							+ "（AdminGoodsUploadRequestMerge.readRequiredLong 抛 UnauthorizedException「未登录」），类级 @DingoResponse(unauthorized=true) → "
							+ "真实 401 包装信封 {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}（原文案不透出）。"
							+ "请求体 @FlexibleBody Map（操作级 requestBody 声明，参数 hidden）：application/json 时 query + body 合并（body 覆盖同名键），"
							+ "非 JSON 有 body 取 body、无 body 取 query；Activated 选店 distributor_id 注入 merged（本端点不读取）。"
							+ "item_id/mprice 必填非空白（否则 → 包装 422「商品ID必填」/「会员价必填」）；**item_id 仅校验，不参与写入**——实际 SKU 范围取 mprice JSON 的正整数键。"
							+ "mprice 须为非空 JSON 对象：{\"<item_id>\":{\"grade\":{\"<等级ID>\":元值},\"vipGrade\":{\"<VIP等级ID>\":元值},\"start_num\":可选正数}}；"
							+ "非法 JSON/非对象/空对象/值非对象/grade・vipGrade 缺失/元值非法/溢出 → 包装 422「会员价数据有误」；"
							+ "键 SKU 本公司行不存在 → 包装 422「商品不存在」；元值 ≤0 → 包装 422「会员价必须大于0」；null/空白元值 → 存 \"0\"；"
							+ "元值 ×100 HALF_UP 转分；高于总部销售价 → 包装 422「会员价格不能比销售价高」；"
							+ "高于门店非共享库存销售价 → 包装 422「会员价格不能比门店销售价高（店铺号：{shopCode}）」；插入行数≠1 → 包装 422「保存会员价失败」。"
							+ "**业务失败统一经 GoodsAdminV1ExceptionAdvice（HIGHEST_PRECEDENCE）包装为 HTTP 200 {data:{message,status_code[,code]}}，无真实 400/422**"
							+ "（类级 Dingo resource=DINGO/badRequest=DINGO_422 的 GlobalExceptionHandler 分支同形态，但 Advice 优先）；"
							+ "@Activated(goods.member.price) 失败 → 500 + 业务码"
							+ "（400002 激活/店铺越权/权限信息 / 42014 未绑定角色 / 400500 菜单权限，需 common.check-superadmin-permission=true）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data:{status:true}}**。"
							+ "副作用（事务）：先删 member_price（company_id + mprice 键 item_id 集）后逐 SKU 插入（mprice 转分编码存储）；"
							+ "start_num 正数 ≤int max 时更新 items.start_num；提交后搜索索引 upsert 扇出；类级 @ShopLog 于非 GET 完成后写操作员日志。",
			operationId = "goods.member.price",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "保存会员价入参（@FlexibleBody；item_id/mprice 必填；mprice JSON 键为 SKU item_id；JSON 时同名 query 键被 body 覆盖）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = GoodsMemberPriceSaveBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "single-sku",
														summary = "单 SKU 双桶会员价（元值）",
														value =
																"{\"item_id\":\"101\",\"mprice\":\"{\\\"101\\\":{\\\"grade\\\":{\\\"2\\\":\\\"85.00\\\"},"
																		+ "\\\"vipGrade\\\":{\\\"1\\\":\\\"90.00\\\"}}}\"}"),
												@ExampleObject(
														name = "multi-sku-start-num",
														summary = "多 SKU + 起订量",
														value =
																"{\"item_id\":\"101\",\"mprice\":\"{\\\"101\\\":{\\\"grade\\\":{\\\"2\\\":85},\\\"vipGrade\\\":{\\\"1\\\":90},\\\"start_num\\\":2},"
																		+ "\\\"102\\\":{\\\"grade\\\":{\\\"2\\\":\\\"\\\"},\\\"vipGrade\\\":{\\\"1\\\":null}}}\"}")
											})))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 三形态：成功 → 标准 ApiResult data={status:true}；业务/参数失败（GoodsAdminV1ExceptionAdvice）→ {data:{message,status_code:422}}；"
								+ "@Activated 失败 → {data:{message,status_code:500,code}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													GoodsMemberPriceSaveSuccessEnvelopeDoc.class,
													GoodsMemberPriceSaveBizFailEnvelopeDoc.class,
													GoodsMemberPriceSaveActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "保存成功",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "biz-item-id-required",
											summary = "item_id 空白（包装 422）",
											value = "{\"data\":{\"message\":\"商品ID必填\",\"status_code\":422}}"),
									@ExampleObject(
											name = "biz-mprice-required",
											summary = "mprice 空白（包装 422）",
											value = "{\"data\":{\"message\":\"会员价必填\",\"status_code\":422}}"),
									@ExampleObject(
											name = "biz-mprice-invalid",
											summary = "mprice 结构/元值非法（包装 422）",
											value = "{\"data\":{\"message\":\"会员价数据有误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "biz-not-exist",
											summary = "mprice 键 SKU 不存在（包装 422）",
											value = "{\"data\":{\"message\":\"商品不存在\",\"status_code\":422}}"),
									@ExampleObject(
											name = "biz-price-positive",
											summary = "会员价≤0（包装 422）",
											value = "{\"data\":{\"message\":\"会员价必须大于0\",\"status_code\":422}}"),
									@ExampleObject(
											name = "biz-above-sale",
											summary = "高于总部销售价（包装 422）",
											value = "{\"data\":{\"message\":\"会员价格不能比销售价高\",\"status_code\":422}}"),
									@ExampleObject(
											name = "biz-above-shop-sale",
											summary = "高于门店销售价（包装 422）",
											value = "{\"data\":{\"message\":\"会员价格不能比门店销售价高（店铺号：SH001）\",\"status_code\":422}}"),
									@ExampleObject(
											name = "activated-not-active",
											summary = "@Activated 未激活（包装 500+400002）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":500,\"code\":400002}}"),
									@ExampleObject(
											name = "activated-no-permission",
											summary = "@Activated 菜单权限（包装 500+400500，需开启 check-superadmin-permission）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【goods.member.price】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器/拦截器缺失/非法 Authorization 或过期/黑名单 → Dingo 信封 {data:{message,status_code:401}}；"
								+ "方法内 JWT 属性缺失或 company_id 缺失/非数字 → UnauthorizedException，类级 unauthorized=true → 包装信封 {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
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
	@Activated(routeAlias = "goods.member.price")
	@PostMapping(value = "/save", name = "保存会员价")
	public ResponseEntity<ApiResult<Map<String, Object>>> saveMemberPrice(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Map<String, Object> input = AdminGoodsUploadRequestMerge.mergeInputLikeFlexibleResolver(request, body);
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = AdminGoodsUploadRequestMerge.readRequiredLong(ud, "company_id");
		String itemIdStr = requireNonBlankParam(input, "item_id", "商品ID必填");
		String mpriceStr = requireNonBlankParam(input, "mprice", "会员价必填");
		memberPriceSaveService.saveMemberPrice(companyId, itemIdStr, mpriceStr);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", true)));
	}

	@Operation(
			summary = "会员价列表",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封 {data:{message,status_code:401}}；"
							+ "checkUserAuth 失败 → 真实 403 plain）；方法内 JWT 属性缺失 → UnauthorizedException「未登录」，"
							+ "类级 @DingoResponse(unauthorized=true) → 真实 401 包装信封 {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}（原文案不透出）。"
							+ "路径 item_id：空白/非数字/<1 → 包装 422「商品ID无效」；JWT 属性缺失或 company_id 缺失/非数字"
							+ "（AdminGoodsUploadRequestMerge.readRequiredLong 抛 UnauthorizedException「未登录」）→ 真实 401 包装信封（见 401）。"
							+ "本公司行不存在 → 包装 422「商品获取失败」。"
							+ "**业务失败统一经 GoodsAdminV1ExceptionAdvice（HIGHEST_PRECEDENCE）包装为 HTTP 200 {data:{message,status_code[,code]}}，无真实 400/422**"
							+ "（类级 Dingo resource=DINGO/badRequest=DINGO_422 的 GlobalExceptionHandler 分支同形态，但 Advice 优先）；"
							+ "@Activated(goods.items.detail，与商品详情共用别名) 失败 → 500 + 业务码"
							+ "（400002 激活/店铺越权/权限信息 / 42014 未绑定角色 / 400500 菜单权限，需 common.check-superadmin-permission=true）。"
							+ "多规格（nospec false/0）按 default_item_id=item_id 取全部 SKU；单规格按 item_id；不分页。"
							+ "行 = toRow 标准行 + default_item_id 归一（缺省/null/0/非数字 → item_id）+ 富化（tagList/distributor_name/operator_name/supplier_name/"
							+ "commission_ratio/itemMainCatName/item_cat_id/itemCatName/promotion_activity/activity_price/type_labels/多语言 item_name・brief・intro）"
							+ "+ 药品条件键 + item_spec/item_spec_desc + memberGrade（vipGrade/grade 两桶，动态键为等级 ID 字符串，"
							+ "cell 键 vip_grade_id/grade_name[/lv_type]/mprice；mprice 缺省 \"\"，已配置会员价由 mprice JSON 回填）；见 GoodsMemberPriceListRow。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data:{total_count,list}}**。只读，无写库。",
			operationId = "goods.member.price.list",
			parameters = {
				@Parameter(name = "country_code", in = ParameterIn.QUERY, description = "语言标签（可选；多语言覆盖 item_name/brief/intro；缺省回落 Accept-Language/zh-CN）", example = "zh-CN"),
				@Parameter(name = "Accept-Language", in = ParameterIn.HEADER, description = "语言回落（可选；query country_code 缺失时生效）", example = "zh-CN")
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 三形态：成功 → 标准 ApiResult data={total_count,list}（行含 memberGrade）；"
								+ "业务/参数失败（GoodsAdminV1ExceptionAdvice）→ {data:{message,status_code:422}}；@Activated 失败 → {data:{message,status_code:500,code}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													GoodsMemberPriceListSuccessEnvelopeDoc.class,
													GoodsMemberPriceListBizFailEnvelopeDoc.class,
													GoodsMemberPriceListActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "有命中（行仅示意部分键，全量见 GoodsMemberPriceListRow）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,"
															+ "\"list\":[{\"item_id\":101,\"goods_id\":11,\"item_name\":\"口罩\",\"price\":10000,"
															+ "\"store\":100,\"nospec\":true,\"default_item_id\":101,\"item_type\":\"normal\","
															+ "\"item_spec\":[],\"item_spec_desc\":\"\",\"tagList\":[],\"type_labels\":[],"
															+ "\"memberGrade\":{\"vipGrade\":{\"1\":{\"vip_grade_id\":1,\"grade_name\":\"VIP1\",\"lv_type\":1,\"mprice\":\"9000\"}},"
															+ "\"grade\":{\"2\":{\"vip_grade_id\":2,\"grade_name\":\"银卡\",\"mprice\":\"\"}}}}]}}"),
									@ExampleObject(
											name = "biz-item-id",
											summary = "item_id 空白/非数字/<1（包装 422）",
											value = "{\"data\":{\"message\":\"商品ID无效\",\"status_code\":422}}"),
									@ExampleObject(
											name = "biz-not-exist",
											summary = "本公司行不存在（包装 422）",
											value = "{\"data\":{\"message\":\"商品获取失败\",\"status_code\":422}}"),
									@ExampleObject(
											name = "activated-not-active",
											summary = "@Activated 未激活（包装 500+400002）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":500,\"code\":400002}}"),
									@ExampleObject(
											name = "activated-no-permission",
											summary = "@Activated 菜单权限（包装 500+400500，需开启 check-superadmin-permission）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【goods.items.detail】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器/拦截器缺失/非法 Authorization 或过期/黑名单 → Dingo 信封 {data:{message,status_code:401}}；"
								+ "方法内 JWT 属性缺失或 company_id 缺失/非数字 → UnauthorizedException，类级 unauthorized=true → 包装信封 {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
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
	@Activated(routeAlias = "goods.items.detail")
	@GetMapping(value = "/{item_id}", name = "会员价列表")
	public ResponseEntity<ApiResult<Map<String, Object>>> getMemberPriceList(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(description = "商品 ID（必填；≥1 整数；空白/非数字/<1 → 包装 422「商品ID无效」；多规格按 default_item_id 取全部 SKU）", example = "101")
					@PathVariable("item_id") String itemIdStr) {
		String t = itemIdStr == null ? "" : itemIdStr.trim();
		if (!StringUtils.hasText(t)) {
			throw new BadRequestException("商品ID无效");
		}
		long itemId;
		try {
			itemId = Long.parseLong(t);
		} catch (NumberFormatException e) {
			throw new BadRequestException("商品ID无效");
		}
		if (itemId < 1L) {
			throw new BadRequestException("商品ID无效");
		}
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = AdminGoodsUploadRequestMerge.readRequiredLong(ud, "company_id");
		Map<String, Object> data = memberPriceListQueryService.getMemberPriceList(companyId, itemId, RequestLangTag.current(langueProperties));
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	private static String requireNonBlankParam(Map<String, Object> input, String key, String message) {
		Object v = input.get(key);
		if (v == null) {
			throw new BadRequestException(message);
		}
		String s = v.toString().trim();
		if (s.isEmpty()) {
			throw new BadRequestException(message);
		}
		return s;
	}
}
