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

package cn.shopex.ecshopx.datacube.api.admin.v1;

import cn.shopex.ecshopx.common.annotation.AdminAuth;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.exception.ForbiddenException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysBizFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.companys.service.activation.CompanysActivationService;
import cn.shopex.ecshopx.datacube.api.admin.v1.doc.DatacubeCompanyDataForbiddenEnvelopeDoc;
import cn.shopex.ecshopx.datacube.api.admin.v1.doc.DatacubeCompanyDataUnauthorizedPlainEnvelopeDoc;
import cn.shopex.ecshopx.datacube.api.admin.v1.doc.DatacubeMiniProgramPagesActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.datacube.api.admin.v1.doc.DatacubeMiniProgramPagesSuccessEnvelopeDoc;
import cn.shopex.ecshopx.datacube.service.DatacubeShopRoutePermissionService;
import cn.shopex.ecshopx.datacube.service.miniprogram.DatacubeMiniProgramPagesService;
import cn.shopex.ecshopx.espier.security.OperatorJwtAuthenticationFilter;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import cn.shopex.ecshopx.common.annotation.Activated;
import cn.shopex.ecshopx.common.annotation.ShopLog;

@AdminAuth
@ShopLog
@Tag(name = "管理端-数据立方小程序", description = "小程序页面及参数信息查询（datacube miniprogram）")
@DingoResponse(resource = DingoResponse.ResourceStyle.DINGO)
@RestController("datacubeAdminV1MiniProgram")
@RequestMapping("/api/v1/datacube/miniprogram")
public class MiniProgramController {

	private final CompanysActivationService companysActivationService;

	private final DatacubeShopRoutePermissionService datacubeShopRoutePermissionService;

	private final DatacubeMiniProgramPagesService datacubeMiniProgramPagesService;

	public MiniProgramController(
			CompanysActivationService companysActivationService,
			DatacubeShopRoutePermissionService datacubeShopRoutePermissionService,
			DatacubeMiniProgramPagesService datacubeMiniProgramPagesService) {
		this.companysActivationService = companysActivationService;
		this.datacubeShopRoutePermissionService = datacubeShopRoutePermissionService;
		this.datacubeMiniProgramPagesService = datacubeMiniProgramPagesService;
	}

	@Operation(
			summary = "获取小程序的页面及参数信息",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）；"
							+ "控制器 JWT 属性非 Map → 真实 401 ApiResult {code:401,msg:未登录}（unauthorized 缺省 false）。"
							+ "company_id 缺失/≤0 → HTTP 200 + data.status_code=403「未激活」；非数值 → 500。"
							+ "公司未激活/禁用 → 403 嵌入；路由权限（miniprogram.pages）失败 → 403 嵌入。"
							+ "**成功为 Dingo 信封仅 data 键（无 code/msg），data 直接为页面行数组**（行恒 3 键 page/label/pathParams，"
							+ "pathParams 元素恒 2 键 param_name/param_label）。"
							+ "wxappid 必填（trim 空白 → 422 添加来源出错: wxappid 不能为空）；"
							+ "按 company_id+authorizer_appid+未删除查 Weapp，不存在 → 422 获取小程序模板出错，请检查后再试。"
							+ "模板 yykmendian → pages/index + pages/course_detail；其余（含 yykweishop）→ pages/index + pages/item/espier-detail。"
							+ "只读，无副作用（ShopLogInterceptor 跳过 GET）。无真实 400 分支（wxappid 为 String）。"
							+ "@Activated(miniprogram.pages) 失败 → HTTP 200 + data.status_code=500 + data.code。",
			operationId = "miniprogram.pages")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：Dingo 信封仅 data 键，data 直接为页面行数组（行恒 3 键，pathParams 元素恒 2 键）。"
								+ "失败也走 HTTP 200：data.status_code=422（添加来源出错: wxappid 不能为空 /"
								+ " 获取小程序模板出错，请检查后再试）/ 403（未激活・公司未激活/禁用・路由无权限）/"
								+ " 500 + code（@Activated 失败，400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													DatacubeMiniProgramPagesSuccessEnvelopeDoc.class,
													DatacubeMiniProgramPagesActivatedFailEnvelopeDoc.class,
													DatacubeCompanyDataForbiddenEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-default",
											summary = "默认模板（data 直接为数组；行 3 键）",
											value =
													"{\"data\":[{\"page\":\"pages/index\",\"label\":\"首页\",\"pathParams\":[]},"
															+ "{\"page\":\"pages/item/espier-detail\",\"label\":\"商品详情页\","
															+ "\"pathParams\":[{\"param_name\":\"id\",\"param_label\":\"商品ID\"}]}]}"),
									@ExampleObject(
											name = "success-yykmendian",
											summary = "yykmendian 模板（课程详情页）",
											value =
													"{\"data\":[{\"page\":\"pages/index\",\"label\":\"首页\",\"pathParams\":[]},"
															+ "{\"page\":\"pages/course_detail\",\"label\":\"课程详情页\","
															+ "\"pathParams\":[{\"param_name\":\"id\",\"param_label\":\"课程ID\"}]}]}"),
									@ExampleObject(
											name = "fail-wxappid",
											summary = "wxappid 缺失/空白（嵌入 422）",
											value = "{\"data\":{\"message\":\"添加来源出错: wxappid 不能为空\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-template",
											summary = "小程序不存在（嵌入 422）",
											value = "{\"data\":{\"message\":\"获取小程序模板出错，请检查后再试\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-forbidden",
											summary = "company_id 缺失/≤0（嵌入 403，HTTP 仍 200）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【miniprogram.pages】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器 Dingo 信封（无 code 键，缺失/非法 Authorization 固定英文句；"
								+ "黑名单/过期/校验失败「登录验证错误」）；控制器 JWT 属性非 Map →"
								+ " ApiResult {code:401,msg:未登录}（unauthorized 缺省 false，原文透出，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysAuthFailDingoEnvelopeDoc.class,
													DatacubeCompanyDataUnauthorizedPlainEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "unauthorized-dingo",
											summary = "缺失/非法 Authorization（过滤器 Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-plain",
											summary = "控制器 JWT 属性非 Map（ApiResult 原文）",
											value = "{\"code\":401,\"msg\":\"未登录\"}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」→ 标准 ApiResult（NON_NULL，data 省略）。"
								+ "注意未激活/路由无权限走 HTTP 200 + data.status_code=403，不在此形态。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；"
								+ "company_id 非数值（NumberFormatException）/DB 异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "miniprogram.pages")
	@GetMapping(value = "/pages", name = "获取小程序的页面及参数信息")
	public ResponseEntity<?> getPages(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(
					description = "小程序 authorizer_appid（**必填**；trim 空白 → 422 添加来源出错: wxappid 不能为空）",
					required = true,
					example = "wx1234567890abcdef",
					schema = @Schema(type = "string"))
			@RequestParam(name = "wxappid", required = false) String wxappid) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		Map<String, Object> user = new LinkedHashMap<>();
		for (Map.Entry<?, ?> e : ud.entrySet()) {
			user.put(String.valueOf(e.getKey()), e.getValue());
		}

		Object companyObj = user.get("company_id");
		if (companyObj == null) {
			throw new ForbiddenException("未激活");
		}
		long companyId = toLong(companyObj);
		if (companyId <= 0) {
			throw new ForbiddenException("未激活");
		}

		companysActivationService.assertShopOperatorCompanyActive(companyId);
		datacubeShopRoutePermissionService.assertMiniprogramPages(user);

		List<Map<String, Object>> pages = datacubeMiniProgramPagesService.getPages(companyId, wxappid);
		return ResponseEntity.ok(Map.of("data", pages));
	}

	private static long toLong(Object o) {
		if (o == null) {
			return 0L;
		}
		if (o instanceof Number n) {
			return n.longValue();
		}
		return Long.parseLong(o.toString());
	}
}
