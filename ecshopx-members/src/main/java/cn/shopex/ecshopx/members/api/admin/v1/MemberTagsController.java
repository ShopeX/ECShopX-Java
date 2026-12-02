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

package cn.shopex.ecshopx.members.api.admin.v1;

import cn.shopex.ecshopx.common.annotation.Activated;
import cn.shopex.ecshopx.common.annotation.AdminAuth;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.ShopLog;
import cn.shopex.ecshopx.common.auth.DualJwtSupport;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.common.web.FlexibleHttpServletParameterMap;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailWrappedEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysBizFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.members.api.admin.v1.doc.MemberRelTagActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.members.api.admin.v1.doc.MemberRelTagBodyDoc;
import cn.shopex.ecshopx.members.api.admin.v1.doc.MemberRelTagDelActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.members.api.admin.v1.doc.MemberRelTagDelBodyDoc;
import cn.shopex.ecshopx.members.api.admin.v1.doc.MemberRelTagDelSuccessEnvelopeDoc;
import cn.shopex.ecshopx.members.api.admin.v1.doc.MemberRelTagSuccessEnvelopeDoc;
import cn.shopex.ecshopx.members.api.admin.v1.doc.MemberTagCreateActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.members.api.admin.v1.doc.MemberTagCreateBodyDoc;
import cn.shopex.ecshopx.members.api.admin.v1.doc.MemberTagCreateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.members.api.admin.v1.doc.MemberTagDeleteActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.members.api.admin.v1.doc.MemberTagDeleteSuccessEnvelopeDoc;
import cn.shopex.ecshopx.members.api.admin.v1.doc.MemberTagDetailActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.members.api.admin.v1.doc.MemberTagDetailEmptyEnvelopeDoc;
import cn.shopex.ecshopx.members.api.admin.v1.doc.MemberTagDetailSuccessEnvelopeDoc;
import cn.shopex.ecshopx.members.api.admin.v1.doc.MemberTagGroupCreateActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.members.api.admin.v1.doc.MemberTagGroupCreateBodyDoc;
import cn.shopex.ecshopx.members.api.admin.v1.doc.MemberTagGroupCreateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.members.api.admin.v1.doc.MemberTagGroupDeleteActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.members.api.admin.v1.doc.MemberTagGroupDeleteSuccessEnvelopeDoc;
import cn.shopex.ecshopx.members.api.admin.v1.doc.MemberTagGroupListActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.members.api.admin.v1.doc.MemberTagGroupListRowDoc;
import cn.shopex.ecshopx.members.api.admin.v1.doc.MemberTagGroupListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.members.api.admin.v1.doc.MemberTagGroupRowDoc;
import cn.shopex.ecshopx.members.api.admin.v1.doc.MemberTagGroupUpdateActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.members.api.admin.v1.doc.MemberTagGroupUpdateBodyDoc;
import cn.shopex.ecshopx.members.api.admin.v1.doc.MemberTagGroupUpdateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.members.api.admin.v1.doc.MemberTagListActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.members.api.admin.v1.doc.MemberTagListRowDoc;
import cn.shopex.ecshopx.members.api.admin.v1.doc.MemberTagListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.members.api.admin.v1.doc.MemberTagUpdateActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.members.api.admin.v1.doc.MemberTagUpdateBodyDoc;
import cn.shopex.ecshopx.members.api.admin.v1.doc.MemberTagUpdateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.members.api.admin.v1.doc.MemberTagsearchActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.members.api.admin.v1.doc.MemberTagsearchSuccessEnvelopeDoc;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import cn.shopex.ecshopx.common.config.LangueProperties;
import cn.shopex.ecshopx.common.web.locale.RequestLangTag;
import cn.shopex.ecshopx.common.web.locale.RequestCountryCode;
import cn.shopex.ecshopx.members.service.MemberTagsCreateService;
import cn.shopex.ecshopx.members.service.MemberTagsListParams;
import cn.shopex.ecshopx.members.service.MemberTagsListService;
import cn.shopex.ecshopx.members.service.MemberTagsRelUserService;
import cn.shopex.ecshopx.members.service.MemberTagsUpdateService;
import cn.shopex.ecshopx.members.service.admin.AdminMemberRelTagsUserIdsQueryService;
import cn.shopex.ecshopx.members.service.systemtag.MemberSystemTagCodes;
import cn.shopex.ecshopx.members.service.systemtag.MemberTagGroupWithSystemHelper;
import jakarta.servlet.http.HttpServletRequest;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_422,
		unauthorized = true,
		notFound = true)
@AdminAuth
@ShopLog
@Tag(name = "管理端-会员标签", description = "会员标签增删改查/关联会员/标签组（members member tags）")
@RestController("membersAdminV1MemberTags")
@RequestMapping("/api/v1/member")
public class MemberTagsController {

	private final MemberTagsCreateService memberTagsCreateService;
	private final MemberTagsRelUserService memberTagsRelUserService;
	private final MemberTagsUpdateService memberTagsUpdateService;
	private final MemberTagsListService memberTagsListService;
	private final AdminMemberRelTagsUserIdsQueryService adminMemberRelTagsUserIdsQueryService;
	private final LangueProperties langueProperties;

	public MemberTagsController(
			MemberTagsCreateService memberTagsCreateService,
			MemberTagsRelUserService memberTagsRelUserService,
			MemberTagsUpdateService memberTagsUpdateService,
			MemberTagsListService memberTagsListService,
			AdminMemberRelTagsUserIdsQueryService adminMemberRelTagsUserIdsQueryService,
			LangueProperties langueProperties) {
		this.memberTagsCreateService = memberTagsCreateService;
		this.memberTagsRelUserService = memberTagsRelUserService;
		this.memberTagsUpdateService = memberTagsUpdateService;
		this.memberTagsListService = memberTagsListService;
		this.adminMemberRelTagsUserIdsQueryService = adminMemberRelTagsUserIdsQueryService;
		this.langueProperties = langueProperties;
	}

	@Operation(
			summary = "新增会员标签",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator/POS 双 JWT（readCompanyAndDistributorFromJwt：jwt 缺失/空 或 company_id 缺失/≤0 → "
							+ "UnauthorizedException「未登录」，类级 unauthorized=true → 真实 401 包装信封 {data:{message,code:401001,status_code:401}}；"
							+ "过滤器/拦截器缺失/非法 → 真实 401 Dingo 信封）。"
							+ "body 为 @FlexibleBody Map，merged=query+body（body 覆盖），双通道同名 query 与 body 等价。"
							+ "入库字段：tag_name（**必填**，trim 非空否则 422「标签名称不能为空」；重复 → 422「标签名称不能重复」）、"
							+ "tag_color（缺省 #ff1939）、font_color（缺省 #ffffff）、description（空白→null）、category_id（宽松 int 缺省 0）、"
							+ "group_id（>0 绑定标签组，组不存在/非数字 → 422「标签组不存在或不属于当前公司」）、country_code（多语言语种）。"
							+ "仅校验不入库：tag_kind/type（system → 422「系统标签不可编辑」）、tag_code/code（保留编码 → 同文案）；新建固定 manual。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 为新建标签行（19 键，同列表行）。"
							+ "插入失败/tagId 缺失 → 422「创建失败」（或 DB 具体原因）。"
							+ "副作用（@Transactional）：INSERT members_tags + 多语言切片写入 + 可选 INSERT members_tag_group_rel。"
							+ "@Activated(member.tag.add) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "member.tag.add",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "新增会员标签请求体（tag_name 必填；其余可选）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = MemberTagCreateBodyDoc.class),
											examples =
													@ExampleObject(
															name = "body",
															value =
																	"{\"tag_name\":\"高价值\",\"tag_color\":\"#ff1939\",\"font_color\":\"#ffffff\","
																			+ "\"description\":\"高价值会员\",\"category_id\":0,\"group_id\":1,\"country_code\":\"zh-CN\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 为新建标签行（19 键）。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：422（标签名称不能为空 / 标签名称不能重复 /"
								+ " 系统标签不可编辑 / 创建失败 / 标签组不存在或不属于当前公司）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													MemberTagCreateSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													MemberTagCreateActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "新增成功（data 标签行 19 键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"tag_id\":\"1\",\"company_id\":1,\"tag_name\":\"高价值\","
															+ "\"description\":\"高价值会员\",\"tag_icon\":null,\"saleman_id\":0,\"tag_status\":\"online\",\"category_id\":0,"
															+ "\"self_tag_count\":0,\"tag_color\":\"#ff1939\",\"font_color\":\"#ffffff\",\"distributor_id\":0,"
															+ "\"created\":1700000000,\"updated\":1700000000,\"source\":\"self\",\"wechat_tag_id\":null,"
															+ "\"type\":\"manual\",\"code\":null,\"rule_version\":1}}"),
									@ExampleObject(
											name = "fail-name",
											summary = "标签名称为空（嵌入 422）",
											value = "{\"data\":{\"message\":\"标签名称不能为空\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-duplicate",
											summary = "标签名称重复（嵌入 422）",
											value = "{\"data\":{\"message\":\"标签名称不能重复\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【member.tag.add】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器/拦截器缺失/非法 Authorization → Dingo 信封 {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 readCompanyAndDistributorFromJwt 抛 UnauthorizedException，unauthorized=true → 包装信封 "
								+ "{data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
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
											name = "unauthorized-dingo",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」→ 标准 ApiResult（NON_NULL，data 省略）。",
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
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "member.tag.add")
	@PostMapping(value = "/tag", name = "新增会员标签", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> createTags(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Map<String, Object> merged = new LinkedHashMap<>();
		merged.putAll(FlexibleHttpServletParameterMap.toObjectMap(request));
		if (body != null) {
			merged.putAll(body);
		}
		long[] ctx = readCompanyAndDistributorFromJwt(request);
		long companyId = ctx[0];
		long distributorId = ctx[1];

		String tagName = merged.get("tag_name") == null ? "" : merged.get("tag_name").toString().trim();
		if (!StringUtils.hasText(tagName)) {
			throw new BadRequestException("标签名称不能为空");
		}

		String requestLangTag = RequestCountryCode.resolve(langueProperties, merged);
		Map<String, Object> row =
				memberTagsCreateService.createTags(companyId, distributorId, merged, requestLangTag);
		return ResponseEntity.ok(ApiResult.ok(row));
	}

	private static long parseLongOrZero(Object v) {
		if (v == null) {
			return 0L;
		}
		try {
			return Long.parseLong(String.valueOf(v).trim());
		} catch (NumberFormatException e) {
			return 0L;
		}
	}

	private long[] readCompanyAndDistributorFromJwt(HttpServletRequest request) {
		Map<String, Object> jwt = DualJwtSupport.claims(request);
		if (jwt == null || jwt.isEmpty()) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = DualJwtSupport.requireCompanyId(request);
		Long distributorId = DualJwtSupport.longClaim(jwt, "distributor_id");
		return new long[] {companyId, distributorId == null ? 0L : distributorId};
	}

	private static boolean isTagIdsCommaSplitCandidate(Object v) {
		if (v == null) {
			return false;
		}
		if (v instanceof Collection<?> c) {
			return !c.isEmpty();
		}
		if (v instanceof Object[] arr) {
			return arr.length > 0;
		}
		if (v instanceof long[] arr) {
			return arr.length > 0;
		}
		if (v instanceof int[] arr) {
			return arr.length > 0;
		}
		if (v instanceof short[] arr) {
			return arr.length > 0;
		}
		if (v instanceof byte[] arr) {
			return arr.length > 0;
		}
		if (v instanceof char[] arr) {
			return arr.length > 0;
		}
		if (v instanceof float[] arr) {
			return arr.length > 0;
		}
		if (v instanceof double[] arr) {
			return arr.length > 0;
		}
		if (v instanceof boolean[] arr) {
			return arr.length > 0;
		}
		if (v instanceof Number) {
			return true;
		}
		if (v instanceof String s) {
			return StringUtils.hasText(s.trim());
		}
		return false;
	}

	private static boolean isListCollectionOrArray(Object v) {
		if (v == null) {
			return false;
		}
		if (v instanceof Collection<?>) {
			return true;
		}
		return v.getClass().isArray();
	}

	@Operation(
			summary = "删除会员标签",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator/POS 双 JWT（readCompanyAndDistributorFromJwt：jwt 缺失/空 或 company_id 缺失/≤0 → "
							+ "UnauthorizedException「未登录」，类级 unauthorized=true → 真实 401 包装信封 {data:{message,code:401001,status_code:401}}；"
							+ "过滤器/拦截器缺失/非法 → 真实 401 Dingo 信封）。"
							+ "path 参数 tag_id（字符串 trim 后按 tag_id+company_id 匹配；查无 → 幂等成功）。无 body/query。"
							+ "命中行先全量过系统标签守卫：任一行为 system 标签 → 422「系统标签不可编辑」（不删除任何行）。"
							+ "行级分销商过滤：distributor_id 非 null 且 ≠ JWT distributor_id 的行跳过；null distributor 行可删。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 1 键 status（布尔，固定 true）。"
							+ "DB 异常 → 422（具体原因或缺省文案「创建失败」）。"
							+ "副作用（@Transactional）：DELETE members_tags + 6 语言切片表 outside_item_multi_lang_mod_lang_*（失败忽略）；"
							+ "**不级联删除 members_rel_tags / members_tag_group_rel**。"
							+ "@Activated(member.tag.delete) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "member.tag.delete")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 status=true（标签不存在亦幂等成功）。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：422（系统标签不可编辑 / DB 具体原因或缺省「创建失败」）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													MemberTagDeleteSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													MemberTagDeleteActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "删除成功（幂等）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-system",
											summary = "系统标签不可编辑（嵌入 422）",
											value = "{\"data\":{\"message\":\"系统标签不可编辑\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【member.tag.delete】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器/拦截器缺失/非法 Authorization → Dingo 信封 {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 readCompanyAndDistributorFromJwt 抛 UnauthorizedException，unauthorized=true → 包装信封 "
								+ "{data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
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
											name = "unauthorized-dingo",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」→ 标准 ApiResult（NON_NULL，data 省略）。",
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
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "member.tag.delete")
	@DeleteMapping(value = "/tag/{tag_id}", name = "删除会员标签", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> deleteTag(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(description = "标签主键 ID（字符串 trim 后按 tag_id+company_id 匹配；查无 → 幂等成功）",
					required = true, example = "1", schema = @Schema(type = "string"))
					@PathVariable("tag_id") String tagId) {
		long[] ctx = readCompanyAndDistributorFromJwt(request);
		memberTagsCreateService.deleteTag(ctx[0], ctx[1], tagId);
		Map<String, Object> data = new LinkedHashMap<>();
		data.put("status", Boolean.TRUE);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "更新会员标签",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator/POS 双 JWT（readCompanyAndDistributorFromJwt：jwt 缺失/空 或 company_id 缺失/≤0 → "
							+ "UnauthorizedException「未登录」，类级 unauthorized=true → 真实 401 包装信封 {data:{message,code:401001,status_code:401}}；"
							+ "过滤器/拦截器缺失/非法 → 真实 401 Dingo 信封）。"
							+ "body 为 @FlexibleBody Map，merged=query+body（body 覆盖），双通道同名 query 与 body 等价。"
							+ "请求体 6 键：tag_id（**必填**，解析 long；缺失/空白 → 422「tagId不能为空」，非数字 → 422「tagId格式错误」）、"
							+ "tag_name（**必填**，空白 → 422「标签名称不能为空」）、tag_color（**必填**，空白 → 422「标签颜色」）、"
							+ "font_color（**必填**，空白 → 422「标签字体颜色」）、description（可选，提交才更新，空白→null）、category_id（可选，提交才更新，宽松 int）。"
							+ "行查无/分销商不匹配/回读缺失 → 422「未查询到更新数据」；系统标签（实体 tag_kind=system）→ 422「系统标签不可编辑」。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 为更新后标签行（19 键，同列表行）。"
							+ "副作用（@Transactional）：UPDATE members_tags（tag_name/tag_color/font_color/description/category_id/updated）。"
							+ "@Activated(member.tag.update) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "member.tag.update",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "更新会员标签请求体（tag_id/tag_name/tag_color/font_color 必填；description/category_id 可选）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = MemberTagUpdateBodyDoc.class),
											examples =
													@ExampleObject(
															name = "body",
															value =
																	"{\"tag_id\":\"1\",\"tag_name\":\"高价值\",\"tag_color\":\"#ff1939\",\"font_color\":\"#ffffff\","
																			+ "\"description\":\"高价值会员\",\"category_id\":0}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 为更新后标签行（19 键）。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：422（tagId不能为空 / tagId格式错误 / 标签名称不能为空 /"
								+ " 标签颜色 / 标签字体颜色 / 未查询到更新数据 / 系统标签不可编辑 / 更新失败）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													MemberTagUpdateSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													MemberTagUpdateActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "更新成功（data 标签行 19 键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"tag_id\":\"1\",\"company_id\":1,\"tag_name\":\"高价值\","
															+ "\"description\":\"高价值会员\",\"tag_icon\":null,\"saleman_id\":0,\"tag_status\":\"online\",\"category_id\":0,"
															+ "\"self_tag_count\":0,\"tag_color\":\"#ff1939\",\"font_color\":\"#ffffff\",\"distributor_id\":0,"
															+ "\"created\":1700000000,\"updated\":1700000001,\"source\":\"self\",\"wechat_tag_id\":null,"
															+ "\"type\":\"manual\",\"code\":null,\"rule_version\":1}}"),
									@ExampleObject(
											name = "fail-tagid",
											summary = "tagId 为空（嵌入 422）",
											value = "{\"data\":{\"message\":\"tagId不能为空\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-notfound",
											summary = "未查询到更新数据（嵌入 422）",
											value = "{\"data\":{\"message\":\"未查询到更新数据\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【member.tag.update】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器/拦截器缺失/非法 Authorization → Dingo 信封 {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 readCompanyAndDistributorFromJwt 抛 UnauthorizedException，unauthorized=true → 包装信封 "
								+ "{data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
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
											name = "unauthorized-dingo",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」→ 标准 ApiResult（NON_NULL，data 省略）。",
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
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "member.tag.update")
	@PutMapping(value = "/tag", name = "更新会员标签", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> updateTags(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Map<String, Object> merged = new LinkedHashMap<>();
		merged.putAll(FlexibleHttpServletParameterMap.toObjectMap(request));
		if (body != null) {
			merged.putAll(body);
		}
		long[] ctx = readCompanyAndDistributorFromJwt(request);
		Map<String, Object> row = memberTagsUpdateService.updateTags(ctx[0], ctx[1], merged);
		return ResponseEntity.ok(ApiResult.ok(row));
	}

	@Operation(
			summary = "会员标签列表",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator/POS 双 JWT（readCompanyAndDistributorFromJwt：jwt 缺失/空 或 company_id 缺失/≤0 → "
							+ "UnauthorizedException「未登录」，类级 unauthorized=true → 真实 401 包装信封 {data:{message,code:401001,status_code:401}}；"
							+ "过滤器/拦截器缺失/非法 → 真实 401 Dingo 信封）。"
							+ "query 参数（经 request.getParameter 读取，均可选）：page（缺省 1，最小 1）、page_size（缺省 -1；>0 分页，否则返回全部）、"
							+ "tag_name（模糊匹配 tag_name 或 tag_code）、category_id（解析为 long→int 精确匹配）、tag_status（self 仅私有，否则排除 self）、"
							+ "tag_kind（manual|system；空白时回退 type 参数）、type（tag_kind 别名）、editable（1/true → 强制 tag_kind=manual）。"
							+ "语言切片由请求 Locale（CountryCodeLocaleFilter）决定，覆盖 tag_name/description。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 2 键 total_count（int）/list（标签行数组，每行 19 键，created 降序）。"
							+ "本方法无 BadRequest/Resource 路径（无 422 形态）。副作用：只读查询 + 实时会员数统计 + 多语言切片。"
							+ "@Activated(member.tag.list) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "member.tag.list")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 2 键 total_count + list（每行 19 键）。"
								+ "@Activated 失败也走 HTTP 200：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													MemberTagListSuccessEnvelopeDoc.class,
													MemberTagListActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "标签列表成功（list 行 19 键，节选一条）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":100,\"list\":["
															+ "{\"tag_id\":\"1\",\"company_id\":1,\"tag_name\":\"高价值\",\"description\":\"高价值会员\",\"tag_icon\":\"\","
															+ "\"saleman_id\":0,\"tag_status\":\"self\",\"category_id\":0,\"self_tag_count\":12,\"tag_color\":\"#ff1939\","
															+ "\"font_color\":\"#ffffff\",\"distributor_id\":0,\"created\":1700000000,\"updated\":1700000000,"
															+ "\"source\":\"self\",\"wechat_tag_id\":\"\",\"type\":\"manual\",\"code\":\"\",\"rule_version\":1}]}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【member.tag.list】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器/拦截器缺失/非法 Authorization → Dingo 信封 {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 readCompanyAndDistributorFromJwt 抛 UnauthorizedException，unauthorized=true → 包装信封 "
								+ "{data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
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
											name = "unauthorized-dingo",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」→ 标准 ApiResult（NON_NULL，data 省略）。",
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
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Parameter(in = ParameterIn.QUERY, name = "page", required = false,
			description = "页码（缺省 1，最小 1；非数字回落 1）",
			schema = @Schema(type = "integer", defaultValue = "1"), example = "1")
	@Parameter(in = ParameterIn.QUERY, name = "page_size", required = false,
			description = "每页条数（缺省 -1；>0 分页，≤0 返回全部；非数字回落 -1）",
			schema = @Schema(type = "integer", defaultValue = "-1"), example = "20")
	@Parameter(in = ParameterIn.QUERY, name = "tag_name", required = false,
			description = "标签名关键词（模糊匹配 tag_name 或 tag_code）",
			schema = @Schema(type = "string"), example = "高价值")
	@Parameter(in = ParameterIn.QUERY, name = "category_id", required = false,
			description = "分类 ID（解析为 long→int 精确匹配）",
			schema = @Schema(type = "string"), example = "1")
	@Parameter(in = ParameterIn.QUERY, name = "tag_status", required = false,
			description = "标签类型过滤（self 仅私有自定义；其它值排除 self）",
			schema = @Schema(type = "string"), example = "self")
	@Parameter(in = ParameterIn.QUERY, name = "tag_kind", required = false,
			description = "标签种类（manual|system；空白时回退 type 参数）",
			schema = @Schema(type = "string"), example = "manual")
	@Parameter(in = ParameterIn.QUERY, name = "type", required = false,
			description = "tag_kind 别名（仅 tag_kind 空白时生效）",
			schema = @Schema(type = "string"), example = "manual")
	@Parameter(in = ParameterIn.QUERY, name = "editable", required = false,
			description = "仅可编辑（1/true → 强制 tag_kind=manual）",
			schema = @Schema(type = "string"), example = "1")
	@Activated(routeAlias = "member.tag.list")
	@GetMapping(value = "/tag", name = "会员标签列表", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> getTagsList(
			@Parameter(hidden = true) HttpServletRequest request) {
		int page = parseTagsListPage(request.getParameter("page"));
		int pageSize = parseTagsListPageSize(request.getParameter("page_size"));
		String tagNameRaw = request.getParameter("tag_name");
		String tagName = StringUtils.hasText(tagNameRaw) ? tagNameRaw : null;
		String categoryIdRaw = request.getParameter("category_id");
		String categoryId = StringUtils.hasText(categoryIdRaw) ? categoryIdRaw : null;
		String tagStatusRaw = request.getParameter("tag_status");
		String tagStatus = StringUtils.hasText(tagStatusRaw) ? tagStatusRaw : null;
		String tagKindRaw = request.getParameter("tag_kind");
		if (!StringUtils.hasText(tagKindRaw)) {
			tagKindRaw = request.getParameter("type");
		}
		String tagKind = StringUtils.hasText(tagKindRaw) ? tagKindRaw.trim() : null;
		String editableRaw = request.getParameter("editable");
		if ("1".equals(editableRaw) || "true".equalsIgnoreCase(editableRaw)) {
			tagKind = MemberSystemTagCodes.KIND_MANUAL;
		}
		MemberTagsListParams params =
				new MemberTagsListParams(page, pageSize, tagName, categoryId, tagStatus, tagKind);
		long[] ctx = readCompanyAndDistributorFromJwt(request);
		String requestLangTag = RequestLangTag.current(langueProperties);
		Map<String, Object> data = memberTagsListService.getTagsList(ctx[0], ctx[1], params, requestLangTag);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	private static int parseTagsListPage(String raw) {
		if (!StringUtils.hasText(raw)) {
			return Math.max(1, 1);
		}
		String t = raw.trim();
		if (t.isEmpty()) {
			return Math.max(1, 1);
		}
		if (t.matches("^-?\\d+$")) {
			try {
				return Math.max(1, Integer.parseInt(t));
			} catch (NumberFormatException e) {
				return 1;
			}
		}
		return 1;
	}

	private static int parseTagsListPageSize(String raw) {
		if (!StringUtils.hasText(raw)) {
			return -1;
		}
		String t = raw.trim();
		if (t.isEmpty()) {
			return -1;
		}
		if (t.matches("^-?\\d+$")) {
			try {
				return Integer.parseInt(t);
			} catch (NumberFormatException e) {
				return -1;
			}
		}
		return -1;
	}

	@Operation(
			summary = "会员标签详情",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator/POS 双 JWT（readCompanyAndDistributorFromJwt：jwt 缺失/空 或 company_id 缺失/≤0 → "
							+ "UnauthorizedException「未登录」，类级 unauthorized=true → 真实 401 包装信封 {data:{message,code:401001,status_code:401}}；"
							+ "过滤器/拦截器缺失/非法 → 真实 401 Dingo 信封）。"
							+ "path 参数 tag_id（Long.parseLong(trim)；非数字/≤0 → 回落 0 → 查无 → data=[]）。无 body。"
							+ "查询范围：company_id + tag_id AND（distributor_id=JWT distributor_id OR tag_kind=system）——系统标签跨分销商可见。"
							+ "语言切片由请求 Locale（CountryCodeLocaleFilter：query country_code 优先，回落 Accept-Language）决定，覆盖 tag_name/description。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**：命中 → data 为标签行（恒 19 键，self_tag_count 为实时会员数统计）；"
							+ "查无（含 tag_id 无效、他公司、他分销商非系统标签）→ data 恒 []（空数组，不报错）。"
							+ "本方法无 BadRequest/Resource 路径（无 422 形态）；DB 异常未捕获 → 真实 500。副作用：无（只读查询 + 实时会员数统计 + 多语言切片读取）。"
							+ "@Activated(member.tag.get) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "member.tag.get")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 为标签行（恒 19 键）或空数组 []（查无/无效 tag_id）。"
								+ "@Activated 失败也走 HTTP 200：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													MemberTagDetailSuccessEnvelopeDoc.class,
													MemberTagDetailEmptyEnvelopeDoc.class,
													MemberTagDetailActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "详情成功（data 标签行 19 键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"tag_id\":\"1\",\"company_id\":1,\"tag_name\":\"高价值\","
															+ "\"description\":\"高价值会员\",\"tag_icon\":\"\",\"saleman_id\":0,\"tag_status\":\"self\",\"category_id\":0,"
															+ "\"self_tag_count\":12,\"tag_color\":\"#ff1939\",\"font_color\":\"#ffffff\",\"distributor_id\":0,"
															+ "\"created\":1700000000,\"updated\":1700000000,\"source\":\"self\",\"wechat_tag_id\":\"\","
															+ "\"type\":\"manual\",\"code\":\"\",\"rule_version\":1}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "查无/无效 tag_id（data 恒 []）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【member.tag.get】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器/拦截器缺失/非法 Authorization → Dingo 信封 {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 readCompanyAndDistributorFromJwt 抛 UnauthorizedException，unauthorized=true → 包装信封 "
								+ "{data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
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
											name = "unauthorized-dingo",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」→ 标准 ApiResult（NON_NULL，data 省略）。",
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
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "member.tag.get")
	@GetMapping(value = "/tag/{tag_id}", name = "会员标签详情", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Object>> getTagsInfo(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(description = "标签主键 ID（Long.parseLong(trim)；非数字/≤0 → 回落 0 → 查无 → data=[]）",
					required = true, example = "1", schema = @Schema(type = "string"))
					@PathVariable("tag_id") String tagIdStr) {
		long tagId;
		try {
			tagId = tagIdStr == null ? 0L : Long.parseLong(tagIdStr.trim());
		} catch (NumberFormatException e) {
			tagId = 0L;
		}
		if (tagId <= 0) {
			tagId = 0L;
		}
		long[] ctx = readCompanyAndDistributorFromJwt(request);
		String lang = RequestLangTag.current(langueProperties);
		Object data = memberTagsListService.getTagsInfo(ctx[0], ctx[1], tagId, lang);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "删除会员标签关联",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator/POS 双 JWT（claims 缺失/空 或 requireCompanyId 缺失/company_id≤0 → "
							+ "UnauthorizedException「未登录」，类级 unauthorized=true → 真实 401 包装信封 {data:{message,code:401001,status_code:401}}；"
							+ "过滤器/拦截器缺失/非法 → 真实 401 Dingo 信封）。"
							+ "请求体 @FlexibleBody Map（操作级 requestBody 声明，参数 hidden）+ query 双通道（body 覆盖）："
							+ "user_id 必填单标量 long（空选择 → 422「请选择会员」）；tag_id 必填单标量 long（空选择 → 422「请选择标签」；"
							+ "\"crm\" → 422「标签不能关闭」；非法 → 422 格式错误）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 1 键 status=true（boolean）。"
							+ "副作用：DELETE members_rel_tags 关联（单会员单标签）。"
							+ "@Activated(member.tag.del) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "member.tag.del",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "删除会员标签关联入参（@FlexibleBody；user_id/tag_id 均必填单标量）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = MemberRelTagDelBodyDoc.class),
											examples =
													@ExampleObject(
															name = "body",
															value = "{\"user_id\":1,\"tag_id\":1}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 status=true。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：422（请选择会员 / 请选择标签 / 标签不能关闭 / 参数格式错误）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													MemberRelTagDelSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													MemberRelTagDelActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "删除成功（data.status=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-crm",
											summary = "crm 标签不能关闭（嵌入 422）",
											value = "{\"data\":{\"message\":\"标签不能关闭\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-users",
											summary = "未选择会员（嵌入 422）",
											value = "{\"data\":{\"message\":\"请选择会员\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【member.tag.del】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器/拦截器缺失/非法 Authorization → Dingo 信封 {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 claims 缺失/空 或 requireCompanyId 抛 UnauthorizedException，unauthorized=true → 包装信封 "
								+ "{data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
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
											name = "unauthorized-dingo",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」→ 标准 ApiResult（NON_NULL，data 省略）。",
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
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "member.tag.del")
	@PostMapping(value = "/reltagdel", name = "删除会员标签关联", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> tagsRelUserDel(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Map<String, Object> merged = new LinkedHashMap<>();
		merged.putAll(FlexibleHttpServletParameterMap.toObjectMap(request));
		if (body != null) {
			merged.putAll(body);
		}
		long companyId = readCompanyAndDistributorFromJwt(request)[0];
		if (isEmptyBulkSelection(merged.get("user_id"))) {
			throw new BadRequestException("请选择会员");
		}
		if (isEmptyBulkSelection(merged.get("tag_id"))) {
			throw new BadRequestException("请选择标签");
		}
		memberTagsRelUserService.tagsRelUserDel(companyId, merged.get("user_id"), merged.get("tag_id"));
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", true)));
	}

	@Operation(
			summary = "关联会员标签",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator/POS 双 JWT（claims 缺失/空 或 requireCompanyId 缺失/company_id≤0 → "
							+ "UnauthorizedException「未登录」，类级 unauthorized=true → 真实 401 包装信封 {data:{message,code:401001,status_code:401}}；"
							+ "过滤器/拦截器缺失/非法 → 真实 401 Dingo 信封）。"
							+ "请求体 @FlexibleBody Map（操作级 requestBody 声明，参数 hidden）+ query 双通道（body 覆盖）："
							+ "user_ids 必填（标量 long 或数组，正整数去重；空选择 → 422「请选择会员」）；"
							+ "tag_ids 必填（标量 long / 数组 / 逗号串，正整数去重；空选择 → 422「请选择标签」；非法 → 422「标签参数格式错误」）。"
							+ "三分支：双数组 → 笛卡尔积批量关联；user 标量 + tag 列表 → 按会员替换关联；user 数组 + tag 标量 → 按标签批量关联。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 1 键 status=true（boolean）。"
							+ "副作用：INSERT/替换 members_rel_tags 关联。"
							+ "@Activated(member.tag.rel) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "member.tag.rel",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "关联会员标签入参（@FlexibleBody；user_ids/tag_ids 均必填）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = MemberRelTagBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "bulk",
														summary = "双数组批量关联",
														value = "{\"user_ids\":[1,2,3],\"tag_ids\":[1,2]}"),
												@ExampleObject(
														name = "replace",
														summary = "单会员替换标签",
														value = "{\"user_ids\":1,\"tag_ids\":\"1,2\"}")
											})))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 status=true。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：422（请选择会员 / 请选择标签 / 标签参数格式错误 / 会员参数格式错误）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													MemberRelTagSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													MemberRelTagActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "关联成功（data.status=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-users",
											summary = "未选择会员（嵌入 422）",
											value = "{\"data\":{\"message\":\"请选择会员\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-tags",
											summary = "未选择标签（嵌入 422）",
											value = "{\"data\":{\"message\":\"请选择标签\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【member.tag.rel】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器/拦截器缺失/非法 Authorization → Dingo 信封 {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 claims 缺失/空 或 requireCompanyId 抛 UnauthorizedException，unauthorized=true → 包装信封 "
								+ "{data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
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
											name = "unauthorized-dingo",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」→ 标准 ApiResult（NON_NULL，data 省略）。",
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
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "member.tag.rel")
	@PostMapping(value = "/reltag", name = "关联会员标签", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> tagsRelUser(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Map<String, Object> merged = new LinkedHashMap<>();
		merged.putAll(FlexibleHttpServletParameterMap.toObjectMap(request));
		if (body != null) {
			merged.putAll(body);
		}
		long companyId = readCompanyAndDistributorFromJwt(request)[0];
		Object rawUserIds = merged.get("user_ids");
		Object rawTagIds = merged.get("tag_ids");
		if (isEmptyBulkSelection(rawUserIds)) {
			throw new BadRequestException("请选择会员");
		}
		if (isEmptyBulkSelection(rawTagIds)) {
			throw new BadRequestException("请选择标签");
		}
		memberTagsRelUserService.tagsRelUser(companyId, rawUserIds, rawTagIds);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", true)));
	}

	private static boolean isEmptyBulkSelection(Object v) {
		if (v == null) {
			return true;
		}
		if (Boolean.FALSE.equals(v)) {
			return true;
		}
		if (v instanceof Number n && n.longValue() == 0L) {
			return true;
		}
		if (v instanceof String s) {
			String t = s.trim();
			if (!StringUtils.hasText(t)) {
				return true;
			}
			if ("0".equals(t)) {
				return true;
			}
			return false;
		}
		if (v instanceof Collection<?> c) {
			return c.isEmpty();
		}
		if (v instanceof Map<?, ?> m) {
			return m.isEmpty();
		}
		if (v.getClass().isArray()) {
			return isZeroLengthArray(v);
		}
		return false;
	}

	private static boolean isZeroLengthArray(Object v) {
		if (v instanceof Object[] a) {
			return a.length == 0;
		}
		if (v instanceof long[] a) {
			return a.length == 0;
		}
		if (v instanceof int[] a) {
			return a.length == 0;
		}
		if (v instanceof short[] a) {
			return a.length == 0;
		}
		if (v instanceof byte[] a) {
			return a.length == 0;
		}
		if (v instanceof char[] a) {
			return a.length == 0;
		}
		if (v instanceof float[] a) {
			return a.length == 0;
		}
		if (v instanceof double[] a) {
			return a.length == 0;
		}
		if (v instanceof boolean[] a) {
			return a.length == 0;
		}
		// JVM array runtimes are only the nine primitive 1D kinds above or reference arrays (Object[] and
		// subtypes). isArray() therefore always matched above; default guards API stability if that ever
		// changes.
		return false;
	}

	@Operation(
			summary = "标签筛选会员",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator/POS 双 JWT（readCompanyAndDistributorFromJwt：jwt 缺失/空 或 company_id 缺失/≤0 → "
							+ "UnauthorizedException「未登录」，类级 unauthorized=true → 真实 401 包装信封 {data:{message,code:401001,status_code:401}}；"
							+ "过滤器/拦截器缺失/非法 → 真实 401 Dingo 信封）。"
							+ "query 参数 tagid（可选；逗号分隔标签 ID：trim、跳过空白/0/非数字，仅 long>0；空白/全无效 → data=[]）。无 body/path。"
							+ "查询：members_rel_tags（company_id + tag_id IN 有效 ID，select user_id）→ **去重 user_id 数组**（int64，保持首次出现顺序）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 为会员 user_id 数组（无关联会员或 tagid 无效时恒 []）。"
							+ "本方法无 BadRequest/Resource 路径（无 422 形态）；DB 异常未捕获 → 真实 500。副作用：无（只读）。"
							+ "@Activated(member.tagsearch) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "member.tagsearch")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 为去重会员 user_id 数组（int64，可为 []）。"
								+ "@Activated 失败也走 HTTP 200：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													MemberTagsearchSuccessEnvelopeDoc.class,
													MemberTagsearchActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "筛选成功（data 去重 user_id 数组）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[1001,1002]}"),
									@ExampleObject(
											name = "success-empty",
											summary = "tagid 空白/0/全无效或无关联会员（data 恒 []）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【member.tagsearch】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器/拦截器缺失/非法 Authorization → Dingo 信封 {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 readCompanyAndDistributorFromJwt 抛 UnauthorizedException，unauthorized=true → 包装信封 "
								+ "{data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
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
											name = "unauthorized-dingo",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」→ 标准 ApiResult（NON_NULL，data 省略）。",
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
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Parameter(in = ParameterIn.QUERY, name = "tagid", required = false,
			description = "标签 ID（逗号分隔；trim、跳过空白/0/非数字，仅 long>0；空白/全无效 → data=[]）",
			schema = @Schema(type = "string"), example = "1,2")
	@Activated(routeAlias = "member.tagsearch")
	@GetMapping(value = "/tagsearch", name = "标签筛选会员", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<List<Long>>> getUserIdsByTagids(
			@Parameter(hidden = true) HttpServletRequest request) {
		long companyId = readCompanyAndDistributorFromJwt(request)[0];
		String tagid = request.getParameter("tagid");
		List<Long> data = adminMemberRelTagsUserIdsQueryService.getUserIdsByTagids(companyId, tagid);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "新增标签组",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator/POS 双 JWT（readCompanyAndDistributorFromJwt：jwt 缺失/空 或 company_id 缺失/≤0 → "
							+ "UnauthorizedException「未登录」，类级 unauthorized=true → 真实 401 包装信封 {data:{message,code:401001,status_code:401}}；"
							+ "过滤器/拦截器缺失/非法 → 真实 401 Dingo 信封）。"
							+ "body 为 @FlexibleBody Map，merged=query+body（body 覆盖），双通道同名 query 与 body 等价。"
							+ "请求体 5 键：group_name（**必填**，空白 → 422「标签组名称不能为空」）、description（可选，null→空串）、"
							+ "tag_ids（可选，绑定已有标签；数组/逗号串/数字 → 去重 long>0，仅本公司本分销商有效标签）、"
							+ "tags（可选，新建标签数组，每项 tag_name 必填否则 422「标签名称不能为空」，项内系统标签守卫 → 422「系统标签不可编辑」）、country_code（可选，多语言语种）。"
							+ "首个标签组时若公司已有标签，自动创建「默认标签组」并绑定全部标签。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 为新建标签组行（8 键，**不含 tags**）。"
							+ "插入失败/回读缺失 → 422「创建失败」（或 DB 具体原因）。"
							+ "副作用（@Transactional）：INSERT members_tag_groups + members_tag_group_rel + 可选 members_tags + 多语言切片。"
							+ "@Activated(member.taggroup.add) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "member.taggroup.add",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "新增标签组请求体（group_name 必填；description/tag_ids/tags/country_code 可选）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = MemberTagGroupCreateBodyDoc.class),
											examples =
													@ExampleObject(
															name = "body",
															value =
																	"{\"group_name\":\"高价值人群组\",\"description\":\"\",\"tag_ids\":[1,2],"
																			+ "\"tags\":[{\"tag_name\":\"高价值\",\"tag_color\":\"#ff1939\",\"font_color\":\"#ffffff\"}],\"country_code\":\"zh-CN\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 为新建标签组行（8 键，不含 tags）。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：422（标签组名称不能为空 / 创建失败 /"
								+ " 标签名称不能为空 / 标签名称不能重复 / 系统标签不可编辑）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													MemberTagGroupCreateSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													MemberTagGroupCreateActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "新增成功（data 标签组行 8 键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"group_id\":\"1\",\"group_name\":\"高价值人群组\",\"description\":\"\","
															+ "\"company_id\":1,\"distributor_id\":0,\"wechat_group_id\":null,\"created\":1700000000,\"updated\":1700000000}}"),
									@ExampleObject(
											name = "fail-name",
											summary = "标签组名称为空（嵌入 422）",
											value = "{\"data\":{\"message\":\"标签组名称不能为空\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-create",
											summary = "创建失败（嵌入 422）",
											value = "{\"data\":{\"message\":\"创建失败\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【member.taggroup.add】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器/拦截器缺失/非法 Authorization → Dingo 信封 {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 readCompanyAndDistributorFromJwt 抛 UnauthorizedException，unauthorized=true → 包装信封 "
								+ "{data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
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
											name = "unauthorized-dingo",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」→ 标准 ApiResult（NON_NULL，data 省略）。",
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
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "member.taggroup.add")
	@PostMapping(value = "/tag-group", name = "新增标签组", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> createTagGroup(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Map<String, Object> merged = new LinkedHashMap<>();
		merged.putAll(FlexibleHttpServletParameterMap.toObjectMap(request));
		if (body != null) {
			merged.putAll(body);
		}
		long[] ctx = readCompanyAndDistributorFromJwt(request);
		long companyId = ctx[0];
		long distributorId = ctx[1];

		Object gn = merged.get("group_name");
		String groupName = gn == null ? "" : gn.toString().trim();
		if (!StringUtils.hasText(groupName)) {
			throw new BadRequestException("标签组名称不能为空");
		}

		if (merged.containsKey("tag_ids")) {
			Object tagIdsVal = merged.get("tag_ids");
			if (tagIdsVal != null
					&& isTagIdsCommaSplitCandidate(tagIdsVal)
					&& !isListCollectionOrArray(tagIdsVal)) {
				String raw = tagIdsVal.toString();
				merged.put(
						"tag_ids",
						Arrays.stream(raw.split(","))
								.map(String::trim)
								.filter(StringUtils::hasText)
								.toList());
			}
		}

		String requestLangTag = RequestCountryCode.resolve(langueProperties, merged);
		Map<String, Object> row =
				memberTagsCreateService.createTagGroup(companyId, distributorId, merged, requestLangTag);
		return ResponseEntity.ok(ApiResult.ok(row));
	}

	@Operation(
			summary = "删除标签组",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator/POS 双 JWT（readCompanyAndDistributorFromJwt：jwt 缺失/空 或 company_id 缺失/≤0 → "
							+ "UnauthorizedException「未登录」，类级 unauthorized=true → 真实 401 包装信封 {data:{message,code:401001,status_code:401}}；"
							+ "过滤器/拦截器缺失/非法 → 真实 401 Dingo 信封）。"
							+ "path 参数 group_id（经 parseLongOrZero 解析；非数字 → 0 → 组查无 → 幂等成功）。无 body/query。"
							+ "组查无 → 直接返回（幂等成功）；组内标签已绑定会员（members_rel_tags count>0）→ 422「该标签组下的标签已绑定会员，无法删除」。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 1 键 status（布尔，固定 true）。"
							+ "副作用（@Transactional）：DELETE members_tag_group_rel + members_rel_tags + 孤儿 members_tags + members_tag_groups。"
							+ "@Activated(member.taggroup.delete) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "member.taggroup.delete")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 status=true（组不存在亦幂等成功）。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：422（该标签组下的标签已绑定会员，无法删除 / DB 具体原因）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													MemberTagGroupDeleteSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													MemberTagGroupDeleteActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "删除成功",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-bound",
											summary = "标签已绑定会员（嵌入 422）",
											value = "{\"data\":{\"message\":\"该标签组下的标签已绑定会员，无法删除\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【member.taggroup.delete】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器/拦截器缺失/非法 Authorization → Dingo 信封 {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 readCompanyAndDistributorFromJwt 抛 UnauthorizedException，unauthorized=true → 包装信封 "
								+ "{data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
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
											name = "unauthorized-dingo",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」→ 标准 ApiResult（NON_NULL，data 省略）。",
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
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "member.taggroup.delete")
	@DeleteMapping(value = "/tag-group/{group_id}", name = "删除标签组", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> deleteTagGroup(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(description = "标签组主键 ID（parseLongOrZero 解析；非数字 → 0 → 组查无 → 幂等成功）",
					required = true, example = "1", schema = @Schema(type = "string"))
					@PathVariable("group_id") String groupId) {
		long[] ctx = readCompanyAndDistributorFromJwt(request);
		long companyId = ctx[0];
		long distributorId = ctx[1];
		long gid = parseLongOrZero(groupId);
		memberTagsCreateService.deleteTagGroup(companyId, distributorId, gid);
		Map<String, Object> data = new LinkedHashMap<>();
		data.put("status", Boolean.TRUE);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "标签组列表",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator/POS 双 JWT（readCompanyAndDistributorFromJwt：jwt 缺失/空 或 company_id 缺失/≤0 → "
							+ "UnauthorizedException「未登录」，类级 unauthorized=true → 真实 401 包装信封 {data:{message,code:401001,status_code:401}}；"
							+ "过滤器/拦截器缺失/非法 → 真实 401 Dingo 信封）。"
							+ "query 参数（均可选）：page（缺省 1，最小 1）、pageSize/page_size（每页条数，pageSize 优先，缺省 20，≤0→20）、"
							+ "group_name（非空且非 \"0\" 时按组名或组内标签名匹配过滤）、with_system（1/true/yes → 首页前插虚拟「系统标签」组 group_id=system）。"
							+ "语言切片由请求 Locale 决定，覆盖组内标签 tag_name/description。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 2 键 total_count（int，不含虚拟系统组）/list（标签组行数组，每行 9 键含 tags）。"
							+ "本方法无 BadRequest/Resource 路径（无 422 形态）。副作用：只读查询 + 多语言切片。"
							+ "@Activated(member.taggroup.list) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "member.taggroup.list")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 2 键 total_count + list（每行 9 键含 tags）。"
								+ "@Activated 失败也走 HTTP 200：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													MemberTagGroupListSuccessEnvelopeDoc.class,
													MemberTagGroupListActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "标签组列表成功（组行 9 键，tags 内标签行 19 键，节选）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":10,\"list\":["
															+ "{\"group_id\":\"1\",\"group_name\":\"默认标签组\",\"description\":\"\",\"company_id\":1,\"distributor_id\":0,"
															+ "\"wechat_group_id\":null,\"created\":1700000000,\"updated\":1700000000,\"tags\":["
															+ "{\"tag_id\":\"1\",\"company_id\":1,\"tag_name\":\"高价值\",\"description\":\"\",\"tag_icon\":null,\"saleman_id\":0,"
															+ "\"tag_status\":\"online\",\"category_id\":0,\"self_tag_count\":0,\"tag_color\":\"#ff1939\",\"font_color\":\"#ffffff\","
															+ "\"distributor_id\":0,\"created\":1700000000,\"updated\":1700000000,\"source\":\"self\",\"wechat_tag_id\":null,"
															+ "\"type\":\"manual\",\"code\":null,\"rule_version\":1}]}]}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【member.taggroup.list】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器/拦截器缺失/非法 Authorization → Dingo 信封 {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 readCompanyAndDistributorFromJwt 抛 UnauthorizedException，unauthorized=true → 包装信封 "
								+ "{data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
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
											name = "unauthorized-dingo",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」→ 标准 ApiResult（NON_NULL，data 省略）。",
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
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Parameter(in = ParameterIn.QUERY, name = "page", required = false,
			description = "页码（缺省 1，最小 1；非数字回落 1）",
			schema = @Schema(type = "integer", defaultValue = "1"), example = "1")
	@Parameter(in = ParameterIn.QUERY, name = "pageSize", required = false,
			description = "每页条数（优先于 page_size；缺省 20，≤0→20）",
			schema = @Schema(type = "integer", defaultValue = "20"), example = "20")
	@Parameter(in = ParameterIn.QUERY, name = "page_size", required = false,
			description = "每页条数（pageSize 空白时回退本参数；缺省 20，≤0→20）",
			schema = @Schema(type = "integer", defaultValue = "20"), example = "20")
	@Parameter(in = ParameterIn.QUERY, name = "group_name", required = false,
			description = "组名关键词（非空且非 \"0\" 时按组名或组内标签名匹配过滤）",
			schema = @Schema(type = "string"), example = "默认")
	@Parameter(in = ParameterIn.QUERY, name = "with_system", required = false,
			description = "是否前插虚拟系统标签组（1/true/yes → 首页插入 group_id=system 组）",
			schema = @Schema(type = "string"), example = "1")
	@Activated(routeAlias = "member.taggroup.list")
	@GetMapping(value = "/tag-group", name = "标签组列表", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> getTagGroupList(
			@Parameter(hidden = true) HttpServletRequest request) {
		int page = parseTagsListPage(request.getParameter("page"));
		int pageSize = parseTagGroupListPageSize(request);
		String raw = request.getParameter("group_name");
		boolean withSystem = MemberTagGroupWithSystemHelper.parseWithSystem(request.getParameter("with_system"));
		long companyId = readCompanyAndDistributorFromJwt(request)[0];
		String requestLangTag = RequestLangTag.current(langueProperties);
		Map<String, Object> data =
				memberTagsListService.getTagGroupList(
						companyId, page, pageSize, raw, requestLangTag, withSystem);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	private static int parseTagGroupListPageSize(HttpServletRequest request) {
		String raw = null;
		if (StringUtils.hasText(request.getParameter("pageSize"))) {
			raw = request.getParameter("pageSize");
		} else if (StringUtils.hasText(request.getParameter("page_size"))) {
			raw = request.getParameter("page_size");
		} else {
			return 20;
		}
		String t = raw.trim();
		if (t.isEmpty()) {
			return 20;
		}
		if (t.matches("^-?\\d+$")) {
			try {
				int v = Integer.parseInt(t);
				return v <= 0 ? 20 : v;
			} catch (NumberFormatException e) {
				return 20;
			}
		}
		return 20;
	}

	@Operation(
			summary = "编辑标签组",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator/POS 双 JWT（readCompanyAndDistributorFromJwt：jwt 缺失/空 或 company_id 缺失/≤0 → "
							+ "UnauthorizedException「未登录」，类级 unauthorized=true → 真实 401 包装信封 {data:{message,code:401001,status_code:401}}；"
							+ "过滤器/拦截器缺失/非法 → 真实 401 Dingo 信封）。"
							+ "path 参数 group_id（parseLongOrZero 解析；非数字/≤0 → 422「标签组ID不能为空」）。"
							+ "body 为 @FlexibleBody Map，merged=query+body（body 覆盖），双通道同名 query 与 body 等价。"
							+ "请求体 5 键：group_name（**必填**，空白 → 422「标签组名称不能为空」）、description（可选，键存在才生效，null→null 否则原样）、"
							+ "deleteids（可选，数组/逗号串/数字 → 去重 long>0；删会员关联并递减 self_tag_count、删组关联、孤儿标签删除）、"
							+ "tags（可选，upsert 数组：tag_id 缺省/0 → 随组新建，>0 → 更新既有标签并幂等绑定；每项 tag_name 必填否则 422「标签名称不能为空」；"
							+ "新建分支系统标签守卫 → 422「系统标签不可编辑」）、country_code（可选，仅新建标签时写多语言切片）。"
							+ "组查无 → 422「标签组不存在」。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 2 键：group_id（**JSON number**，long 回显）+ group_name（trim 后回显），不回读组行。"
							+ "副作用（@Transactional）：UPDATE members_tag_groups + deleteids 级联删除（members_rel_tags / self_tag_count / members_tag_group_rel / 孤儿 members_tags）"
							+ "+ tags upsert（INSERT/UPDATE members_tags + 多语言切片 + 幂等 INSERT members_tag_group_rel）。"
							+ "@Activated(member.taggroup.update) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "member.taggroup.update",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "编辑标签组请求体（group_name 必填；description/deleteids/tags/country_code 可选）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = MemberTagGroupUpdateBodyDoc.class),
											examples =
													@ExampleObject(
															name = "body",
															value =
																	"{\"group_name\":\"高价值人群组\",\"description\":\"重点运营人群\",\"deleteids\":[3,4],"
																			+ "\"tags\":[{\"tag_id\":12,\"tag_name\":\"高价值\",\"tag_color\":\"#ff1939\"},"
																			+ "{\"tag_name\":\"新标签\",\"font_color\":\"#ffffff\"}],\"country_code\":\"zh-CN\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 2 键 group_id（数字）+ group_name。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：422（标签组名称不能为空 / 标签组ID不能为空 / 标签组不存在 /"
								+ " 标签名称不能为空 / 标签名称不能重复 / 标签不存在或不属于当前公司 / 系统标签不可编辑 / 创建失败 /"
								+ " 标签组不存在或不属于当前公司 / DB 具体原因）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													MemberTagGroupUpdateSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													MemberTagGroupUpdateActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "编辑成功（data 恒 2 键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"group_id\":1,\"group_name\":\"高价值人群组\"}}"),
									@ExampleObject(
											name = "fail-name",
											summary = "标签组名称为空（嵌入 422）",
											value = "{\"data\":{\"message\":\"标签组名称不能为空\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-notfound",
											summary = "标签组不存在（嵌入 422）",
											value = "{\"data\":{\"message\":\"标签组不存在\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【member.taggroup.update】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器/拦截器缺失/非法 Authorization → Dingo 信封 {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 readCompanyAndDistributorFromJwt 抛 UnauthorizedException，unauthorized=true → 包装信封 "
								+ "{data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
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
											name = "unauthorized-dingo",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」→ 标准 ApiResult（NON_NULL，data 省略）。",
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
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "member.taggroup.update")
	@PutMapping(value = "/tag-group/{group_id}", name = "编辑标签组", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> updateTagGroup(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(description = "标签组主键 ID（parseLongOrZero 解析；非数字/≤0 → 422「标签组ID不能为空」）",
					required = true, example = "1", schema = @Schema(type = "string"))
					@PathVariable("group_id") String groupId,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Map<String, Object> merged = new LinkedHashMap<>();
		merged.putAll(FlexibleHttpServletParameterMap.toObjectMap(request));
		if (body != null) {
			merged.putAll(body);
		}
		long[] ctx = readCompanyAndDistributorFromJwt(request);
		long companyId = ctx[0];
		long distributorId = ctx[1];

		Object gn = merged.get("group_name");
		String groupName = gn == null ? "" : gn.toString().trim();
		if (!StringUtils.hasText(groupName)) {
			throw new BadRequestException("标签组名称不能为空");
		}

		if (merged.containsKey("deleteids")) {
			Object deleteIdsVal = merged.get("deleteids");
			if (deleteIdsVal != null
					&& isTagIdsCommaSplitCandidate(deleteIdsVal)
					&& !isListCollectionOrArray(deleteIdsVal)) {
				String raw = deleteIdsVal.toString();
				merged.put(
						"deleteids",
						Arrays.stream(raw.split(","))
								.map(String::trim)
								.filter(StringUtils::hasText)
								.toList());
			}
		}

		long groupIdParsed = parseLongOrZero(groupId);
		String requestLangTag = RequestCountryCode.resolve(langueProperties, merged);
		Map<String, Object> row =
				memberTagsCreateService.updateTagGroup(companyId, distributorId, groupIdParsed, merged, requestLangTag);
		return ResponseEntity.ok(ApiResult.ok(row));
	}
}
