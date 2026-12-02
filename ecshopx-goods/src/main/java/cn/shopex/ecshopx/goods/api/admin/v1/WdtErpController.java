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
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailWrappedEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.espier.security.OperatorJwtAuthenticationFilter;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsWdtErpItemsUploadActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsWdtErpItemsUploadBizFailEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsWdtErpItemsUploadBodyDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsWdtErpItemsUploadPlainFailEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsWdtErpItemsUploadSuccessDoc;
import cn.shopex.ecshopx.goods.service.wdterp.WdtErpUploadItemsOrchestratorService;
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
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_422,
		unauthorized = true,
		notFound = false
)
@AdminAuth
@ShopLog
@Tag(name = "管理端-旺店通", description = "旺店通 ERP 商品上传（goods wdterp）")
@RestController("goodsAdminV1WdtErp")
@RequestMapping("/api/v1/goods")
public class WdtErpController {

	private final WdtErpUploadItemsOrchestratorService wdtErpUploadItemsOrchestratorService;

	public WdtErpController(WdtErpUploadItemsOrchestratorService wdtErpUploadItemsOrchestratorService) {
		this.wdtErpUploadItemsOrchestratorService = wdtErpUploadItemsOrchestratorService;
	}

	@Operation(
			summary = "旺店通上传商品",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法/过期/黑名单 → 真实 401 Dingo 信封 {data:{message,status_code:401}}；"
							+ "checkUserAuth 失败 → 真实 403 plain）；方法内 JWT 属性缺失或 company_id 缺失/非数字（AdminGoodsUploadRequestMerge.readRequiredLong）"
							+ " → UnauthorizedException「未登录」，类级 @DingoResponse(unauthorized=true) → 真实 401 包装信封"
							+ " {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}（原文案不透出）。"
							+ "请求体 @FlexibleBody Map（操作级 requestBody 声明，参数 hidden）：application/json 时 query + body 合并（body 覆盖同名键），"
							+ "非 JSON 取 body（无 body 取 query/form）；Activated 选店 distributor_id 自动注入。**仅读取 item_id/distributor_id 两键**（item_type 不读取，固定 normal）。"
							+ "item_id：merged 优先、query 兜底；有效值 → 单 ID 过滤（非数字 → 真实 500，无正数校验）；缺省 → 增量模式"
							+ "（Redis 游标 WdtErpLastUploadTime:sha1(companyId) → updated_gte 过滤，完成后游标更新为当前秒）。"
							+ "distributor_id：仅 distributor 操作员生效；query 串 → body → 绑定参数(>0) 优先；body 非数字回落 0；"
							+ "query 经 @RequestParam Integer 绑定，非数字/越界 → 真实 400「参数类型错误: distributor_id」；"
							+ ">0 → 店铺须绑定 wdt_shop_no（否则包装 422「店铺没有绑定旺店通ERP门店」）。"
							+ "固定过滤：item_type=normal、仅默认商品、audit_status=approved；"
							+ "分支：distributor 操作员 + standard 模式 → 店铺关联查询；否则 items 表 item_id 倒序每页 100 同步分页。"
							+ "**业务失败经 GoodsAdminV1ExceptionAdvice（HIGHEST_PRECEDENCE）包装为 HTTP 200 {data:{message,status_code:422}}，无真实 422**；"
							+ "@Activated(goods.wdterp.items.upload) 失败 → 包装 500 + 业务码"
							+ "（400002 激活/店铺越权/权限信息 / 42014 未绑定角色 / 400500 菜单权限，需 common.check-superadmin-permission=true）。"
							+ "**成功响应恒 {\"data\":{\"status\":true}}（非标准 ApiResult，无 code/msg）**，表示同步分页与逐页入队完成，旺店通侧上传异步。"
							+ "副作用：每非空页派发 UPLOAD_ITEMS_TO_WDT_ERP 任务 {company_id,item_ids,distributor_id} → Redis slow 队列（ASYNC、平台默认重试）；"
							+ "增量模式完成后写 Redis 游标；类级 @ShopLog 于非 GET 完成后写操作员日志。",
			operationId = "goods.wdterp.items.upload",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "旺店通上传商品入参（@FlexibleBody；仅 item_id/distributor_id 被读取；JSON 时同名 query 键被 body 覆盖）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = GoodsWdtErpItemsUploadBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "single-item",
														summary = "指定单商品上传",
														value = "{\"item_id\":101}"),
												@ExampleObject(
														name = "incremental",
														summary = "增量上传（无 item_id；按上次上传时间游标）",
														value = "{}")
											})),
			parameters = {
				@Parameter(name = "distributor_id", in = ParameterIn.QUERY, description = "店铺 ID（可选；仅 distributor 操作员生效；Integer 绑定，非数字/越界 → 真实 400「参数类型错误: distributor_id」；>0 → 店铺须绑定旺店通 ERP 门店）", example = "1")
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 三形态：成功 → {data:{status:true}}（无 code/msg；分页入队完成）；"
								+ "业务失败（GoodsAdminV1ExceptionAdvice）→ {data:{message,status_code:422}}；"
								+ "@Activated 失败 → {data:{message,status_code:500,code}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													GoodsWdtErpItemsUploadSuccessDoc.class,
													GoodsWdtErpItemsUploadBizFailEnvelopeDoc.class,
													GoodsWdtErpItemsUploadActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "受理成功（分页入队完成）",
											value = "{\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "biz-wdt-shop",
											summary = "店铺未绑定旺店通 ERP 门店（包装 422）",
											value = "{\"data\":{\"message\":\"店铺没有绑定旺店通ERP门店\",\"status_code\":422}}"),
									@ExampleObject(
											name = "activated-not-active",
											summary = "@Activated 未激活（包装 500+400002）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":500,\"code\":400002}}"),
									@ExampleObject(
											name = "activated-no-permission",
											summary = "@Activated 菜单权限（包装 500+400500，需开启 check-superadmin-permission）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【goods.wdterp.items.upload】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "400",
				description =
						"真实 HTTP 400（无 Dingo 包装）：标准 ApiResult（无 data）——query distributor_id 非数字/超 Integer 范围"
								+ "（MethodArgumentTypeMismatchException，先于方法体执行）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = GoodsWdtErpItemsUploadPlainFailEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "type-mismatch",
												value = "{\"code\":400,\"msg\":\"参数类型错误: distributor_id\"}"))),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器/拦截器缺失/非法 Authorization 或过期/黑名单 → Dingo 信封 {data:{message,status_code:401}}；"
								+ "方法内 JWT 属性缺失或 company_id 缺失/非数字 → UnauthorizedException，unauthorized=true → 包装信封"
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
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；item_id 非数字（NumberFormatException）等未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "goods.wdterp.items.upload")
	@PostMapping(value = "/upload/wdterp/items", name = "旺店通上传商品")
	public ResponseEntity<Map<String, Object>> uploadItems(
			@Parameter(hidden = true) HttpServletRequest request,
			@RequestParam(value = "distributor_id", required = false) Integer distributorIdParam,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = AdminGoodsUploadRequestMerge.readRequiredLong(ud, "company_id");
		Object opTypeObj = ud.get("operator_type");
		String operatorType = opTypeObj != null ? opTypeObj.toString() : "";

		long distributorId = 0L;
		if (operatorType != null && "distributor".equalsIgnoreCase(operatorType.trim())) {
			String q = request.getParameter("distributor_id");
			if (StringUtils.hasText(q)) {
				try {
					distributorId = Long.parseLong(q.trim());
				} catch (NumberFormatException e) {
					distributorId = 0L;
				}
			} else if (body != null && body.get("distributor_id") != null) {
				try {
					distributorId = Long.parseLong(body.get("distributor_id").toString().trim());
				} catch (NumberFormatException e) {
					distributorId = 0L;
				}
			} else if (distributorIdParam != null && distributorIdParam > 0) {
				distributorId = distributorIdParam.longValue();
			}
		}

		Map<String, Object> merged = AdminGoodsUploadRequestMerge.mergeInputLikeFlexibleResolver(request, body);
		wdtErpUploadItemsOrchestratorService.run(request, companyId, operatorType, distributorId, merged);
		return ResponseEntity.ok(Map.of("data", Map.of("status", Boolean.TRUE)));
	}
}
