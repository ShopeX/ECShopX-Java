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

package cn.shopex.ecshopx.wechat.api.admin.v1;

import cn.shopex.ecshopx.common.annotation.Activated;
import cn.shopex.ecshopx.common.annotation.AdminAuth;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.ShopLog;
import cn.shopex.ecshopx.common.auth.OperatorJwtRequestAttributes;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatMenuRemoveBodyDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatMenuRemoveSuccessEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatMenuRemoveBizFailEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatMenuRemoveActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatBodyParseFailEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatAuthFailWrappedEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatMenuAddSuccessEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatMenuAddActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatMenuTreeSuccessEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatMenuTreeActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.wechat.service.WechatMenuService;
import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_422,
		unauthorized = true,
		notFound = false)
@AdminAuth
@ShopLog
@Tag(name = "管理端-微信菜单", description = "微信公众号自定义菜单（wechat menu）")
@RestController("wechatAdminV1Menu")
@RequestMapping("/api/v1/wechat")
public class MenuController {

	private final WechatMenuService wechatMenuService;

	public MenuController(WechatMenuService wechatMenuService) {
		this.wechatMenuService = wechatMenuService;
	}

	@Operation(
			summary = "添加菜单",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性非 Map → **真实 40"
					+ "1 固定文案 code=401001**；appid/company_id 取自 JWT，缺失 → 空串）。**标准 @RequestBody List<Map>（JSON 数"
					+ "组）**；null → 空列表；非法 JSON/非数组 → 真实 400「请求体格式错误」。校验与删除菜单共用（WechatMenuRemoveBodyDoc/SecondDo"
					+ "c 键表）：主菜单 name trim 必填 UTF-8 ≤12 字节；second_menu 键必须存在且为数组；子菜单 name/content 必填；子菜单长度校验实际复"
					+ "查主菜单 name（>24 字节，代码原样）；menu_type 非数字 →「菜单类型参数错误」。appid 空白（校验后）→ 嵌入 400「当前账号未绑定公众号或小程序，请先"
					+ "授权绑定」。副作用：Redis SET menuTree:{sha1(appid+companyId+menu_tree)} + 微信 menu/create 全量重设（映射同"
					+ "删除菜单）。**与删除菜单差异：Redis 写失败/微信 create 失败被忽略仍成功**；成功为标准 ApiResult {code:200,msg:success,dat"
					+ "a}（**data=入参原样回显**）。POST 触发类级 @ShopLog；produces=application/json。@Activated(wechat.add_m"
					+ "enu) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "wechat.add_menu",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "JSON 数组（主菜单对象列表，键表同删除菜单）；null/缺省 → 空列表",
							content =
									@Content(
											mediaType = "application/json",
											array = @io.swagger.v3.oas.annotations.media.ArraySchema(schema = @Schema(implementation = WechatMenuRemoveBodyDoc.class)),
											examples =
													@ExampleObject(
															name = "add-body",
															summary = "单个文本主菜单",
															value =
															"[{\"name\":\"主菜单\",\"menu_type\":1,\"news_type\":\"text\",\"content\":\"回复文本\",\"second_"
															+ "menu\":[]}]"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data=入参原样回显（Redis/微信失败被忽略仍成功）。参数失败：data.st"
						+ "atus_code=422（菜单校验文案）或 400（未绑定）。@Activated 失败：data.status_code=500 + code（400500/400002/"
						+ "42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													WechatMenuAddSuccessEnvelopeDoc.class,
													WechatMenuRemoveBizFailEnvelopeDoc.class,
													WechatMenuAddActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "添加成功（入参回显）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":[{\"name\":\"主菜单\",\"menu_type\":1,\"news_typ"
													+ "e\":\"text\",\"content\":\"回复文本\",\"second_menu\":[]}]}"),
									@ExampleObject(
											name = "fail-name",
											summary = "主菜单名称缺失（嵌入 422）",
											value = "{\"data\":{\"message\":\"主菜单名称必填\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【wechat.add_menu】\",\"status_code\":500,\"code\":400500}"
													+ "}")
								})),
		@ApiResponse(
				responseCode = "400",
				description = "真实 HTTP 400：body 非法 JSON/非数组（HttpMessageNotReadable）→ {code:400,msg:\"请求体格式错误\"}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatBodyParseFailEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "fail-parse",
												value = "{\"code\":400,\"msg\":\"请求体格式错误\"}"))),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 JWT 属性非 Map → unauthorized=true 包装（固定文案 code=401001）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													WechatAuthFailDingoEnvelopeDoc.class,
													WechatAuthFailWrappedEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "unauthorized-dingo",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid"
													+ " authorization header.\",\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败 →"
								+ " 标准 ApiResult {code:403,msg:异常文案}（NON_NULL，data 省略；空文案时「未登录」）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"用户信息错误，checkUserAuth\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；序列化/token 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "wechat.add_menu")
	@PostMapping(value = "/menu", name = "添加菜单", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<List<Map<String, Object>>>> addMenu(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestBody(required = false) List<Map<String, Object>> body) {
		Object attr = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (!(attr instanceof Map)) {
			throw new UnauthorizedException("未登录");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> map = (Map<String, Object>) attr;
		Object appidObj = map.get("authorizer_appid");
		String authorizerAppId = String.valueOf(appidObj == null ? "" : appidObj).trim();
		Object companyIdRaw = map.get("company_id");
		List<Map<String, Object>> validated = wechatMenuService.addMenu(
				authorizerAppId,
				companyIdRaw == null ? "" : String.valueOf(companyIdRaw).trim(),
				body == null ? List.of() : body);
		return ResponseEntity.ok(ApiResult.ok(validated));
	}

	@Operation(
			summary = "删除菜单",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性非 Map → **Unaut"
					+ "horizedException「未登录」→ 真实 401 固定文案 code=401001**；appid/company_id 取自 JWT，缺失 → 空串）。**标准 @"
					+ "RequestBody List<Map>（JSON 数组，非 FlexibleBody）**；null → 空列表；非法 JSON/非数组 → 真实 400「请求体格式错误」"
					+ "。校验（与添加菜单共用）：主菜单 name trim 必填（「主菜单名称必填」）UTF-8 ≤12 字节；second_menu 键必须存在且为数组（「子菜单列表格式错误」）；"
					+ "子菜单 name 必填、content 非空（字符串 trim/Map 非空）；**子菜单长度校验实际复查主菜单 name（>24 字节才触发，代码原样）**；menu_typ"
					+ "e 非数字 →「菜单类型参数错误」。appid 空白（校验后）→ **嵌入 400**「当前账号未绑定公众号或小程序，请先授权绑定」。副作用：Redis SET menuTre"
					+ "e:{sha1(appid+companyId+menu_tree)} 全量树 + 微信 menu/create **全量重设（空数组=删除全部菜单）**；推送映射：menu_"
					+ "type 1 素材（news_type text→click key=text:…/news→click key=news:{media_id}/image→media_id）"
					+ "、2 view、3 miniprogram（appid 回退 app_id）、4 wxsys。成功为标准 ApiResult {code:200,msg:success,dat"
					+ "a:{status}}（**status 三态：true 成功 / false 微信 create 失败 / [] Redis 写失败，均 HTTP 200**）。DELETE"
					+ " 触发类级 @ShopLog；produces=application/json。@Activated(wechat.remove_menu) 失败 → HTTP 200 + "
					+ "data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "wechat.remove_menu",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "JSON 数组（主菜单对象列表）；null/缺省 → 空列表=清空菜单树",
							content =
									@Content(
											mediaType = "application/json",
											array = @io.swagger.v3.oas.annotations.media.ArraySchema(schema = @Schema(implementation = WechatMenuRemoveBodyDoc.class)),
											examples =
													@ExampleObject(
															name = "remove-body",
															summary = "空数组=删除全部菜单",
															value = "[]"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data={status}（三态 true/false/[]）。参数失败：data."
						+ "status_code=422（菜单校验文案）或 400（未绑定）。@Activated 失败：data.status_code=500 + code（400500/40000"
						+ "2/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													WechatMenuRemoveSuccessEnvelopeDoc.class,
													WechatMenuRemoveBizFailEnvelopeDoc.class,
													WechatMenuRemoveActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "删除成功（status=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "success-wx-failed",
											summary = "微信推送失败（status=false，仍 200）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":false}}"),
									@ExampleObject(
											name = "success-redis-failed",
											summary = "Redis 写失败（status=[]，仍 200）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":[]}}"),
									@ExampleObject(
											name = "fail-name",
											summary = "主菜单名称缺失（嵌入 422）",
											value = "{\"data\":{\"message\":\"主菜单名称必填\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【wechat.remove_menu】\",\"status_code\":500,\"code\":4005"
													+ "00}}")
								})),
		@ApiResponse(
				responseCode = "400",
				description = "真实 HTTP 400：body 非法 JSON/非数组（HttpMessageNotReadable）→ {code:400,msg:\"请求体格式错误\"}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatBodyParseFailEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "fail-parse",
												value = "{\"code\":400,\"msg\":\"请求体格式错误\"}"))),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 JWT 属性非 Map → unauthorized=true 包装（固定文案 code=401001）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													WechatAuthFailDingoEnvelopeDoc.class,
													WechatAuthFailWrappedEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "unauthorized-dingo",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid"
													+ " authorization header.\",\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败 →"
								+ " 标准 ApiResult {code:403,msg:异常文案}（NON_NULL，data 省略；空文案时「未登录」）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"用户信息错误，checkUserAuth\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；序列化/token 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "wechat.remove_menu")
	@DeleteMapping(value = "/menu", name = "删除菜单", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> removeMenu(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestBody(required = false) List<Map<String, Object>> body) {
		Object attr = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (!(attr instanceof Map)) {
			throw new UnauthorizedException("未登录");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> map = (Map<String, Object>) attr;
		Object appidObj = map.get("authorizer_appid");
		String authorizerAppId = String.valueOf(appidObj == null ? "" : appidObj).trim();
		Object companyIdRaw = map.get("company_id");
		Map<String, Object> serviceResult = wechatMenuService.removeMenu(
				authorizerAppId,
				companyIdRaw == null ? "" : String.valueOf(companyIdRaw).trim(),
				body == null ? List.of() : body);
		return ResponseEntity.ok(ApiResult.ok(serviceResult));
	}

	@Operation(
			summary = "菜单树",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性非 Map → **真实 40"
					+ "1 固定文案 code=401001**；appid/company_id 取自 JWT，缺失 → 空串参与哈希）。无 query/path/body 入参。只读 Redis "
					+ "menuTree:{sha1(appid+companyId+menu_tree)}：键缺失/空白/非法 JSON/空数组 → data=[]（**无未绑定校验**，与添加/删"
					+ "除不同）。行=存储原样透传 + 归一化：menu_type 归一化 int（null/非法/空串→0，true→1）；second_menu **恒为数组**（缺失/非 Lis"
					+ "t/空 → []，元素透传且 menu_type 同样归一化）；其余键为添加/删除时写入原样（name/content/news_type/url/appid/pagepath"
					+ "/wxsys 等）。成功为标准 ApiResult {code:200,msg:success,data:[...]}。只读，无写副作用。类级 @ShopLog；produce"
					+ "s=application/json。@Activated(wechat.get_menu) 失败 → HTTP 200 + data.status_code=500 + da"
					+ "ta.code（400500/400002/42014）。",
			operationId = "wechat.get_menu")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data=菜单树行数组（menu_type 归一化 int，second_menu "
						+ "恒数组；无树 []）。本端点无业务 422 分支。@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													WechatMenuTreeSuccessEnvelopeDoc.class,
													WechatMenuTreeActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "一主菜单（归一化后）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":[{\"name\":\"主菜单\",\"menu_type\":1,\"news_typ"
													+ "e\":\"text\",\"content\":\"回复文本\",\"second_menu\":[]}]}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无树（data=[]）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【wechat.get_menu】\",\"status_code\":500,\"code\":400500}"
													+ "}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 JWT 属性非 Map → unauthorized=true 包装（固定文案 code=401001）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													WechatAuthFailDingoEnvelopeDoc.class,
													WechatAuthFailWrappedEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "unauthorized-dingo",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid"
													+ " authorization header.\",\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败 →"
								+ " 标准 ApiResult {code:403,msg:异常文案}（NON_NULL，data 省略；空文案时「未登录」）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"用户信息错误，checkUserAuth\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；Redis 连接异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "wechat.get_menu")
	@GetMapping(value = "/menutree", name = "菜单树")
	public ResponseEntity<ApiResult<List<Map<String, Object>>>> getMenuTree(@Parameter(hidden = true) HttpServletRequest request) {
		Object attr = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (!(attr instanceof Map)) {
			throw new UnauthorizedException("未登录");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> map = (Map<String, Object>) attr;
		Object appidObj = map.get("authorizer_appid");
		String authorizerAppId = String.valueOf(appidObj == null ? "" : appidObj).trim();
		Object companyIdRaw = map.get("company_id");
		List<Map<String, Object>> data = wechatMenuService.getMenuTree(
				authorizerAppId, companyIdRaw == null ? "" : String.valueOf(companyIdRaw).trim());
		return ResponseEntity.ok(ApiResult.ok(data));
	}
}
