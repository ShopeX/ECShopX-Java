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
import cn.shopex.ecshopx.common.auth.OperatorJwtRequestAttributes;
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
import cn.shopex.ecshopx.members.api.admin.v1.doc.WechatFansInfoActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.members.api.admin.v1.doc.WechatFansInfoEmptyEnvelopeDoc;
import cn.shopex.ecshopx.members.api.admin.v1.doc.WechatFansInfoSuccessEnvelopeDoc;
import cn.shopex.ecshopx.members.api.admin.v1.doc.WechatFansListActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.members.api.admin.v1.doc.WechatFansListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.members.api.admin.v1.doc.WechatFansOfTagActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.members.api.admin.v1.doc.WechatFansOfTagSuccessEnvelopeDoc;
import cn.shopex.ecshopx.members.api.admin.v1.doc.WechatFansRemarkActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.members.api.admin.v1.doc.WechatFansRemarkBodyDoc;
import cn.shopex.ecshopx.members.api.admin.v1.doc.WechatFansRemarkSuccessEnvelopeDoc;
import cn.shopex.ecshopx.members.api.admin.v1.doc.WechatFansSyncActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.members.api.admin.v1.doc.WechatFansSyncSuccessEnvelopeDoc;
import cn.shopex.ecshopx.members.api.admin.v1.doc.WechatFansTagsActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.members.service.WechatFansInfoService;
import cn.shopex.ecshopx.members.service.WechatFansListService;
import cn.shopex.ecshopx.members.service.WechatFansRemarkService;
import cn.shopex.ecshopx.members.service.WechatFansSyncService;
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
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_400,
		unauthorized = true,
		notFound = true)
@AdminAuth
@ShopLog
@Tag(name = "管理端-微信粉丝", description = "微信粉丝信息/列表/备注/同步（members wechat fans）")
@RestController("membersAdminV1WechatFans")
@RequestMapping("/api/v1/wechat")
public class WechatFansController {

	private final WechatFansRemarkService wechatFansRemarkService;
	private final WechatFansInfoService wechatFansInfoService;
	private final WechatFansListService wechatFansListService;
	private final WechatFansSyncService wechatFansSyncService;

	public WechatFansController(
			WechatFansRemarkService wechatFansRemarkService,
			WechatFansInfoService wechatFansInfoService,
			WechatFansListService wechatFansListService,
			WechatFansSyncService wechatFansSyncService) {
		this.wechatFansRemarkService = wechatFansRemarkService;
		this.wechatFansInfoService = wechatFansInfoService;
		this.wechatFansListService = wechatFansListService;
		this.wechatFansSyncService = wechatFansSyncService;
	}

	@Operation(
			summary = "微信用户列表",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT（OPERATOR_JWT_USER_DATA 属性缺失/非 Map → UnauthorizedException「未登录」，"
							+ "类级 unauthorized=true → 真实 401 包装信封 {data:{message,code:401001,status_code:401}}；过滤器缺失/非法 → 真实 401 Dingo 信封）；"
							+ "authorizer_appid/company_id 取 JWT（可 null 透传）。"
							+ "query 6 键（均可选）：page（缺省 1，非数字回落）、pageSize（缺省 100，非数字回落）、"
							+ "nickname/remark（模糊，转义）、tag_id（**非 0 数字 → 标签分支：绑定 open_id 集合 + 强制 subscribed=true**；非数字 → 空结果）、"
							+ "subscribed（0/false → 未订阅，其余含缺省 → 已订阅）。排序 created DESC。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 2 键 total_count（int）/list（行恒 19 键："
							+ "17 基础 + tags〔{tag_id,tag_name,total}〕+ tagids〔匹配 ID 串〕）。"
							+ "本方法无 BadRequest/Resource 路径（无 422 形态）；count 超 int → 真实 500。副作用：无（只读）。"
							+ "@Activated(wxFans.list) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "wxFans.list")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 2 键 total_count/list（行 19 键）。"
								+ "@Activated 失败也走 HTTP 200：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													WechatFansListSuccessEnvelopeDoc.class,
													WechatFansListActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "列表成功（行 19 键节选）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,\"list\":[{\"company_id\":1,"
															+ "\"authorizer_appid\":\"wx123\",\"subscribed\":true,\"open_id\":\"oABC\",\"nickname\":\"微信用户\","
															+ "\"sex\":1,\"city\":\"\",\"country\":\"\",\"province\":\"\",\"language\":\"zh_CN\",\"headimgurl\":\"\","
															+ "\"subscribe_time\":1700000000,\"unionid\":\"\",\"remark\":\"\",\"groupid\":0,\"tagpop\":false,"
															+ "\"remarkpop\":false,\"tags\":[{\"tag_id\":1,\"tag_name\":\"高价值\",\"total\":10}],\"tagids\":[\"1\"]}]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "tag_id 非数字/无数据（list 恒 []）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":0,\"list\":[]}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【wxFans.list】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器缺失/非法 Authorization → Dingo 信封 {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 Operator JWT 属性缺失抛 UnauthorizedException，unauthorized=true → 包装信封 "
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；count 超 int（ArithmeticException）/DB 异常也走此形态。",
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
			description = "页码（缺省 1；非数字回落 1）",
			schema = @Schema(type = "integer", defaultValue = "1"), example = "1")
	@Parameter(in = ParameterIn.QUERY, name = "pageSize", required = false,
			description = "每页条数（缺省 100；非数字回落 100）",
			schema = @Schema(type = "integer", defaultValue = "100"), example = "100")
	@Parameter(in = ParameterIn.QUERY, name = "nickname", required = false,
			description = "昵称关键词（模糊，转义）",
			schema = @Schema(type = "string"), example = "微信用户")
	@Parameter(in = ParameterIn.QUERY, name = "remark", required = false,
			description = "备注关键词（模糊，转义）",
			schema = @Schema(type = "string"), example = "")
	@Parameter(in = ParameterIn.QUERY, name = "tag_id", required = false,
			description = "微信标签 ID（非 0 数字 → 标签分支强制 subscribed=true；非数字 → 空结果；0/空白 → 普通过滤）",
			schema = @Schema(type = "string"), example = "1")
	@Parameter(in = ParameterIn.QUERY, name = "subscribed", required = false,
			description = "订阅过滤（0/false → 未订阅；1/true/其它/缺省 → 已订阅；标签分支忽略本参数）",
			schema = @Schema(type = "string"), example = "1")
	@Activated(routeAlias = "wxFans.list")
	@GetMapping(value = "/fans/list", name = "微信用户列表")
	public ResponseEntity<ApiResult<Map<String, Object>>> getWxFansList(
			@Parameter(hidden = true) HttpServletRequest request,
			@RequestParam(value = "page", defaultValue = "1") String pageStr,
			@RequestParam(value = "pageSize", defaultValue = "100") String pageSizeStr,
			@RequestParam(value = "nickname", required = false) String nickname,
			@RequestParam(value = "remark", required = false) String remark,
			@RequestParam(value = "tag_id", required = false) String tagId,
			@RequestParam(value = "subscribed", required = false) String subscribed) {
		int page = parseIntQueryOrDefault(pageStr, 1);
		int pageSize = parseIntQueryOrDefault(pageSizeStr, 100);
		String authorizerAppid = readAuthorizerAppidFromJwt(request);
		Long companyId = readNullableCompanyIdFromJwt(request);
		Map<String, Object> data =
				wechatFansListService.getWxFansList(
						authorizerAppid,
						companyId,
						page,
						pageSize,
						nickname,
						remark,
						tagId,
						subscribed);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	private static int parseIntQueryOrDefault(String raw, int defaultValue) {
		if (raw == null || raw.isBlank()) {
			return defaultValue;
		}
		try {
			return Integer.parseInt(raw.trim());
		} catch (NumberFormatException e) {
			return defaultValue;
		}
	}

	@Operation(
			summary = "微信用户基本信息",
			description =
					"鉴权面 admin：AdminAuth 拦截器（**方法内无 JWT 校验**；过滤器缺失/非法 Authorization → 真实 401 Dingo 信封 "
							+ "{data:{message,status_code:401}}；checkUserAuth 失败 → 真实 403 plain）。"
							+ "query 参数 open_id（可选；**缺省 → open_id IS NULL 查询**；非 null → 精确匹配，**无 company 过滤**，LIMIT 1）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**：命中 → data 为粉丝行（恒 18 键，tagpop/remarkpop null→false）；"
							+ "查无 → data 恒 []（空数组，不报错）。"
							+ "本方法无 BadRequest/Resource 路径（无 422/400 形态）；DB 异常未捕获 → 真实 500。副作用：无（只读）。"
							+ "@Activated(wxFans.info) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "wxFans.info")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 为粉丝行（恒 18 键）或空数组 []（查无）。"
								+ "@Activated 失败也走 HTTP 200：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													WechatFansInfoSuccessEnvelopeDoc.class,
													WechatFansInfoEmptyEnvelopeDoc.class,
													WechatFansInfoActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "详情成功（data 粉丝行 18 键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"company_id\":1,\"authorizer_appid\":\"wx123\","
															+ "\"subscribed\":true,\"open_id\":\"oABC\",\"nickname\":\"微信用户\",\"sex\":1,\"city\":\"\","
															+ "\"country\":\"\",\"province\":\"\",\"language\":\"zh_CN\",\"headimgurl\":\"\","
															+ "\"subscribe_time\":1700000000,\"unionid\":\"\",\"remark\":\"\",\"groupid\":0,\"tagids\":\"\","
															+ "\"tagpop\":false,\"remarkpop\":false}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "查无（data 恒 []）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【wxFans.info】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401（过滤器/拦截器缺失/非法 Authorization）→ Dingo 信封 {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内无 UnauthorizedException 路径（无 401001 包装形态）。",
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
	@Parameter(in = ParameterIn.QUERY, name = "open_id", required = false,
			description = "微信 open_id（可选；缺省 → open_id IS NULL 查询；非 null → 精确匹配，无 company 过滤）",
			schema = @Schema(type = "string"), example = "oABC")
	@Activated(routeAlias = "wxFans.info")
	@GetMapping(value = "/fans", name = "微信用户基本信息")
	public ResponseEntity<ApiResult<Object>> getWxFansInfo(
			@RequestParam(value = "open_id", required = false) String openId) {
		Object body = wechatFansInfoService.getWxFansInfo(openId);
		return ResponseEntity.ok(ApiResult.ok(body));
	}

	@Operation(
			summary = "修改备注",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT（OPERATOR_JWT_USER_DATA 属性缺失/非 Map → UnauthorizedException「未登录」，"
							+ "类级 unauthorized=true → 真实 401 包装信封 {data:{message,code:401001,status_code:401}}；过滤器缺失/非法 → 真实 401 Dingo 信封）；"
							+ "authorizer_appid/company_id 取 JWT（可 null）。"
							+ "body 为 @FlexibleBody Map，merged=query+body（body 覆盖），双通道同名 query 与 body 等价。"
							+ "请求体 2 键：open_id（**必填**；null/false/0/空串/\"0\" → 嵌入 411「用户标识必填」）、"
							+ "remark（可选，null→\"\"；**UTF-8 字节 >30 → 嵌入 411「备注长度必须小于30个字符!」**）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 为更新后粉丝行（恒 18 键，同微信用户基本信息行）。"
							+ "appid 空/微信 WxErrorException → 嵌入 400「当前账号未绑定公众号或小程序，请先授权绑定」；"
							+ "本地行查无/update 0 行 → 422「满足条件的用户不存在」；微信 errcode≠0/返回解析失败 → 真实 500。"
							+ "副作用：**微信公众号 API 设置备注（第三方写）** + UPDATE wechat_fans（remark+updated）；无 @Transactional。"
							+ "@Activated(wxFans.remark) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "wxFans.remark",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "修改备注请求体（open_id 必填；remark 可选 ≤30 UTF-8 字节）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = WechatFansRemarkBodyDoc.class),
											examples =
													@ExampleObject(
															name = "body",
															value = "{\"open_id\":\"oABC\",\"remark\":\"重点客户\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 为更新后粉丝行（恒 18 键）。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：411（用户标识必填 / 备注长度必须小于30个字符!）、"
								+ "400（当前账号未绑定公众号或小程序，请先授权绑定）、422（满足条件的用户不存在）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													WechatFansRemarkSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													WechatFansRemarkActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "修改成功（data 粉丝行 18 键节选）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"company_id\":1,\"authorizer_appid\":\"wx123\","
															+ "\"subscribed\":true,\"open_id\":\"oABC\",\"nickname\":\"微信用户\",\"sex\":1,\"remark\":\"重点客户\","
															+ "\"tagpop\":false,\"remarkpop\":false}}"),
									@ExampleObject(
											name = "fail-openid",
											summary = "open_id 无效（嵌入 411）",
											value = "{\"data\":{\"message\":\"用户标识必填\",\"status_code\":411}}"),
									@ExampleObject(
											name = "fail-bind",
											summary = "未绑定公众号（嵌入 400）",
											value = "{\"data\":{\"message\":\"当前账号未绑定公众号或小程序，请先授权绑定\",\"status_code\":400}}"),
									@ExampleObject(
											name = "fail-notfound",
											summary = "本地粉丝行查无（嵌入 422）",
											value = "{\"data\":{\"message\":\"满足条件的用户不存在\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【wxFans.remark】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器缺失/非法 Authorization → Dingo 信封 {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 Operator JWT 属性缺失抛 UnauthorizedException，unauthorized=true → 包装信封 "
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；微信 errcode≠0（errmsg）/返回解析失败/DB 异常也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "wxFans.remark")
	@PutMapping(value = "/fans/remark", name = "修改备注", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> wxremark(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Map<String, Object> merged = new LinkedHashMap<>();
		merged.putAll(FlexibleHttpServletParameterMap.toObjectMap(request));
		if (body != null) {
			merged.putAll(body);
		}

		Object rawOpenId = merged.get("open_id");
		boolean invalid =
				(rawOpenId == null)
						|| (rawOpenId instanceof Boolean b && !b)
						|| (rawOpenId instanceof Number n && n.doubleValue() == 0.0);
		if (!invalid) {
			String s = String.valueOf(rawOpenId);
			if (s.isEmpty() || "0".equals(s)) {
				invalid = true;
			}
		}
		if (invalid) {
			throw new BadRequestException("用户标识必填", 411);
		}
		String openId = String.valueOf(rawOpenId);

		Object rawRemark = merged.get("remark");
		String remarkForCheck = (rawRemark == null) ? "" : String.valueOf(rawRemark);
		if (remarkForCheck.getBytes(StandardCharsets.UTF_8).length > 30) {
			throw new BadRequestException("备注长度必须小于30个字符!", 411);
		}

		String authorizerAppid = readAuthorizerAppidFromJwt(request);
		Long companyId = readNullableCompanyIdFromJwt(request);

		Map<String, Object> data =
				wechatFansRemarkService.wxremark(authorizerAppid, companyId, openId, remarkForCheck);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	private static String readAuthorizerAppidFromJwt(HttpServletRequest request) {
		Object attr = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (!(attr instanceof Map<?, ?>)) {
			throw new UnauthorizedException("未登录");
		}
		Map<?, ?> jwt = (Map<?, ?>) attr;
		Object appidObj = jwt.get("authorizer_appid");
		if (appidObj == null) {
			return null;
		}
		return String.valueOf(appidObj);
	}

	private static Long readNullableCompanyIdFromJwt(HttpServletRequest request) {
		Object attr = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (!(attr instanceof Map<?, ?>)) {
			throw new UnauthorizedException("未登录");
		}
		Map<?, ?> jwt = (Map<?, ?>) attr;
		Object companyIdObj = jwt.get("company_id");
		if (companyIdObj == null) {
			return null;
		}
		try {
			return Long.parseLong(String.valueOf(companyIdObj).trim());
		} catch (NumberFormatException e) {
			return null;
		}
	}

	@Operation(
			summary = "同步粉丝",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT（OPERATOR_JWT_USER_DATA 属性缺失/非 Map → UnauthorizedException「未登录」，"
							+ "类级 unauthorized=true → 真实 401 包装信封 {data:{message,code:401001,status_code:401}}；过滤器缺失/非法 → 真实 401 Dingo 信封）；"
							+ "JWT company_id null/非数字 → 嵌入 400「登录上下文无效」；authorizer_appid 空 → 嵌入 400「当前账号未绑定公众号或小程序，请先授权绑定」。"
							+ "无显式 query/body 参数。"
							+ "Redis 日限频：当日 ≥3 次 → 422「一天只能同步三次粉丝」；10 分钟内重复 → 422「十分钟内只能同步一次」。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 1 键 status（布尔，固定 true；粉丝持久化异步进行）。"
							+ "副作用：Redis 限频列表写（rightPush + 当日过期）+ 微信 API 分页拉取 open_id（每页 10000）+ 每页异步 dispatch 粉丝持久化。"
							+ "@Activated(wxFans.sync) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "wxFans.sync")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 status=true。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：400（登录上下文无效 / 当前账号未绑定公众号或小程序，请先授权绑定）、"
								+ "422（一天只能同步三次粉丝 / 十分钟内只能同步一次）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													WechatFansSyncSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													WechatFansSyncActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "同步触发成功",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-daily-limit",
											summary = "当日次数超限（嵌入 422）",
											value = "{\"data\":{\"message\":\"一天只能同步三次粉丝\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-interval",
											summary = "10 分钟内重复（嵌入 422）",
											value = "{\"data\":{\"message\":\"十分钟内只能同步一次\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【wxFans.sync】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器缺失/非法 Authorization → Dingo 信封 {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 Operator JWT 属性缺失抛 UnauthorizedException，unauthorized=true → 包装信封 "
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；微信 API/Redis 异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "wxFans.sync")
	@GetMapping(value = "/fans/sync", name = "同步粉丝")
	public ResponseEntity<ApiResult<Map<String, Object>>> syncWechatFans(
			@Parameter(hidden = true) HttpServletRequest request) {
		Long companyId = readNullableCompanyIdFromJwt(request);
		if (companyId == null) {
			throw new BadRequestException("登录上下文无效");
		}
		String authorizerAppidOrNull = readAuthorizerAppidFromJwt(request);
		Object attr = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (!(attr instanceof Map<?, ?> jwt)) {
			throw new UnauthorizedException("未登录");
		}
		Object rawCompany = jwt.get("company_id");
		String companyIdRawForSha1 = rawCompany == null ? "" : String.valueOf(rawCompany).trim();

		wechatFansSyncService.syncWechatFans(authorizerAppidOrNull, companyId.longValue(), companyIdRawForSha1);

		Map<String, Object> data = new LinkedHashMap<>();
		data.put("status", Boolean.TRUE);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "用户标签列表",
			description =
					"鉴权面 admin：AdminAuth 拦截器（**方法内无 JWT 校验**；过滤器缺失/非法 Authorization → 真实 401 Dingo 信封；"
							+ "checkUserAuth 失败 → 真实 403 plain）。"
							+ "**空实现端点**：无参数、无服务调用，成功直接返回 **HTTP 200 空 body**（ResponseEntity<Void>，**无 ApiResult 信封**）。"
							+ "唯一 JSON 响应形态为 @Activated(wxFans.tags) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。"
							+ "副作用：无。",
			operationId = "wxFans.tags")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。**成功为空 body**（无 ApiResult 信封）；@Activated 失败时 body 为 Dingo 信封 "
								+ "{data:{message,status_code:500,code}}（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatFansTagsActivatedFailEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "fail-activated",
												summary = "@Activated 菜单权限失败（status_code=500 + code）",
												value =
														"{\"data\":{\"message\":\"您没有操作权限【wxFans.tags】\","
																+ "\"status_code\":500,\"code\":400500}}"))),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401（过滤器/拦截器缺失/非法 Authorization）→ Dingo 信封 {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内无 UnauthorizedException 路径（无 401001 包装形态）。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "wxFans.tags")
	@GetMapping(value = "/fans/tags", name = "用户标签列表")
	public ResponseEntity<Void> getWxTagsOfUser() {
		return ResponseEntity.ok().build();
	}

	@Operation(
			summary = "标签下用户列表",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT（OPERATOR_JWT_USER_DATA 属性缺失/非 Map → UnauthorizedException「未登录」，"
							+ "类级 unauthorized=true → 真实 401 包装信封 {data:{message,code:401001,status_code:401}}；过滤器缺失/非法 → 真实 401 Dingo 信封）；"
							+ "authorizer_appid/company_id 取 JWT（可 null 透传）。"
							+ "query 3 键：page（缺省 1，非数字回落）、pageSize（缺省 100，非数字回落）、"
							+ "tag_id（**必填**；null/blank/\"0\" → 嵌入 411「tag_id必填！」；非数字 → 空结果 total_count=0/list=[]）。"
							+ "查询：标签绑定 open_id 集合 + **强制 subscribed=true** + company/appid 过滤；created DESC。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 2 键 total_count（int）/list（行恒 18 键；"
							+ "tagids 原始 CSV、tagpop/remarkpop 库内原值，无 tags 富化）。"
							+ "本方法无其它 BadRequest/Resource 路径（无 422 形态）；DB 异常未捕获 → 真实 500。副作用：无（只读）。"
							+ "@Activated(wxTags.fans) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "wxTags.fans")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 2 键 total_count/list（行 18 键）。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：411（tag_id必填！）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													WechatFansOfTagSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													WechatFansOfTagActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "列表成功（行 18 键节选）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,\"list\":[{\"company_id\":1,"
															+ "\"authorizer_appid\":\"wx123\",\"subscribed\":true,\"open_id\":\"oABC\",\"nickname\":\"微信用户\","
															+ "\"sex\":1,\"subscribe_time\":1700000000,\"tagids\":\"100\",\"tagpop\":false,\"remarkpop\":false}]}}"),
									@ExampleObject(
											name = "fail-tagid",
											summary = "tag_id 缺失/0（嵌入 411）",
											value = "{\"data\":{\"message\":\"tag_id必填！\",\"status_code\":411}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【wxTags.fans】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器缺失/非法 Authorization → Dingo 信封 {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 Operator JWT 属性缺失抛 UnauthorizedException，unauthorized=true → 包装信封 "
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
			description = "页码（缺省 1；非数字回落 1）",
			schema = @Schema(type = "integer", defaultValue = "1"), example = "1")
	@Parameter(in = ParameterIn.QUERY, name = "pageSize", required = false,
			description = "每页条数（缺省 100；非数字回落 100）",
			schema = @Schema(type = "integer", defaultValue = "100"), example = "100")
	@Parameter(in = ParameterIn.QUERY, name = "tag_id", required = true,
			description = "微信标签 ID（必填；null/blank/\"0\" → 嵌入 411「tag_id必填！」；非数字 → 空结果）",
			schema = @Schema(type = "string"), example = "100")
	@Activated(routeAlias = "wxTags.fans")
	@GetMapping(value = "/tag/fans", name = "标签下用户列表")
	public ResponseEntity<ApiResult<Map<String, Object>>> getWxFansOfTag(
			@Parameter(hidden = true) HttpServletRequest request,
			@RequestParam(value = "page", defaultValue = "1") String pageStr,
			@RequestParam(value = "pageSize", defaultValue = "100") String pageSizeStr,
			@RequestParam(value = "tag_id", required = false) String tagId) {
		int page = parseIntQueryOrDefault(pageStr, 1);
		int pageSize = parseIntQueryOrDefault(pageSizeStr, 100);
		String authorizerAppid = readAuthorizerAppidFromJwt(request);
		Long companyId = readNullableCompanyIdFromJwt(request);
		if (tagId == null || tagId.isBlank() || "0".equals(tagId.trim())) {
			throw new BadRequestException("tag_id必填！", 411);
		}
		Map<String, Object> data =
				wechatFansListService.getWxFansOfTag(authorizerAppid, companyId, page, pageSize, tagId.trim());
		return ResponseEntity.ok(ApiResult.ok(data));
	}
}
