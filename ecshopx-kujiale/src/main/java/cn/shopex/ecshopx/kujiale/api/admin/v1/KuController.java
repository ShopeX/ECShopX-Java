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

package cn.shopex.ecshopx.kujiale.api.admin.v1;

import cn.shopex.ecshopx.common.annotation.Activated;
import cn.shopex.ecshopx.common.annotation.AdminAuth;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.ShopLog;
import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.espier.security.OperatorJwtAuthenticationFilter;
import cn.shopex.ecshopx.kujiale.api.admin.v1.doc.KujialeBindItemBadRequestPlainDoc;
import cn.shopex.ecshopx.kujiale.api.admin.v1.doc.KujialeBindItemBizFailEnvelopeDoc;
import cn.shopex.ecshopx.kujiale.api.admin.v1.doc.KujialeBindItemBodyDoc;
import cn.shopex.ecshopx.kujiale.api.admin.v1.doc.KujialeBindItemSuccessDoc;
import cn.shopex.ecshopx.kujiale.api.admin.v1.doc.KujialeBindItemUnauthorizedPlainDoc;
import cn.shopex.ecshopx.kujiale.api.admin.v1.doc.KujialeUnbindItemBindingDoc;
import cn.shopex.ecshopx.kujiale.api.admin.v1.doc.KujialeUnbindItemBindingsArrayDoc;
import cn.shopex.ecshopx.kujiale.api.admin.v1.doc.KujialeUnbindItemBizFailEnvelopeDoc;
import cn.shopex.ecshopx.kujiale.api.admin.v1.doc.KujialeUnbindItemSuccessDoc;
import cn.shopex.ecshopx.kujiale.api.admin.v1.doc.KujialeWorksItemsBizFailEnvelopeDoc;
import cn.shopex.ecshopx.kujiale.api.admin.v1.doc.KujialeWorksItemsSuccessEnvelopeDoc;
import cn.shopex.ecshopx.kujiale.api.admin.v1.doc.KujialeWorksListBizFailEnvelopeDoc;
import cn.shopex.ecshopx.kujiale.api.admin.v1.doc.KujialeWorksListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.kujiale.api.admin.v1.request.KujialeDesignerWorksBindItemRequest;
import cn.shopex.ecshopx.kujiale.service.KujialeDesignerWorksBindItemService;
import cn.shopex.ecshopx.kujiale.service.KujialeDesignerWorksItemsListService;
import cn.shopex.ecshopx.kujiale.service.KujialeDesignerWorksListService;
import cn.shopex.ecshopx.kujiale.service.KujialeDesignerWorksUnbindItemService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.JsonNodeFactory;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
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
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@AdminAuth
@ShopLog
@DingoResponse(resource = DingoResponse.ResourceStyle.DINGO_FIXED)
@Tag(name = "管理端-酷家乐", description = "酷家乐设计师作品与商品绑定/解绑/关联商品列表/作品列表（kujiale designer works）")
@RestController("kujialeKuAdminV1")
@RequestMapping("/api/v1")
public class KuController {

	private final KujialeDesignerWorksBindItemService kujialeDesignerWorksBindItemService;
	private final KujialeDesignerWorksUnbindItemService kujialeDesignerWorksUnbindItemService;
	private final KujialeDesignerWorksItemsListService kujialeDesignerWorksItemsListService;
	private final KujialeDesignerWorksListService kujialeDesignerWorksListService;

	public KuController(
			KujialeDesignerWorksBindItemService kujialeDesignerWorksBindItemService,
			KujialeDesignerWorksUnbindItemService kujialeDesignerWorksUnbindItemService,
			KujialeDesignerWorksItemsListService kujialeDesignerWorksItemsListService,
			KujialeDesignerWorksListService kujialeDesignerWorksListService) {
		this.kujialeDesignerWorksBindItemService = kujialeDesignerWorksBindItemService;
		this.kujialeDesignerWorksUnbindItemService = kujialeDesignerWorksUnbindItemService;
		this.kujialeDesignerWorksItemsListService = kujialeDesignerWorksItemsListService;
		this.kujialeDesignerWorksListService = kujialeDesignerWorksListService;
	}

	@Operation(
			summary = "绑定设计师作品与商品",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法/过期/黑名单 → 真实 401 Dingo 信封 {data:{message,status_code:401}}；"
							+ "checkUserAuth 失败 → 真实 403 plain）；方法内 JWT 属性非 Map → UnauthorizedException「未登录」，"
							+ "**类级 @DingoResponse unauthorized 缺省 false → 真实 401 plain {code:401,msg:\"未登录\"}（无 401001 包装形态）**；"
							+ "company_id null/空白字符串/非数字/≤0 → Resource「无法获取公司ID」。本路由无 @Activated（无激活/菜单权限中间件）。"
							+ "请求体 @FlexibleBody KujialeDesignerWorksBindItemRequest（required 缺省 true；操作级 requestBody 声明，参数 hidden）："
							+ "JSON 通道 readValue；非 JSON Content-Type 走 query/form 参数图等价转换（重复键/[]/下标键折叠为数组）。"
							+ "item_id 必填：正整数或数组（整数 >0；整数值浮点；数字字符串 BigDecimal 正整数），非法元素静默丢弃、去重保序；"
							+ "design_id 必填非空字符串。缺失/null/design_id 非字符串或空串 → Resource「422 Unprocessable Content」"
							+ "（fieldErrors 构造但未随异常携带，响应无 errors 键）；归一化后无有效 ID → Resource「item_id 参数无效」。"
							+ "空体 → BadRequest「请求体不能为空」，**badRequest 缺省 NONE → 真实 400 plain {code:400,msg}**；JSON 解析失败异常上抛 → 500。"
							+ "**成功为裸 Map（无 ApiResult code/msg 包装）{success,message,success_count,skipped_count,data,errors}**："
							+ "逐商品查 Items（查无或 company_id 不符即外租户 → errors「商品不存在: {id}」，ECX-10893）；"
							+ "已存在 (item_id,design_id) 关联 → skipped_count++（existsRel 无 company 过滤）；插入失败 → errors「商品 {id} 绑定失败：{msg}」；"
							+ "success=errors.isEmpty()，message 固定「绑定完成」（部分/全部失败不变，HTTP 仍 200）；data 仅含新建行（6 键）。"
							+ "**Resource 经类级 Dingo(resource=DINGO_FIXED) 包装为 HTTP 200 {data:{message,status_code:422}}（固定 422，无 code/errors 键）**。"
							+ "副作用：逐商品插入 kujiale_designer_works_item_rel（方法无事务注解）；类级 @ShopLog 写操作员日志。",
			operationId = "kujiale.designer-works.bind-item",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "绑定请求（item_id + design_id；未知键忽略；query/form 通道等价）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = KujialeBindItemBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "array",
														summary = "批量绑定",
														value = "{\"item_id\":[7,8],\"design_id\":\"design-1\"}"),
												@ExampleObject(
														name = "single",
														summary = "单个商品（标量）",
														value = "{\"item_id\":7,\"design_id\":\"design-1\"}")
											})))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 双形态：成功 → 裸 Map {success,message,success_count,skipped_count,data,errors}"
								+ "（部分/全部失败 success=false，message 仍「绑定完成」）；"
								+ "业务失败 → {data:{message:\"422 Unprocessable Content\"|\"item_id 参数无效\"|\"无法获取公司ID\",status_code:422}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													KujialeBindItemSuccessDoc.class,
													KujialeBindItemBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "全部绑定成功",
											value =
													"{\"success\":true,\"message\":\"绑定完成\",\"success_count\":1,\"skipped_count\":0,"
															+ "\"data\":[{\"id\":1,\"item_id\":7,\"design_id\":\"design-1\","
															+ "\"goods_bn\":\"BN-7\",\"created\":1780848000,\"updated\":1780848000}],\"errors\":[]}"),
									@ExampleObject(
											name = "success-partial",
											summary = "部分失败（商品查无/外租户；HTTP 仍 200，success=false）",
											value =
													"{\"success\":false,\"message\":\"绑定完成\",\"success_count\":1,\"skipped_count\":0,"
															+ "\"data\":[{\"id\":1,\"item_id\":7,\"design_id\":\"design-1\","
															+ "\"goods_bn\":\"BN-7\",\"created\":1780848000,\"updated\":1780848000}],"
															+ "\"errors\":[\"商品不存在: 8\"]}"),
									@ExampleObject(
											name = "success-skipped",
											summary = "关联已存在全部跳过",
											value =
													"{\"success\":true,\"message\":\"绑定完成\",\"success_count\":0,\"skipped_count\":1,"
															+ "\"data\":[],\"errors\":[]}"),
									@ExampleObject(
											name = "biz-validation-missing",
											summary = "item_id/design_id 缺失或 design_id 非法（包装 422，无 errors 键）",
											value = "{\"data\":{\"message\":\"422 Unprocessable Content\",\"status_code\":422}}"),
									@ExampleObject(
											name = "biz-invalid-item-id",
											summary = "item_id 归一化后无有效正整数（包装 422）",
											value = "{\"data\":{\"message\":\"item_id 参数无效\",\"status_code\":422}}"),
									@ExampleObject(
											name = "biz-company-id",
											summary = "JWT company_id 缺失/非法（包装 422）",
											value = "{\"data\":{\"message\":\"无法获取公司ID\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "400",
				description = "真实 HTTP 400（badRequest 缺省 NONE，标准 ApiResult 无 data）：空体 →「请求体不能为空」。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = KujialeBindItemBadRequestPlainDoc.class),
								examples =
										@ExampleObject(
												name = "empty-body",
												value = "{\"code\":400,\"msg\":\"请求体不能为空\"}"))),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器/拦截器缺失/非法 Authorization 或过期/黑名单 → Dingo 信封 {data:{message,status_code:401}}；"
								+ "方法内 JWT 属性非 Map → UnauthorizedException，unauthorized 缺省 false → plain {code:401,msg:\"未登录\"}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysAuthFailDingoEnvelopeDoc.class,
													KujialeBindItemUnauthorizedPlainDoc.class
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
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案；含 required JSON 解析失败异常上抛。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@PostMapping(value = "/kujiale/designer-works/bind-item", name = "绑定设计师作品与商品")
	public ResponseEntity<Map<String, Object>> bindDesignerWorksItem(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody KujialeDesignerWorksBindItemRequest body) {
		long companyId = readCompanyIdForDesignerWorks(request);
		return ResponseEntity.ok(kujialeDesignerWorksBindItemService.bind(body, companyId));
	}

	@Operation(
			summary = "解绑设计师作品与商品",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法/过期/黑名单 → 真实 401 Dingo 信封 {data:{message,status_code:401}}；"
							+ "checkUserAuth 失败 → 真实 403 plain）；方法内 JWT 属性非 Map → UnauthorizedException「未登录」，"
							+ "**类级 @DingoResponse unauthorized 缺省 false → 真实 401 plain {code:401,msg:\"未登录\"}（无 401001 包装形态）**；"
							+ "company_id null/空白字符串/非数字/≤0 → Resource「无法获取公司ID」。本路由无 @Activated（无激活/菜单权限中间件）。"
							+ "请求体 @FlexibleBody JsonNode（required 缺省 true；操作级 requestBody 声明，参数 hidden）：JSON 通道 readValue；"
							+ "非 JSON Content-Type 走 query/form 参数图等价转换；**multipart/form-data → 视为空对象**（对齐为一个空行 → 行级错误）。"
							+ "根节点双形态：单对象 {design_id,item_id} 或对象数组（多行）；空数组 [] → 一个空行；标量数组整体视为单行（非对象 → 行级错误）；"
							+ "JSON null → Resource「参数格式错误，需要传入数组格式」。"
							+ "逐行校验：design_id/item_id 缺失或 null →「第n条数据缺少 design_id 或 item_id」；item_id 非正整数 →「item_id 格式错误」；"
							+ "design_id trim 后空/\"0\" →「design_id 不能为空」；绑定不存在或商品查无/外租户（ECX-10894）→「绑定关系不存在」且不删除。"
							+ "行级失败仅计 fail_count/errors，HTTP 仍 200。空体 → BadRequest「请求体不能为空」，**badRequest 缺省 NONE → 真实 400 plain**。"
							+ "**成功为裸 Map 外层 {data:inner}（无 ApiResult code/msg 包装）**：inner 固定 5 键 success（恒 true）/message（固定「批量解绑完成」）/"
							+ "total/success_count/fail_count + 可选 errors（仅行级失败非空时存在）。"
							+ "**Resource 经类级 Dingo(resource=DINGO_FIXED) 包装为 HTTP 200 {data:{message,status_code:422}}（固定 422，无 code/errors 键）**。"
							+ "副作用：逐行 DELETE kujiale_designer_works_item_rel（方法无事务注解）；类级 @ShopLog 写操作员日志。",
			operationId = "kujiale.designer-works.unbind-item",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "解绑请求（单对象 {design_id,item_id} 或对象数组；未知键忽略；query/form 通道等价；multipart 视为空行）",
							content =
									@Content(
											mediaType = "application/json",
											schema =
													@Schema(
															oneOf = {
																KujialeUnbindItemBindingDoc.class,
																KujialeUnbindItemBindingsArrayDoc.class
															}),
											examples = {
												@ExampleObject(
														name = "array",
														summary = "批量解绑（对象数组）",
														value =
																"[{\"design_id\":\"design-1\",\"item_id\":7},"
																		+ "{\"design_id\":\"design-1\",\"item_id\":8}]"),
												@ExampleObject(
														name = "single",
														summary = "单行解绑（单对象）",
														value = "{\"design_id\":\"design-1\",\"item_id\":7}")
											})))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 双形态：成功 → 外层 {data:{success,message,total,success_count,fail_count[,errors]}}"
								+ "（行级失败 success 仍 true，errors 列出「第n条数据…」）；"
								+ "业务失败 → {data:{message:\"参数格式错误，需要传入数组格式\"|\"无法获取公司ID\"|\"解绑失败：{msg}\",status_code:422}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													KujialeUnbindItemSuccessDoc.class,
													KujialeUnbindItemBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "全部解绑成功",
											value =
													"{\"data\":{\"success\":true,\"message\":\"批量解绑完成\",\"total\":1,"
															+ "\"success_count\":1,\"fail_count\":0}}"),
									@ExampleObject(
											name = "success-partial",
											summary = "部分行失败（HTTP 仍 200，success 仍 true，errors 存在）",
											value =
													"{\"data\":{\"success\":true,\"message\":\"批量解绑完成\",\"total\":2,"
															+ "\"success_count\":1,\"fail_count\":1,"
															+ "\"errors\":[\"第2条数据的绑定关系不存在\"]}}"),
									@ExampleObject(
											name = "success-empty-array",
											summary = "空数组 [] → 一个空行（行级错误）",
											value =
													"{\"data\":{\"success\":true,\"message\":\"批量解绑完成\",\"total\":1,"
															+ "\"success_count\":0,\"fail_count\":1,"
															+ "\"errors\":[\"第1条数据缺少 design_id 或 item_id\"]}}"),
									@ExampleObject(
											name = "biz-format",
											summary = "JSON null 根节点（包装 422）",
											value = "{\"data\":{\"message\":\"参数格式错误，需要传入数组格式\",\"status_code\":422}}"),
									@ExampleObject(
											name = "biz-company-id",
											summary = "JWT company_id 缺失/非法（包装 422）",
											value = "{\"data\":{\"message\":\"无法获取公司ID\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "400",
				description = "真实 HTTP 400（badRequest 缺省 NONE，标准 ApiResult 无 data）：空体 →「请求体不能为空」。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = KujialeBindItemBadRequestPlainDoc.class),
								examples =
										@ExampleObject(
												name = "empty-body",
												value = "{\"code\":400,\"msg\":\"请求体不能为空\"}"))),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器/拦截器缺失/非法 Authorization 或过期/黑名单 → Dingo 信封 {data:{message,status_code:401}}；"
								+ "方法内 JWT 属性非 Map → UnauthorizedException，unauthorized 缺省 false → plain {code:401,msg:\"未登录\"}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysAuthFailDingoEnvelopeDoc.class,
													KujialeBindItemUnauthorizedPlainDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "bad-credentials",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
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
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案；含 required JSON 解析失败异常上抛。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@DeleteMapping(value = "/kujiale/designer-works/unbind-item", name = "解绑设计师作品与商品")
	public ResponseEntity<Map<String, Object>> unbindDesignerWorksItem(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody JsonNode body) {
		// multipart 表单字段与 JSON 的合并方式不同，此路由对齐为一个空行记录
		JsonNode effective = body;
		String ct = request.getContentType();
		if (ct != null && ct.toLowerCase().contains("multipart/form-data")) {
			effective = JsonNodeFactory.instance.objectNode();
		}
		long companyId = readCompanyIdForDesignerWorks(request);
		Map<String, Object> inner = kujialeDesignerWorksUnbindItemService.unbind(effective, companyId);
		return ResponseEntity.ok(Map.of("data", inner));
	}

	@Operation(
			summary = "查询关联了design的商品列表",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法/过期/黑名单 → 真实 401 Dingo 信封 {data:{message,status_code:401}}；"
							+ "checkUserAuth 失败 → 真实 403 plain）；方法内 JWT 属性非 Map → UnauthorizedException「未登录」，"
							+ "**类级 @DingoResponse unauthorized 缺省 false → 真实 401 plain {code:401,msg:\"未登录\"}**；"
							+ "company_id null/空白字符串/非数字/≤0 → Resource「无法获取公司ID」。"
							+ "入参（query）：page 可选整数串（缺省 1；非整数 → validation.integer、＜1 → validation.min.numeric）；"
							+ "pageSize 可选整数串（缺省 20；非整数/＜1/＞100 → validation.integer/min/max.numeric）；"
							+ "校验失败抛 Resource「422 Unprocessable Content」（fieldErrors 未随异常携带，响应无 errors 键）；"
							+ "item_name/item_bn 模糊（LIKE %v%）；goods_bn 模糊（rel.goods_bn OR items.goods_bn）；design_id 精确；design_name 模糊（作品名）；"
							+ "approve_status/item_category 可重复键多值（单值 =、多值 IN）；字符串筛选 trim后空白视为不传。"
							+ "查询：kujiale_designer_works_item_rel INNER JOIN items（i.company_id 过滤）LEFT JOIN kujiale_designer_works，"
							+ "rel.created DESC，LIMIT/OFFSET；total_count=COUNT(DISTINCT rel.id)。"
							+ "**成功为裸 {data:{success,total_count,page,pageSize,list}}（无 ApiResult code/msg 包装）**；行固定 16 键（含 design/bind_info 嵌套、tagList）："
							+ "goods_bn 优先 rel.goods_bn；stock 取 items.store（非数字 → null）；itemCatName 销售类目逗号拼接；pics JSON 列解析（非法 → []）；"
							+ "design.tags 作品标签逗号拼接；无记录 list=[]。"
							+ "**Resource 经类级 Dingo(resource=DINGO_FIXED) 包装为 HTTP 200 {data:{message,status_code:422}}（固定 422，无 code/errors 键）；"
							+ "@Activated(kujiale.designer.works.items) 失败的嵌入 500+业务码（400002/42014/400500）亦被压平为 422 且无 code 键**。"
							+ "副作用：无（只读；GET 不触发类级 @ShopLog 写日志）。",
			operationId = "kujiale.designer.works.items")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 双形态：成功 → 裸 {data:{success,total_count,page,pageSize,list}}（行 16 键）；"
								+ "业务失败 → {data:{message,status_code:422}}（分页校验「422 Unprocessable Content」/「无法获取公司ID」/"
								+ "@Activated 文案，DINGO_FIXED 压平嵌入码）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													KujialeWorksItemsSuccessEnvelopeDoc.class,
													KujialeWorksItemsBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "查询成功",
											value =
													"{\"data\":{\"success\":true,\"total_count\":1,\"page\":1,\"pageSize\":20,\"list\":[{"
															+ "\"item_id\":7,\"item_name\":\"北欧沙发\",\"item_bn\":\"IB-7\",\"goods_bn\":\"BN-7\","
															+ "\"approve_status\":\"onsale\",\"item_category\":\"10\",\"stock\":10,"
															+ "\"itemCatName\":\"客厅,沙发\",\"tagList\":[{\"tag_id\":1,\"tag_name\":\"新品\","
															+ "\"tag_color\":\"#FF0000\",\"font_color\":\"#FFFFFF\"}],\"price\":199900,"
															+ "\"market_price\":299900,\"pics\":[],\"created\":1780848000,\"updated\":1780848000,"
															+ "\"design\":{\"design_id\":\"design-1\",\"design_name\":\"现代客厅\","
															+ "\"cover_pic\":null,\"tags\":\"客厅,现代\"},"
															+ "\"bind_info\":{\"rel_id\":1,\"bind_created\":1780848000}}]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无符合条件记录（list=[]）",
											value =
													"{\"data\":{\"success\":true,\"total_count\":0,\"page\":1,\"pageSize\":20,\"list\":[]}}"),
									@ExampleObject(
											name = "biz-paging-invalid",
											summary = "page/pageSize 非整数或越界（包装 422，无 errors 键）",
											value = "{\"data\":{\"message\":\"422 Unprocessable Content\",\"status_code\":422}}"),
									@ExampleObject(
											name = "biz-company-id",
											summary = "JWT company_id 缺失/非法（包装 422）",
											value = "{\"data\":{\"message\":\"无法获取公司ID\",\"status_code\":422}}"),
									@ExampleObject(
											name = "activated-not-active",
											summary = "@Activated 未激活（DINGO_FIXED 压平为 422，无 code 键）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":422}}"),
									@ExampleObject(
											name = "activated-no-permission",
											summary = "@Activated 菜单权限（DINGO_FIXED 压平为 422，无 code 键）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【kujiale.designer.works.items】\","
															+ "\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器/拦截器缺失/非法 Authorization 或过期/黑名单 → Dingo 信封 {data:{message,status_code:401}}；"
								+ "方法内 JWT 属性非 Map → UnauthorizedException，unauthorized 缺省 false → plain {code:401,msg:\"未登录\"}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysAuthFailDingoEnvelopeDoc.class,
													KujialeBindItemUnauthorizedPlainDoc.class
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
	@Activated(routeAlias = "kujiale.designer.works.items")
	@GetMapping(value = "/kujiale/designer-works/items", name = "查询关联了design的商品列表")
	public ResponseEntity<Map<String, Object>> getDesignerWorksItems(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(description = "页码（可选整数串；缺省 1；非整数/＜1 → 包装 422「422 Unprocessable Content」）",
					example = "1", schema = @Schema(type = "string"))
			@RequestParam(value = "page", required = false) String page,
			@Parameter(description = "每页条数（可选整数串；缺省 20，上限 100；非整数/＜1/＞100 → 包装 422「422 Unprocessable Content」）",
					example = "20", schema = @Schema(type = "string"))
			@RequestParam(value = "pageSize", required = false) String pageSize,
			@Parameter(description = "商品名模糊筛选（可选；trim 后空白视为不传；LIKE %v%）",
					example = "沙发", schema = @Schema(type = "string"))
			@RequestParam(value = "item_name", required = false) String itemName,
			@Parameter(description = "商品货号 item_bn 模糊筛选（可选；LIKE %v%）",
					example = "IB-7", schema = @Schema(type = "string"))
			@RequestParam(value = "item_bn", required = false) String itemBn,
			@Parameter(description = "货品货号模糊筛选（可选；rel.goods_bn OR items.goods_bn LIKE %v%）",
					example = "BN-7", schema = @Schema(type = "string"))
			@RequestParam(value = "goods_bn", required = false) String goodsBn,
			@Parameter(description = "作品 ID 精确筛选（可选）",
					example = "design-1", schema = @Schema(type = "string"))
			@RequestParam(value = "design_id", required = false) String designId,
			@Parameter(description = "作品名模糊筛选（可选；LIKE %v%）",
					example = "现代客厅", schema = @Schema(type = "string"))
			@RequestParam(value = "design_name", required = false) String designName,
			@Parameter(description = "商品状态筛选（可选；可重复键多值：单值 =、多值 IN；onsale/offline_sale/instock/only_show）",
					array = @ArraySchema(schema = @Schema(type = "string")))
			@RequestParam(value = "approve_status", required = false) String[] approveStatus,
			@Parameter(description = "商品主类目筛选（可选；可重复键多值：单值 =、多值 IN；主类目 ID 字符串）",
					array = @ArraySchema(schema = @Schema(type = "string")))
			@RequestParam(value = "item_category", required = false) String[] itemCategory) {
		long companyId = readCompanyIdForDesignerWorks(request);
		Map<String, Object> inner = kujialeDesignerWorksItemsListService.list(
				companyId,
				page,
				pageSize,
				itemName,
				itemBn,
				goodsBn,
				designId,
				designName,
				approveStatus,
				itemCategory);
		return ResponseEntity.ok(Map.of("data", inner));
	}

	private static long readCompanyIdForDesignerWorks(HttpServletRequest request) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		Object v = ud.get("company_id");
		if (v == null) {
			throw new ResourceException("无法获取公司ID");
		}
		if (v instanceof String s && !StringUtils.hasText(s.trim())) {
			throw new ResourceException("无法获取公司ID");
		}
		long cid;
		if (v instanceof Number n) {
			cid = n.longValue();
		} else {
			try {
				cid = Long.parseLong(v.toString().trim());
			} catch (NumberFormatException e) {
				throw new ResourceException("无法获取公司ID");
			}
		}
		if (cid <= 0) {
			throw new ResourceException("无法获取公司ID");
		}
		return cid;
	}

	@Operation(
			summary = "获取设计师作品列表",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法/过期/黑名单 → 真实 401 Dingo 信封 {data:{message,status_code:401}}；"
							+ "checkUserAuth 失败 → 真实 403 plain）；**方法内无 JWT/company_id 校验（无 HttpServletRequest 参数）**，"
							+ "SQL 亦无 company_id 过滤（kujiale_designer_works 平台级作品表）。"
							+ "入参（query）：page 可选整数串（缺省 1；非整数/＜1 → validation.integer/min.numeric）；"
							+ "pageSize 可选整数串（缺省 20；非整数/＜1/＞100 → validation.integer/min/max.numeric）；"
							+ "校验失败抛 Resource「422 Unprocessable Content」（fieldErrors 未随异常携带，响应无 errors 键）；"
							+ "**keyword 非空（原样判断，未 trim）时优先**：design_name OR design_id LIKE %keyword%，忽略 design_name/design_id 参数；"
							+ "否则 design_name 模糊（trim）+ design_id 精确（trim）；LIKE 通配符 _/% 不转义（源码 javadoc 明示）。"
							+ "created DESC 分页；total_count：keyword 分支 COUNT(*)，否则 COUNT(id)。"
							+ "**成功为裸 {data:{success,total_count,page,pageSize,list}}（无 ApiResult code/msg 包装）**；行固定 14 键："
							+ "view_count/like_count null/非数字 → 0；is_bound=design_id 命中关联表（无 company 过滤，多条取最后一条）；"
							+ "bound_item 仅绑定且商品查得到时非 null（4 键，goods_bn 优先 rel.goods_bn），否则 null；无记录 list=[]。"
							+ "**Resource 经类级 Dingo(resource=DINGO_FIXED) 包装为 HTTP 200 {data:{message,status_code:422}}（固定 422，无 code/errors 键）；"
							+ "@Activated(kujiale.designer.works.list) 失败的嵌入 500+业务码（400002/42014/400500）亦被压平为 422 且无 code 键**。"
							+ "副作用：无（只读；GET 不触发类级 @ShopLog 写日志）。",
			operationId = "kujiale.designer.works.list")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 双形态：成功 → 裸 {data:{success,total_count,page,pageSize,list}}（行 14 键，bound_item 可 null）；"
								+ "业务失败 → {data:{message,status_code:422}}（分页校验「422 Unprocessable Content」/@Activated 文案，DINGO_FIXED 压平嵌入码）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													KujialeWorksListSuccessEnvelopeDoc.class,
													KujialeWorksListBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-bound",
											summary = "查询成功（已绑定商品）",
											value =
													"{\"data\":{\"success\":true,\"total_count\":1,\"page\":1,\"pageSize\":20,\"list\":[{"
															+ "\"id\":1,\"design_id\":\"design-1\",\"design_name\":\"现代客厅\",\"cover_pic\":null,"
															+ "\"plan_id\":\"plan-1\",\"comm_name\":\"某某小区\",\"city\":\"上海\",\"name\":\"设计师A\","
															+ "\"view_count\":10,\"like_count\":2,\"created\":1780848000,\"updated\":1780848000,"
															+ "\"is_bound\":true,\"bound_item\":{\"item_id\":7,\"item_name\":\"北欧沙发\","
															+ "\"item_bn\":\"IB-7\",\"goods_bn\":\"BN-7\"}}]}}"),
									@ExampleObject(
											name = "success-unbound",
											summary = "未绑定商品（is_bound=false，bound_item=null）",
											value =
													"{\"data\":{\"success\":true,\"total_count\":1,\"page\":1,\"pageSize\":20,\"list\":[{"
															+ "\"id\":2,\"design_id\":\"design-2\",\"design_name\":\"北欧卧室\",\"cover_pic\":null,"
															+ "\"plan_id\":\"plan-2\",\"comm_name\":\"某某小区\",\"city\":\"上海\",\"name\":\"设计师B\","
															+ "\"view_count\":0,\"like_count\":0,\"created\":1780848000,\"updated\":1780848000,"
															+ "\"is_bound\":false,\"bound_item\":null}]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无符合条件记录（list=[]）",
											value =
													"{\"data\":{\"success\":true,\"total_count\":0,\"page\":1,\"pageSize\":20,\"list\":[]}}"),
									@ExampleObject(
											name = "biz-paging-invalid",
											summary = "page/pageSize 非整数或越界（包装 422，无 errors 键）",
											value = "{\"data\":{\"message\":\"422 Unprocessable Content\",\"status_code\":422}}"),
									@ExampleObject(
											name = "activated-not-active",
											summary = "@Activated 未激活（DINGO_FIXED 压平为 422，无 code 键）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":422}}"),
									@ExampleObject(
											name = "activated-no-permission",
											summary = "@Activated 菜单权限（DINGO_FIXED 压平为 422，无 code 键）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【kujiale.designer.works.list】\","
															+ "\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401（过滤器/拦截器，Dingo 信封）：缺失/非法 Authorization 或过期/黑名单；"
								+ "本方法内无 UnauthorizedException 路径（无 JWT 属性校验）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysAuthFailDingoEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "bad-credentials",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "expired",
											value = "{\"data\":{\"message\":\"登录验证错误\",\"status_code\":401}}")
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
	@Activated(routeAlias = "kujiale.designer.works.list")
	@GetMapping(value = "/kujiale/designer-works/list", name = "获取设计师作品列表")
	public ResponseEntity<Map<String, Object>> getDesignerWorksList(
			@Parameter(description = "页码（可选整数串；缺省 1；非整数/＜1 → 包装 422「422 Unprocessable Content」）",
					example = "1", schema = @Schema(type = "string"))
			@RequestParam(value = "page", required = false) String page,
			@Parameter(description = "每页条数（可选整数串；缺省 20，上限 100；非整数/＜1/＞100 → 包装 422「422 Unprocessable Content」）",
					example = "20", schema = @Schema(type = "string"))
			@RequestParam(value = "pageSize", required = false) String pageSize,
			@Parameter(description = "作品名模糊筛选（可选；trim 后空白视为不传；仅 keyword 为空时生效；LIKE 通配符不转义）",
					example = "现代客厅", schema = @Schema(type = "string"))
			@RequestParam(value = "design_name", required = false) String designName,
			@Parameter(description = "作品 ID 精确筛选（可选；trim；仅 keyword 为空时生效）",
					example = "design-1", schema = @Schema(type = "string"))
			@RequestParam(value = "design_id", required = false) String designId,
			@Parameter(description = "关键词（可选；非空即优先：design_name OR design_id LIKE %keyword%，忽略 design_name/design_id；未 trim，纯空格也触发）",
					example = "客厅", schema = @Schema(type = "string"))
			@RequestParam(value = "keyword", required = false) String keyword) {
		Map<String, Object> inner =
				kujialeDesignerWorksListService.list(page, pageSize, designName, designId, keyword);
		return ResponseEntity.ok(Map.of("data", inner));
	}
}
