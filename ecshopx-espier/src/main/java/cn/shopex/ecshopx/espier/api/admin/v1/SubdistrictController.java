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

package cn.shopex.ecshopx.espier.api.admin.v1;

import cn.shopex.ecshopx.common.annotation.Activated;
import cn.shopex.ecshopx.common.annotation.AdminAuth;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.ShopLog;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.common.web.FlexibleHttpServletParameterMap;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysBizFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.espier.api.admin.v1.doc.EspierSubdistrictDeleteActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.espier.api.admin.v1.doc.EspierSubdistrictDeleteSuccessEnvelopeDoc;
import cn.shopex.ecshopx.espier.api.admin.v1.doc.EspierSubdistrictGetActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.espier.api.admin.v1.doc.EspierSubdistrictGetSuccessEnvelopeDoc;
import cn.shopex.ecshopx.espier.service.subdistrict.SubdistrictApplicationService;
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
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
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
@Tag(name = "管理端-街道社区", description = "街道社区列表/详情/保存/删除（espier subdistrict）")
@RestController("espierAdminV1Subdistrict")
@RequestMapping("/api/v1/espier/subdistrict")
public class SubdistrictController {

	private final SubdistrictApplicationService subdistrictApplicationService;

	public SubdistrictController(SubdistrictApplicationService subdistrictApplicationService) {
		this.subdistrictApplicationService = subdistrictApplicationService;
	}

	@Activated(routeAlias = "espier.subdistrict.list.get")
	@GetMapping(name = "获取街道社区列表")
	public ResponseEntity<ApiResult<List<Map<String, Object>>>> get(
			HttpServletRequest request,
			@RequestParam(name = "label", required = false) String label) {
		List<Map<String, Object>> data = subdistrictApplicationService.get(request, label);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "获取街道社区",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封 {data:{message,status_code:401}}）；"
							+ "本方法不抛 UnauthorizedException，故无包装 401001 形态。company_id 由 JWT 注入（缺失 → 422「未登录」/「无法获取公司ID」）。"
							+ "path 参数 id 经 parseLongOrNull：空白/非数字 → 按 id=-1 查询（必无行）。"
							+ "**data 双形态**：命中行 → 9 键对象 id/company_id/parent_id/label/distributor_id/regions_id/province/city/area；"
							+ "**无行 → 空数组 []**（仍 code=200）。distributor_id 为逗号包裹列拆分的字符串数组（列缺省 \",\" → [\"\"]）；"
							+ "regions_id 为列 JSON 解码值（通常行政区划编码数组；列空/解码失败 → null）；province/city/area 可空。"
							+ "**JWT operator_type=distributor 分支**：query distributor_id 须宽松命中行店铺列表，否则 ForbiddenException「没有权限查看」"
							+ "（类级 @DingoResponse → **HTTP 仍 200** + data.status_code=403）；命中后响应 distributor_id 被替换为单元素 [query 值或 \"\"]。"
							+ "本方法不抛 BadRequestException（类级 badRequest=DINGO_422 对本条不生效）。"
							+ "副作用：无（只读查询 espier_subdistrict）。"
							+ "@Activated(espier.subdistrict.get) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "espier.subdistrict.get")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 为 9 键对象；无行/id 非法 → data=[]。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：422（未登录 / 无法获取公司ID）、"
								+ "403（没有权限查看，仅 distributor 操作员店铺未命中）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													EspierSubdistrictGetSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													EspierSubdistrictGetActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "命中行（data 9 键对象）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"id\":1,\"company_id\":1,\"parent_id\":0,"
															+ "\"label\":\"某某街道\",\"distributor_id\":[\"101\",\"102\"],\"regions_id\":[],"
															+ "\"province\":\"上海市\",\"city\":\"上海市\",\"area\":\"黄浦区\"}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无匹配行或 id 非法（data 为空数组）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}"),
									@ExampleObject(
											name = "fail-forbidden-distributor",
											summary = "distributor 操作员店铺未命中（嵌入 403，HTTP 仍 200）",
											value = "{\"data\":{\"message\":\"没有权限查看\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-company",
											summary = "JWT 公司 ID 缺失（嵌入 422）",
											value = "{\"data\":{\"message\":\"无法获取公司ID\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【espier.subdistrict.get】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401（AdminAuth 拦截器 / Operator JWT 过滤器 writeUnauthorized）：缺失/非法 Authorization → Dingo 信封 {data:{message,status_code:401}}（无 code 键）。"
								+ "本方法不抛 UnauthorizedException，无包装 401001 形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysAuthFailDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized-dingo",
												value =
														"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
																+ "\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」→ 标准 ApiResult（NON_NULL，data 省略）。"
								+ "注意与 distributor 店铺未命中的嵌入 403（HTTP 200）区分。",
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
	@Parameter(name = "distributor_id", in = ParameterIn.QUERY,
			description = "店铺 ID（仅 JWT operator_type=distributor 时读取：须宽松命中行店铺列表，否则嵌入 403「没有权限查看」；"
					+ "命中后响应 distributor_id 替换为单元素 [本值或 \"\"]）",
			required = false, example = "101", schema = @Schema(type = "string"))
	@Activated(routeAlias = "espier.subdistrict.get")
	@GetMapping(value = "/{id}", name = "获取街道社区")
	public ResponseEntity<ApiResult<Object>> getInfo(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(description = "街道社区主键 ID（parseLongOrNull 解析；空白/非数字 → 按 id=-1 查询，必返回 data=[]）",
					required = true, example = "1", schema = @Schema(type = "string"))
					@PathVariable("id") String id) {
		Map<String, Object> map = subdistrictApplicationService.getInfo(request, id);
		if (map == null) {
			return ResponseEntity.ok(ApiResult.ok(Collections.emptyList()));
		}
		return ResponseEntity.ok(ApiResult.ok(map));
	}

	@Operation(
			summary = "删除街道社区",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封 {data:{message,status_code:401}}）；"
							+ "本方法不抛 UnauthorizedException，故无包装 401001 形态。company_id 由 JWT 注入（缺失 → 422「未登录」/「无法获取公司ID」）。"
							+ "path 参数 id 经 parseLongOrNull：空白/非数字 → rowId=-1（匹配不到任何行）。"
							+ "**行为按 JWT operator_type 分支**：distributor 操作员读取 query distributor_id——行不存在 → 422「数据不存在」；"
							+ "从行 distributor_id 列表按宽松相等移除该店铺，剩余非空 → UPDATE 编码列表（affected=0 → 422「未查询到更新数据」），"
							+ "剩余为空 → DELETE 本行 + 子行（parent_id=id）；其它操作员直接 DELETE 本行 + 子行（**无存在性检查，幂等**）。"
							+ "本方法不抛 BadRequestException（类级 badRequest=DINGO_422 对本条不生效）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 1 键 status=true（boolean）。"
							+ "副作用（**服务方法无 @Transactional**）：DELETE/UPDATE espier_subdistrict 行（含级联删子行）；Redis DEL 键 \"subdistrict\"。"
							+ "@Activated(espier.subdistrict.delete) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "espier.subdistrict.delete")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 status=true（非 distributor 操作员无匹配行也幂等 true）。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：422（未登录 / 无法获取公司ID / 数据不存在 / 未查询到更新数据，后两者仅 distributor 分支）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													EspierSubdistrictDeleteSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													EspierSubdistrictDeleteActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "删除成功（data.status=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-not-found-distributor",
											summary = "distributor 操作员且行不存在（嵌入 422）",
											value = "{\"data\":{\"message\":\"数据不存在\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-company",
											summary = "JWT 公司 ID 缺失（嵌入 422）",
											value = "{\"data\":{\"message\":\"无法获取公司ID\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【espier.subdistrict.delete】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401（AdminAuth 拦截器 / Operator JWT 过滤器 writeUnauthorized）：缺失/非法 Authorization → Dingo 信封 {data:{message,status_code:401}}（无 code 键）。"
								+ "本方法不抛 UnauthorizedException，无包装 401001 形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysAuthFailDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized-dingo",
												value =
														"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
																+ "\"status_code\":401}}"))),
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB/Redis 异常未捕获也走此形态（服务方法无事务，已执行的删除不回滚）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Parameter(name = "distributor_id", in = ParameterIn.QUERY,
			description = "店铺 ID（仅 JWT operator_type=distributor 时读取：从行 distributor_id 列表宽松移除该店铺；"
					+ "移除后列表为空则删除整行及子行，否则仅更新列表）",
			required = false, example = "101", schema = @Schema(type = "string"))
	@Activated(routeAlias = "espier.subdistrict.delete")
	@DeleteMapping(value = "/{id}", name = "删除街道社区")
	public ResponseEntity<ApiResult<Map<String, Object>>> delete(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(description = "街道社区主键 ID（parseLongOrNull 解析；空白/非数字 → rowId=-1 匹配不到行；"
					+ "非 distributor 操作员幂等删除本行及子行）",
					required = true, example = "1", schema = @Schema(type = "string"))
					@PathVariable("id") String id) {
		subdistrictApplicationService.delete(request, id);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", true)));
	}

	@Activated(routeAlias = "espier.subdistrict.save")
	@PutMapping(name = "保存街道社区")
	public ResponseEntity<ApiResult<Map<String, Object>>> save(
			HttpServletRequest request, @FlexibleBody(required = false) Map<String, Object> body) {
		LinkedHashMap<String, Object> merged = new LinkedHashMap<>();
		merged.putAll(FlexibleHttpServletParameterMap.toObjectMap(request));
		if (body != null) {
			merged.putAll(body);
		}
		LinkedHashMap<String, Object> onlyMap = new LinkedHashMap<>();
		onlyMap.put("id", merged.get("id"));
		onlyMap.put("parent_id", merged.get("parent_id"));
		onlyMap.put("label", merged.get("label"));
		onlyMap.put("distributor_id", merged.get("distributor_id"));
		if (merged.containsKey("regions_id")) {
			onlyMap.put("regions_id", merged.get("regions_id"));
		}
		onlyMap.put("province", merged.get("province"));
		onlyMap.put("city", merged.get("city"));
		onlyMap.put("area", merged.get("area"));
		Map<String, Object> data = subdistrictApplicationService.save(request, onlyMap);
		return ResponseEntity.ok(ApiResult.ok(data));
	}
}
