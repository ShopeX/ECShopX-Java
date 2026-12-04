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
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatDefaultReplySuccessEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatDefaultReplyBizFailEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatDefaultReplyActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatBodyParseFailEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatDefaultReplySetBodyDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatDefaultReplySetSuccessEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatDefaultReplySetBizFailEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatDefaultReplySetActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatKeywordReplyDeleteBodyDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatKeywordReplyDeleteSuccessEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatKeywordReplyDeleteBizFailEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatKeywordReplyDeleteActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatKeywordReplyListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatKeywordReplyListBizFailEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatKeywordReplyListActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatKeywordReplyAddBodyDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatKeywordReplyAddSuccessEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatKeywordReplyAddBizFailEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatKeywordReplyAddActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatKeywordReplyPutBodyDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatKeywordReplyPutSuccessEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatKeywordReplyPutBizFailEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatKeywordReplyPutActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatOpenKfReplyGetSuccessEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatOpenKfReplyGetBizFailEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatOpenKfReplyGetActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatOpenKfReplySetBodyDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatOpenKfReplySetSuccessEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatOpenKfReplySetBizFailEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatOpenKfReplySetActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatSubscribeReplySuccessEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatSubscribeReplyBizFailEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatSubscribeReplyActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatSubscribeReplySetBodyDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatSubscribeReplySetSuccessEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatSubscribeReplySetBizFailEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatSubscribeReplySetActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.wechat.service.DefaultReplyQueryService;
import cn.shopex.ecshopx.wechat.service.DefaultReplyRedisService;
import cn.shopex.ecshopx.wechat.service.KeywordAutoreplyQueryService;
import cn.shopex.ecshopx.wechat.service.KeywordAutoreplyRedisService;
import cn.shopex.ecshopx.wechat.service.OpenKfReplyService;
import cn.shopex.ecshopx.wechat.service.SubscribeReplyQueryService;
import cn.shopex.ecshopx.wechat.service.SubscribeReplyRedisService;
import jakarta.servlet.http.HttpServletRequest;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_422,
		unauthorized = true,
		notFound = false)
@AdminAuth
@ShopLog
@Tag(name = "管理端-微信消息回复", description = "微信公众号默认/关键字/关注/多客服回复（wechat message reply）")
@RestController("wechatAdminV1MessageReply")
@RequestMapping("/api/v1/wechat")
public class MessageReplyController {

	private final SubscribeReplyRedisService subscribeReplyRedisService;
	private final DefaultReplyRedisService defaultReplyRedisService;
	private final DefaultReplyQueryService defaultReplyQueryService;
	private final KeywordAutoreplyRedisService keywordAutoreplyRedisService;
	private final KeywordAutoreplyQueryService keywordAutoreplyQueryService;
	private final OpenKfReplyService openKfReplyService;
	private final SubscribeReplyQueryService subscribeReplyQueryService;

	public MessageReplyController(
			SubscribeReplyRedisService subscribeReplyRedisService,
			DefaultReplyRedisService defaultReplyRedisService,
			DefaultReplyQueryService defaultReplyQueryService,
			KeywordAutoreplyRedisService keywordAutoreplyRedisService,
			KeywordAutoreplyQueryService keywordAutoreplyQueryService,
			OpenKfReplyService openKfReplyService,
			SubscribeReplyQueryService subscribeReplyQueryService) {
		this.subscribeReplyRedisService = subscribeReplyRedisService;
		this.defaultReplyRedisService = defaultReplyRedisService;
		this.defaultReplyQueryService = defaultReplyQueryService;
		this.keywordAutoreplyRedisService = keywordAutoreplyRedisService;
		this.keywordAutoreplyQueryService = keywordAutoreplyQueryService;
		this.openKfReplyService = openKfReplyService;
		this.subscribeReplyQueryService = subscribeReplyQueryService;
	}

	@Operation(
			summary = "新增关键字回复",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性非 Map → **BadRe"
					+ "quest「登录上下文无效」→ 嵌入 422**；appid=JWT authorizer_appid trim）。**@FlexibleBody(required=false"
					+ ") Map**：body 键优先（含 null），否则 query/表单参数（keywords_rule 取原始参数串不 trim）；JSON body 非法 → 真实 400"
					+ "「请求体格式错误」。校验链：keywords_rule 须对象数组或 JSON 数组字符串（null/空白/非法/元素非对象 → 422「请填写必填参数」）；rule_name"
					+ " 非空非「0」；同名已存在 → 422「当前规则已存在，请换一个规则名称」；reply_type String 化仅 text/image/news/card；reply_co"
					+ "ntent String 化非空非「0」（均「请填写必填参数」）；元素 keyword PHP 真值才保留（全剔除 → 422「请填写关键字」）；保留元素 reply_mode"
					+ " 仅 equal/contain（否则 422「关键字匹配模式只支持equal或者contain」）。副作用：Redis HSET autoreply:{sha1(appid+"
					+ "keyword_autoreply_info)} 字段 rule_name（rule_name/keywords_rule/reply_type/reply_content 4"
					+ " 键 JSON；无 DB 写入）。成功为标准 ApiResult {code:200,msg:success,data:{status:true}}（恒 1 键）。POST 触"
					+ "发类级 @ShopLog；produces=application/json。@Activated(wechat.keyword.messagereply.add) 失败 → "
					+ "HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "wechat.keyword.messagereply.add",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "body 键优先，否则 query/表单参数；keywords_rule 支持数组或 JSON 数组字符串",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = WechatKeywordReplyAddBodyDoc.class),
											examples =
													@ExampleObject(
															name = "add-body",
															summary = "contain 匹配文本回复",
															value =
															"{\"rule_name\":\"欢迎规则\",\"keywords_rule\":[{\"keyword\":\"优惠\",\"reply_mode\":\"contain"
															+ "\"}],\"reply_type\":\"text\",\"reply_content\":\"回复：优惠活动进行中\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data={status:true}。参数/业务失败：data.status_cod"
						+ "e=422（文案清单见 WechatKeywordReplyAddBizFailData）。@Activated 失败：data.status_code=500 + code（"
						+ "400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													WechatKeywordReplyAddSuccessEnvelopeDoc.class,
													WechatKeywordReplyAddBizFailEnvelopeDoc.class,
													WechatKeywordReplyAddActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "新增成功（status=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-dup-rule",
											summary = "规则名重复（嵌入 422）",
											value = "{\"data\":{\"message\":\"当前规则已存在，请换一个规则名称\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【wechat.keyword.messagereply.add】\",\"status_code\":500,"
													+ "\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "400",
				description = "真实 HTTP 400：JSON body 非法 JSON（readValue 失败）→ {code:400,msg:\"请求体格式错误\"}。",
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
						"真实 HTTP 401：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）。方法内 JWT 缺陷走嵌入 422 非 401。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatAuthFailDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized-dingo",
												value =
															"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid"
															+ " authorization header.\",\"status_code\":401}}"))),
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；Redis/序列化异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "wechat.keyword.messagereply.add")
	@PostMapping(value = "/keyword/reply", name = "新增关键字回复", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> addKeywordReply(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Object attr = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (!(attr instanceof Map<?, ?> map)) {
			throw new BadRequestException("登录上下文无效");
		}
		Object rawAppid = map.get("authorizer_appid");
		String authorizerAppId = (rawAppid == null) ? null : String.valueOf(rawAppid).trim();
		Object ruleNameRaw = resolveKeywordReplyField(request, body, "rule_name");
		String ruleNameParam =
				ruleNameRaw == null ? null : (ruleNameRaw instanceof String s ? s : String.valueOf(ruleNameRaw));
		Object keywordsRaw = resolveKeywordReplyRaw(request, body);
		Object replyType = resolveKeywordReplyField(request, body, "reply_type");
		Object replyContent = resolveKeywordReplyField(request, body, "reply_content");
		keywordAutoreplyRedisService.addKeywordReply(
				authorizerAppId, ruleNameParam, keywordsRaw, replyType, replyContent);
		Map<String, Object> data = new LinkedHashMap<>();
		data.put("status", Boolean.TRUE);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "关键字回复列表",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性非 Map → **BadRe"
					+ "quest「登录上下文无效」→ 嵌入 422**；appid=JWT authorizer_appid trim，可 null）。无 query/path/body 入参。Re"
					+ "dis HGETALL autoreply:{sha1(appid+keyword_autoreply_info)}：空白/非法 JSON 条目跳过；无条目 → list=[]"
					+ "。行恒 6 键 {rule_name,keywords_rule,reply_type,reply_content,isopen,is_new}：rule_name=哈希字段名"
					+ "（空白回退 JSON rule_name）；keywords_rule 元素对象数组（已证键 keyword/reply_mode，其余键透传）；reply_content 转"
					+ "换：text/image 字符串；voice/news {content,media_id}（**调微信永久素材**；appid 空白 → 422「当前账号未绑定公众号，请先绑"
					+ "定公众号」）；**card 等其他类型 → []**（写入允许 card 但读出 []）；isopen/is_new **恒 false**。成功为标准 ApiResult {"
					+ "code:200,msg:success,data:{list}}。类级 @ShopLog；produces=application/json。@Activated(wecha"
					+ "t.keyword.messagereply.get) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/4000"
					+ "02/42014）。",
			operationId = "wechat.keyword.messagereply.get")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data={list}（行恒 6 键；无条目 []）。参数/业务失败：data.st"
						+ "atus_code=422（登录上下文无效 / 当前账号未绑定公众号，请先绑定公众号）。@Activated 失败：data.status_code=500 + code（40"
						+ "0500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													WechatKeywordReplyListSuccessEnvelopeDoc.class,
													WechatKeywordReplyListBizFailEnvelopeDoc.class,
													WechatKeywordReplyListActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "一条文本规则（6 键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":[{\"rule_name\":\"欢迎规则\",\"keywords"
													+ "_rule\":[{\"keyword\":\"优惠\",\"reply_mode\":\"contain\"}],\"reply_type\":\"text\",\"repl"
													+ "y_content\":\"回复：优惠活动进行中\",\"isopen\":false,\"is_new\":false}]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无规则（list=[]）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":[]}}"),
									@ExampleObject(
											name = "fail-unbound",
											summary = "未绑定公众号（嵌入 422）",
											value =
"{\"data\":{\"message\":\"当前账号未绑定公众号，请先绑定公众号\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【wechat.keyword.messagereply.get】\",\"status_code\":500,"
													+ "\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）。方法内 JWT 缺陷走嵌入 422 非 401。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatAuthFailDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized-dingo",
												value =
															"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid"
															+ " authorization header.\",\"status_code\":401}}"))),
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；Redis/微信素材接口异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "wechat.keyword.messagereply.get")
	@GetMapping(value = "/keyword/reply", name = "关键字回复列表", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> getKeywordReplyList(@Parameter(hidden = true) HttpServletRequest request) {
		Object attr = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (!(attr instanceof Map<?, ?> map)) {
			throw new BadRequestException("登录上下文无效");
		}
		Object rawAppid = map.get("authorizer_appid");
		String authorizerAppId = rawAppid == null ? null : String.valueOf(rawAppid).trim();
		List<Map<String, Object>> list = keywordAutoreplyQueryService.getKeywordReplyList(authorizerAppId);
		Map<String, Object> data = new LinkedHashMap<>();
		data.put("list", list);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "更新关键字回复",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性非 Map → **BadRe"
					+ "quest「登录上下文无效」→ 嵌入 422**；appid=JWT authorizer_appid trim）。**@FlexibleBody(required=false"
					+ ") Map**：body 键优先，否则 query/表单参数；JSON body 非法 → 真实 400「请求体格式错误」。**rule_name 须已存在**（null/哈希"
					+ "无此字段 → 422「当前更新的规则不存在」，先于其他校验）。其余同新增：keywords_rule 对象数组或 JSON 数组字符串（非法 →「请填写必填参数」）；reply"
					+ "_type 仅 text/image/news/card；reply_content 非空非「0」；元素 keyword PHP 真值才保留（全剔除 →「请填写关键字」）；re"
					+ "ply_mode 仅 equal/contain（「关键字匹配模式只支持equal或者contain」）。副作用：Redis HSET 覆盖 autoreply:{sha1(a"
					+ "ppid+keyword_autoreply_info)} 字段 rule_name（4 键 JSON；无 DB 写入）。成功为标准 ApiResult {code:200,m"
					+ "sg:success,data:{status:true}}（恒 1 键）。PUT 触发类级 @ShopLog；produces=application/json。@Activ"
					+ "ated(wechat.keyword.messagereply.put) 失败 → HTTP 200 + data.status_code=500 + data.code（4"
					+ "00500/400002/42014）。",
			operationId = "wechat.keyword.messagereply.put",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "body 键优先，否则 query/表单参数；rule_name 须已存在",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = WechatKeywordReplyPutBodyDoc.class),
											examples =
													@ExampleObject(
															name = "put-body",
															summary = "改为 equal 匹配并更新内容",
															value =
															"{\"rule_name\":\"欢迎规则\",\"keywords_rule\":[{\"keyword\":\"优惠\",\"reply_mode\":\"equal\"}"
															+ "],\"reply_type\":\"text\",\"reply_content\":\"回复：优惠活动升级\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data={status:true}。参数/业务失败：data.status_cod"
						+ "e=422（文案清单见 WechatKeywordReplyPutBizFailData）。@Activated 失败：data.status_code=500 + code（"
						+ "400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													WechatKeywordReplyPutSuccessEnvelopeDoc.class,
													WechatKeywordReplyPutBizFailEnvelopeDoc.class,
													WechatKeywordReplyPutActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "更新成功（status=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-rule-missing",
											summary = "规则不存在（嵌入 422）",
											value = "{\"data\":{\"message\":\"当前更新的规则不存在\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【wechat.keyword.messagereply.put】\",\"status_code\":500,"
													+ "\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "400",
				description = "真实 HTTP 400：JSON body 非法 JSON（readValue 失败）→ {code:400,msg:\"请求体格式错误\"}。",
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
						"真实 HTTP 401：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）。方法内 JWT 缺陷走嵌入 422 非 401。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatAuthFailDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized-dingo",
												value =
															"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid"
															+ " authorization header.\",\"status_code\":401}}"))),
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；Redis/序列化异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "wechat.keyword.messagereply.put")
	@PutMapping(value = "/keyword/reply", name = "更新关键字回复", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> updateKeywordReply(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Object attr = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (!(attr instanceof Map<?, ?> map)) {
			throw new BadRequestException("登录上下文无效");
		}
		Object rawAppid = map.get("authorizer_appid");
		String authorizerAppId = (rawAppid == null) ? null : String.valueOf(rawAppid).trim();
		Object ruleNameRaw = resolveKeywordReplyField(request, body, "rule_name");
		String ruleNameParam =
				ruleNameRaw == null ? null : (ruleNameRaw instanceof String s ? s : String.valueOf(ruleNameRaw));
		Object keywordsRaw = resolveKeywordReplyRaw(request, body);
		Object replyType = resolveKeywordReplyField(request, body, "reply_type");
		Object replyContent = resolveKeywordReplyField(request, body, "reply_content");
		keywordAutoreplyRedisService.updateKeywordReply(
				authorizerAppId, ruleNameParam, keywordsRaw, replyType, replyContent);
		Map<String, Object> data = new LinkedHashMap<>();
		data.put("status", Boolean.TRUE);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "删除关键字回复",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性非 Map → **BadRe"
					+ "quest「登录上下文无效」→ 嵌入 422**；appid=JWT authorizer_appid trim，可 null 参与哈希）。**@FlexibleBody(re"
					+ "quired=false) Map**：resolveKeywordReplyField body 键优先（含 null），否则 query/表单参数 trim；JSON bo"
					+ "dy 非法 → 真实 400「请求体格式错误」。仅读取 rule_name（String 化；null → 哈希字段空串）。副作用：Redis HDEL autoreply:{"
					+ "sha1(appid+keyword_autoreply_info)} 字段 rule_name（**无存在性校验，幂等**：规则不存在也成功；无 DB 写入）。成功为标准 A"
					+ "piResult {code:200,msg:success,data:{status:true}}（恒 1 键）。DELETE 触发类级 @ShopLog；produces="
					+ "application/json。@Activated(wechat.keyword.messagereply.delete) 失败 → HTTP 200 + data.sta"
					+ "tus_code=500 + data.code（400500/400002/42014）。",
			operationId = "wechat.keyword.messagereply.delete",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "body 键优先（含 null），否则 query/表单参数 trim；仅读取 rule_name",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = WechatKeywordReplyDeleteBodyDoc.class),
											examples =
													@ExampleObject(
															name = "delete-body",
															summary = "按规则名删除",
															value = "{\"rule_name\":\"欢迎规则\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data={status:true}（幂等）。参数失败：data.status_co"
						+ "de=422（登录上下文无效）。@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													WechatKeywordReplyDeleteSuccessEnvelopeDoc.class,
													WechatKeywordReplyDeleteBizFailEnvelopeDoc.class,
													WechatKeywordReplyDeleteActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "删除成功（含幂等成功）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-context",
											summary = "登录上下文无效（嵌入 422）",
											value = "{\"data\":{\"message\":\"登录上下文无效\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【wechat.keyword.messagereply.delete】\",\"status_code\":5"
													+ "00,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "400",
				description = "真实 HTTP 400：JSON body 非法 JSON（readValue 失败）→ {code:400,msg:\"请求体格式错误\"}。",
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
						"真实 HTTP 401：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）。方法内 JWT 缺陷走嵌入 422 非 401。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatAuthFailDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized-dingo",
												value =
															"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid"
															+ " authorization header.\",\"status_code\":401}}"))),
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；Redis 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "wechat.keyword.messagereply.delete")
	@DeleteMapping(value = "/keyword/reply", name = "删除关键字回复", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> deleteKeywordReply(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Object attr = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (!(attr instanceof Map<?, ?> map)) {
			throw new BadRequestException("登录上下文无效");
		}
		Object rawAppid = map.get("authorizer_appid");
		String authorizerAppId = (rawAppid == null) ? null : String.valueOf(rawAppid).trim();
		Object ruleNameRaw = resolveKeywordReplyField(request, body, "rule_name");
		String ruleNameParam =
				ruleNameRaw == null ? null : (ruleNameRaw instanceof String s ? s : String.valueOf(ruleNameRaw));
		keywordAutoreplyRedisService.deleteKeywordReply(authorizerAppId, ruleNameParam);
		Map<String, Object> data = new LinkedHashMap<>();
		data.put("status", Boolean.TRUE);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "设置默认回复",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性非 Map → **BadRe"
					+ "quest「登录上下文无效」→ 嵌入 422**；appid=JWT authorizer_appid trim，可 null 参与哈希）。**@FlexibleBody(re"
					+ "quired=false) Map**：resolveSubscribeReplyField **body 键优先**（含 null 值），否则 query/表单参数 trim"
					+ "，均无 → null；JSON body 非法 → 真实 400「请求体格式错误」。reply_type/reply_content **无校验原样存**（任意类型含 null"
					+ "；查询侧 text/image 字符串、voice/news 素材包装、其他 []）。副作用：Redis SET defaultReply:{sha1(appid+messag"
					+ "e_default_autoreply_info)}（{reply_type,reply_content} JSON，无 TTL，无 DB 写入；序列化失败 → 真实 500）"
					+ "。成功为标准 ApiResult {code:200,msg:success,data:{status:true}}（恒 1 键）。POST 触发类级 @ShopLog；pro"
					+ "duces=application/json。@Activated(wechat.default.messagereply.add) 失败 → HTTP 200 + data."
					+ "status_code=500 + data.code（400500/400002/42014）。",
			operationId = "wechat.default.messagereply.add",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "body 键优先（含 null），否则 query/表单参数 trim；可缺省（存 null 值）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = WechatDefaultReplySetBodyDoc.class),
											examples =
													@ExampleObject(
															name = "set-body",
															summary = "设置文本默认回复",
															value =
"{\"reply_type\":\"text\",\"reply_content\":\"欢迎关注示例公众号！\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data={status:true}。参数失败：data.status_code=4"
						+ "22（登录上下文无效）。@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													WechatDefaultReplySetSuccessEnvelopeDoc.class,
													WechatDefaultReplySetBizFailEnvelopeDoc.class,
													WechatDefaultReplySetActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "保存成功（status=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-context",
											summary = "登录上下文无效（嵌入 422）",
											value = "{\"data\":{\"message\":\"登录上下文无效\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【wechat.default.messagereply.add】\",\"status_code\":500,"
													+ "\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "400",
				description = "真实 HTTP 400：JSON body 非法 JSON（readValue 失败）→ {code:400,msg:\"请求体格式错误\"}。",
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
						"真实 HTTP 401：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）。方法内 JWT 缺陷走嵌入 422 非 401。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatAuthFailDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized-dingo",
												value =
															"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid"
															+ " authorization header.\",\"status_code\":401}}"))),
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；Redis/序列化异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "wechat.default.messagereply.add")
	@PostMapping(value = "/default/reply", name = "设置默认回复", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> setDefaultReply(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Object attr = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (!(attr instanceof Map<?, ?> map)) {
			throw new BadRequestException("登录上下文无效");
		}
		Object rawAppid = map.get("authorizer_appid");
		String authorizerAppId = (rawAppid == null) ? null : String.valueOf(rawAppid).trim();
		Object replyType = resolveSubscribeReplyField(request, body, "reply_type");
		Object replyContent = resolveSubscribeReplyField(request, body, "reply_content");
		defaultReplyRedisService.setDefaultReply(authorizerAppId, replyType, replyContent);
		Map<String, Object> data = new LinkedHashMap<>();
		data.put("status", Boolean.TRUE);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "获取默认回复",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性非 Map → **BadRe"
					+ "quest「登录上下文无效」→ 嵌入 422**；appid=JWT authorizer_appid trim，可 null）。无 query/path/body 入参。读 "
					+ "Redis defaultReply:{sha1(appid+message_default_autoreply_info)}（sharedStringRedisTemplat"
					+ "e；缺失/非法 JSON/非对象 → 默认）。reply_content PHP 真值（非空串/非「0」/非 false/非 0/非空集合）命中 → {reply_type,r"
					+ "eply_content}：text/image → 字符串；voice/news → **调微信永久素材接口**包装 {content,media_id}（appid 空白 "
					+ "→ 422「当前账号未绑定公众号，请先绑定公众号」）；其他类型 → []。未配置/无效 → **{reply_content:空串,reply_type:news}（键序 co"
					+ "ntent 在前）**。成功为标准 ApiResult {code:200,msg:success,data}（恒 2 键）。副作用：voice/news 时第三方只读调用。p"
					+ "roduces=application/json；类级 @ShopLog。@Activated(wechat.default.messagereply.get) 失败 → HT"
					+ "TP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "wechat.default.messagereply.get")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 2 键（text/image 字符串；voice/news {cont"
						+ "ent,media_id}；其他 []；未配置默认空串+news）。参数/业务失败：data.status_code=422（登录上下文无效 / 当前账号未绑定公众号，请先绑定"
						+ "公众号）。@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													WechatDefaultReplySuccessEnvelopeDoc.class,
													WechatDefaultReplyBizFailEnvelopeDoc.class,
													WechatDefaultReplyActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-text",
											summary = "文本回复",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"reply_type\":\"text\",\"reply_content\":\""
													+ "欢迎关注示例公众号！\"}}"),
									@ExampleObject(
											name = "success-news",
											summary = "图文回复（素材包装）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"reply_type\":\"news\",\"reply_content\":{"
													+ "\"content\":{\"news_item\":[{\"title\":\"示例图文\",\"url\":\"https://mp.weixin.qq.com/s/dem"
													+ "o\"}]},\"media_id\":\"MEDIA_ID_DEMO\"}}}"),
									@ExampleObject(
											name = "success-default",
											summary = "未配置（content 空串在前 + news）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"reply_content\":\"\",\"reply_type\":\"news\"}}"),
									@ExampleObject(
											name = "fail-unbound",
											summary = "未绑定公众号（嵌入 422）",
											value =
"{\"data\":{\"message\":\"当前账号未绑定公众号，请先绑定公众号\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【wechat.default.messagereply.get】\",\"status_code\":500,"
													+ "\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）。方法内 JWT 缺陷走嵌入 422 非 401。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatAuthFailDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized-dingo",
												value =
															"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid"
															+ " authorization header.\",\"status_code\":401}}"))),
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；Redis/微信素材接口异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "wechat.default.messagereply.get")
	@GetMapping(value = "/default/reply", name = "获取默认回复", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> getDefaultReply(@Parameter(hidden = true) HttpServletRequest request) {
		Object attr = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (!(attr instanceof Map<?, ?> map)) {
			throw new BadRequestException("登录上下文无效");
		}
		Object rawAppid = map.get("authorizer_appid");
		String authorizerAppId = rawAppid == null ? null : String.valueOf(rawAppid).trim();
		Map<String, Object> body = defaultReplyQueryService.getDefaultReply(authorizerAppId);
		return ResponseEntity.ok(ApiResult.ok(body));
	}

	@Operation(
			summary = "多客服回复查询",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性非 Map → **BadRe"
					+ "quest「登录上下文无效」→ 嵌入 422**）。无 query/path/body 入参（request 经 RequestContextHolder 获取）。appid="
					+ "JWT authorizer_appid String.valueOf（**本端点不 trim**，代码原样）。只读 Redis transfer:{sha1(appid+se"
					+ "t_open_kf_reply)}：值**严格等于字符串「true」**→ true，其余（含缺失）→ false。成功为标准 ApiResult {code:200,msg:"
					+ "success,data:{isOpenKfReply}}（恒 1 键，**键名驼峰**）。只读，无写副作用。类级 @ShopLog；produces=application/"
					+ "json。@Activated(wechat.openkf.messagereply.get) 失败 → HTTP 200 + data.status_code=500 + d"
					+ "ata.code（400500/400002/42014）。",
			operationId = "wechat.openkf.messagereply.get")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data={isOpenKfReply}（Boolean 恒 1 键）。参数失败：d"
						+ "ata.status_code=422（登录上下文无效）。@Activated 失败：data.status_code=500 + code（400500/400002/420"
						+ "14）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													WechatOpenKfReplyGetSuccessEnvelopeDoc.class,
													WechatOpenKfReplyGetBizFailEnvelopeDoc.class,
													WechatOpenKfReplyGetActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-open",
											summary = "已开启",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"isOpenKfReply\":true}}"),
									@ExampleObject(
											name = "success-closed",
											summary = "未开启/未配置",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"isOpenKfReply\":false}}"),
									@ExampleObject(
											name = "fail-context",
											summary = "登录上下文无效（嵌入 422）",
											value = "{\"data\":{\"message\":\"登录上下文无效\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【wechat.openkf.messagereply.get】\",\"status_code\":500,"
													+ "\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）。方法内 JWT 缺陷走嵌入 422 非 401。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatAuthFailDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized-dingo",
												value =
															"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid"
															+ " authorization header.\",\"status_code\":401}}"))),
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
	@Activated(routeAlias = "wechat.openkf.messagereply.get")
	@GetMapping(value = "/openkf/reply", name = "多客服回复查询", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> getOpenKfReply() {
		HttpServletRequest request =
				((ServletRequestAttributes) RequestContextHolder.currentRequestAttributes()).getRequest();
		Object attr = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (!(attr instanceof Map<?, ?> map)) {
			throw new BadRequestException("登录上下文无效");
		}
		Object rawAppid = map.get("authorizer_appid");
		String authorizerAppId = (rawAppid == null) ? null : String.valueOf(rawAppid);
		boolean status = openKfReplyService.getOpenKfReply(authorizerAppId);
		Map<String, Object> data = new LinkedHashMap<>();
		data.put("isOpenKfReply", status);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "多客服回复设置",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性非 Map → **BadRe"
					+ "quest「登录上下文无效」→ 嵌入 422**；appid=JWT authorizer_appid String.valueOf 不 trim）。**@FlexibleBo"
					+ "dy(required=false) Map**：body 键 isOpenKfReply 优先（含 null），否则 query/表单参数 trim；JSON body 非法"
					+ " → 真实 400「请求体格式错误」。appid 空白 → **嵌入 400**「当前账号未绑定公众号或小程序，请先授权绑定」。isOpenKfReply：Boolean tr"
					+ "ue 或字符串「true」→ 开启；**开启且微信客服列表为空 → 422「不存在客服人员，请先添加客服后再开启」**；存储 String.valueOf 原样（null → "
					+ "「false」），查询侧仅「true」算开启。副作用：微信 getkflist+在线列表只读校验 + Redis SET transfer:{sha1(appid+set_op"
					+ "en_kf_reply)}。成功为标准 ApiResult {code:200,msg:success,data:{isOpenKfReply}}（恒 1 键，**回显入参原值"
					+ "**，null → 「false」）。POST 触发类级 @ShopLog；produces=application/json。@Activated(wechat.openkf"
					+ ".messagereply.set) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）"
					+ "。",
			operationId = "wechat.openkf.messagereply.set",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "body 键 isOpenKfReply 优先，否则 query/表单参数；可缺省（存 false）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = WechatOpenKfReplySetBodyDoc.class),
											examples =
													@ExampleObject(
															name = "set-body",
															summary = "开启多客服回复",
															value = "{\"isOpenKfReply\":true}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data={isOpenKfReply}（回显入参；null → 「false」）。"
						+ "参数/业务失败：data.status_code=422（无客服/微信列表失败）或 400（未绑定）。@Activated 失败：data.status_code=500 + "
						+ "code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													WechatOpenKfReplySetSuccessEnvelopeDoc.class,
													WechatOpenKfReplySetBizFailEnvelopeDoc.class,
													WechatOpenKfReplySetActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "开启成功（回显 true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"isOpenKfReply\":true}}"),
									@ExampleObject(
											name = "success-default",
											summary = "缺省（回显字符串 false）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"isOpenKfReply\":\"false\"}}"),
									@ExampleObject(
											name = "fail-no-kf",
											summary = "无客服（嵌入 422）",
											value = "{\"data\":{\"message\":\"不存在客服人员，请先添加客服后再开启\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【wechat.openkf.messagereply.set】\",\"status_code\":500,"
													+ "\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "400",
				description = "真实 HTTP 400：JSON body 非法 JSON（readValue 失败）→ {code:400,msg:\"请求体格式错误\"}。",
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
						"真实 HTTP 401：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）。方法内 JWT 缺陷走嵌入 422 非 401。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatAuthFailDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized-dingo",
												value =
															"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid"
															+ " authorization header.\",\"status_code\":401}}"))),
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；客服列表 WxErrorException → IllegalStateException 走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "wechat.openkf.messagereply.set")
	@PostMapping(value = "/openkf/reply", name = "多客服回复设置", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> setOpenKfReply(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Object attr = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (!(attr instanceof Map<?, ?> map)) {
			throw new BadRequestException("登录上下文无效");
		}
		Object rawAppid = map.get("authorizer_appid");
		String authorizerAppId = (rawAppid == null) ? null : String.valueOf(rawAppid);
		Object raw = resolveOpenKfReplyField(request, body);
		Object echo = (raw == null) ? "false" : raw;
		openKfReplyService.setOpenKfReply(authorizerAppId, echo);
		Map<String, Object> data = new LinkedHashMap<>();
		data.put("isOpenKfReply", echo);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "关注回复查询",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性非 Map → **BadRe"
					+ "quest「登录上下文无效」→ 嵌入 422**；appid=JWT authorizer_appid String.valueOf **不 trim**，代码原样）。无 qu"
					+ "ery/path/body 入参（request 经 RequestContextHolder）。读 Redis subscribeReply:{sha1(appid+mess"
					+ "age_subscribe_autoreply_info)}（缺失/非法 JSON → 默认）。reply_content PHP 真值（null 视为 []）命中 → {re"
					+ "ply_type,reply_content}：text/image 字符串；voice/news {content,media_id}（**调微信永久素材**；appid 空"
					+ "白 → 422「当前账号未绑定公众号，请先绑定公众号」）；其他 → []。未配置/无效 → **{reply_content:空串,reply_type:news}（conte"
					+ "nt 在前）**。成功为标准 ApiResult {code:200,msg:success,data}（恒 2 键）。类级 @ShopLog；produces=applica"
					+ "tion/json。@Activated(wechat.subscribe.messagereply.get) 失败 → HTTP 200 + data.status_code"
					+ "=500 + data.code（400500/400002/42014）。",
			operationId = "wechat.subscribe.messagereply.get")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 2 键（命中 reply_type 在前；未配置 content 空串"
						+ "在前+news）。参数/业务失败：data.status_code=422（登录上下文无效 / 未绑定公众号）。@Activated 失败：data.status_code=5"
						+ "00 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													WechatSubscribeReplySuccessEnvelopeDoc.class,
													WechatSubscribeReplyBizFailEnvelopeDoc.class,
													WechatSubscribeReplyActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-text",
											summary = "文本关注回复",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"reply_type\":\"text\",\"reply_content\":\"欢迎关注！\"}}"),
									@ExampleObject(
											name = "success-default",
											summary = "未配置（content 空串在前 + news）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"reply_content\":\"\",\"reply_type\":\"news\"}}"),
									@ExampleObject(
											name = "fail-unbound",
											summary = "未绑定公众号（嵌入 422）",
											value = "{\"data\":{\"message\":\"当前账号未绑定公众号，请先绑定公众号\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【wechat.subscribe.messagereply.get】\",\"status_code\":50"
													+ "0,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）。方法内 JWT 缺陷走嵌入 422 非 401。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatAuthFailDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized-dingo",
												value =
															"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid"
															+ " authorization header.\",\"status_code\":401}}"))),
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；Redis/微信素材接口异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "wechat.subscribe.messagereply.get")
	@GetMapping(value = "/subscribe/reply", name = "关注回复查询", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> getSubscribeReply() {
		HttpServletRequest request =
				((ServletRequestAttributes) RequestContextHolder.currentRequestAttributes()).getRequest();
		Object attr = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (!(attr instanceof Map<?, ?> map)) {
			throw new BadRequestException("登录上下文无效");
		}
		Object rawAppid = map.get("authorizer_appid");
		String authorizerAppId = (rawAppid == null) ? null : String.valueOf(rawAppid);
		Map<String, Object> body = subscribeReplyQueryService.getSubscribeReply(authorizerAppId);
		return ResponseEntity.ok(ApiResult.ok(body));
	}

	@Operation(
			summary = "关注回复设置",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性非 Map → **BadRe"
					+ "quest「登录上下文无效」→ 嵌入 422**；appid=JWT authorizer_appid String.valueOf **不 trim**，代码原样）。**@F"
					+ "lexibleBody(required=false) Map**：resolveSubscribeReplyField body 键优先（含 null），否则 query/表"
					+ "单参数 trim；JSON body 非法 → 真实 400「请求体格式错误」。reply_type/reply_content **无校验原样存**（任意类型含 null；查"
					+ "询侧 text/image 字符串、voice/news 素材包装、其他 []）。副作用：Redis SET subscribeReply:{sha1(appid+messag"
					+ "e_subscribe_autoreply_info)}（{reply_type,reply_content} JSON，无 TTL，无 DB 写入；序列化失败 → 真实 50"
					+ "0）。成功为标准 ApiResult {code:200,msg:success,data:{status:true}}（恒 1 键）。POST 触发类级 @ShopLog；p"
					+ "roduces=application/json。@Activated(wechat.subscribe.messagereply.set) 失败 → HTTP 200 + d"
					+ "ata.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "wechat.subscribe.messagereply.set",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "body 键优先（含 null），否则 query/表单参数 trim；可缺省（存 null 值）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = WechatSubscribeReplySetBodyDoc.class),
											examples =
													@ExampleObject(
															name = "set-body",
															summary = "设置文本关注回复",
															value = "{\"reply_type\":\"text\",\"reply_content\":\"欢迎关注！\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data={status:true}。参数失败：data.status_code=4"
						+ "22（登录上下文无效）。@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													WechatSubscribeReplySetSuccessEnvelopeDoc.class,
													WechatSubscribeReplySetBizFailEnvelopeDoc.class,
													WechatSubscribeReplySetActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "保存成功（status=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-context",
											summary = "登录上下文无效（嵌入 422）",
											value = "{\"data\":{\"message\":\"登录上下文无效\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【wechat.subscribe.messagereply.set】\",\"status_code\":50"
													+ "0,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "400",
				description = "真实 HTTP 400：JSON body 非法 JSON（readValue 失败）→ {code:400,msg:\"请求体格式错误\"}。",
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
						"真实 HTTP 401：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）。方法内 JWT 缺陷走嵌入 422 非 401。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatAuthFailDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized-dingo",
												value =
															"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid"
															+ " authorization header.\",\"status_code\":401}}"))),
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；Redis/序列化异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "wechat.subscribe.messagereply.set")
	@PostMapping(value = "/subscribe/reply", name = "关注回复设置", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> setSubscribeReply(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Object attr = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (!(attr instanceof Map<?, ?> map)) {
			throw new BadRequestException("登录上下文无效");
		}
		Object rawAppid = map.get("authorizer_appid");
		String authorizerAppId = (rawAppid == null) ? null : String.valueOf(rawAppid);
		Object replyType = resolveSubscribeReplyField(request, body, "reply_type");
		Object replyContent = resolveSubscribeReplyField(request, body, "reply_content");
		subscribeReplyRedisService.setSubscribeReply(authorizerAppId, replyType, replyContent);
		Map<String, Object> data = new LinkedHashMap<>();
		data.put("status", Boolean.TRUE);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	private static Object resolveSubscribeReplyField(HttpServletRequest request, Map<String, Object> body, String name) {
		if (body != null && body.containsKey(name)) {
			return body.get(name);
		}
		if (request.getParameterMap().containsKey(name)) {
			String raw = request.getParameter(name);
			return (raw == null) ? "" : raw.trim();
		}
		return null;
	}

	private static Object resolveOpenKfReplyField(HttpServletRequest request, Map<String, Object> body) {
		if (body != null && body.containsKey("isOpenKfReply")) {
			return body.get("isOpenKfReply");
		}
		if (request.getParameterMap().containsKey("isOpenKfReply")) {
			String raw = request.getParameter("isOpenKfReply");
			return (raw == null) ? "" : raw.trim();
		}
		return null;
	}

	private static Object resolveKeywordReplyField(HttpServletRequest request, Map<String, Object> body, String name) {
		if (body != null && body.containsKey(name)) {
			return body.get(name);
		}
		if (request.getParameterMap().containsKey(name)) {
			String raw = request.getParameter(name);
			return (raw == null) ? "" : raw.trim();
		}
		return null;
	}

	private static Object resolveKeywordReplyRaw(HttpServletRequest request, Map<String, Object> body) {
		if (body != null && body.containsKey("keywords_rule")) {
			return body.get("keywords_rule");
		}
		if (request.getParameterMap().containsKey("keywords_rule")) {
			return request.getParameter("keywords_rule");
		}
		return null;
	}
}
