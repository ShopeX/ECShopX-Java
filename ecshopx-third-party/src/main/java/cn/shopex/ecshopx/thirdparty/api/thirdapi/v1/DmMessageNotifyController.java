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

package cn.shopex.ecshopx.thirdparty.api.thirdapi.v1;

import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.Activated;
import cn.shopex.ecshopx.common.annotation.ShopLog;
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.thirdparty.api.thirdapi.v1.doc.ThirdPartyDmMessageNotifyBizFailEnvelopeDoc;
import cn.shopex.ecshopx.thirdparty.api.thirdapi.v1.doc.ThirdPartyDmMessageNotifyBodyDoc;
import cn.shopex.ecshopx.thirdparty.api.thirdapi.v1.doc.ThirdPartyDmMessageNotifySuccessEnvelopeDoc;
import cn.shopex.ecshopx.thirdparty.api.thirdapi.v1.doc.ThirdPartyOperatorFilter401EnvelopeDoc;
import cn.shopex.ecshopx.thirdparty.api.v1.doc.ThirdPartySaasCertParamTypeMismatch400Doc;
import cn.shopex.ecshopx.thirdparty.api.v1.doc.ThirdPartySaasCertServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.thirdparty.service.dm.DmMessageNotifyWebhookService;
import cn.shopex.ecshopx.thirdparty.web.ThirdPartyHttpInputMerge;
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
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_422,
		unauthorized = true,
		notFound = false)
@Tag(name = "第三方-达摩消息回调", description = "达摩消息订阅回调（卡模板创建/修改/删除同步）")
@ShopLog
@RestController("thirdPartyDmMessageNotifyThirdApiV1")
@RequestMapping("/api/v1")
public class DmMessageNotifyController {

	private final DmMessageNotifyWebhookService dmMessageNotifyWebhookService;

	public DmMessageNotifyController(DmMessageNotifyWebhookService dmMessageNotifyWebhookService) {
		this.dmMessageNotifyWebhookService = dmMessageNotifyWebhookService;
	}

	@Operation(
			summary = "达摩消息订阅回调 messageNotify",
			description =
					"鉴权面：**第三方回调，业务侧签名校验当前为占位实现（不实际校验）**；"
							+ "但 `OperatorJwtAuthenticationFilter.shouldNotFilter` **未豁免本路径**，"
							+ "运行期无 Authorization: Bearer 时**先返回真实 401**（见 401 响应）。"
							+ "类级 `@ShopLog`、方法级 `@Activated(routeAlias=\"third.dm.messageNotify\")`；"
							+ "`api.thirdapi` 包不属任何 springdoc 分组，仅出现在默认规格 `/v3/api-docs`。"
							+ "**companyId 取自路径且为租户权威**（≤0 → 嵌入 422「companyId must be positive」；"
							+ "非数字 → 真实 400 标准 ApiResult）。"
							+ "**合并规则**：JSON 下 **body 覆盖同名 query/form**；非 JSON 只用 body（为空回落参数表）。"
							+ "**topic 取值顺序** topic→Topic→msg_type→MsgType；**event** event→Event→msg_event→MsgEvent→msg_Event。"
							+ "**归一化**：sync_card_template_* 大小写不敏感；**topic=card + event=cardTemplateModify/Delete** "
							+ "归一为对应 sync_*；**cardTemplateCreate 不在归一化内 → 走 noop**。"
							+ "**非卡模板同步主题直接返回 {status:true,noop:true}**（不写库）。"
							+ "内层卡字段提取：content（对象或 JSON 字符串）→ postdata（对象）→ 剔除信封键后的其余键；"
							+ "**content 非法 JSON → 嵌入 422**；随后强制 company_id 并补默认值"
							+ "（card_type=normal、coupon_type=cash、title=dm-template、color=Color010、"
							+ "date_type=DATE_TYPE_FIX_TIME_RANGE、begin_date/end_date=0、distributor_id=[]）。"
							+ "authorizer_appid：**body 优先，回落 Authorizer-Appid 头**，再缺为空串。"
							+ "**成功外层只有 data 一个键**：create/modify → **72 键标准卡行 + status:true**；"
							+ "delete → {card_id,company_id,status:true}；缺 card_id 或本地无该卡 → "
							+ "{status:true,noop:true,company_id}。"
							+ "**副作用**：create/modify 写 kaquan_discount_cards 与关联商品/多语言，"
							+ "**事务提交后投递券新增/编辑事件**；delete 走删除门面。",
			operationId = "third.dm.messageNotify",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "达摩消息信封（topic/event + content/postdata；卡字段也可平铺）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = ThirdPartyDmMessageNotifyBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "create",
														value = "{\"topic\":\"sync_card_template_create\","
																+ "\"content\":{\"title\":\"门店满减券\",\"coupon_type\":\"cash\"},"
																+ "\"authorizer_appid\":\"wx1234567890abcdef\"}"),
												@ExampleObject(
														name = "card-event-modify",
														summary = "拆分信封（topic=card + event 归一化）",
														value = "{\"topic\":\"card\",\"event\":\"cardTemplateModify\","
																+ "\"content\":\"{\\\"card_id\\\":88,\\\"title\\\":\\\"新标题\\\"}\"}")
											})),
			parameters = {
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.PATH, name = "companyId", required = true,
						description = "公司 ID（**long 绑定，租户权威**；≤0 → 嵌入 422；非数字 → 真实 400）",
						example = "38", schema = @Schema(type = "integer", format = "int64")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "topic", required = false,
						description = "消息主题（**JSON 请求下被 body 覆盖**）",
						example = "sync_card_template_create", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "event", required = false,
						description = "事件名（**JSON 请求下被 body 覆盖**；topic=card 时用于归一化）",
						example = "cardTemplateModify", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "authorizer_appid", required = false,
						description = "授权方 appid（**JSON 请求下被 body 覆盖**；均缺失时回落 Authorizer-Appid 头）",
						example = "wx1234567890abcdef", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.HEADER, name = "Authorizer-Appid", required = false,
						description = "授权方 appid 头（**仅当合并入参无 authorizer_appid 时使用**）",
						example = "wx1234567890abcdef", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.HEADER, name = "Authorization", required = false,
						description = "**运行期实际需要**：运营 JWT `Bearer {token}`（过滤器未豁免本路径）",
						example = "Bearer eyJhbGciOiJIUzI1NiJ9.e30.signature", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。**外层只有 data**：卡行（72 键 + status）/ 删除结果 / noop 对象；"
								+ "业务失败同 200：{data:{message,status_code:422}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									ThirdPartyDmMessageNotifySuccessEnvelopeDoc.class,
									ThirdPartyDmMessageNotifyBizFailEnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "created",
											summary = "创建成功（节选卡行键）",
											value = "{\"data\":{\"card_id\":88,\"company_id\":38,"
													+ "\"card_type\":\"normal\",\"coupon_type\":\"cash\","
													+ "\"title\":\"门店满减券\",\"color\":\"Color010\","
													+ "\"begin_time\":0,\"end_time\":0,\"tag_ids\":[],"
													+ "\"status\":true}}"),
									@ExampleObject(
											name = "deleted",
											summary = "删除成功",
											value = "{\"data\":{\"card_id\":88,\"company_id\":38,\"status\":true}}"),
									@ExampleObject(
											name = "noop-topic",
											summary = "非卡模板同步主题（忽略）",
											value = "{\"data\":{\"status\":true,\"noop\":true}}"),
									@ExampleObject(
											name = "noop-missing-card",
											summary = "modify/delete 缺 card_id 或本地无该卡",
											value = "{\"data\":{\"noop\":true,\"company_id\":38,\"status\":true}}"),
									@ExampleObject(
											name = "fail-company",
											summary = "companyId 非正（嵌入 422）",
											value = "{\"data\":{\"message\":\"companyId must be positive\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "400",
				description =
						"真实 HTTP 400（标准 ApiResult）：路径 companyId 为 long 绑定，"
								+ "传非数字 → {code:400,msg:\"参数类型错误: companyId\"}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = ThirdPartySaasCertParamTypeMismatch400Doc.class),
								examples =
										@ExampleObject(
												name = "type-mismatch",
												value = "{\"code\":400,\"msg\":\"参数类型错误: companyId\"}"))),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401（**运营 JWT 过滤器直写，先于业务处理**）："
								+ "{data:{message,status_code:401}}，无 code 字段。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = ThirdPartyOperatorFilter401EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "missing-bearer",
												value = "{\"data\":{\"message\":\"Failed to authenticate because of bad credentials "
														+ "or an invalid authorization header.\",\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = ThirdPartySaasCertServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "third.dm.messageNotify")
	@PostMapping(value = "/third/dm/messageNotify/{companyId}", name = "达摩消息订阅回调 messageNotify")
	public ResponseEntity<Map<String, Object>> messageNotify(
			@PathVariable("companyId") long companyId,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body,
			@Parameter(hidden = true) HttpServletRequest request) {
		if (companyId <= 0) {
			throw new BadRequestException("companyId must be positive");
		}
		Map<String, Object> merged = ThirdPartyHttpInputMerge.mergeJsonLikeBodyWithQuery(request, body);
		Map<String, Object> data = dmMessageNotifyWebhookService.handle(companyId, merged, request);
		LinkedHashMap<String, Object> wrapped = new LinkedHashMap<>();
		wrapped.put("data", data);
		return ResponseEntity.ok(wrapped);
	}
}
