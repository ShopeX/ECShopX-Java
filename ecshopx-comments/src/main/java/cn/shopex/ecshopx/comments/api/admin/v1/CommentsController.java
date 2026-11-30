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

package cn.shopex.ecshopx.comments.api.admin.v1;

import cn.shopex.ecshopx.comments.api.admin.v1.doc.CommentsAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.comments.api.admin.v1.doc.CommentsAuthFailPlainEnvelopeDoc;
import cn.shopex.ecshopx.comments.api.admin.v1.doc.CommentsBizFailEnvelopeDoc;
import cn.shopex.ecshopx.comments.api.admin.v1.doc.CommentsCreateBodyDoc;
import cn.shopex.ecshopx.comments.api.admin.v1.doc.CommentsForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.comments.api.admin.v1.doc.CommentsListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.comments.api.admin.v1.doc.CommentsServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.comments.api.admin.v1.doc.CommentsUpdateBodyDoc;
import cn.shopex.ecshopx.comments.api.admin.v1.doc.CommentsWriteSuccessEnvelopeDoc;
import cn.shopex.ecshopx.comments.service.CommentsCreateRequestGate;
import cn.shopex.ecshopx.common.annotation.Activated;
import cn.shopex.ecshopx.common.annotation.AdminAuth;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.ShopLog;
import cn.shopex.ecshopx.comments.service.CommentsMenuPermissionService;
import cn.shopex.ecshopx.comments.service.ShopCommentCreateService;
import cn.shopex.ecshopx.comments.service.ShopCommentListService;
import cn.shopex.ecshopx.comments.service.ShopCommentUpdateService;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.companys.service.OperatorLogsWriteService;
import cn.shopex.ecshopx.espier.security.OperatorJwtAuthenticationFilter;
import com.fasterxml.jackson.databind.ObjectMapper;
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
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Comments 店铺评论（管理端）", description = "店铺评论的创建、更新与列表")
@AdminAuth
@ShopLog
@DingoResponse(
    resource = DingoResponse.ResourceStyle.DINGO,
    badRequest = DingoResponse.BadRequestStyle.DINGO_400
)
@RestController("commentsAdminV1")
@RequestMapping("/api/v1")
public class CommentsController {

	private final CommentsCreateRequestGate commentsCreateRequestGate;
	private final ShopCommentCreateService shopCommentCreateService;
	private final ShopCommentUpdateService shopCommentUpdateService;
	private final ShopCommentListService shopCommentListService;
	private final OperatorLogsWriteService operatorLogsWriteService;
	private final ObjectMapper objectMapper;

	public CommentsController(
			CommentsCreateRequestGate commentsCreateRequestGate,
			ShopCommentCreateService shopCommentCreateService,
			ShopCommentUpdateService shopCommentUpdateService,
			ShopCommentListService shopCommentListService,
			OperatorLogsWriteService operatorLogsWriteService,
			ObjectMapper objectMapper) {
		this.commentsCreateRequestGate = commentsCreateRequestGate;
		this.shopCommentCreateService = shopCommentCreateService;
		this.shopCommentUpdateService = shopCommentUpdateService;
		this.shopCommentListService = shopCommentListService;
		this.operatorLogsWriteService = operatorLogsWriteService;
		this.objectMapper = objectMapper;
	}

	@Operation(
			summary = "创建评论",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 控制器 Operator JWT（缺失按「未登录」**HTTP 401 plain**——"
							+ "类注解未开 unauthorized，原文案透出）。双通道：@FlexibleBody(required=false)，"
							+ "Content-Type 含 application/json 时 query 参数与 body 合并（**body 同名键优先**），"
							+ "否则仅取参数 Map；body 可缺省（字段从 query 取）。"
							+ " 门禁（CommentsCreateRequestGate）：JWT operator_type 空报「operator_type 不能为空」"
							+ "（HTTP 200+400）；source≠salesperson_workwechat 时校验菜单权限 comment.create"
							+ "（staff 无角色报「帐号没有绑定角色，请联系管理员添加」、无权限报「您没有此操作的权限」，"
							+ "均 200+403）；company_id 缺失/≤0 报「未激活」、公司查无/禁用报「未激活或者被禁止登入」"
							+ "（source=salesperson 跳过激活校验）；distributor JWT 须有 distributor_ids（否则「权限信息有误」），"
							+ "入参 distributor_id 须在授权集合内（否则「您没有权限管理此店铺」）。"
							+ " JWT company_id 无效另报「无相关企业信息！」（**HTTP 200 + data.status_code=411**，"
							+ "DINGO_400 嵌入码）；operator_id 缺失/非数字报「operator_id 缺失或无效」（200+400）。"
							+ " 字段校验：user_id 必填；content UTF-8 字节 15–15000（422）；pics 键必须出现（400），"
							+ "数组/JSON 字符串解析，≤3 元素（422）；shop_id 缺省 \"0\"；source 可选落库；"
							+ "distributor_id 仅权限校验不落库。"
							+ " 副作用：插入 shop_comments（stuck/hid/is_reply=false）+ 写 operator_logs"
							+ "（operator_name=创建评论，含 X-Forwarded-For 首段 IP；日志写失败 → HTTP 500）。"
							+ "成功 data=评论对象 11 键。",
			operationId = "comment.create",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							description =
									"评论字段（6 个被读取键；user_id/content/pics 必填；JSON 时同名 query 与 body 等价、"
											+ "body 优先；company_id/operator_type 入参被 JWT 覆盖）",
							required = false,
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = CommentsCreateBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "create-with-pic",
														summary = "带 1 张图片与来源",
														value =
																"{\"user_id\":\"5\",\"content\":\"这条评论用于演示创建接口的最小长度要求。\",\"pics\":[\"https://cdn.example.com/comment/1.jpg\"],\"shop_id\":\"0\",\"source\":\"wechat\"}"),
												@ExampleObject(
														name = "create-empty-pics",
														summary = "pics 键出现但为空数组（合法；shop_id/source 缺省）",
														value =
																"{\"user_id\":\"5\",\"content\":\"这条评论用于演示创建接口的最小长度要求。\",\"pics\":[]}")
											})))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success、data=评论对象 11 键；"
								+ "业务失败也走 HTTP 200：data.status_code=400（缺少必填字段: user_id / pics、"
								+ "operator_type 不能为空、operator_id 缺失或无效、pics 参数无效）、"
								+ "411（无相关企业信息！）、422（评论内容必须大于5个汉字或15个字母！/ 评论内容不超过500个汉字！/"
								+ " 最多添加三张评论图片！）、403（未激活 / 未激活或者被禁止登入 / 权限信息有误 /"
								+ " 您没有权限管理此店铺 / 您没有此操作的权限 / 帐号没有绑定角色，请联系管理员添加）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CommentsWriteSuccessEnvelopeDoc.class,
													CommentsBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "创建成功（data 11 键全量）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"comment_id\":1,"
															+ "\"company_id\":\"1\",\"user_id\":\"5\",\"shop_id\":\"0\","
															+ "\"content\":\"这条评论用于演示创建接口的最小长度要求。\","
															+ "\"pics\":[\"https://cdn.example.com/comment/1.jpg\"],"
															+ "\"stuck\":false,\"hid\":false,\"source\":\"wechat\","
															+ "\"created\":1700000000,\"updated\":1700000000}}"),
									@ExampleObject(
											name = "fail-content",
											summary = "内容过短（HTTP 仍 200，data.status_code=422）",
											value =
													"{\"data\":{\"message\":\"评论内容必须大于5个汉字或15个字母！\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-company",
											summary = "JWT company_id 无效（嵌入码 411）",
											value = "{\"data\":{\"message\":\"无相关企业信息！\",\"status_code\":411}}"),
									@ExampleObject(
											name = "fail-shop-scope",
											summary = "distributor_id 越权（HTTP 仍 200，data.status_code=403）",
											value = "{\"data\":{\"message\":\"您没有权限管理此店铺\",\"status_code\":403}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败双形态：拦截器 401 Dingo 信封；控制器 JWT 缺失（unauthorized 默认 false）"
								+ " → HTTP 401 plain ApiResult.fail(401, \"未登录\")（原文案透出）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CommentsAuthFailDingoEnvelopeDoc.class,
													CommentsAuthFailPlainEnvelopeDoc.class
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
											summary = "控制器未登录（plain，原文案）",
											value = "{\"code\":401,\"msg\":\"未登录\"}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"激活/权限校验失败（拦截器阶段）：AdminAuthInterceptor.writeForbidden 写出 ApiResult.fail(403, msg)"
								+ "（NON_NULL，data 省略）。业务越权不走本形态（HTTP 200 + 403，见 200）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CommentsForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden-route",
												summary = "路由权限不足（拦截器）",
												value = "{\"code\":403,\"msg\":\"您没有操作权限【comment.create】\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常：GlobalExceptionHandler.handleException → ApiResult.fail(500, \"服务器内部错误\")；"
								+ "含 JSON body 解析失败、operator_logs 写入失败、JWT merchant_id 非数字。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CommentsServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "comment.create")
	@PostMapping(value = "/comment", name = "创建评论")
	public ResponseEntity<ApiResult<Map<String, Object>>> createComment(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true)
					@FlexibleBody(required = false) Map<String, Object> body) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		Map<String, Object> merged = mergeInputLikeFlexibleResolver(request, body);
		long companyIdLong = readCompanyIdForComment(ud);
		Object opTypeJwt = ud.get("operator_type");
		if (opTypeJwt != null) {
			merged.put("operator_type", opTypeJwt.toString());
		}
		commentsCreateRequestGate.validateBeforeCreate(request, merged);
		String companyIdStr = String.valueOf(companyIdLong);
		merged.put("company_id", companyIdStr);
		long operatorId = readRequiredLong(ud, "operator_id");
		Map<String, Object> data = shopCommentCreateService.create(companyIdLong, merged);

		Map<String, Object> logCtx = new LinkedHashMap<>();
		logCtx.put("company_id", companyIdLong);
		logCtx.put("operator_id", (int) operatorId);
		logCtx.put("request_uri", "/api/v1/comment");
		logCtx.put("ip", clientIp(request));
		try {
			logCtx.put("params", objectMapper.writeValueAsString(merged));
		} catch (Exception e) {
			logCtx.put("params", merged.toString());
		}
		logCtx.put("operator_name", "创建评论");
		logCtx.put("log_type", "operator");
		Object merchantId = ud.get("merchant_id");
		if (merchantId != null) {
			logCtx.put("merchant_id", merchantId instanceof Number n ? n.longValue() : Long.parseLong(merchantId.toString()));
		}
		operatorLogsWriteService.addLogs(logCtx);

		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "更新评论",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 控制器 Operator JWT（缺失按「未登录」**HTTP 401 plain**）。"
							+ "双通道：@FlexibleBody(required=false)，JSON 时 query 参数与 body 合并（body 同名键优先）。"
							+ " 门禁与创建一致（路由别名 comment.update）：operator_type 空 400；菜单权限/激活/distributor"
							+ " 授权校验（403）；company_id 无效「无相关企业信息！」（**200+411**）；"
							+ "operator_id 缺失/非数字 400。"
							+ " 路径 comment_id：trim 解析 Long >0，空/非数字/≤0/查无/跨公司均报"
							+ "「comment_id={原值}的评论不存在」（HTTP 200+422）。"
							+ " 仅读取 is_stick/is_hide（键出现且非 null 才生效；宽松布尔：仅 true/\"true\" 为 true，"
							+ "其余 false）→ 更新 stuck/hid + updated 并重载返回；两键均缺省 **no-op** 原样返回当前评论。"
							+ " distributor_id 仅权限校验不落库；其余键忽略。"
							+ " 副作用：更新 shop_comments（仅 touch 时）+ 写 operator_logs（operator_name=更新评论；"
							+ "日志写失败 → HTTP 500）。成功 data=评论对象 11 键（同创建）。",
			operationId = "comment.update",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							description =
									"更新字段（3 个被读取键均可选；is_stick/is_hide 均缺省=no-op 返回现值；"
											+ "JSON 时同名 query 与 body 等价、body 优先）",
							required = false,
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = CommentsUpdateBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "stick-and-hide",
														summary = "置顶并取消隐藏",
														value = "{\"is_stick\":\"true\",\"is_hide\":\"false\"}"),
												@ExampleObject(
														name = "hide-only",
														summary = "仅隐藏（布尔真值）",
														value = "{\"is_hide\":true}")
											})))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success、data=评论对象 11 键；"
								+ "业务失败也走 HTTP 200：data.status_code=400（operator_type 不能为空 /"
								+ " operator_id 缺失或无效）、411（无相关企业信息！）、422（comment_id={原值}的评论不存在）、"
								+ "403（未激活 / 未激活或者被禁止登入 / 权限信息有误 / 您没有权限管理此店铺 /"
								+ " 您没有此操作的权限 / 帐号没有绑定角色，请联系管理员添加）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CommentsWriteSuccessEnvelopeDoc.class,
													CommentsBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-stick",
											summary = "置顶成功（data 11 键全量，stuck=true）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"comment_id\":1,"
															+ "\"company_id\":\"1\",\"user_id\":\"5\",\"shop_id\":\"0\","
															+ "\"content\":\"这条评论用于演示创建接口的最小长度要求。\","
															+ "\"pics\":[\"https://cdn.example.com/comment/1.jpg\"],"
															+ "\"stuck\":true,\"hid\":false,\"source\":\"wechat\","
															+ "\"created\":1700000000,\"updated\":1700086400}}"),
									@ExampleObject(
											name = "fail-not-found",
											summary = "评论不存在/跨公司/id 非法（HTTP 仍 200，data.status_code=422）",
											value =
													"{\"data\":{\"message\":\"comment_id=999的评论不存在\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-company",
											summary = "JWT company_id 无效（嵌入码 411）",
											value = "{\"data\":{\"message\":\"无相关企业信息！\",\"status_code\":411}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败双形态：拦截器 401 Dingo 信封；控制器 JWT 缺失（unauthorized 默认 false）"
								+ " → HTTP 401 plain ApiResult.fail(401, \"未登录\")（原文案透出）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CommentsAuthFailDingoEnvelopeDoc.class,
													CommentsAuthFailPlainEnvelopeDoc.class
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
											summary = "控制器未登录（plain，原文案）",
											value = "{\"code\":401,\"msg\":\"未登录\"}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"激活/权限校验失败（拦截器阶段）：AdminAuthInterceptor.writeForbidden 写出 ApiResult.fail(403, msg)"
								+ "（NON_NULL，data 省略）。业务越权不走本形态（HTTP 200 + 403，见 200）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CommentsForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden-route",
												summary = "路由权限不足（拦截器）",
												value = "{\"code\":403,\"msg\":\"您没有操作权限【comment.update】\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常：GlobalExceptionHandler.handleException → ApiResult.fail(500, \"服务器内部错误\")；"
								+ "含 JSON body 解析失败、operator_logs 写入失败、JWT merchant_id 非数字。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CommentsServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "comment.update")
	@PatchMapping(value = "/comment/{comment_id}", name = "更新评论")
	public ResponseEntity<ApiResult<Map<String, Object>>> updateComment(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(description = "评论 id（trim 解析 Long >0；空/非数字/≤0/查无/跨公司均报「comment_id={原值}的评论不存在」）",
					required = true, example = "1")
					@PathVariable("comment_id") String commentId,
			@Parameter(hidden = true)
					@FlexibleBody(required = false) Map<String, Object> body) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		Map<String, Object> merged = mergeInputLikeFlexibleResolver(request, body);
		long companyIdLong = readCompanyIdForComment(ud);
		Object opTypeJwt = ud.get("operator_type");
		if (opTypeJwt != null) {
			merged.put("operator_type", opTypeJwt.toString());
		}
		commentsCreateRequestGate.validateBeforeUpdate(request, merged);
		long operatorId = readRequiredLong(ud, "operator_id");
		Map<String, Object> data = shopCommentUpdateService.update(commentId, merged, companyIdLong);

		Map<String, Object> logCtx = new LinkedHashMap<>();
		logCtx.put("company_id", companyIdLong);
		logCtx.put("operator_id", (int) operatorId);
		logCtx.put("request_uri", "/api/v1/comment/" + commentId);
		logCtx.put("ip", clientIp(request));
		try {
			logCtx.put("params", objectMapper.writeValueAsString(merged));
		} catch (Exception e) {
			logCtx.put("params", merged.toString());
		}
		logCtx.put("operator_name", "更新评论");
		logCtx.put("log_type", "operator");
		Object merchantId = ud.get("merchant_id");
		if (merchantId != null) {
			logCtx.put("merchant_id", merchantId instanceof Number n ? n.longValue() : Long.parseLong(merchantId.toString()));
		}
		operatorLogsWriteService.addLogs(logCtx);

		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "获取评论列表",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 控制器 Operator JWT（缺失按「未登录」**HTTP 401 plain**）。"
							+ "过滤/分页从 query 读取（方法签名无 @RequestParam）；门禁与创建一致（路由别名 comments.list）："
							+ "operator_type 空 400；菜单权限/激活/distributor 授权校验（403，distributor_id query 参与校验）；"
							+ "company_id 无效「无相关企业信息！」（**200+411**）。"
							+ " 过滤：is_hide（键出现且非空才生效：\"1\"/\"true\"（忽略大小写）→只看隐藏，\"0\"/\"false\"→只看未隐藏，"
							+ "其他值报「is_hide 参数无效」200+400）；shop_id（trim 后非空非\"0\"才生效，字符串精确匹配）。"
							+ " 分页：page_no 优先 pageNo（缺省 1；≤0 报「页码必须大于 0」、非整数报「页码格式无效」）；"
							+ "pageSize 优先 page_size（**缺省 50、上限 50 裁剪**；≤0 报「每页条数必须大于 0」、"
							+ "非整数报「每页条数格式无效」；均 200+400）。"
							+ " data={total_count,list:[行 16 键]}：13 实体键 + nickname/headimgurl（members 微信用户信息"
							+ "批量查询，**任一用户查无报「用户信息错误」200+422**）+ create_date（Asia/Shanghai yyyy-MM-dd）；"
							+ "stuck 倒序 + created 倒序；空页 list=[] 不做会员查询。只读无副作用。",
			operationId = "comments.list",
			parameters = {
				@Parameter(name = "is_hide", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "隐藏过滤（\"1\"/\"true\" 只看隐藏 / \"0\"/\"false\" 只看未隐藏，忽略大小写；其他值 400）",
						example = "0"),
				@Parameter(name = "shop_id", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "店铺 id（trim 后非空非\"0\"才生效，字符串精确匹配）", example = "12"),
				@Parameter(name = "distributor_id", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "店铺权限校验（仅门禁：distributor/staff 授权集合校验，不参与查询过滤）", example = "12"),
				@Parameter(name = "page_no", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "页码（优先于 pageNo；缺省 1；≤0/非整数 400）", example = "1"),
				@Parameter(name = "pageNo", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "页码别名（仅 page_no 未传/空白时生效）", example = "1"),
				@Parameter(name = "pageSize", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "每页条数（优先于 page_size；缺省 50，上限 50 裁剪；≤0/非整数 400）", example = "20"),
				@Parameter(name = "page_size", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "每页条数别名（仅 pageSize 未传/空白时生效；同上限 50）", example = "20")
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success、data={total_count,list}；"
								+ "业务失败也走 HTTP 200：data.status_code=400（is_hide 参数无效 / 页码必须大于 0 /"
								+ " 页码格式无效 / 每页条数必须大于 0 / 每页条数格式无效 / operator_type 不能为空）、"
								+ "411（无相关企业信息！）、422（用户信息错误）、403（未激活 / 未激活或者被禁止登入 /"
								+ " 权限信息有误 / 您没有权限管理此店铺 / 您没有此操作的权限 / 帐号没有绑定角色，请联系管理员添加）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CommentsListSuccessEnvelopeDoc.class,
													CommentsBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "1 条评论（行 16 键全量）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,"
															+ "\"list\":[{\"comment_id\":1,\"company_id\":\"1\",\"user_id\":\"5\","
															+ "\"shop_id\":\"0\",\"content\":\"这条评论用于演示创建接口的最小长度要求。\","
															+ "\"pics\":[\"https://cdn.example.com/comment/1.jpg\"],"
															+ "\"is_reply\":false,\"reply_content\":null,\"stuck\":false,"
															+ "\"hid\":false,\"reply_time\":null,\"created\":1700000000,"
															+ "\"updated\":1700000000,\"nickname\":\"张三\","
															+ "\"headimgurl\":\"https://cdn.example.com/avatar/5.jpg\","
															+ "\"create_date\":\"2023-11-15\"}]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无匹配（不做会员查询）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":0,\"list\":[]}}"),
									@ExampleObject(
											name = "fail-member",
											summary = "会员信息查无（HTTP 仍 200，data.status_code=422）",
											value = "{\"data\":{\"message\":\"用户信息错误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-is-hide",
											summary = "is_hide 非法值（HTTP 仍 200，data.status_code=400）",
											value = "{\"data\":{\"message\":\"is_hide 参数无效\",\"status_code\":400}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败双形态：拦截器 401 Dingo 信封；控制器 JWT 缺失（unauthorized 默认 false）"
								+ " → HTTP 401 plain ApiResult.fail(401, \"未登录\")（原文案透出）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CommentsAuthFailDingoEnvelopeDoc.class,
													CommentsAuthFailPlainEnvelopeDoc.class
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
											summary = "控制器未登录（plain，原文案）",
											value = "{\"code\":401,\"msg\":\"未登录\"}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"激活/权限校验失败（拦截器阶段）：AdminAuthInterceptor.writeForbidden 写出 ApiResult.fail(403, msg)"
								+ "（NON_NULL，data 省略）。业务越权不走本形态（HTTP 200 + 403，见 200）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CommentsForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden-route",
												summary = "路由权限不足（拦截器）",
												value = "{\"code\":403,\"msg\":\"您没有操作权限【comments.list】\"}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常：GlobalExceptionHandler.handleException → ApiResult.fail(500, \"服务器内部错误\")。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CommentsServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "comments.list")
	@GetMapping(value = "/comments", name = "获取评论列表")
	public ResponseEntity<ApiResult<Map<String, Object>>> getComments(
			@Parameter(hidden = true) HttpServletRequest request) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		Map<String, Object> jwtClaims = new LinkedHashMap<>();
		for (Map.Entry<?, ?> e : ud.entrySet()) {
			jwtClaims.put(String.valueOf(e.getKey()), e.getValue());
		}
		Map<String, Object> mergedQuery = parameterMapToMap(request);
		Object opTypeJwt = jwtClaims.get("operator_type");
		if (opTypeJwt != null) {
			mergedQuery.put("operator_type", opTypeJwt.toString());
		}
		commentsCreateRequestGate.validateBeforeList(request, jwtClaims, CommentsMenuPermissionService.ROUTE_ALIAS_COMMENTS_LIST);
		long companyIdLong = readCompanyIdForComment(ud);

		Map<String, Object> filterParams = new LinkedHashMap<>();
		if (mergedQuery.containsKey("is_hide") && mergedQuery.get("is_hide") != null) {
			filterParams.put("hid", mergedQuery.get("is_hide"));
		}
		if (mergedQuery.containsKey("shop_id") && isTruthyShopId(mergedQuery.get("shop_id"))) {
			filterParams.put("shop_id", mergedQuery.get("shop_id").toString().trim());
		}
		int pageNo = parsePageNo(mergedQuery);
		int pageSize = parsePageSize(mergedQuery);
		Map<String, Object> data = shopCommentListService.list(companyIdLong, filterParams, pageNo, pageSize);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	private static String clientIp(HttpServletRequest request) {
		String xff = request.getHeader("X-Forwarded-For");
		if (StringUtils.hasText(xff)) {
			return xff.split(",")[0].trim();
		}
		return request.getRemoteAddr() != null ? request.getRemoteAddr() : "";
	}

	private Map<String, Object> mergeInputLikeFlexibleResolver(HttpServletRequest request, Map<String, Object> body) {
		String ct = request.getContentType();
		boolean jsonLike = ct != null && ct.toLowerCase().contains("application/json");
		if (jsonLike) {
			LinkedHashMap<String, Object> input = new LinkedHashMap<>(parameterMapToMap(request));
			if (body != null) {
				input.putAll(body);
			}
			return input;
		}
		return body != null ? body : new LinkedHashMap<>();
	}

	private static Map<String, Object> parameterMapToMap(HttpServletRequest request) {
		Map<String, Object> m = new LinkedHashMap<>();
		request.getParameterMap().forEach((k, v) -> {
			if (v != null && v.length > 0 && StringUtils.hasText(v[0])) {
				m.put(k, v[0]);
			}
		});
		return m;
	}

	private static long readCompanyIdForComment(Map<?, ?> ud) {
		Object v = ud.get("company_id");
		if (v == null) {
			throw new BadRequestException("无相关企业信息！", 411);
		}
		long id;
		if (v instanceof Number n) {
			id = n.longValue();
		} else {
			try {
				id = Long.parseLong(v.toString());
			} catch (NumberFormatException e) {
				throw new BadRequestException("无相关企业信息！", 411);
			}
		}
		if (id <= 0) {
			throw new BadRequestException("无相关企业信息！", 411);
		}
		return id;
	}

	private static boolean isTruthyShopId(Object shopIdRaw) {
		if (shopIdRaw == null) {
			return false;
		}
		String t = shopIdRaw.toString().trim();
		if (!StringUtils.hasText(t) || "0".equals(t)) {
			return false;
		}
		return true;
	}

	private static int parsePageNo(Map<String, Object> mergedQuery) {
		if (mergedQuery.containsKey("page_no")) {
			Object v = mergedQuery.get("page_no");
			if (v != null && StringUtils.hasText(v.toString())) {
				try {
					int p = Integer.parseInt(v.toString().trim());
					if (p > 0) {
						return p;
					}
					throw new BadRequestException("页码必须大于 0");
				} catch (NumberFormatException e) {
					throw new BadRequestException("页码格式无效");
				}
			}
		}
		if (mergedQuery.containsKey("pageNo")) {
			Object v = mergedQuery.get("pageNo");
			if (v != null && StringUtils.hasText(v.toString())) {
				try {
					int p = Integer.parseInt(v.toString().trim());
					if (p > 0) {
						return p;
					}
					throw new BadRequestException("页码必须大于 0");
				} catch (NumberFormatException e) {
					throw new BadRequestException("页码格式无效");
				}
			}
		}
		return 1;
	}

	/** ECX-10918：每页条数上限（对齐 PHP Comments MAX_PAGE_SIZE）。 */
	static final int MAX_PAGE_SIZE = 50;

	private static int parsePageSize(Map<String, Object> mergedQuery) {
		if (mergedQuery.containsKey("pageSize")) {
			Object v = mergedQuery.get("pageSize");
			if (v != null && StringUtils.hasText(v.toString())) {
				try {
					int s = Integer.parseInt(v.toString().trim());
					if (s > 0) {
						// ECX-10918：裁剪到上限，防超大 pageSize 拉全量
						return Math.min(s, MAX_PAGE_SIZE);
					}
					throw new BadRequestException("每页条数必须大于 0");
				} catch (NumberFormatException e) {
					throw new BadRequestException("每页条数格式无效");
				}
			}
		}
		if (mergedQuery.containsKey("page_size")) {
			Object v = mergedQuery.get("page_size");
			if (v != null && StringUtils.hasText(v.toString())) {
				try {
					int s = Integer.parseInt(v.toString().trim());
					if (s > 0) {
						// ECX-10918：裁剪到上限，防超大 pageSize 拉全量
						return Math.min(s, MAX_PAGE_SIZE);
					}
					throw new BadRequestException("每页条数必须大于 0");
				} catch (NumberFormatException e) {
					throw new BadRequestException("每页条数格式无效");
				}
			}
		}
		return MAX_PAGE_SIZE;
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
}
