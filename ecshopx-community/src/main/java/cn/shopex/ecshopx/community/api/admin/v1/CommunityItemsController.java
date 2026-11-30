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

package cn.shopex.ecshopx.community.api.admin.v1;

import cn.shopex.ecshopx.common.annotation.Activated;
import cn.shopex.ecshopx.common.annotation.AdminAuth;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.ShopLog;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.ActivatedRequestAttributes;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.community.api.admin.v1.doc.CommunityAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.community.api.admin.v1.doc.CommunityAuthFailPlainEnvelopeDoc;
import cn.shopex.ecshopx.community.api.admin.v1.doc.CommunityBizFailEnvelopeDoc;
import cn.shopex.ecshopx.community.api.admin.v1.doc.CommunityForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.community.api.admin.v1.doc.CommunityItemMinDeliveryNumBodyDoc;
import cn.shopex.ecshopx.community.api.admin.v1.doc.CommunityItemSortBodyDoc;
import cn.shopex.ecshopx.community.api.admin.v1.doc.CommunityItemsAddBodyDoc;
import cn.shopex.ecshopx.community.api.admin.v1.doc.CommunityItemsListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.community.api.admin.v1.doc.CommunityItemsWriteSuccessEnvelopeDoc;
import cn.shopex.ecshopx.community.api.admin.v1.doc.CommunityServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.community.dto.CommunityItemsListQuery;
import cn.shopex.ecshopx.community.service.CommunityItemsCreateService;
import cn.shopex.ecshopx.community.service.CommunityItemsListService;
import cn.shopex.ecshopx.common.core.domain.PageResult;
import cn.shopex.ecshopx.espier.security.OperatorJwtAuthenticationFilter;
import jakarta.servlet.http.HttpServletRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Community 社区团购商品（管理端）", description = "社区团购商品池的列表、添加、起送量/排序修改与删除")
@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_422,
		unauthorized = true,
		notFound = false
)
@AdminAuth
@ShopLog
@RestController("communityAdminV1Items")
@RequestMapping("/api/v1/community")
public class CommunityItemsController {

	private final CommunityItemsCreateService communityItemsCreateService;
	private final CommunityItemsListService communityItemsListService;

	public CommunityItemsController(
			CommunityItemsCreateService communityItemsCreateService,
			CommunityItemsListService communityItemsListService) {
		this.communityItemsCreateService = communityItemsCreateService;
		this.communityItemsListService = communityItemsListService;
	}

	@Operation(
			summary = "商品列表",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 控制器 Operator JWT（缺失/company_id 缺失经 unauthorized=true"
							+ " 包装为 401001）。**分页必填且先于 JWT 校验**：page/pageSize 缺失报「获取商品列表出错.」"
							+ "+ errors.page/pageSize=[validation.required]、page<1 报 validation.min.numeric"
							+ "（HTTP 200+422，控制器内 advice）；pageSize>2000 裁剪 2000、≤0 归 10；"
							+ "Integer/Long 绑定失败 → HTTP 400「参数类型错误: {name}」。"
							+ " 过滤：item_name 优先 keywords（trim 模糊 LIKE）；item_bn 模糊/barcode 精确预查默认商品 id"
							+ "（查无直接空结果）；category 非\"0\"解析类目树 id 集（非法/查无空结果）；"
							+ "approve_status=processing/rejected 转 audit_status 过滤，其余按上架状态精确；"
							+ "brand_id 整数非 0 生效（非法静默忽略）；in_activity 键出现即启用活动时间窗"
							+ "（start<now<end 且状态非 fail/success），值仅字面 \"true\" 为 true；"
							+ "activity_id 优先 activit_id（>0 时限定活动）；distributor JWT distributor_id 三级兜底"
							+ "（query→Activated 属性→JWT，缺省 0），非 distributor 恒 0。"
							+ " 固定条件：items.item_type=normal、is_default=1、company 匹配。"
							+ " data={total_count,list:[行 90 键]}：items 84 列 + min_delivery_num + 5 派生"
							+ "（sort 覆盖社区排序/nospec 转布尔/pics 数组/store SKU 合计覆盖/item_main_cat_id/"
							+ "item_cat_id/tagList(12 键元素)/itemMainCatName/itemCatName([名称] 数组)）；"
							+ "item_id 倒序。只读无副作用。",
			operationId = "community.items.list.get")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success、data={total_count,list}（行 90 键见"
								+ " CommunityItemsListRow）；分页校验失败也走 HTTP 200：data.status_code=422"
								+ "（获取商品列表出错. + errors.page/pageSize）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CommunityItemsListSuccessEnvelopeDoc.class,
													CommunityBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "1 个商品（行展示代表键，全量 90 键见 schema）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,"
															+ "\"list\":[{\"item_id\":1001,\"goods_id\":2001,\"company_id\":1,"
															+ "\"item_name\":\"示例商品\",\"item_bn\":\"BN1001\","
															+ "\"price\":100,\"market_price\":120,\"store\":10,"
															+ "\"approve_status\":\"onsale\",\"audit_status\":\"approved\","
															+ "\"distributor_id\":0,\"nospec\":true,\"sort\":0,"
															+ "\"min_delivery_num\":10,\"item_main_cat_id\":\"5\","
															+ "\"item_cat_id\":[5],\"tagList\":[],\"itemMainCatName\":\"生鲜\","
															+ "\"itemCatName\":[\"[生鲜]\"]}]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无匹配（含预查空结果）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":0,\"list\":[]}}"),
									@ExampleObject(
											name = "fail-page",
											summary = "page/pageSize 缺失（HTTP 仍 200，data.status_code=422 + errors）",
											value =
													"{\"data\":{\"message\":\"获取商品列表出错.\",\"status_code\":422,"
															+ "\"errors\":{\"page\":[\"validation.required\"],"
															+ "\"pageSize\":[\"validation.required\"]}}}")
								})),
		@ApiResponse(
				responseCode = "400",
				description =
						"分页/活动/店铺参数类型绑定失败（MethodArgumentTypeMismatchException）：HTTP 400"
								+ " ApiResult.fail(400, \"参数类型错误: {name}\")（NON_NULL，data 省略；schema 同 plain code/msg 形态）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CommunityForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "bad-page",
												summary = "page 非整数（code 为 400）",
												value = "{\"code\":400,\"msg\":\"参数类型错误: page\"}"))),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败双形态：拦截器 401 Dingo 信封；控制器 JWT/company_id 缺失经 unauthorized=true"
								+ " 包装为「Unable to authenticate user.」+ code=401001（原文案「未登录」不透出）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CommunityAuthFailDingoEnvelopeDoc.class,
													CommunityAuthFailPlainEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "auth-missing",
											summary = "缺失/非法 Authorization（拦截器 Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials"
															+ " or an invalid authorization header.\",\"status_code\":401}}"),
									@ExampleObject(
											name = "auth-no-jwt",
											summary = "控制器未登录（GlobalExceptionHandler 包装）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,"
															+ "\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"激活/权限校验失败（拦截器阶段）：AdminAuthInterceptor.writeForbidden 写出 ApiResult.fail(403, msg)"
								+ "（NON_NULL，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CommunityForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden-route",
												summary = "路由权限不足（拦截器）",
												value = "{\"code\":403,\"msg\":\"您没有操作权限【community.items.list.get】\"}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常：GlobalExceptionHandler.handleException → ApiResult.fail(500, \"服务器内部错误\")。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CommunityServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "community.items.list.get")
	@GetMapping(value = "/items", name = "商品列表")
	public ResponseEntity<ApiResult<Map<String, Object>>> getItemsList(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(description = "页码（必填 ≥1；缺失/＜1 报「获取商品列表出错.」+ errors.page，HTTP 200+422；非整数 HTTP 400）",
					required = true, example = "1")
					@RequestParam(value = "page", required = false) Integer page,
			@Parameter(description = "每页条数（必填；缺失报 errors.pageSize；>2000 裁剪 2000、≤0 归 10；非整数 HTTP 400）",
					required = true, example = "20")
					@RequestParam(value = "pageSize", required = false) Integer pageSize,
			@Parameter(description = "关键词（trim 模糊匹配商品名；item_name 优先）", example = "苹果")
					@RequestParam(value = "keywords", required = false) String keywords,
			@Parameter(description = "商品名称（trim 模糊 LIKE；优先于 keywords）", example = "红富士苹果")
					@RequestParam(value = "item_name", required = false) String itemName,
			@Parameter(description = "商品编号（模糊预查默认商品 id；查无直接空结果）", example = "BN1001")
					@RequestParam(value = "item_bn", required = false) String itemBn,
			@Parameter(description = "条形码（精确预查默认商品 id；查无/交集为空直接空结果）", example = "6900000000001")
					@RequestParam(value = "barcode", required = false) String barcode,
			@Parameter(description = "商品状态（processing/rejected 转审核状态过滤；onsale/offline_sale/instock/only_show 按上架状态精确）",
					example = "onsale")
					@RequestParam(value = "approve_status", required = false) String approveStatus,
			@Parameter(description = "品牌 id（整数非 0 生效；0/非整数静默忽略）", example = "3")
					@RequestParam(value = "brand_id", required = false) String brandId,
			@Parameter(description = "类目 id（非\"0\"解析类目树商品集；非法/查无空结果）", example = "5")
					@RequestParam(value = "category", required = false) String category,
			@Parameter(description = "店铺 id（仅 distributor JWT：query→Activated 属性→JWT 三级兜底缺省 0；非 distributor 恒 0；非整数 HTTP 400）",
					example = "12")
					@RequestParam(value = "distributor_id", required = false) Integer distributorId,
			@Parameter(description = "是否活动中（键出现即启用活动时间窗过滤；值仅字面 \"true\" 为 true）", example = "true")
					@RequestParam(value = "in_activity", required = false) String inActivityRaw,
			@Parameter(description = "活动 id 别名（仅 activity_id 未传/≤0 时生效；>0 限定活动；非整数 HTTP 400）", example = "1")
					@RequestParam(value = "activit_id", required = false) Long activitId,
			@Parameter(description = "活动 id（>0 时限定该活动并启用活动联表；非整数 HTTP 400）", example = "1")
					@RequestParam(value = "activity_id", required = false) Long activityId) {
		Map<String, List<String>> paginationErrors = new LinkedHashMap<>();
		if (page == null) {
			paginationErrors.put("page", List.of("validation.required"));
		}
		if (pageSize == null) {
			paginationErrors.put("pageSize", List.of("validation.required"));
		}
		if (!paginationErrors.isEmpty()) {
			throw new BadRequestException("获取商品列表出错.", paginationErrors, 422);
		}
		if (page < 1) {
			throw new BadRequestException(
					"获取商品列表出错.", Map.of("page", List.of("validation.min.numeric")), 422);
		}

		Object rawUd = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(rawUd instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		Object cid = ud.get("company_id");
		if (cid == null) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = parseCompanyId(cid);
		String operatorType = stringVal(ud.get("operator_type"));
		int distributorIdVal = 0;
		if ("distributor".equals(operatorType)) {
			Map<String, Object> queryMerged = new LinkedHashMap<>();
			if (distributorId != null) {
				queryMerged.put("distributor_id", distributorId);
			}
			distributorIdVal = resolveDistributorIdForCreate(request, queryMerged, ud);
		}

		boolean inActivityKeyPresent = request.getParameterMap().containsKey("in_activity");
		boolean inActivity = "true".equals(inActivityRaw);

		Long normalizedActivityId = null;
		if (activityId != null && activityId > 0) {
			normalizedActivityId = activityId;
		} else if (activitId != null && activitId > 0) {
			normalizedActivityId = activitId;
		}

		CommunityItemsListQuery query = CommunityItemsListQuery.builder()
				.companyId(companyId)
				.operatorType(operatorType)
				.distributorId(distributorIdVal)
				.keywords(keywords)
				.itemName(itemName)
				.itemBn(itemBn)
				.barcode(barcode)
				.approveStatus(approveStatus)
				.brandIdRaw(brandId)
				.categoryRaw(category)
				.inActivityParameterPresent(inActivityKeyPresent)
				.inActivity(inActivity)
				.normalizedActivityId(normalizedActivityId)
				.page(page.intValue())
				.pageSize(pageSize.intValue())
				.build();

		PageResult<Map<String, Object>> pr = communityItemsListService.getItemsList(query);
		Map<String, Object> data = Map.of("total_count", pr.getTotal(), "list", pr.getList());
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "添加商品",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 控制器 Operator JWT（缺失/company_id 缺失或非整数经 unauthorized=true"
							+ " 包装为 401001）。双通道：@FlexibleBody(required=false)，JSON 时 query 与 body 合并"
							+ "（body 同名键优先）；distributor_id 仅 distributor JWT（query→Activated 属性→JWT 三级兜底，"
							+ "宽松解析缺省 0；非 distributor 恒 0）。"
							+ " goods_id 必填（单值/数组/逗号字符串，仅保留 >0 整数；空 → errors.goods_id=validation.required，"
							+ "The given data was invalid.，HTTP 200+422 控制器内 advice）。"
							+ " 逐 goods 校验（事务前）：company+distributor 维度无 SKU 报「ID为{id}的商品不存在」；"
							+ "任一 SKU audit_status≠approved 报「商品{名称}还未审核通过」；无 approve_status=onsale SKU 报"
							+ "「商品{名称}还未上架」（均 200+422）。"
							+ " 副作用（事务）：community_items 幂等插入（已存在跳过；DB 冲突转「validation.conflict」422）。"
							+ "成功 data={status:true}。",
			operationId = "community.items.add",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							description =
									"添加商品字段（goods_id 必填；JSON 时同名 query 与 body 等价、body 优先）",
							required = false,
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = CommunityItemsAddBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "batch-array",
														summary = "数组批量添加",
														value = "{\"goods_id\":[2001,2002]}"),
												@ExampleObject(
														name = "single-csv",
														summary = "逗号字符串（店铺商品，distributor JWT）",
														value = "{\"goods_id\":\"2001,2002\",\"distributor_id\":\"12\"}")
											})))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success、data={status:true}；"
								+ "校验/业务失败也走 HTTP 200：data.status_code=422（The given data was invalid.+errors.goods_id /"
								+ " ID为{id}的商品不存在 / 商品{名称}还未审核通过 / 商品{名称}还未上架 / validation.conflict）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CommunityItemsWriteSuccessEnvelopeDoc.class,
													CommunityBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "批量添加成功（已存在幂等跳过）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-goods",
											summary = "goods_id 缺失/全非法（HTTP 仍 200，data.status_code=422 + errors）",
											value =
													"{\"data\":{\"message\":\"The given data was invalid.\",\"status_code\":422,"
															+ "\"errors\":{\"goods_id\":[\"validation.required\"]}}}"),
									@ExampleObject(
											name = "fail-not-approved",
											summary = "SKU 未审核通过",
											value = "{\"data\":{\"message\":\"商品示例商品还未审核通过\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-not-onsale",
											summary = "无上架 SKU",
											value = "{\"data\":{\"message\":\"商品示例商品还未上架\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败双形态：拦截器 401 Dingo 信封；控制器 JWT/company_id 缺失经 unauthorized=true"
								+ " 包装为「Unable to authenticate user.」+ code=401001（原文案「未登录」不透出）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CommunityAuthFailDingoEnvelopeDoc.class,
													CommunityAuthFailPlainEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "auth-missing",
											summary = "缺失/非法 Authorization（拦截器 Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials"
															+ " or an invalid authorization header.\",\"status_code\":401}}"),
									@ExampleObject(
											name = "auth-no-jwt",
											summary = "控制器未登录（GlobalExceptionHandler 包装）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,"
															+ "\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"激活/权限校验失败（拦截器阶段）：AdminAuthInterceptor.writeForbidden 写出 ApiResult.fail(403, msg)"
								+ "（NON_NULL，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CommunityForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden-route",
												summary = "路由权限不足（拦截器）",
												value = "{\"code\":403,\"msg\":\"您没有操作权限【community.items.add】\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常：GlobalExceptionHandler.handleException → ApiResult.fail(500, \"服务器内部错误\")；"
								+ "含 JSON body 解析失败。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CommunityServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "community.items.add")
	@PostMapping(value = "/items", name = "添加商品")
	public ResponseEntity<ApiResult<Map<String, Object>>> createItems(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true)
					@FlexibleBody(required = false) Map<String, Object> body) {
		Object rawUd = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(rawUd instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		Object cid = ud.get("company_id");
		if (cid == null) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = parseCompanyId(cid);

		Map<String, Object> merged = mergeInputLikeFlexibleResolver(request, body);
		String operatorType = stringVal(ud.get("operator_type"));
		int distributorId = 0;
		if ("distributor".equals(operatorType)) {
			distributorId = resolveDistributorIdForCreate(request, merged, ud);
		}

		List<Long> goodsIds = normalizeGoodsIds(merged.get("goods_id"));
		if (goodsIds.isEmpty()) {
			throw new BadRequestException(
					"The given data was invalid.", Map.of("goods_id", List.of("validation.required")));
		}

		communityItemsCreateService.batchInsert(companyId, distributorId, goodsIds);
		Map<String, Object> data = Map.of("status", true);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@ExceptionHandler(BadRequestException.class)
	public ResponseEntity<?> handleBadRequest(BadRequestException ex) {
		int statusCode = ex.getEmbeddedStatusCode() != null ? ex.getEmbeddedStatusCode() : 422;
		return dingo422(ex.getMessage(), ex.getFieldErrors(), statusCode);
	}

	private static ResponseEntity<?> dingo422(String message, Map<String, List<String>> errors, int statusCode) {
		Map<String, Object> data = new LinkedHashMap<>();
		data.put("message", message);
		data.put("status_code", statusCode);
		if (errors != null && !errors.isEmpty()) {
			data.put("errors", errors);
		}
		return ResponseEntity.ok(Map.of("data", data));
	}

	private Map<String, Object> mergeInputLikeFlexibleResolver(HttpServletRequest request, Map<String, Object> body) {
		String ct = request.getContentType();
		boolean jsonLike = ct != null && ct.toLowerCase().contains("application/json");
		if (jsonLike) {
			LinkedHashMap<String, Object> input = new LinkedHashMap<>(parameterMapToMapLikeResolver(request));
			if (body != null) {
				input.putAll(body);
			}
			return input;
		}
		return body != null ? body : new LinkedHashMap<>();
	}

	private static Map<String, Object> parameterMapToMapLikeResolver(HttpServletRequest request) {
		Map<String, Object> m = new LinkedHashMap<>();
		request.getParameterMap().forEach((k, v) -> {
			if (v != null && v.length > 0 && StringUtils.hasText(v[0])) {
				m.put(k, v[0]);
			}
		});
		return m;
	}

	private static List<Long> normalizeGoodsIds(Object raw) {
		if (raw == null) {
			return List.of();
		}
		if (raw instanceof Collection<?> c) {
			List<Long> out = new ArrayList<>();
			for (Object o : c) {
				Long id = toPositiveLong(o);
				if (id != null) {
					out.add(id);
				}
			}
			return out;
		}
		if (raw instanceof Object[] arr) {
			List<Long> out = new ArrayList<>();
			for (Object o : arr) {
				Long id = toPositiveLong(o);
				if (id != null) {
					out.add(id);
				}
			}
			return out;
		}
		if (raw instanceof Number n) {
			long v = n.longValue();
			return v > 0 ? List.of(v) : List.of();
		}
		if (raw instanceof String s) {
			String t = s.trim();
			if (!StringUtils.hasText(t)) {
				return List.of();
			}
			List<Long> out = new ArrayList<>();
			for (String part : t.split(",")) {
				String p = part.trim();
				if (!StringUtils.hasText(p)) {
					continue;
				}
				Long id = toPositiveLong(p);
				if (id != null) {
					out.add(id);
				}
			}
			return out;
		}
		return List.of();
	}

	private static Long toPositiveLong(Object o) {
		if (o == null) {
			return null;
		}
		if (o instanceof Number n) {
			long v = n.longValue();
			return v > 0 ? v : null;
		}
		try {
			long v = Long.parseLong(o.toString().trim());
			return v > 0 ? v : null;
		} catch (NumberFormatException e) {
			return null;
		}
	}

	private static long parseCompanyId(Object v) {
		if (v instanceof Number n) {
			return n.longValue();
		}
		try {
			return Long.parseLong(v.toString().trim());
		} catch (NumberFormatException e) {
			throw new UnauthorizedException("未登录");
		}
	}

	private static int resolveDistributorIdForCreate(
			HttpServletRequest request, Map<String, Object> merged, Map<?, ?> ud) {
		Object d = merged.get("distributor_id");
		if (d == null && StringUtils.hasText(request.getParameter("distributor_id"))) {
			d = request.getParameter("distributor_id");
		}
		if (d == null) {
			Object attr = request.getAttribute(ActivatedRequestAttributes.DISTRIBUTOR_ID);
			if (attr != null) {
				d = attr;
			}
		}
		if (d == null && ud != null) {
			Object jwtDid = ud.get("distributor_id");
			if (jwtDid != null) {
				d = jwtDid;
			}
		}
		return parseIntLoose(d, 0);
	}

	private static int parseIntLoose(Object v, int defaultVal) {
		if (v == null) {
			return defaultVal;
		}
		if (v instanceof Number n) {
			return n.intValue();
		}
		try {
			return Integer.parseInt(v.toString().trim());
		} catch (NumberFormatException e) {
			return defaultVal;
		}
	}

	private static String stringVal(Object v) {
		return v == null ? "" : String.valueOf(v);
	}

	private static boolean isMinDeliveryNumInputPresent(Map<String, Object> merged) {
		if (!merged.containsKey("min_delivery_num")) {
			return false;
		}
		Object v = merged.get("min_delivery_num");
		if (v == null) {
			return false;
		}
		if (v instanceof String s) {
			return StringUtils.hasText(s.trim());
		}
		if (v instanceof Collection<?> c) {
			return !c.isEmpty();
		}
		if (v instanceof Object[] arr) {
			return arr.length > 0;
		}
		return true;
	}

	private static boolean isSortInputPresent(Map<String, Object> merged) {
		if (!merged.containsKey("sort")) {
			return false;
		}
		Object v = merged.get("sort");
		if (v == null) {
			return false;
		}
		if (v instanceof String s) {
			return StringUtils.hasText(s.trim());
		}
		if (v instanceof Collection<?> c) {
			return !c.isEmpty();
		}
		if (v instanceof Object[] arr) {
			return arr.length > 0;
		}
		return true;
	}

	private static int parseMinDeliveryNumForStorage(Object raw) {
		Object v = unwrapMinDeliveryNumValue(raw);
		Double parsed = parseLooseDouble(v);
		if (parsed == null || !Double.isFinite(parsed)) {
			return 0;
		}
		double d = parsed;
		if (d > Integer.MAX_VALUE || d < Integer.MIN_VALUE) {
			throw new BadRequestException(
					"The given data was invalid.", Map.of("min_delivery_num", List.of("validation.numeric")));
		}
		if (d > 0) {
			return (int) Math.floor(d);
		}
		return 0;
	}

	private static int parseSortForStorage(Object raw) {
		Object v = unwrapMinDeliveryNumValue(raw);
		Double parsed = parseLooseDouble(v);
		if (parsed == null || !Double.isFinite(parsed)) {
			return 0;
		}
		double d = parsed;
		if (d > Integer.MAX_VALUE || d < Integer.MIN_VALUE) {
			throw new BadRequestException(
					"The given data was invalid.", Map.of("sort", List.of("validation.numeric")));
		}
		if (d > 0) {
			return (int) Math.floor(d);
		}
		return 0;
	}

	private static Object unwrapMinDeliveryNumValue(Object raw) {
		if (raw instanceof Collection<?> c && !c.isEmpty()) {
			return c.iterator().next();
		}
		if (raw instanceof Object[] arr && arr.length > 0) {
			return arr[0];
		}
		return raw;
	}

	private static Double parseLooseDouble(Object v) {
		if (v == null) {
			return null;
		}
		if (v instanceof Number n) {
			return n.doubleValue();
		}
		if (v instanceof String s) {
			String t = s.trim();
			if (!StringUtils.hasText(t)) {
				return null;
			}
			try {
				return Double.parseDouble(t);
			} catch (NumberFormatException e) {
				return null;
			}
		}
		return null;
	}

	@Operation(
			summary = "修改商品起送量",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 控制器 Operator JWT（缺失/company_id 缺失或非整数经 unauthorized=true"
							+ " 包装为 401001）。双通道：@FlexibleBody(required=false)，JSON 时 query 与 body 合并"
							+ "（body 同名键优先）；distributor_id 仅 distributor JWT（query→Activated 属性→JWT 三级兜底，"
							+ "宽松解析缺省 0；非 distributor 恒 0）。"
							+ " goods_id 必填（单值/数组/逗号字符串，仅保留 >0 整数；空 → errors.goods_id=validation.required）；"
							+ "min_delivery_num 键必须出现（非 null/空白/空数组；宽松数值：非数字按 0、>0 向下取整、≤0 归 0、"
							+ "超 int 报 validation.numeric）；校验失败均 The given data was invalid. + errors，"
							+ "HTTP 200+422（控制器内 advice）。"
							+ " 副作用：按 company+distributor+goods_id 集合批量更新 community_items.min_delivery_num"
							+ "（查无幂等成功，不校验商品存在）。成功 data={status:true}。",
			operationId = "community.item.minDeliveryNum.update",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							description =
									"起送量字段（goods_id/min_delivery_num 必填；JSON 时同名 query 与 body 等价、body 优先）",
							required = false,
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = CommunityItemMinDeliveryNumBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "batch-array",
														summary = "数组批量设置起送量 10",
														value = "{\"goods_id\":[1001,1002],\"min_delivery_num\":10}"),
												@ExampleObject(
														name = "single-csv",
														summary = "逗号字符串 + 字符串数值（向下取整）",
														value = "{\"goods_id\":\"1001,1002\",\"min_delivery_num\":\"5.9\"}")
											})))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success、data={status:true}；"
								+ "校验失败也走 HTTP 200：data.status_code=422（The given data was invalid. + "
								+ "errors.goods_id / errors.min_delivery_num）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CommunityItemsWriteSuccessEnvelopeDoc.class,
													CommunityBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "批量更新成功（或查无幂等）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-goods",
											summary = "goods_id 缺失/全非法（HTTP 仍 200，data.status_code=422 + errors）",
											value =
													"{\"data\":{\"message\":\"The given data was invalid.\",\"status_code\":422,"
															+ "\"errors\":{\"goods_id\":[\"validation.required\"]}}}"),
									@ExampleObject(
											name = "fail-numeric",
											summary = "起送量超 int 范围",
											value =
													"{\"data\":{\"message\":\"The given data was invalid.\",\"status_code\":422,"
															+ "\"errors\":{\"min_delivery_num\":[\"validation.numeric\"]}}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败双形态：拦截器 401 Dingo 信封；控制器 JWT/company_id 缺失经 unauthorized=true"
								+ " 包装为「Unable to authenticate user.」+ code=401001（原文案「未登录」不透出）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CommunityAuthFailDingoEnvelopeDoc.class,
													CommunityAuthFailPlainEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "auth-missing",
											summary = "缺失/非法 Authorization（拦截器 Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials"
															+ " or an invalid authorization header.\",\"status_code\":401}}"),
									@ExampleObject(
											name = "auth-no-jwt",
											summary = "控制器未登录（GlobalExceptionHandler 包装）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,"
															+ "\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"激活/权限校验失败（拦截器阶段）：AdminAuthInterceptor.writeForbidden 写出 ApiResult.fail(403, msg)"
								+ "（NON_NULL，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CommunityForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden-route",
												summary = "路由权限不足（拦截器）",
												value =
														"{\"code\":403,\"msg\":\"您没有操作权限【community.item.minDeliveryNum.update】\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常：GlobalExceptionHandler.handleException → ApiResult.fail(500, \"服务器内部错误\")；"
								+ "含 JSON body 解析失败。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CommunityServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "community.item.minDeliveryNum.update")
	@PostMapping(value = "/itemMinDeliveryNum", name = "修改商品起送量")
	public ResponseEntity<ApiResult<Map<String, Object>>> updateItemMinDeliveryNum(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true)
					@FlexibleBody(required = false) Map<String, Object> body) {
		Object rawUd = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(rawUd instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		Object cid = ud.get("company_id");
		if (cid == null) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = parseCompanyId(cid);

		Map<String, Object> merged = mergeInputLikeFlexibleResolver(request, body);
		String operatorType = stringVal(ud.get("operator_type"));
		int distributorId = 0;
		if ("distributor".equals(operatorType)) {
			distributorId = resolveDistributorIdForCreate(request, merged, ud);
		}

		List<Long> goodsIds = normalizeGoodsIds(merged.get("goods_id"));
		if (goodsIds.isEmpty()) {
			throw new BadRequestException(
					"The given data was invalid.", Map.of("goods_id", List.of("validation.required")));
		}

		if (!isMinDeliveryNumInputPresent(merged)) {
			throw new BadRequestException(
					"The given data was invalid.", Map.of("min_delivery_num", List.of("validation.required")));
		}

		int minDeliveryNum = parseMinDeliveryNumForStorage(merged.get("min_delivery_num"));

		communityItemsCreateService.updateMinDeliveryNumByFilter(companyId, distributorId, goodsIds, minDeliveryNum);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", true)));
	}

	@Operation(
			summary = "修改商品排序编号",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 控制器 Operator JWT（缺失/company_id 缺失或非整数经 unauthorized=true"
							+ " 包装为 401001）。双通道：@FlexibleBody(required=false)，JSON 时 query 与 body 合并"
							+ "（body 同名键优先）；distributor_id 仅 distributor JWT（query→Activated 属性→JWT 三级兜底，"
							+ "宽松解析缺省 0；非 distributor 恒 0）。"
							+ " goods_id 必填（单值/数组/逗号字符串，仅保留 >0 整数；空 → errors.goods_id=validation.required）；"
							+ "sort 键必须出现（非 null/空白/空数组；宽松数值：非数字按 0、>0 向下取整、≤0 归 0、"
							+ "超 int 报 validation.numeric）；校验失败均 The given data was invalid. + errors，"
							+ "HTTP 200+422（控制器内 advice）。"
							+ " 副作用：按 company+distributor+goods_id 集合批量更新 community_items.sort"
							+ "（社区排序，列表接口 sort 键即此值；查无幂等成功）。成功 data={status:true}。",
			operationId = "community.item.sort.update",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							description =
									"排序字段（goods_id/sort 必填；JSON 时同名 query 与 body 等价、body 优先）",
							required = false,
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = CommunityItemSortBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "batch-array",
														summary = "数组批量设置排序 5",
														value = "{\"goods_id\":[1001,1002],\"sort\":5}"),
												@ExampleObject(
														name = "single-csv",
														summary = "逗号字符串 + 字符串数值（向下取整）",
														value = "{\"goods_id\":\"1001,1002\",\"sort\":\"3.7\"}")
											})))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success、data={status:true}；"
								+ "校验失败也走 HTTP 200：data.status_code=422（The given data was invalid. + "
								+ "errors.goods_id / errors.sort）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CommunityItemsWriteSuccessEnvelopeDoc.class,
													CommunityBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "批量更新成功（或查无幂等）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-goods",
											summary = "goods_id 缺失/全非法（HTTP 仍 200，data.status_code=422 + errors）",
											value =
													"{\"data\":{\"message\":\"The given data was invalid.\",\"status_code\":422,"
															+ "\"errors\":{\"goods_id\":[\"validation.required\"]}}}"),
									@ExampleObject(
											name = "fail-numeric",
											summary = "排序超 int 范围",
											value =
													"{\"data\":{\"message\":\"The given data was invalid.\",\"status_code\":422,"
															+ "\"errors\":{\"sort\":[\"validation.numeric\"]}}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败双形态：拦截器 401 Dingo 信封；控制器 JWT/company_id 缺失经 unauthorized=true"
								+ " 包装为「Unable to authenticate user.」+ code=401001（原文案「未登录」不透出）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CommunityAuthFailDingoEnvelopeDoc.class,
													CommunityAuthFailPlainEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "auth-missing",
											summary = "缺失/非法 Authorization（拦截器 Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials"
															+ " or an invalid authorization header.\",\"status_code\":401}}"),
									@ExampleObject(
											name = "auth-no-jwt",
											summary = "控制器未登录（GlobalExceptionHandler 包装）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,"
															+ "\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"激活/权限校验失败（拦截器阶段）：AdminAuthInterceptor.writeForbidden 写出 ApiResult.fail(403, msg)"
								+ "（NON_NULL，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CommunityForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden-route",
												summary = "路由权限不足（拦截器）",
												value = "{\"code\":403,\"msg\":\"您没有操作权限【community.item.sort.update】\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常：GlobalExceptionHandler.handleException → ApiResult.fail(500, \"服务器内部错误\")；"
								+ "含 JSON body 解析失败。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CommunityServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "community.item.sort.update")
	@PostMapping(value = "/itemSort", name = "修改商品排序编号")
	public ResponseEntity<ApiResult<Map<String, Object>>> updateItemSort(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true)
					@FlexibleBody(required = false) Map<String, Object> body) {
		Object rawUd = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(rawUd instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		Object cid = ud.get("company_id");
		if (cid == null) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = parseCompanyId(cid);

		Map<String, Object> merged = mergeInputLikeFlexibleResolver(request, body);
		String operatorType = stringVal(ud.get("operator_type"));
		int distributorId = 0;
		if ("distributor".equals(operatorType)) {
			distributorId = resolveDistributorIdForCreate(request, merged, ud);
		}

		List<Long> goodsIds = normalizeGoodsIds(merged.get("goods_id"));
		if (goodsIds.isEmpty()) {
			throw new BadRequestException(
					"The given data was invalid.", Map.of("goods_id", List.of("validation.required")));
		}

		if (!isSortInputPresent(merged)) {
			throw new BadRequestException(
					"The given data was invalid.", Map.of("sort", List.of("validation.required")));
		}

		int sortValue = parseSortForStorage(merged.get("sort"));

		communityItemsCreateService.updateSortByFilter(companyId, distributorId, goodsIds, sortValue);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", true)));
	}

	@Operation(
			summary = "删除商品",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 控制器 Operator JWT（缺失/company_id 缺失或非整数经 unauthorized=true"
							+ " 包装为 401001）。路径 goods_id 宽松解析（**非数字/≤0 按 0 处理**，不报参数错误）。"
							+ " distributor_id：distributor JWT 依次取 query 参数 → Activated 请求属性 → JWT distributor_id"
							+ "（宽松整数解析缺省 0）；非 distributor 恒 0 平台商品池。"
							+ " 守卫：商品处于**进行中的活动**（活动时间窗联表命中）报「活动中的商品不能删除」"
							+ "（HTTP 200+422）；否则按 company+distributor+goods_id 删除 community_items 行"
							+ "（**查无幂等成功**）。成功 data={status:true}。",
			operationId = "community.item.delete")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success、data={status:true}（含查无幂等）；"
								+ "业务失败也走 HTTP 200：data.status_code=422（活动中的商品不能删除）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CommunityItemsWriteSuccessEnvelopeDoc.class,
													CommunityBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "删除成功（或查无幂等）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-in-activity",
											summary = "活动中商品（HTTP 仍 200，data.status_code=422）",
											value = "{\"data\":{\"message\":\"活动中的商品不能删除\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "400",
				description =
						"distributor_id 参数类型绑定失败（Integer @RequestParam，MethodArgumentTypeMismatchException）："
								+ "HTTP 400 ApiResult.fail(400, \"参数类型错误: distributor_id\")（NON_NULL，data 省略；"
								+ "schema 同 plain code/msg 形态）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CommunityForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "bad-distributor",
												summary = "distributor_id 非整数（code 为 400）",
												value = "{\"code\":400,\"msg\":\"参数类型错误: distributor_id\"}"))),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败双形态：拦截器 401 Dingo 信封；控制器 JWT/company_id 缺失经 unauthorized=true"
								+ " 包装为「Unable to authenticate user.」+ code=401001（原文案「未登录」不透出）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CommunityAuthFailDingoEnvelopeDoc.class,
													CommunityAuthFailPlainEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "auth-missing",
											summary = "缺失/非法 Authorization（拦截器 Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials"
															+ " or an invalid authorization header.\",\"status_code\":401}}"),
									@ExampleObject(
											name = "auth-no-jwt",
											summary = "控制器未登录（GlobalExceptionHandler 包装）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,"
															+ "\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"激活/权限校验失败（拦截器阶段）：AdminAuthInterceptor.writeForbidden 写出 ApiResult.fail(403, msg)"
								+ "（NON_NULL，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CommunityForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden-route",
												summary = "路由权限不足（拦截器）",
												value = "{\"code\":403,\"msg\":\"您没有操作权限【community.item.delete】\"}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常：GlobalExceptionHandler.handleException → ApiResult.fail(500, \"服务器内部错误\")。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CommunityServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "community.item.delete")
	@DeleteMapping(value = "/item/{goods_id}", name = "删除商品")
	public ResponseEntity<ApiResult<Map<String, Object>>> deleteItem(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(description = "商品 id（宽松解析；非数字/≤0 按 0 处理，查无幂等成功）", required = true, example = "1001")
					@PathVariable("goods_id") String goodsId,
			@Parameter(description = "店铺 id（仅 distributor JWT 生效：query → Activated 属性 → JWT distributor_id 依次兜底，宽松解析缺省 0；非 distributor 恒 0；非整数 HTTP 400）",
					example = "12")
					@RequestParam(value = "distributor_id", required = false) Integer distributorIdParam) {
		Object rawUd = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(rawUd instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		Object cid = ud.get("company_id");
		if (cid == null) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = parseCompanyId(cid);
		String operatorType = stringVal(ud.get("operator_type"));
		int distributorIdVal = 0;
		if ("distributor".equals(operatorType)) {
			Map<String, Object> queryMerged = new LinkedHashMap<>();
			if (distributorIdParam != null) {
				queryMerged.put("distributor_id", distributorIdParam);
			}
			distributorIdVal = resolveDistributorIdForCreate(request, queryMerged, ud);
		}

		Long parsedGoods = toPositiveLong(goodsId);
		long goodsIdVal = parsedGoods != null ? parsedGoods : 0L;

		communityItemsListService.assertNotInActiveActivityForDelete(companyId, distributorIdVal, goodsIdVal);
		communityItemsCreateService.deleteByGoodsFilter(companyId, distributorIdVal, goodsIdVal);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", true)));
	}
}
