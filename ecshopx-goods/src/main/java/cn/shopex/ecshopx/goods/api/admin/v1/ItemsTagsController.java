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
import cn.shopex.ecshopx.common.annotation.ShopLog;
import cn.shopex.ecshopx.common.config.LangueProperties;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.common.web.locale.RequestCountryCode;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.espier.security.OperatorJwtAuthenticationFilter;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsTagsCreateActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsTagsCreateBizFailEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsTagsCreateBodyDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsTagsCreatePlainFailEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsTagsCreateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsTagsDeleteActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsTagsDeleteBizFailEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsTagsDeletePlainFailEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsTagsDeleteSuccessEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsTagsDetailActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsTagsDetailBizFailEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsTagsDetailEmptyEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsTagsDetailPlainFailEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsTagsDetailSuccessEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsTagsListActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsTagsListBizFailEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsTagsListPlainFailEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsTagsSortBizFailEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsTagsSortBodyDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsTagsSortSuccessEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsTagsItemsBizFailEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsTagsItemsSuccessEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsTagsListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsTagsRelItemActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsTagsRelItemBizFailEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsTagsRelItemBodyDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsTagsRelItemPlainFailEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsTagsRelItemSuccessEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsTagsUpdateActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsTagsUpdateBizFailEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsTagsUpdateBodyDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsTagsUpdatePlainFailEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsTagsUpdateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsTagsearchActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsTagsearchBizFailEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsTagsearchPlainFailEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsTagsearchSuccessEnvelopeDoc;
import cn.shopex.ecshopx.goods.service.ItemsTagsCreateService;
import cn.shopex.ecshopx.goods.service.ItemsTagsDeleteService;
import cn.shopex.ecshopx.goods.service.ItemsTagsQueryService;
import cn.shopex.ecshopx.goods.service.ItemsTagsRelService;
import cn.shopex.ecshopx.goods.service.ItemsTagsUpdateService;
import com.fasterxml.jackson.databind.ObjectMapper;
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
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@AdminAuth
@ShopLog
@Tag(name = "管理端-商品标签", description = "商品标签增删改查与商品关联标签（goods tag）")
@RestController("goodsAdminV1ItemsTags")
@RequestMapping("/api/v1/goods")
public class ItemsTagsController {

	@SuppressWarnings("unused")
	private final ObjectMapper objectMapper;
	private final ItemsTagsCreateService itemsTagsCreateService;
	private final ItemsTagsUpdateService itemsTagsUpdateService;
	private final ItemsTagsDeleteService itemsTagsDeleteService;
	private final ItemsTagsQueryService itemsTagsQueryService;
	private final ItemsTagsRelService itemsTagsRelService;
	private final LangueProperties langueProperties;

	public ItemsTagsController(ObjectMapper objectMapper, ItemsTagsCreateService itemsTagsCreateService,
			ItemsTagsUpdateService itemsTagsUpdateService, ItemsTagsDeleteService itemsTagsDeleteService,
			ItemsTagsQueryService itemsTagsQueryService, ItemsTagsRelService itemsTagsRelService,
			LangueProperties langueProperties) {
		this.objectMapper = objectMapper;
		this.itemsTagsCreateService = itemsTagsCreateService;
		this.itemsTagsUpdateService = itemsTagsUpdateService;
		this.itemsTagsDeleteService = itemsTagsDeleteService;
		this.itemsTagsQueryService = itemsTagsQueryService;
		this.itemsTagsRelService = itemsTagsRelService;
		this.langueProperties = langueProperties;
	}

	@Operation(
			summary = "添加商品标签",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法/过期/黑名单 → 真实 401 Dingo 信封 {data:{message,status_code:401}}；"
							+ "checkUserAuth 失败 → 真实 403 plain）；方法内 JWT 属性缺失 → UnauthorizedException「未登录」，"
							+ "本 Controller 无 @DingoResponse → 真实 401 plain {code:401,msg:\"未登录\"}。"
							+ "请求体 @FlexibleBody Map（操作级 requestBody 声明，参数 hidden）：application/json 时 query + body 合并（body 覆盖同名键），非 JSON 仅取 body。"
							+ "company_id 由 JWT readRequiredLong 注入（缺失/非数字 → 包装 422「company_id 缺失或无效」）；"
							+ "distributor_id 取 JWT（null→0；非数字 → 包装 422「distributor_id 无效」），不读请求 distributor_id。"
							+ "tag_name 必填（trim；null/空白 → 包装 422「标签名称不能为空」；同公司+同店铺同名 → 包装 422「标签名称不能重复」）；"
							+ "tag_color/font_color 必填（原样存储不 trim；null/空白 → 包装 422「标签颜色」/「标签字体颜色」）；"
							+ "front_show 必填（仅整数 0/1 或字符串 \"0\"/\"1\"；否则 → 包装 422「前台显示类型错误」）；description 可选；"
							+ "country_code 可选（merged 优先，回落 query/Accept-Language，缺省 zh-CN；决定多语言分片写入语种）。tag_icon 本端点不读取。"
							+ "**业务失败统一经 GoodsAdminV1ExceptionAdvice（HIGHEST_PRECEDENCE）包装为 HTTP 200 {data:{message,status_code:422}}，无真实 400/422**；"
							+ "@Activated(goods.tag.add) 失败 → 包装 500 + 业务码"
							+ "（400002 激活/店铺越权/权限信息 / 42014 未绑定角色 / 400500 菜单权限，需 common.check-superadmin-permission=true）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data:新建标签行}**（toTagRowMap 12 键；tag_id 自增、created/updated 当前秒、tag_icon null；"
							+ "无列表端点的 distributor_name/is_platform 富化与多语言覆盖）。"
							+ "副作用（事务）：items_tags insert + 多语言分片 upsert tag_name/description（afterTagInsert）；类级 @ShopLog 于非 GET 完成后写操作员日志。",
			operationId = "goods.tag.add",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "添加商品标签入参（@FlexibleBody；tag_name/tag_color/font_color/front_show 必填；JSON 时同名 query 键被 body 覆盖）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = GoodsTagsCreateBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "create",
														summary = "新建平台标签",
														value =
																"{\"tag_name\":\"热销\",\"tag_color\":\"#ff1939\",\"font_color\":\"#ffffff\","
																		+ "\"front_show\":1,\"description\":\"热销商品标签\",\"country_code\":\"zh-CN\"}"),
												@ExampleObject(
														name = "minimal",
														summary = "最小必填（front_show 字符串形态）",
														value =
																"{\"tag_name\":\"新品\",\"tag_color\":\"#00b578\",\"font_color\":\"#ffffff\","
																		+ "\"front_show\":\"0\"}")
											})))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 三形态：成功 → 标准 ApiResult data=新建标签行（见 GoodsTagsCreateRow）；"
								+ "业务/参数失败（GoodsAdminV1ExceptionAdvice）→ {data:{message,status_code:422}}；"
								+ "@Activated 失败 → {data:{message,status_code:500,code}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													GoodsTagsCreateSuccessEnvelopeDoc.class,
													GoodsTagsCreateBizFailEnvelopeDoc.class,
													GoodsTagsCreateActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "创建成功",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"tag_id\":1,\"company_id\":1,"
															+ "\"distributor_id\":0,\"tag_name\":\"热销\",\"tag_color\":\"#ff1939\","
															+ "\"font_color\":\"#ffffff\",\"description\":\"热销商品标签\",\"tag_icon\":null,"
															+ "\"front_show\":1,\"created\":1700000000,\"updated\":1700000000}}"),
									@ExampleObject(
											name = "biz-name-duplicate",
											summary = "同公司+同店铺同名（包装 422）",
											value = "{\"data\":{\"message\":\"标签名称不能重复\",\"status_code\":422}}"),
									@ExampleObject(
											name = "biz-name-missing",
											summary = "tag_name 缺省/空白（包装 422）",
											value = "{\"data\":{\"message\":\"标签名称不能为空\",\"status_code\":422}}"),
									@ExampleObject(
											name = "biz-front-show",
											summary = "front_show 非 0/1（包装 422）",
											value = "{\"data\":{\"message\":\"前台显示类型错误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "activated-not-active",
											summary = "@Activated 未激活（包装 500+400002）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":500,\"code\":400002}}"),
									@ExampleObject(
											name = "activated-no-permission",
											summary = "@Activated 菜单权限（包装 500+400500，需开启 check-superadmin-permission）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【goods.tag.add】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器/拦截器缺失/非法 Authorization 或过期/黑名单 → Dingo 信封 {data:{message,status_code:401}}；"
								+ "方法内 JWT 属性缺失 → UnauthorizedException「未登录」，无 Dingo 包装 → 标准 ApiResult {code:401,msg}（无 data）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysAuthFailDingoEnvelopeDoc.class,
													GoodsTagsCreatePlainFailEnvelopeDoc.class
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
											name = "unauthorized-plain",
											value = "{\"code\":401,\"msg\":\"未登录\"}")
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
	@Activated(routeAlias = "goods.tag.add")
	@PostMapping(value = "/tag", name = "添加商品标签")
	public ResponseEntity<ApiResult<Map<String, Object>>> createTags(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = readRequiredLong(ud, "company_id");
		long distributorId = readDistributorId(ud);

		Map<String, Object> merged = mergeInputLikeFlexibleResolver(request, body);

		String countryCode = RequestCountryCode.resolve(langueProperties, merged);

		validateCreateTagParams(merged);

		Map<String, Object> data = itemsTagsCreateService.createTag(companyId, distributorId, merged, countryCode);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	private void validateUpdateTagParams(Map<String, Object> merged) {
		Object tagIdObj = merged.get("tag_id");
		if (tagIdObj == null) {
			throw new ResourceException("tagId不能为空");
		}
		if (!(tagIdObj instanceof Number)) {
			try {
				Long.parseLong(tagIdObj.toString().trim());
			} catch (NumberFormatException e) {
				throw new ResourceException("tagId不能为空");
			}
		}
		Object tagNameObj = merged.get("tag_name");
		if (tagNameObj == null || !StringUtils.hasText(tagNameObj.toString().trim())) {
			throw new ResourceException("标签名称不能为空");
		}
		Object tagColorObj = merged.get("tag_color");
		if (tagColorObj == null || !StringUtils.hasText(tagColorObj.toString().trim())) {
			throw new ResourceException("标签颜色");
		}
		Object fontColorObj = merged.get("font_color");
		if (fontColorObj == null || !StringUtils.hasText(fontColorObj.toString().trim())) {
			throw new ResourceException("标签字体颜色");
		}
		assertValidFrontShow(merged.get("front_show"));
	}

	private void validateCreateTagParams(Map<String, Object> merged) {
		Object tagNameObj = merged.get("tag_name");
		if (tagNameObj == null || !StringUtils.hasText(tagNameObj.toString().trim())) {
			throw new ResourceException("标签名称不能为空");
		}
		Object tagColorObj = merged.get("tag_color");
		if (tagColorObj == null || !StringUtils.hasText(tagColorObj.toString().trim())) {
			throw new ResourceException("标签颜色");
		}
		Object fontColorObj = merged.get("font_color");
		if (fontColorObj == null || !StringUtils.hasText(fontColorObj.toString().trim())) {
			throw new ResourceException("标签字体颜色");
		}
		assertValidFrontShow(merged.get("front_show"));
	}

	private static void assertValidFrontShow(Object v) {
		if (v == null) {
			throw new ResourceException("前台显示类型错误");
		}
		if (v instanceof Integer || v instanceof Long || v instanceof Short || v instanceof Byte) {
			long lv = ((Number) v).longValue();
			if (lv != 0L && lv != 1L) {
				throw new ResourceException("前台显示类型错误");
			}
			return;
		}
		if (v instanceof Number) {
			throw new ResourceException("前台显示类型错误");
		}
		String s = v.toString().trim();
		if (!"0".equals(s) && !"1".equals(s)) {
			throw new ResourceException("前台显示类型错误");
		}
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

	private static long readDistributorId(Map<?, ?> ud) {
		Object v = ud.get("distributor_id");
		if (v == null) {
			return 0L;
		}
		if (v instanceof Number n) {
			return n.longValue();
		}
		try {
			return Long.parseLong(v.toString());
		} catch (NumberFormatException e) {
			throw new BadRequestException("distributor_id 无效");
		}
	}

	@Operation(
			summary = "删除商品标签",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法/过期/黑名单 → 真实 401 Dingo 信封 {data:{message,status_code:401}}；"
							+ "checkUserAuth 失败 → 真实 403 plain）；方法内 JWT 属性缺失 → UnauthorizedException「未登录」，"
							+ "本 Controller 无 @DingoResponse → 真实 401 plain {code:401,msg:\"未登录\"}。仅 path 入参（无 body/query 读取）。"
							+ "company_id 由 JWT readRequiredLong 注入（缺失/非数字 → 包装 422「company_id 缺失或无效」）。"
							+ "tag_id 宽松解析：trim 后 Long.parseLong；非数字/≤0 回落 0（不报错）。"
							+ "**幂等**：行不存在/他公司/tag_id=0 均不报错，仍返回成功；删除仅按 company_id+tag_id 限定，**无店铺权限校验**（与更新端点不同）。"
							+ "**业务失败统一经 GoodsAdminV1ExceptionAdvice（HIGHEST_PRECEDENCE）包装为 HTTP 200 {data:{message,status_code:422}}，无真实 400/422**；"
							+ "@Activated(goods.tag.delete) 失败 → 包装 500 + 业务码"
							+ "（400002 激活/店铺越权/权限信息 / 42014 未绑定角色 / 400500 菜单权限，需 common.check-superadmin-permission=true）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data:{status:true}}**。"
							+ "副作用（事务）：items_rel_tags 关联计数>0 时先删关联，再删 items_tags 行；多语言分片不随删；类级 @ShopLog 于非 GET 完成后写操作员日志。",
			operationId = "goods.tag.delete",
			parameters = {
				@Parameter(name = "tag_id", in = ParameterIn.PATH, description = "标签 ID（path 必填；trim 后整数解析；非数字/≤0 回落 0 不报错，幂等删除）", required = true, example = "1")
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 三形态：成功 → 标准 ApiResult data={status:true}（幂等：行不存在亦成功）；"
								+ "业务/参数失败（GoodsAdminV1ExceptionAdvice）→ {data:{message,status_code:422}}；"
								+ "@Activated 失败 → {data:{message,status_code:500,code}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													GoodsTagsDeleteSuccessEnvelopeDoc.class,
													GoodsTagsDeleteBizFailEnvelopeDoc.class,
													GoodsTagsDeleteActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "删除成功（行不存在亦此形态）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "biz-company",
											summary = "JWT company_id 缺失/非数字（包装 422）",
											value = "{\"data\":{\"message\":\"company_id 缺失或无效\",\"status_code\":422}}"),
									@ExampleObject(
											name = "activated-not-active",
											summary = "@Activated 未激活（包装 500+400002）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":500,\"code\":400002}}"),
									@ExampleObject(
											name = "activated-no-permission",
											summary = "@Activated 菜单权限（包装 500+400500，需开启 check-superadmin-permission）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【goods.tag.delete】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器/拦截器缺失/非法 Authorization 或过期/黑名单 → Dingo 信封 {data:{message,status_code:401}}；"
								+ "方法内 JWT 属性缺失 → UnauthorizedException「未登录」，无 Dingo 包装 → 标准 ApiResult {code:401,msg}（无 data）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysAuthFailDingoEnvelopeDoc.class,
													GoodsTagsDeletePlainFailEnvelopeDoc.class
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
											name = "unauthorized-plain",
											value = "{\"code\":401,\"msg\":\"未登录\"}")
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
	@Activated(routeAlias = "goods.tag.delete")
	@DeleteMapping(value = "/tag/{tag_id}", name = "删除商品标签")
	public ResponseEntity<ApiResult<Map<String, Object>>> deleteTag(
			@Parameter(hidden = true) HttpServletRequest request,
			@PathVariable("tag_id") String tagIdStr) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = readRequiredLong(ud, "company_id");
		long tagId;
		try {
			tagId = tagIdStr == null ? 0L : Long.parseLong(tagIdStr.trim());
		} catch (NumberFormatException e) {
			tagId = 0L;
		}
		if (tagId <= 0) {
			tagId = 0L;
		}
		itemsTagsDeleteService.deleteTag(companyId, tagId);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", true)));
	}

	@Operation(
			summary = "更新商品标签",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法/过期/黑名单 → 真实 401 Dingo 信封 {data:{message,status_code:401}}；"
							+ "checkUserAuth 失败 → 真实 403 plain）；方法内 JWT 属性缺失 → UnauthorizedException「未登录」，"
							+ "本 Controller 无 @DingoResponse → 真实 401 plain {code:401,msg:\"未登录\"}。"
							+ "请求体 @FlexibleBody Map（操作级 requestBody 声明，参数 hidden）：application/json 时 query + body 合并（body 覆盖同名键），非 JSON 仅取 body。"
							+ "company_id 由 JWT readRequiredLong 注入（缺失/非数字 → 包装 422「company_id 缺失或无效」）；"
							+ "distributor_id 取 JWT（null→0；非数字 → 包装 422「distributor_id 无效」），不读请求 distributor_id。"
							+ "tag_id 必填（整数/数字串；null/非数字 → 包装 422「tagId不能为空」）；tag_name 必填（trim；null/空白 →「标签名称不能为空」）；"
							+ "tag_color/font_color 必填（原样存储不 trim；null/空白 →「标签颜色」/「标签字体颜色」）；"
							+ "front_show 必填（仅整数 0/1 或字符串 \"0\"/\"1\"；否则 →「前台显示类型错误」）；"
							+ "description 可选（**仅键存在时更新**：null → 清空，缺省键保留原值）；country_code 可选（merged 优先，回落 query/Accept-Language，缺省 zh-CN）。"
							+ "业务校验：行不存在 → 包装 422「标签不存在」；他公司 →「未查询到更新数据」；"
							+ "JWT distributor_id≠0 且行店铺不一致 →「没有权限编辑该标签」（平台操作员 JWT=0 不限）；"
							+ "同公司+同行店铺同名（排除自身）→「标签名称不能重复」；update 影响 0 行 →「未查询到更新数据」。"
							+ "tag_id/distributor_id/created 不更新；tag_icon 本端点不读取。"
							+ "**业务失败统一经 GoodsAdminV1ExceptionAdvice（HIGHEST_PRECEDENCE）包装为 HTTP 200 {data:{message,status_code:422}}，无真实 400/422**；"
							+ "@Activated(goods.tag.update) 失败 → 包装 500 + 业务码"
							+ "（400002 激活/店铺越权/权限信息 / 42014 未绑定角色 / 400500 菜单权限，需 common.check-superadmin-permission=true）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data:更新后标签行}**（toTagRowMap 12 键；updated 当前秒；"
							+ "无列表端点的 distributor_name/is_platform 富化与多语言覆盖）。"
							+ "副作用（事务）：items_tags update + 多语言分片 upsert（仅 tag_name/description 键存在时，afterTagUpdate 按键分别 upsert）；"
							+ "类级 @ShopLog 于非 GET 完成后写操作员日志。",
			operationId = "goods.tag.update",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "更新商品标签入参（@FlexibleBody；tag_id/tag_name/tag_color/font_color/front_show 必填；JSON 时同名 query 键被 body 覆盖）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = GoodsTagsUpdateBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "update",
														summary = "更新标签（含 description 覆写）",
														value =
																"{\"tag_id\":1,\"tag_name\":\"热销\",\"tag_color\":\"#ff1939\","
																		+ "\"font_color\":\"#ffffff\",\"front_show\":1,\"description\":\"更新后的描述\","
																		+ "\"country_code\":\"zh-CN\"}"),
												@ExampleObject(
														name = "keep-description",
														summary = "不带 description 键（保留原描述）",
														value =
																"{\"tag_id\":1,\"tag_name\":\"热销\",\"tag_color\":\"#00b578\","
																		+ "\"font_color\":\"#ffffff\",\"front_show\":\"0\"}")
											})))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 三形态：成功 → 标准 ApiResult data=更新后标签行（见 GoodsTagsUpdateRow）；"
								+ "业务/参数失败（GoodsAdminV1ExceptionAdvice）→ {data:{message,status_code:422}}；"
								+ "@Activated 失败 → {data:{message,status_code:500,code}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													GoodsTagsUpdateSuccessEnvelopeDoc.class,
													GoodsTagsUpdateBizFailEnvelopeDoc.class,
													GoodsTagsUpdateActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "更新成功",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"tag_id\":1,\"company_id\":1,"
															+ "\"distributor_id\":0,\"tag_name\":\"热销\",\"tag_color\":\"#ff1939\","
															+ "\"font_color\":\"#ffffff\",\"description\":\"更新后的描述\",\"tag_icon\":null,"
															+ "\"front_show\":1,\"created\":1700000000,\"updated\":1700000100}}"),
									@ExampleObject(
											name = "biz-not-found",
											summary = "标签不存在（包装 422）",
											value = "{\"data\":{\"message\":\"标签不存在\",\"status_code\":422}}"),
									@ExampleObject(
											name = "biz-distributor-forbidden",
											summary = "店铺操作员编辑他店标签（包装 422）",
											value = "{\"data\":{\"message\":\"没有权限编辑该标签\",\"status_code\":422}}"),
									@ExampleObject(
											name = "biz-name-duplicate",
											summary = "同公司+同行店铺同名（包装 422）",
											value = "{\"data\":{\"message\":\"标签名称不能重复\",\"status_code\":422}}"),
									@ExampleObject(
											name = "biz-tag-id",
											summary = "tag_id 缺省/非数字（包装 422）",
											value = "{\"data\":{\"message\":\"tagId不能为空\",\"status_code\":422}}"),
									@ExampleObject(
											name = "activated-not-active",
											summary = "@Activated 未激活（包装 500+400002）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":500,\"code\":400002}}"),
									@ExampleObject(
											name = "activated-no-permission",
											summary = "@Activated 菜单权限（包装 500+400500，需开启 check-superadmin-permission）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【goods.tag.update】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器/拦截器缺失/非法 Authorization 或过期/黑名单 → Dingo 信封 {data:{message,status_code:401}}；"
								+ "方法内 JWT 属性缺失 → UnauthorizedException「未登录」，无 Dingo 包装 → 标准 ApiResult {code:401,msg}（无 data）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysAuthFailDingoEnvelopeDoc.class,
													GoodsTagsUpdatePlainFailEnvelopeDoc.class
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
											name = "unauthorized-plain",
											value = "{\"code\":401,\"msg\":\"未登录\"}")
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
	@Activated(routeAlias = "goods.tag.update")
	@PutMapping(value = "/tag", name = "更新商品标签")
	public ResponseEntity<ApiResult<Map<String, Object>>> updateTags(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = readRequiredLong(ud, "company_id");
		long distributorId = readDistributorId(ud);

		Map<String, Object> merged = mergeInputLikeFlexibleResolver(request, body);

		String countryCode = RequestCountryCode.resolve(langueProperties, merged);

		validateUpdateTagParams(merged);

		Map<String, Object> data = itemsTagsUpdateService.updateTag(companyId, distributorId, merged, countryCode);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "修改商品标签排序",
			description =
					"标签列表行内改排序（sort 越大越靠前，列表按 sort DESC、created DESC 展示）。鉴权面 admin（AdminAuth + Operator JWT；未登录 → 401）；"
							+ "权限别名复用 goods.tag.update（能编辑标签即可改排序，无需新增菜单权限）。"
							+ "company_id 由 JWT 注入（缺失/非数字 → 包装 422「company_id 缺失或无效」）；tag_id 非数字/≤0/标签不存在 → 包装 422「标签不存在」，他公司 →「未查询到更新数据」，店铺操作员改他店标签 →「没有权限编辑该标签」。"
							+ "Body：sort（数字/数字串；缺失/null 回落 0；非数字 → 包装 422「排序参数无效」）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data:{tag_id,sort}}**；业务失败经 GoodsAdminV1ExceptionAdvice 包装为 HTTP 200 {data:{message,status_code:422}}。",
			operationId = "goods.tag.sort",
			parameters = {
				@Parameter(name = "tag_id", in = ParameterIn.PATH, description = "标签 ID（path 必填；非数字/≤0 → 包装 422「标签不存在」）", required = true, example = "1")
			},
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "改排序入参（@FlexibleBody；sort 越大越靠前）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = GoodsTagsSortBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "sort",
														summary = "设置排序为 10",
														value = "{\"sort\":10}")
											})))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 三形态：成功 → 标准 ApiResult data={tag_id,sort}（见 GoodsTagsSortSuccessEnvelope）；"
								+ "业务/参数失败（GoodsAdminV1ExceptionAdvice）→ {data:{message,status_code:422}}；"
								+ "@Activated 失败 → {data:{message,status_code:500,code}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													GoodsTagsSortSuccessEnvelopeDoc.class,
													GoodsTagsSortBizFailEnvelopeDoc.class,
													GoodsTagsUpdateActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "改排序成功",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"tag_id\":1,\"sort\":10}}"),
									@ExampleObject(
											name = "biz-tag-not-found",
											summary = "标签不存在/tag_id 无效（包装 422）",
											value = "{\"data\":{\"message\":\"标签不存在\",\"status_code\":422}}"),
									@ExampleObject(
											name = "biz-sort-invalid",
											summary = "sort 非数字（包装 422）",
											value = "{\"data\":{\"message\":\"排序参数无效\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description = "真实 HTTP 401：过滤器/拦截器失败 → Dingo 信封；方法内 JWT 缺失 → 标准 ApiResult {code:401,msg:\"未登录\"}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysAuthFailDingoEnvelopeDoc.class,
													GoodsTagsUpdatePlainFailEnvelopeDoc.class
												}),
								examples =
										@ExampleObject(
												name = "unauthorized-plain",
												value = "{\"code\":401,\"msg\":\"未登录\"}"))),
		@ApiResponse(
				responseCode = "403",
				description = "真实 HTTP 403（checkUserAuth 失败）。",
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
	@Activated(routeAlias = "goods.tag.update")
	@PutMapping(value = "/tag/{tag_id}/sort", name = "修改商品标签排序")
	public ResponseEntity<ApiResult<Map<String, Object>>> updateTagSort(
			@Parameter(hidden = true) HttpServletRequest request,
			@PathVariable("tag_id") String tagIdStr,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = readRequiredLong(ud, "company_id");
		long distributorId = readDistributorId(ud);
		long tagId;
		try {
			tagId = tagIdStr == null ? 0L : Long.parseLong(tagIdStr.trim());
		} catch (NumberFormatException e) {
			tagId = 0L;
		}
		if (tagId <= 0) {
			throw new ResourceException("标签不存在");
		}
		Map<String, Object> merged = mergeInputLikeFlexibleResolver(request, body);
		Integer sort = parseSortParam(merged.get("sort"));
		Map<String, Object> data = itemsTagsUpdateService.updateSort(companyId, distributorId, tagId, sort);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	private static Integer parseSortParam(Object v) {
		if (v == null) {
			return 0;
		}
		if (v instanceof Number n) {
			return n.intValue();
		}
		try {
			return Integer.parseInt(v.toString().trim());
		} catch (NumberFormatException e) {
			throw new BadRequestException("排序参数无效");
		}
	}

	@Operation(
			summary = "商品标签列表",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法/过期/黑名单 → 真实 401 Dingo 信封 {data:{message,status_code:401}}；"
							+ "checkUserAuth 失败 → 真实 403 plain）；方法内 JWT 属性缺失 → UnauthorizedException「未登录」，"
							+ "本 Controller 无 @DingoResponse → 真实 401 plain {code:401,msg:\"未登录\"}。仅 query 入参（GET，无 body）。"
							+ "page/pageSize 必填（pageSize 仅接受 camelCase 键，page_size 不接受）：缺失 → 包装 422「page 必填」/「pageSize 必填」；"
							+ "非整数/page<1 → 包装 422「分页参数错误」；pageSize<1 或 >1000 → 包装 422「每页最多查询1000条数据」。"
							+ "JWT company_id 必填（缺失/非数字 → 包装 422「company_id 缺失或无效」）；JWT distributor_id null→0（非数字 → 包装 422「distributor_id 无效」）。"
							+ "店铺范围：tag_source=distributor → distributor_id>0；platform → distributor_id=0（忽略大小写；其他值走默认分支）；"
							+ "默认 q=query distributor_id（非数字 → 包装 422「distributor_id 无效」）或 JWT distributor_id；"
							+ "isPlatform=true/1 → distributor_id IN(0,q)，否则 EQ q；JWT distributor_id=0 且 query 有值且非 IN 模式 → 强制 EQ query 值；"
							+ "pageSize=500 → EQ 非零扩为 IN(0,eq)、IN 列表补 0（平台+店铺全集场景）。"
							+ "tag_name：trim 后先按多语言分片 tag_name LIKE（country_code 语种）与主表 LIKE 合并命中 tag_id IN；无命中 → 主表 tag_name LIKE。"
							+ "goods_ids：可选，按关联商品（SPU goods_id）多选筛选，逗号分隔或重复参数（如 goods_ids=55,56），OR 语义；"
							+ "非数字/≤0 → 包装 422「商品ID参数错误」；后端按 goods_id 查默认 SKU default_item_id 再匹配 items_rel_tags（不传或空串不筛选；与 tag_name 同传取交集；无命中直接返回空列表）。"
							+ "front_show：仅键存在时参与过滤；仅 0/1 有效（整数或字符串），否则 → 包装 422「前台显示类型错误」。"
							+ "country_code 缺省 zh-CN；多语言分片非空值覆盖行内 tag_name/description。"
							+ "行 = toTagRowMap 12 键 + distributor_name/is_platform/goods_count 富化（total>0 时：distributor_id>0 且查到店铺名 → 店铺名/false；否则 \"平台\"/true；goods_count 为 items_rel_tags 已关联商品数，无关联 0）；sort DESC、created DESC（sort 越大越靠前，行内改排序调 PUT /tag/{tag_id}/sort）。"
							+ "**业务失败统一经 GoodsAdminV1ExceptionAdvice（HIGHEST_PRECEDENCE）包装为 HTTP 200 {data:{message,status_code:422}}，无真实 400/422**；"
							+ "@Activated(goods.tag.list) 失败 → 包装 500 + 业务码"
							+ "（400002 激活/店铺越权/权限信息 / 42014 未绑定角色 / 400500 菜单权限，需 common.check-superadmin-permission=true）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data:{total_count,list}}**。只读，无写库（GET 不触发 @ShopLog 写入）。",
			operationId = "goods.tag.list",
			parameters = {
				@Parameter(name = "page", in = ParameterIn.QUERY, description = "页码（必填；≥1 整数；缺失 → 包装 422「page 必填」；非整数/<1 → 包装 422「分页参数错误」）", required = true, example = "1"),
				@Parameter(name = "pageSize", in = ParameterIn.QUERY, description = "每页条数（必填；仅 camelCase 键，page_size 不接受；1–1000；缺失 → 包装 422「pageSize 必填」；非整数 → 「分页参数错误」；越界 → 「每页最多查询1000条数据」；=500 时店铺范围扩为平台+店铺全集）", required = true, example = "10"),
				@Parameter(name = "tag_name", in = ParameterIn.QUERY, description = "标签名关键词（可选；trim；多语言分片 + 主表 LIKE 合并命中 tag_id IN；无命中 → 主表 LIKE）"),
				@Parameter(name = "country_code", in = ParameterIn.QUERY, description = "语言标签（可选，缺省 zh-CN；关键词多语言搜索与行内 tag_name/description 覆盖）", example = "zh-CN"),
				@Parameter(name = "tag_source", in = ParameterIn.QUERY, description = "标签来源（可选；distributor → 仅店铺标签 distributor_id>0；platform → 仅平台标签 distributor_id=0；忽略大小写；其他值走默认店铺范围）", example = "platform"),
				@Parameter(name = "isPlatform", in = ParameterIn.QUERY, description = "含平台标签（可选；true/1 → distributor_id IN(0,q)；否则 EQ q；tag_source=distributor/platform 时不生效）", example = "true"),
				@Parameter(name = "distributor_id", in = ParameterIn.QUERY, description = "店铺 ID（可选；long；非数字 → 包装 422「distributor_id 无效」；缺省回落 JWT distributor_id；JWT distributor_id=0 且本键有值且非 IN 模式 → 强制 EQ 本键值）", example = "0"),
				@Parameter(name = "front_show", in = ParameterIn.QUERY, description = "前台显示（可选；仅键存在时参与过滤；仅 0/1 有效，否则 → 包装 422「前台显示类型错误」）", example = "1"),
				@Parameter(name = "goods_ids", in = ParameterIn.QUERY, description = "关联商品 SPU ID 多选筛选（可选；逗号分隔如 55,56 或重复参数；OR 语义：查 items.default_item_id 后匹配 items_rel_tags；非数字/≤0 → 包装 422「商品ID参数错误」）", example = "55,56")
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 三形态：成功 → 标准 ApiResult data={total_count,list}（行见 GoodsTagsListRow；无命中 list=[]、total_count=0）；"
								+ "业务/参数失败（GoodsAdminV1ExceptionAdvice）→ {data:{message,status_code:422}}；"
								+ "@Activated 失败 → {data:{message,status_code:500,code}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													GoodsTagsListSuccessEnvelopeDoc.class,
													GoodsTagsListBizFailEnvelopeDoc.class,
													GoodsTagsListActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "有命中",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,\"list\":[{\"tag_id\":1,"
															+ "\"company_id\":1,\"distributor_id\":0,\"tag_name\":\"热销\",\"tag_color\":\"#ff1939\","
															+ "\"font_color\":\"#ffffff\",\"description\":null,\"tag_icon\":null,\"front_show\":1,\"sort\":10,"
															+ "\"created\":1700000000,\"updated\":1700000000,\"distributor_name\":\"平台\","
															+ "\"is_platform\":true,\"goods_count\":12}]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无命中",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":0,\"list\":[]}}"),
									@ExampleObject(
											name = "biz-page-missing",
											summary = "page 缺失（包装 422）",
											value = "{\"data\":{\"message\":\"page 必填\",\"status_code\":422}}"),
									@ExampleObject(
											name = "biz-pagesize-max",
											summary = "pageSize 越界（包装 422）",
											value = "{\"data\":{\"message\":\"每页最多查询1000条数据\",\"status_code\":422}}"),
									@ExampleObject(
											name = "biz-front-show",
											summary = "front_show 非 0/1（包装 422）",
											value = "{\"data\":{\"message\":\"前台显示类型错误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "activated-not-active",
											summary = "@Activated 未激活（包装 500+400002）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":500,\"code\":400002}}"),
									@ExampleObject(
											name = "activated-no-permission",
											summary = "@Activated 菜单权限（包装 500+400500，需开启 check-superadmin-permission）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【goods.tag.list】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器/拦截器缺失/非法 Authorization 或过期/黑名单 → Dingo 信封 {data:{message,status_code:401}}；"
								+ "方法内 JWT 属性缺失 → UnauthorizedException「未登录」，无 Dingo 包装 → 标准 ApiResult {code:401,msg}（无 data）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysAuthFailDingoEnvelopeDoc.class,
													GoodsTagsListPlainFailEnvelopeDoc.class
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
											name = "unauthorized-plain",
											value = "{\"code\":401,\"msg\":\"未登录\"}")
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
	@Activated(routeAlias = "goods.tag.list")
	@GetMapping(value = "/tag", name = "商品标签列表")
	public ResponseEntity<ApiResult<Map<String, Object>>> getTagsList(
			@Parameter(hidden = true) HttpServletRequest request,
			@RequestParam(name = "page", required = false) String pageStr,
			@RequestParam(name = "tag_name", required = false) String tagName,
			@RequestParam(name = "country_code", required = false) String countryCode,
			@RequestParam(name = "tag_source", required = false) String tagSource,
			@RequestParam(name = "isPlatform", required = false) String isPlatformStr,
			@RequestParam(name = "distributor_id", required = false) String distributorIdQueryStr,
			@RequestParam(name = "goods_ids", required = false) List<String> goodsIdsParams) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = readRequiredLong(ud, "company_id");
		long jwtDistributorId = readDistributorId(ud);

		if (!StringUtils.hasText(pageStr)) {
			throw new BadRequestException("page 必填");
		}
		int page;
		try {
			page = Integer.parseInt(pageStr.trim());
		} catch (NumberFormatException e) {
			throw new BadRequestException("分页参数错误");
		}
		// 分页查询参数仅接受 camelCase 键名 pageSize；不接受 page_size
		String pageSizeRaw = request.getParameter("pageSize");
		if (!StringUtils.hasText(pageSizeRaw)) {
			throw new BadRequestException("pageSize 必填");
		}
		int pageSize;
		try {
			pageSize = Integer.parseInt(pageSizeRaw.trim());
		} catch (NumberFormatException e) {
			throw new BadRequestException("分页参数错误");
		}

		boolean frontShowParameterPresent = request.getParameterMap().containsKey("front_show");
		Integer frontShowValue = null;
		if (frontShowParameterPresent) {
			String rawFront = request.getParameter("front_show");
			assertValidFrontShow(rawFront);
			frontShowValue = frontShowToInt(rawFront);
		}

		Boolean isPlatform = parseIsPlatformFlag(isPlatformStr);
		List<Long> goodsIds = parseOptionalGoodsIds(goodsIdsParams);

		Map<String, Object> data = itemsTagsQueryService.getTagsList(companyId, jwtDistributorId, page, pageSize, tagName, frontShowParameterPresent,
				frontShowValue, countryCode, tagSource, isPlatform, distributorIdQueryStr, goodsIds);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	private static List<Long> parseOptionalGoodsIds(List<String> goodsIdsParams) {
		if (goodsIdsParams == null || goodsIdsParams.isEmpty()) {
			return List.of();
		}
		java.util.LinkedHashSet<Long> seen = new java.util.LinkedHashSet<>();
		for (String rawToken : goodsIdsParams) {
			if (!StringUtils.hasText(rawToken)) {
				continue;
			}
			for (String part : rawToken.split(",")) {
				if (!StringUtils.hasText(part)) {
					continue;
				}
				long v;
				try {
					v = Long.parseLong(part.trim());
				} catch (NumberFormatException e) {
					throw new BadRequestException("商品ID参数错误");
				}
				if (v <= 0L) {
					throw new BadRequestException("商品ID参数错误");
				}
				seen.add(v);
			}
		}
		return new ArrayList<>(seen);
	}

	private static Integer frontShowToInt(Object v) {
		if (v instanceof Number n) {
			return (int) n.longValue();
		}
		return Integer.parseInt(v.toString().trim());
	}

	private static Boolean parseIsPlatformFlag(String s) {
		if (!StringUtils.hasText(s)) {
			return false;
		}
		String t = s.trim().toLowerCase();
		return "true".equals(t) || "1".equals(t);
	}

	@Operation(
			summary = "商品标签详情",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法/过期/黑名单 → 真实 401 Dingo 信封 {data:{message,status_code:401}}；"
							+ "checkUserAuth 失败 → 真实 403 plain）；方法内 JWT 属性缺失 → UnauthorizedException「未登录」，"
							+ "本 Controller 无 @DingoResponse → 真实 401 plain {code:401,msg:\"未登录\"}。仅 path 入参（无 body/query 读取）。"
							+ "company_id 由 JWT readRequiredLong 注入（缺失/非数字 → 包装 422「company_id 缺失或无效」）。"
							+ "tag_id 宽松解析：trim 后 Long.parseLong；非数字/≤0 回落 0（不报错）。"
							+ "**data 双形态**（ApiResult<Object>）：selectById 命中且 company_id 一致 → 标签行（toTagRowMap 12 键，主表原值；"
							+ "无多语言覆盖与 distributor_name/is_platform 富化）；行不存在/他公司/公司为空/tag_id 回落 0 → **空形态 data=[]**（ECX-10948，仍 HTTP 200 成功）。"
							+ "**业务失败统一经 GoodsAdminV1ExceptionAdvice（HIGHEST_PRECEDENCE）包装为 HTTP 200 {data:{message,status_code:422}}，无真实 400/422**；"
							+ "@Activated(goods.tag.get) 失败 → 包装 500 + 业务码"
							+ "（400002 激活/店铺越权/权限信息 / 42014 未绑定角色 / 400500 菜单权限，需 common.check-superadmin-permission=true）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data:行|[]}**。只读，无写库（GET 不触发 @ShopLog 写入）。",
			operationId = "goods.tag.get",
			parameters = {
				@Parameter(name = "tag_id", in = ParameterIn.PATH, description = "标签 ID（path 必填；trim 后整数解析；非数字/≤0 回落 0 → 空形态 data=[]）", required = true, example = "1")
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 四形态：命中 → 标准 ApiResult data=标签行（见 GoodsTagsDetailRow）；"
								+ "行不存在/他公司/tag_id 无效 → 空形态 data=[]；"
								+ "业务/参数失败（GoodsAdminV1ExceptionAdvice）→ {data:{message,status_code:422}}；"
								+ "@Activated 失败 → {data:{message,status_code:500,code}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													GoodsTagsDetailSuccessEnvelopeDoc.class,
													GoodsTagsDetailEmptyEnvelopeDoc.class,
													GoodsTagsDetailBizFailEnvelopeDoc.class,
													GoodsTagsDetailActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "命中（主表原值行）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"tag_id\":1,\"company_id\":1,"
															+ "\"distributor_id\":0,\"tag_name\":\"热销\",\"tag_color\":\"#ff1939\","
															+ "\"font_color\":\"#ffffff\",\"description\":null,\"tag_icon\":null,"
															+ "\"front_show\":1,\"created\":1700000000,\"updated\":1700000000}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "行不存在/他公司/tag_id 无效（空形态）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}"),
									@ExampleObject(
											name = "biz-company",
											summary = "JWT company_id 缺失/非数字（包装 422）",
											value = "{\"data\":{\"message\":\"company_id 缺失或无效\",\"status_code\":422}}"),
									@ExampleObject(
											name = "activated-not-active",
											summary = "@Activated 未激活（包装 500+400002）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":500,\"code\":400002}}"),
									@ExampleObject(
											name = "activated-no-permission",
											summary = "@Activated 菜单权限（包装 500+400500，需开启 check-superadmin-permission）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【goods.tag.get】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器/拦截器缺失/非法 Authorization 或过期/黑名单 → Dingo 信封 {data:{message,status_code:401}}；"
								+ "方法内 JWT 属性缺失 → UnauthorizedException「未登录」，无 Dingo 包装 → 标准 ApiResult {code:401,msg}（无 data）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysAuthFailDingoEnvelopeDoc.class,
													GoodsTagsDetailPlainFailEnvelopeDoc.class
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
											name = "unauthorized-plain",
											value = "{\"code\":401,\"msg\":\"未登录\"}")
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
	@Activated(routeAlias = "goods.tag.get")
	@GetMapping(value = "/tag/{tag_id}", name = "商品标签详情")
	public ResponseEntity<ApiResult<Object>> getTagsInfo(
			@Parameter(hidden = true) HttpServletRequest request,
			@PathVariable("tag_id") String tagIdStr) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = readRequiredLong(ud, "company_id");
		long tagId;
		try {
			tagId = tagIdStr == null ? 0L : Long.parseLong(tagIdStr.trim());
		} catch (NumberFormatException e) {
			tagId = 0L;
		}
		if (tagId <= 0) {
			tagId = 0L;
		}
		Object data = itemsTagsQueryService.getTagInfoByTagId(companyId, tagId);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "标签关联商品列表",
			description =
					"标签列表页「关联商品 N 件 → 查看」：按标签分页查看关联商品。鉴权面 admin（AdminAuth + Operator JWT；未登录 → 401）；"
							+ "权限别名复用 goods.tag.get（能看标签详情即可查看关联商品，无需新增菜单权限）。"
							+ "company_id 由 JWT 注入（缺失/非数字 → 包装 422「company_id 缺失或无效」）；tag_id 非数字/≤0 或标签不存在/他公司 → 包装 422「标签不存在」。"
							+ "page/pageSize 必填：缺失 → 包装 422「page 必填」/「pageSize 必填」；非整数/page<1 →「分页参数错误」；pageSize 越界 →「每页最多查询1000条数据」。"
							+ "口径：items_rel_tags 按 company_id+tag_id 分页（关联 id 升序），total_count 与列表页关联件数一致；"
							+ "行回商品展示字段（item_id/goods_id/item_name/item_bn/goods_bn/pics/price/market_price/store/approve_status/distributor_id/created），商品已删除/他司时仅保留 item_id 占位（其余 null、pics=[]）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data:{tag_id,tag_name,total_count,list}}**。只读。",
			operationId = "goods.tag.items",
			parameters = {
				@Parameter(name = "tag_id", in = ParameterIn.PATH, description = "标签 ID（path 必填；非数字/≤0/不存在/他公司 → 包装 422「标签不存在」）", required = true, example = "1"),
				@Parameter(name = "page", in = ParameterIn.QUERY, description = "页码（必填；≥1 整数）", required = true, example = "1"),
				@Parameter(name = "pageSize", in = ParameterIn.QUERY, description = "每页条数（必填；仅 camelCase 键；1–1000）", required = true, example = "10")
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 三形态：成功 → 标准 ApiResult data={tag_id,tag_name,total_count,list}（见 GoodsTagsItemsSuccessEnvelope）；"
								+ "业务/参数失败（GoodsAdminV1ExceptionAdvice）→ {data:{message,status_code:422}}；"
								+ "@Activated 失败 → {data:{message,status_code:500,code}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													GoodsTagsItemsSuccessEnvelopeDoc.class,
													GoodsTagsItemsBizFailEnvelopeDoc.class,
													GoodsTagsDetailActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "有命中",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"tag_id\":1,\"tag_name\":\"New\",\"total_count\":12,"
															+ "\"list\":[{\"item_id\":101,\"goods_id\":55,\"item_name\":\"示例商品\",\"item_bn\":\"BN101\","
															+ "\"goods_bn\":\"GB55\",\"pics\":[\"https://example.com/1.jpg\"],\"price\":19900,"
															+ "\"market_price\":29900,\"store\":10,\"approve_status\":\"onsale\",\"distributor_id\":0,"
															+ "\"created\":1700000000}]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "标签无关联商品",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"tag_id\":1,\"tag_name\":\"New\",\"total_count\":0,\"list\":[]}}"),
									@ExampleObject(
											name = "biz-tag-not-found",
											summary = "标签不存在/他公司/tag_id 无效（包装 422）",
											value = "{\"data\":{\"message\":\"标签不存在\",\"status_code\":422}}"),
									@ExampleObject(
											name = "biz-page-missing",
											summary = "page 缺失（包装 422）",
											value = "{\"data\":{\"message\":\"page 必填\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description = "真实 HTTP 401：过滤器/拦截器失败 → Dingo 信封；方法内 JWT 缺失 → 标准 ApiResult {code:401,msg:\"未登录\"}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysAuthFailDingoEnvelopeDoc.class,
													GoodsTagsDetailPlainFailEnvelopeDoc.class
												}),
								examples =
										@ExampleObject(
												name = "unauthorized-plain",
												value = "{\"code\":401,\"msg\":\"未登录\"}"))),
		@ApiResponse(
				responseCode = "403",
				description = "真实 HTTP 403（checkUserAuth 失败）。",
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
	@Activated(routeAlias = "goods.tag.get")
	@GetMapping(value = "/tag/{tag_id}/items", name = "标签关联商品列表")
	public ResponseEntity<ApiResult<Map<String, Object>>> getTagItems(
			@Parameter(hidden = true) HttpServletRequest request,
			@PathVariable("tag_id") String tagIdStr,
			@RequestParam(name = "page", required = false) String pageStr) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = readRequiredLong(ud, "company_id");
		long tagId;
		try {
			tagId = tagIdStr == null ? 0L : Long.parseLong(tagIdStr.trim());
		} catch (NumberFormatException e) {
			tagId = 0L;
		}
		if (tagId <= 0) {
			throw new ResourceException("标签不存在");
		}
		if (!StringUtils.hasText(pageStr)) {
			throw new BadRequestException("page 必填");
		}
		int page;
		try {
			page = Integer.parseInt(pageStr.trim());
		} catch (NumberFormatException e) {
			throw new BadRequestException("分页参数错误");
		}
		String pageSizeRaw = request.getParameter("pageSize");
		if (!StringUtils.hasText(pageSizeRaw)) {
			throw new BadRequestException("pageSize 必填");
		}
		int pageSize;
		try {
			pageSize = Integer.parseInt(pageSizeRaw.trim());
		} catch (NumberFormatException e) {
			throw new BadRequestException("分页参数错误");
		}
		Map<String, Object> data = itemsTagsQueryService.getTagItems(companyId, tagId, page, pageSize);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "商品关联标签",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封 {data:{message,status_code:401}}；"
							+ "checkUserAuth 失败 → 真实 403 plain）；方法内 JWT 属性缺失 → UnauthorizedException「未登录」→ 真实 401 plain {code:401,msg}（本 Controller 无 @DingoResponse）。"
							+ "请求体 @FlexibleBody Map（操作级 requestBody 声明，参数 hidden）：application/json 时 query + body 合并（body 覆盖同名键），非 JSON 仅取 body。"
							+ "company_id 由 JWT readRequiredLong 注入（缺失/非数字 → 包装 422「company_id 缺失或无效」）。"
							+ "item_ids 必填（多形态：数字 → 单值；逗号串 → 拆分（空白段跳过）；数组 → 批量；空 → 包装 422「请选择商品」；非数字段/非法元素 → 包装 422「参数格式错误」）；"
							+ "tag_ids 可选（多形态同 item_ids；缺省/空 → 清空关联）。"
							+ "写入分支：双数组 → 逐商品差量同步（增缺失/删多余）；item_ids 单值（非数组须恰 1 个，否则 参数格式错误）→ 先删该商品全部关联再插 tag_ids；"
							+ "item_ids 数组 + tag_ids 单值（非数组且 >1 → 参数格式错误；空 → 0 清空）→ 逐商品先删全部再插单标签。"
							+ "tag_ids 非空且商品存在 → 活动冲突校验，失败 → 包装 422「商品标签导致活动冲突」或活动侧动态文案。"
							+ "**业务失败统一经 GoodsAdminV1ExceptionAdvice（HIGHEST_PRECEDENCE）包装为 HTTP 200 {data:{message,status_code[,code]}}，无真实 400/422**；"
							+ "@Activated(goods.tag.rel) 失败 → 500 + 业务码"
							+ "（400002 激活/店铺越权/权限信息 / 42014 未绑定角色 / 400500 菜单权限，需 common.check-superadmin-permission=true）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data:{status:true}}**。"
							+ "副作用（事务）：items_rel_tags 差量同步/先删后插；提交后派发 ItemTagEditEvent（{company_id}，异步）；类级 @ShopLog 于非 GET 完成后写操作员日志。",
			operationId = "goods.tag.rel",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "商品关联标签入参（@FlexibleBody；item_ids 必填；tag_ids 可选空清空；JSON 时同名 query 键被 body 覆盖）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = GoodsTagsRelItemBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "batch-sync",
														summary = "双数组差量同步",
														value = "{\"item_ids\":[101,102],\"tag_ids\":[1,2]}"),
												@ExampleObject(
														name = "single-item",
														summary = "单商品设置标签（先删后插）",
														value = "{\"item_ids\":101,\"tag_ids\":[1,2]}"),
												@ExampleObject(
														name = "clear",
														summary = "清空标签（tag_ids 缺省）",
														value = "{\"item_ids\":[101,102]}")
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
													GoodsTagsRelItemSuccessEnvelopeDoc.class,
													GoodsTagsRelItemBizFailEnvelopeDoc.class,
													GoodsTagsRelItemActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "关联成功",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "biz-items-required",
											summary = "item_ids 空（包装 422）",
											value = "{\"data\":{\"message\":\"请选择商品\",\"status_code\":422}}"),
									@ExampleObject(
											name = "biz-format",
											summary = "ID 非数字/形态非法（包装 422）",
											value = "{\"data\":{\"message\":\"参数格式错误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "biz-activity-conflict",
											summary = "活动冲突（包装 422）",
											value = "{\"data\":{\"message\":\"商品标签导致活动冲突\",\"status_code\":422}}"),
									@ExampleObject(
											name = "biz-company-missing",
											summary = "JWT company_id 缺失（包装 422）",
											value = "{\"data\":{\"message\":\"company_id 缺失或无效\",\"status_code\":422}}"),
									@ExampleObject(
											name = "activated-not-active",
											summary = "@Activated 未激活（包装 500+400002）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":500,\"code\":400002}}"),
									@ExampleObject(
											name = "activated-no-permission",
											summary = "@Activated 菜单权限（包装 500+400500，需开启 check-superadmin-permission）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【goods.tag.rel】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器/拦截器缺失/非法 Authorization 或过期/黑名单 → Dingo 信封 {data:{message,status_code:401}}；"
								+ "方法内 JWT 属性缺失 → UnauthorizedException「未登录」→ 标准 ApiResult {code:401,msg}（无 data，本 Controller 无 Dingo 包装）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysAuthFailDingoEnvelopeDoc.class,
													GoodsTagsRelItemPlainFailEnvelopeDoc.class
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
											name = "unauthorized",
											value = "{\"code\":401,\"msg\":\"未登录\"}")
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
	@Activated(routeAlias = "goods.tag.rel")
	@PostMapping(value = "/reltag", name = "商品关联标签")
	public ResponseEntity<ApiResult<Map<String, Object>>> tagsRelItem(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = readRequiredLong(ud, "company_id");
		Map<String, Object> merged = mergeInputLikeFlexibleResolver(request, body);
		itemsTagsRelService.relateTags(companyId, merged);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", true)));
	}

	@Operation(
			summary = "按标签查商品",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法/过期/黑名单 → 真实 401 Dingo 信封 {data:{message,status_code:401}}；"
							+ "checkUserAuth 失败 → 真实 403 plain）；方法内 JWT 属性缺失 → UnauthorizedException「未登录」，"
							+ "本 Controller 无 @DingoResponse → 真实 401 plain {code:401,msg:\"未登录\"}。仅 query 入参（GET，无 body）。"
							+ "tag_id 多值/逗号分隔；逐值 trim：空白/\"0\"/非数字/≤0 跳过（不报错）。"
							+ "**早退**：tag_id 缺省/空/全无效 → data=[]（此时不读 JWT company_id，company_id 缺失亦成功）。"
							+ "存在有效 tag_id 时：company_id 由 JWT readRequiredLong 注入（缺失/非数字 → 包装 422「company_id 缺失或无效」）；"
							+ "items_rel_tags 按 company_id+tag_id eq/in 查询，item_id 升序去重（null 跳过），逐 ID 字符串化返回。"
							+ "**业务失败统一经 GoodsAdminV1ExceptionAdvice（HIGHEST_PRECEDENCE）包装为 HTTP 200 {data:{message,status_code:422}}，无真实 400/422**；"
							+ "@Activated(goods.tagsearch) 失败 → 包装 500 + 业务码"
							+ "（400002 激活/店铺越权/权限信息 / 42014 未绑定角色 / 400500 菜单权限，需 common.check-superadmin-permission=true）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data:商品 ID 字符串数组}**（无命中 []）。只读，无写库（GET 不触发 @ShopLog 写入）。",
			operationId = "goods.tagsearch",
			parameters = {
				@Parameter(name = "tag_id", in = ParameterIn.QUERY, description = "标签 ID（可选；多值/逗号分隔；trim 后空白/0/非数字/≤0 跳过；缺省/全无效 → data=[]）", example = "1")
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 三形态：成功 → 标准 ApiResult data=商品 ID 字符串数组（升序去重；无命中/标签全无效 []）；"
								+ "业务/参数失败（GoodsAdminV1ExceptionAdvice）→ {data:{message,status_code:422}}；"
								+ "@Activated 失败 → {data:{message,status_code:500,code}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													GoodsTagsearchSuccessEnvelopeDoc.class,
													GoodsTagsearchBizFailEnvelopeDoc.class,
													GoodsTagsearchActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "有命中（商品 ID 字符串数组）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[\"101\",\"102\"]}"),
									@ExampleObject(
											name = "success-empty",
											summary = "tag_id 缺省/全无效或无关联商品",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}"),
									@ExampleObject(
											name = "biz-company",
											summary = "JWT company_id 缺失/非数字（包装 422）",
											value = "{\"data\":{\"message\":\"company_id 缺失或无效\",\"status_code\":422}}"),
									@ExampleObject(
											name = "activated-not-active",
											summary = "@Activated 未激活（包装 500+400002）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":500,\"code\":400002}}"),
									@ExampleObject(
											name = "activated-no-permission",
											summary = "@Activated 菜单权限（包装 500+400500，需开启 check-superadmin-permission）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【goods.tagsearch】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器/拦截器缺失/非法 Authorization 或过期/黑名单 → Dingo 信封 {data:{message,status_code:401}}；"
								+ "方法内 JWT 属性缺失 → UnauthorizedException「未登录」，无 Dingo 包装 → 标准 ApiResult {code:401,msg}（无 data）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysAuthFailDingoEnvelopeDoc.class,
													GoodsTagsearchPlainFailEnvelopeDoc.class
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
											name = "unauthorized-plain",
											value = "{\"code\":401,\"msg\":\"未登录\"}")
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
	@Activated(routeAlias = "goods.tagsearch")
	@GetMapping(value = "/tagsearch", name = "按标签查商品")
	public ResponseEntity<ApiResult<List<String>>> getItemIdsByTagids(
			@Parameter(hidden = true) HttpServletRequest request,
			@RequestParam(name = "tag_id", required = false) List<String> tagIdParams) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		if (tagIdParams == null || tagIdParams.isEmpty()) {
			return ResponseEntity.ok(ApiResult.ok(List.of()));
		}
		List<Long> tagIds = parsePositiveTagIds(tagIdParams);
		if (tagIds.isEmpty()) {
			return ResponseEntity.ok(ApiResult.ok(List.of()));
		}
		long companyId = readRequiredLong(ud, "company_id");
		List<String> data = itemsTagsQueryService.getItemIdsByTagIds(companyId, tagIds);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	private static List<Long> parsePositiveTagIds(List<String> tagIdParams) {
		List<Long> out = new ArrayList<>();
		for (String token : tagIdParams) {
			if (token == null) {
				continue;
			}
			String t = token.trim();
			if (t.isEmpty() || "0".equals(t)) {
				continue;
			}
			try {
				long v = Long.parseLong(t);
				if (v <= 0L) {
					continue;
				}
				out.add(v);
			} catch (NumberFormatException ignored) {
				// skip invalid token
			}
		}
		return out;
	}
}
