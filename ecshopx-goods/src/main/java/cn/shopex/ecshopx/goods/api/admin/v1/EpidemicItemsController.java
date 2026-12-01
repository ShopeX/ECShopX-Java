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
import cn.shopex.ecshopx.common.annotation.DataPass;
import cn.shopex.ecshopx.common.annotation.AdminAuth;
import cn.shopex.ecshopx.common.annotation.ShopLog;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.espier.security.OperatorJwtAuthenticationFilter;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsEpidemicItemsListPlainFailEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsEpidemicItemsListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsEpidemicRegisterExportPlainFailEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsEpidemicRegisterExportSuccessEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsEpidemicRegisterListPlainFailEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsEpidemicRegisterListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.goods.service.EpidemicItemsListService;
import cn.shopex.ecshopx.goods.service.EpidemicRegisterExportFacadeService;
import cn.shopex.ecshopx.goods.service.EpidemicRegisterListService;
import cn.shopex.ecshopx.goods.web.DatapassBlockResolver;
import cn.shopex.ecshopx.orders.repository.OrderEpidemicRegisterListFilter;
import cn.shopex.ecshopx.orders.repository.OrderEpidemicRegisterQueryRepository;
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
import java.util.List;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@AdminAuth
@ShopLog
@Tag(name = "管理端-疫情商品", description = "疫情商品列表与疫情登记列表/导出（goods epidemic）")
@RestController("goodsAdminV1EpidemicItems")
@RequestMapping("/api/v1/goods")
public class EpidemicItemsController {

	private final EpidemicItemsListService epidemicItemsListService;
	private final EpidemicRegisterListService epidemicRegisterListService;
	private final OrderEpidemicRegisterQueryRepository orderEpidemicRegisterQueryRepository;
	private final EpidemicRegisterExportFacadeService epidemicRegisterExportFacadeService;

	public EpidemicItemsController(EpidemicItemsListService epidemicItemsListService,
			EpidemicRegisterListService epidemicRegisterListService,
			OrderEpidemicRegisterQueryRepository orderEpidemicRegisterQueryRepository,
			EpidemicRegisterExportFacadeService epidemicRegisterExportFacadeService) {
		this.epidemicItemsListService = epidemicItemsListService;
		this.epidemicRegisterListService = epidemicRegisterListService;
		this.orderEpidemicRegisterQueryRepository = orderEpidemicRegisterQueryRepository;
		this.epidemicRegisterExportFacadeService = epidemicRegisterExportFacadeService;
	}

	@Operation(
			summary = "疫情商品列表",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）；"
							+ "方法内 JWT 属性缺失 → UnauthorizedException「未登录」。"
							+ "**本 Controller 无类级 @DingoResponse：失败均为真实 HTTP 状态 + 标准 ApiResult {code,msg}（无 data）**。"
							+ "company_id 缺失/非数字 → 真实 400「company_id 缺失或无效」；page/page_size 非数字或 <1 → 真实 400「分页参数错误」；"
							+ "page_size>1000 → 真实 400「每页最多查询1000条数据」。"
							+ "过滤：company_id + is_epidemic=1；distributor_id 空白/非数字 → 不过滤（-1），≥0 → 精确匹配（0 为有效过滤值）。"
							+ "country_code 缺省 zh-CN（多语言覆盖 item_name，itemName 镜像随之更新）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 2 键 total_count（Long）+ list（行恒 14 键，见 schema）；"
							+ "total=0 → {total_count:0,list:[]}。只读，无写库。"
							+ "@Activated(goods.epidemicItems.list) 失败 → 真实 HTTP 422 plain（msg 如「您没有操作权限【goods.epidemicItems.list】」/「未激活」）。",
			operationId = "goods.epidemicItems.list")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data={total_count,list}；行恒 14 键"
								+ "（item_id/company_id/store/item_bn/barcode/item_name + 驼峰镜像 itemId/itemName/itemBn/companyId + 常量"
								+ " consumeType=\"\"/item_main_cat_id=\"\"/nospec=false/is_medicine=0）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = GoodsEpidemicItemsListSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "有命中",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,\"list\":[{"
															+ "\"item_id\":101,\"company_id\":1,\"store\":100,\"item_bn\":\"BN001\","
															+ "\"barcode\":\"\",\"item_name\":\"口罩\",\"itemId\":101,\"consumeType\":\"\","
															+ "\"itemName\":\"口罩\",\"itemBn\":\"BN001\",\"companyId\":1,"
															+ "\"item_main_cat_id\":\"\",\"nospec\":false,\"is_medicine\":0}]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无命中",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":0,\"list\":[]}}")
								})),
		@ApiResponse(
				responseCode = "400",
				description =
						"真实 HTTP 400（无 Dingo 包装）：标准 ApiResult（无 data）——company_id 缺失或无效 / 分页参数错误 / 每页最多查询1000条数据。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = GoodsEpidemicItemsListPlainFailEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "fail-paging",
											value = "{\"code\":400,\"msg\":\"分页参数错误\"}"),
									@ExampleObject(
											name = "fail-page-size",
											value = "{\"code\":400,\"msg\":\"每页最多查询1000条数据\"}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：AdminAuth 拦截器/Operator JWT 过滤器缺失/非法 Authorization → Dingo 信封 {data:{message,status_code:401}}；"
								+ "方法内 JWT 属性缺失 → UnauthorizedException「未登录」→ 标准 ApiResult {code:401,msg}（无 data）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = GoodsEpidemicItemsListPlainFailEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"code\":401,\"msg\":\"未登录\"}"))),
		@ApiResponse(
				responseCode = "422",
				description =
						"真实 HTTP 422（无 Dingo 包装）：标准 ApiResult（无 data）——@Activated(goods.epidemicItems.list) 失败"
								+ "（您没有操作权限【goods.epidemicItems.list】 / 未激活 / 未激活或者被禁止登入 / 权限信息有误 / 您没有权限管理此店铺 / 帐号没有绑定角色，请联系管理员添加）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = GoodsEpidemicItemsListPlainFailEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "fail-activated",
												value = "{\"code\":422,\"msg\":\"您没有操作权限【goods.epidemicItems.list】\"}"))),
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
	@Activated(routeAlias = "goods.epidemicItems.list")
	@GetMapping(value = "/epidemicItems/list", name = "疫情商品列表")
	public ResponseEntity<ApiResult<Map<String, Object>>> epidemicItemsList(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(description = "店铺 ID 过滤（可选；空白/非数字 → 不过滤；≥0 精确匹配，0 为有效值）", required = false, example = "0")
					@RequestParam(name = "distributor_id", required = false) String distributorIdRaw,
			@Parameter(description = "页码（可选，缺省 1；须 ≥1 整数，否则真实 400「分页参数错误」）", required = false, example = "1")
					@RequestParam(name = "page", required = false, defaultValue = "1") String pageRaw,
			@Parameter(description = "每页条数（可选，缺省 10；须 1..1000 整数，否则真实 400「分页参数错误」/「每页最多查询1000条数据」）",
					required = false, example = "10")
					@RequestParam(name = "page_size", required = false, defaultValue = "10") String pageSizeRaw,
			@Parameter(description = "语言标签（可选，缺省 zh-CN；多语言覆盖 item_name/itemName）", required = false, example = "zh-CN")
					@RequestParam(name = "country_code", required = false, defaultValue = "zh-CN") String countryCode) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = readRequiredLong(ud, "company_id");
		Integer distributorFilter = parseDistributorIdFilter(distributorIdRaw);
		int page = parsePageInt(pageRaw);
		int pageSize = parsePageSizeInt(pageSizeRaw);
		validatePaging(page, pageSize);

		String country = StringUtils.hasText(countryCode) ? countryCode.trim() : "zh-CN";
		Map<String, Object> data = epidemicItemsListService.listEpidemicItems(companyId, distributorFilter, page, pageSize,
				country);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	private static Integer parseDistributorIdFilter(String raw) {
		if (raw == null || raw.trim().isEmpty()) {
			return -1;
		}
		try {
			return Integer.parseInt(raw.trim());
		} catch (NumberFormatException e) {
			return -1;
		}
	}

	private static int parsePageInt(String pageRaw) {
		try {
			return Integer.parseInt(pageRaw.trim());
		} catch (NumberFormatException e) {
			throw new BadRequestException("分页参数错误");
		}
	}

	private static int parsePageSizeInt(String pageSizeRaw) {
		try {
			return Integer.parseInt(pageSizeRaw.trim());
		} catch (NumberFormatException e) {
			throw new BadRequestException("分页参数错误");
		}
	}

	private static void validatePaging(int page, int pageSize) {
		if (page < 1) {
			throw new BadRequestException("分页参数错误");
		}
		if (pageSize < 1) {
			throw new BadRequestException("分页参数错误");
		}
		if (pageSize > 1000) {
			throw new BadRequestException("每页最多查询1000条数据");
		}
	}

	private static long readRequiredLong(Map<?, ?> ud, String key) {
		Object v = ud.get(key);
		if (v == null) {
			throw new BadRequestException(key + " 缺失或无效");
		}
		if (v instanceof Number n) {
			return n.longValue();
		}
		try {
			return Long.parseLong(v.toString());
		} catch (NumberFormatException e) {
			throw new BadRequestException(key + " 缺失或无效");
		}
	}

	/** Export/async log: JWT may omit operator_id; missing, blank, or non-numeric → 0 so count runs first. */
	private static long readOptionalOperatorIdForExport(Map<?, ?> ud) {
		Object v = ud.get("operator_id");
		if (v == null) {
			return 0L;
		}
		if (v instanceof Number n) {
			return n.longValue();
		}
		String s = v.toString().trim();
		if (s.isEmpty()) {
			return 0L;
		}
		try {
			return Long.parseLong(s);
		} catch (NumberFormatException e) {
			return 0L;
		}
	}

	@Operation(
			summary = "疫情登记列表",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）；"
							+ "方法内 JWT 属性缺失 → UnauthorizedException「未登录」。"
							+ "**本 Controller 无类级 @DingoResponse：失败均为真实 HTTP 状态 + 标准 ApiResult {code,msg}（无 data）**。"
							+ "company_id 缺失/非数字 → 真实 400「company_id 缺失或无效」；distributor_id 非数字 → 真实 400「店铺参数错误」"
							+ "（空白串 → 0 为有效过滤值；不传 → staff 回落 JWT distributor_ids，非 staff 不过滤）；"
							+ "page/page_size 非数字或 <1 → 「分页参数错误」；page_size>1000 → 「每页最多查询1000条数据」。"
							+ "店铺范围：operator_type=staff 时 distributor_id 优先，否则 JWT distributor_ids IN；非 staff 仅 distributor_id 精确匹配。"
							+ "order_time_start/end 须**同时非空白**才生效；接受 Unix 秒（钳制 int 范围）/ yyyy-MM-dd HH:mm:ss / yyyy-MM-dd（Asia/Shanghai）；"
							+ "解析失败 → 真实 400「下单时间参数格式错误」（列表路径 strict=true，区别于导出）。"
							+ "脱敏：X-Datapass-Block 头或 x-datapass-block query 真值（非空且非 0/false）→ name 保留末字其余 *、mobile 前 3 位+******+第 10 位起。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 2 键 total_count（Long）+ list"
							+ "（行 8 固定键 + 条件键 distributor_name，见 schema）；total=0 → {total_count:0,list:[]}。只读，无写库。"
							+ "@Activated(goods.epidemicRegister.list) 失败 → 真实 HTTP 422 plain（msg 如「您没有操作权限【goods.epidemicRegister.list】」/「未激活」）。",
			operationId = "goods.epidemicRegister.list",
			parameters = {
				@Parameter(
						name = "x-datapass-block",
						in = ParameterIn.QUERY,
						description = "数据脱敏开关（可选；非空且非 0/false 视为开启；与 X-Datapass-Block 头任一真值即脱敏 name/mobile）",
						required = false,
						example = "1"),
				@Parameter(
						name = "X-Datapass-Block",
						in = ParameterIn.HEADER,
						description = "数据脱敏开关（可选；非空且非 0/false 视为开启；与 x-datapass-block query 任一真值即脱敏 name/mobile）",
						required = false,
						example = "1")
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data={total_count,list}；"
								+ "行 8 固定键（id/order_id/user_id/company_id/distributor_id/name/mobile/created）+ 条件键 distributor_name；"
								+ "created 为 yyyy-MM-dd HH:mm:ss（Asia/Shanghai）字符串；datapass 开启时 name/mobile 脱敏。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = GoodsEpidemicRegisterListSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "有命中（未脱敏）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,\"list\":[{"
															+ "\"id\":1,\"order_id\":1001,\"user_id\":1,\"company_id\":1,"
															+ "\"distributor_id\":0,\"name\":\"张三\",\"mobile\":\"13800000000\","
															+ "\"created\":\"2026-01-01 10:00:00\",\"distributor_name\":\"旗舰店\"}]}}"),
									@ExampleObject(
											name = "success-masked",
											summary = "datapass 开启（name/mobile 脱敏）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,\"list\":[{"
															+ "\"id\":1,\"order_id\":1001,\"user_id\":1,\"company_id\":1,"
															+ "\"distributor_id\":0,\"name\":\"*三\",\"mobile\":\"138******00\","
															+ "\"created\":\"2026-01-01 10:00:00\"}]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无命中",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":0,\"list\":[]}}")
								})),
		@ApiResponse(
				responseCode = "400",
				description =
						"真实 HTTP 400（无 Dingo 包装）：标准 ApiResult（无 data）——company_id 缺失或无效 / 店铺参数错误 / 分页参数错误 /"
								+ " 每页最多查询1000条数据 / 下单时间参数格式错误。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = GoodsEpidemicRegisterListPlainFailEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "fail-paging",
											value = "{\"code\":400,\"msg\":\"分页参数错误\"}"),
									@ExampleObject(
											name = "fail-order-time",
											value = "{\"code\":400,\"msg\":\"下单时间参数格式错误\"}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：AdminAuth 拦截器/Operator JWT 过滤器缺失/非法 Authorization → Dingo 信封 {data:{message,status_code:401}}；"
								+ "方法内 JWT 属性缺失 → UnauthorizedException「未登录」→ 标准 ApiResult {code:401,msg}（无 data）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = GoodsEpidemicRegisterListPlainFailEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"code\":401,\"msg\":\"未登录\"}"))),
		@ApiResponse(
				responseCode = "422",
				description =
						"真实 HTTP 422（无 Dingo 包装）：标准 ApiResult（无 data）——@Activated(goods.epidemicRegister.list) 失败"
								+ "（您没有操作权限【goods.epidemicRegister.list】 / 未激活 / 未激活或者被禁止登入 / 权限信息有误 / 您没有权限管理此店铺 / 帐号没有绑定角色，请联系管理员添加）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = GoodsEpidemicRegisterListPlainFailEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "fail-activated",
												value = "{\"code\":422,\"msg\":\"您没有操作权限【goods.epidemicRegister.list】\"}"))),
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
	@DataPass
	@Activated(routeAlias = "goods.epidemicRegister.list")
	@GetMapping(value = "/epidemicRegister/list", name = "疫情登记列表")
	public ResponseEntity<ApiResult<Map<String, Object>>> epidemicRegisterList(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(description = "页码（可选，缺省 1；须 ≥1 整数，否则真实 400「分页参数错误」）", required = false, example = "1")
					@RequestParam(name = "page", required = false, defaultValue = "1") String pageRaw,
			@Parameter(description = "每页条数（可选，缺省 10；须 1..1000 整数，否则真实 400「分页参数错误」/「每页最多查询1000条数据」）",
					required = false, example = "10")
					@RequestParam(name = "page_size", required = false, defaultValue = "10") String pageSizeRaw,
			@Parameter(description = "下单时间起（可选；须与 order_time_end 同时非空白才生效；Unix 秒 / yyyy-MM-dd HH:mm:ss / yyyy-MM-dd，Asia/Shanghai；解析失败 → 真实 400）",
					required = false, example = "2026-01-01 00:00:00")
					@RequestParam(name = "order_time_start", required = false) String orderTimeStart,
			@Parameter(description = "下单时间止（可选；须与 order_time_start 同时非空白才生效；格式同 order_time_start）",
					required = false, example = "2026-01-31")
					@RequestParam(name = "order_time_end", required = false) String orderTimeEnd,
			@Parameter(description = "店铺 ID（可选；不传 → staff 回落 JWT distributor_ids、非 staff 不过滤；空白串 → 0 精确匹配；非数字 → 真实 400「店铺参数错误」）",
					required = false, example = "0")
					@RequestParam(name = "distributor_id", required = false) String distributorIdRaw) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = readRequiredLong(ud, "company_id");
		String operatorType = ud.get("operator_type") != null ? ud.get("operator_type").toString() : "";
		List<Long> jwtDistributorIds = EpidemicRegisterListService.parseDistributorIds(ud.get("distributor_ids"));
		Long distributorIdParam = parseDistributorIdQueryParam(distributorIdRaw);
		int page = parsePageInt(pageRaw);
		int pageSize = parsePageSizeInt(pageSizeRaw);
		validatePaging(page, pageSize);
		boolean datapassBlock = DatapassBlockResolver.isBlocked(request);
		Map<String, Object> data = epidemicRegisterListService.buildAndList(companyId, operatorType, jwtDistributorIds,
				distributorIdParam, orderTimeStart, orderTimeEnd, page, pageSize, datapassBlock);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	private static Long parseDistributorIdQueryParam(String raw) {
		if (raw == null) {
			return null;
		}
		String t = raw.trim();
		if (t.isEmpty()) {
			return 0L;
		}
		try {
			return Long.parseLong(t);
		} catch (NumberFormatException e) {
			throw new BadRequestException("店铺参数错误");
		}
	}

	@Operation(
			summary = "疫情登记导出",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）；"
							+ "方法内 JWT 属性缺失 → UnauthorizedException「未登录」。"
							+ "**本 Controller 无类级 @DingoResponse：失败均为真实 HTTP 状态 + 标准 ApiResult {code,msg}（无 data）**。"
							+ "company_id 缺失/非数字 → 真实 400「company_id 缺失或无效」；distributor_id 非数字 → 真实 400「店铺参数错误」"
							+ "（空白串 → 0 为有效过滤值；不传 → 不按店铺过滤）。operator_id 缺失/空白/非数字 → 0（仅异步日志用）。"
							+ "**无请求体**：过滤仅 query 参数。店铺范围：operator_type=staff 时 distributor_id 优先，否则 JWT distributor_ids IN；"
							+ "非 staff 仅 distributor_id 精确匹配。"
							+ "order_time_start/end 须**同时非空白**才生效；接受 Unix 秒（钳制 int 范围）/ yyyy-MM-dd HH:mm:ss / yyyy-MM-dd（Asia/Shanghai）；"
							+ "解析失败**静默忽略**时间范围（导出路径 strict=false，不报「下单时间参数格式错误」）。"
							+ "计数校验（真实 422）：count≤0「导出有误,暂无数据导出」；count>15000「导出有误，当前导出数据为 {count} 条，最高导出 15000 条数据」。"
							+ "x-datapass-block 头（大小写两种拼写均读取）原值传入异步任务 payload（datapass_block），控制导出文件脱敏。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data:{status:true}}**。"
							+ "副作用：派发异步 CSV 导出任务（epidemic_register；payload 键 company_id/distributor_id/distributor_ids/order_time|gte/order_time|lte/datapass_block）；无同步写库。"
							+ "@Activated(goods.epidemicRegister.export) 失败 → 真实 HTTP 422 plain（msg 如「您没有操作权限【goods.epidemicRegister.export】」/「未激活」）。",
			operationId = "goods.epidemicRegister.export",
			parameters =
					@Parameter(
							name = "x-datapass-block",
							in = ParameterIn.HEADER,
							description = "数据脱敏开关（可选；原值透传异步导出任务；非空且非 0/false 视为开启脱敏）",
							required = false,
							example = "1"))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description = "HTTP 200。成功：标准 ApiResult code=200、msg=success，data={status:true}（导出任务已派发）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = GoodsEpidemicRegisterExportSuccessEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "success",
												summary = "导出任务已派发",
												value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"))),
		@ApiResponse(
				responseCode = "400",
				description =
						"真实 HTTP 400（无 Dingo 包装）：标准 ApiResult（无 data）——company_id 缺失或无效 / 店铺参数错误（distributor_id 非数字）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = GoodsEpidemicRegisterExportPlainFailEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "fail-distributor",
												value = "{\"code\":400,\"msg\":\"店铺参数错误\"}"))),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：AdminAuth 拦截器/Operator JWT 过滤器缺失/非法 Authorization → Dingo 信封 {data:{message,status_code:401}}；"
								+ "方法内 JWT 属性缺失 → UnauthorizedException「未登录」→ 标准 ApiResult {code:401,msg}（无 data）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = GoodsEpidemicRegisterExportPlainFailEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"code\":401,\"msg\":\"未登录\"}"))),
		@ApiResponse(
				responseCode = "422",
				description =
						"真实 HTTP 422（无 Dingo 包装）：标准 ApiResult（无 data）——导出有误,暂无数据导出（count≤0）/"
								+ " 导出有误，当前导出数据为 {count} 条，最高导出 15000 条数据（count>15000）；"
								+ "@Activated(goods.epidemicRegister.export) 失败亦走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = GoodsEpidemicRegisterExportPlainFailEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "fail-empty",
											value = "{\"code\":422,\"msg\":\"导出有误,暂无数据导出\"}"),
									@ExampleObject(
											name = "fail-over-limit",
											value = "{\"code\":422,\"msg\":\"导出有误，当前导出数据为 15001 条，最高导出 15000 条数据\"}"),
									@ExampleObject(
											name = "fail-activated",
											value = "{\"code\":422,\"msg\":\"您没有操作权限【goods.epidemicRegister.export】\"}")
								})),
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
	@DataPass
	@Activated(routeAlias = "goods.epidemicRegister.export")
	@PostMapping(value = "/epidemicRegister/export", name = "疫情登记导出")
	public ResponseEntity<ApiResult<Map<String, Object>>> exportEpidemicRegisterData(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(description = "下单时间起（可选；须与 order_time_end 同时非空白才生效；Unix 秒 / yyyy-MM-dd HH:mm:ss / yyyy-MM-dd，Asia/Shanghai；解析失败静默忽略）",
					required = false, example = "2026-01-01 00:00:00")
					@RequestParam(name = "order_time_start", required = false) String orderTimeStart,
			@Parameter(description = "下单时间止（可选；须与 order_time_start 同时非空白才生效；格式同 order_time_start）",
					required = false, example = "2026-01-31")
					@RequestParam(name = "order_time_end", required = false) String orderTimeEnd,
			@Parameter(description = "店铺 ID（可选；不传 → 不按店铺过滤（staff 回落 JWT distributor_ids）；空白串 → 0 精确匹配；非数字 → 真实 400「店铺参数错误」）",
					required = false, example = "0")
					@RequestParam(name = "distributor_id", required = false) String distributorIdRaw) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = readRequiredLong(ud, "company_id");
		long operatorId = readOptionalOperatorIdForExport(ud);
		String operatorType = ud.get("operator_type") != null ? ud.get("operator_type").toString() : "";
		List<Long> jwtDistributorIds = EpidemicRegisterListService.parseDistributorIds(ud.get("distributor_ids"));
		Long distributorIdParam = parseDistributorIdQueryParam(distributorIdRaw);
		OrderEpidemicRegisterListFilter filter = epidemicRegisterListService.buildListFilter(companyId, operatorType,
				jwtDistributorIds, distributorIdParam, orderTimeStart, orderTimeEnd, false);
		long count = orderEpidemicRegisterQueryRepository.countByFilter(filter);
		if (count <= 0L) {
			throw new ResourceException("导出有误,暂无数据导出");
		}
		if (count > 15000L) {
			throw new ResourceException("导出有误，当前导出数据为 " + count + " 条，最高导出 15000 条数据");
		}
		String datapassBlockHeader = request.getHeader("x-datapass-block");
		if (datapassBlockHeader == null) {
			datapassBlockHeader = request.getHeader("X-Datapass-Block");
		}
		epidemicRegisterExportFacadeService.submitExport(filter, operatorId, datapassBlockHeader);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", true)));
	}
}
