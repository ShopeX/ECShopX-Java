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

package cn.shopex.ecshopx.datacube.api.front.v1;

import cn.shopex.ecshopx.common.annotation.FrontNoAuth;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.common.web.H5FrontAuthAttributes;
import cn.shopex.ecshopx.datacube.service.TrackViewNumService;
import cn.shopex.ecshopx.datacube.web.TrackFlexibleInputMerge;
import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;
import cn.shopex.ecshopx.datacube.api.front.v1.doc.DatacubeTrackViewNumBodyDoc;
import cn.shopex.ecshopx.datacube.api.front.v1.doc.DatacubeTrackViewNumSuccessEnvelopeDoc;
import cn.shopex.ecshopx.datacube.api.front.v1.doc.DatacubeTrackAnon401EnvelopeDoc;
import cn.shopex.ecshopx.datacube.api.front.v1.doc.DatacubeFrontServerErrorEnvelopeDoc;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@FrontNoAuth
@Tag(name = "H5-浏览统计", description = "页面浏览 PV/UV 上报（datacube track front，公开）")
@RestController("datacubeFrontV1Track")
@RequestMapping("/api/v1/h5app")
public class TrackController {

	private final TrackViewNumService trackViewNumService;

	public TrackController(TrackViewNumService trackViewNumService) {
		this.trackViewNumService = trackViewNumService;
	}

	@Operation(
			summary = "统计浏览人数",
			description =
					"鉴权面 front 公开（类级 @FrontNoAuth，security=[]）：有效 H5 Bearer JWT 直接取 company_id（不校验 disabled）；否则匿名链 "
					+ "appid(query 优先/header authorizer-appid，wx 前缀查微信授权、否则支付宝小程序) → 非 saas 固定 system-companys-id / "
					+ "saas 主租户 → query company_id → Origin 域名；全失败 → **真实 401 标准 ApiResult 原文「无权访问该API,非法访问！」**"
					+ "（类无 @DingoResponse）。**双通道**：JSON CT → query 非空首值 + body putAll 覆盖（body 优先）；非 JSON CT body=null"
					+ " → query+form 折叠（[] 后缀/多值成数组，scalarString 取首元素）。@FlexibleBody required=false：非法 JSON/空体被吞（null"
					+ " 回落 query/form），无「请求体不能为空」分支。三键 monitor_id/source_id/open_id toString+trim。**恒成功 {code:200,data:"
					+ "{status:true}}**：company_id≤0、id 非正整数、monitor/source 非本租户已注册（ECX-10920 防刷）均静默丢弃仍返回 true。"
					+ "副作用：注册实体命中时 Redis HINCRBY PV（datecube_tracklog:viewnum:{cid}|{monitor}:page_view:{source}，field=服务器时区"
					+ " yyyyMMdd）；bloom（uv_bloom_filter:{monitor}:{source}，open_id 空串也去重）判新 → HINCRBY UV；wechat_users 命中 → "
					+ "HINCRBY 会员访客。无业务 400/422。",
			operationId = "h5app.wxapp.track.viewnum",
			parameters = {
				@Parameter(name = "appid", in = ParameterIn.QUERY,
						description = "鉴权隐含：小程序 appid（匿名租户解析第一优先；wx 前缀查微信授权，否则支付宝小程序；解析失败 → 401。等价 header authorizer-appid）",
						schema = @Schema(type = "string")),
				@Parameter(name = "company_id", in = ParameterIn.QUERY,
						description = "鉴权隐含：企业 id（匿名链第三优先，正整数生效）", example = "11", schema = @Schema(type = "string")),
				@Parameter(name = "monitor_id", in = ParameterIn.QUERY,
						description = "监测点 id（双通道：JSON body 同名键优先；非正整数/非本租户注册 → 静默不计数）", example = "77", schema = @Schema(type = "string")),
				@Parameter(name = "source_id", in = ParameterIn.QUERY,
						description = "来源 id（双通道：JSON body 同名键优先；非正整数/非本租户注册 → 静默不计数）", example = "5", schema = @Schema(type = "string")),
				@Parameter(name = "open_id", in = ParameterIn.QUERY,
						description = "微信 open_id（双通道：JSON body 同名键优先；UV 去重键，缺省空串；匿名鉴权 claims 也读取 query open_id）", example = "open-1", schema = @Schema(type = "string")),
				@Parameter(name = "union_id", in = ParameterIn.QUERY,
						description = "鉴权隐含：unionid（仅写入匿名 claims，本方法业务不读取）", schema = @Schema(type = "string")),
				@Parameter(name = "authorizer-appid", in = ParameterIn.HEADER,
						description = "鉴权隐含：appid 的 header 等价通道（query appid 优先）", schema = @Schema(type = "string"))
			},
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "JSON body 可选（required=false，非法 JSON/空体被吞回落 query/form）；三键与 query 等价、body 优先",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = DatacubeTrackViewNumBodyDoc.class),
											examples =
													@ExampleObject(
															name = "track-body",
															summary = "上报浏览（测试样例值）",
															value = "{\"monitor_id\":\"77\",\"source_id\":\"5\",\"open_id\":\"open-1\"}"))))
	@SecurityRequirements
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 **恒成功**：标准 ApiResult data={status:true}（未注册/非法 id 静默丢弃也返回 true，无业务失败分支）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = DatacubeTrackViewNumSuccessEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "success",
												value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"))),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401（FrontNoAuth 拦截器直写，类无 DingoResponse）：匿名租户解析全失败（appid 无效/未注册且无固定租户/query/Origin）→ **标准 ApiResult 原文**「无权访问该API,非法访问！」。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = DatacubeTrackAnon401EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "anon-unauthorized",
												value = "{\"code\":401,\"msg\":\"无权访问该API,非法访问！\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；Redis/DB 连接异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = DatacubeFrontServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@PostMapping(value = "/wxapp/track/viewnum", name = "统计浏览人数")
	public ResponseEntity<ApiResult<Map<String, Boolean>>> addViewNum(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Map<String, Object> merged = TrackFlexibleInputMerge.merge(request, body);
		long companyId = resolveCompanyId(request);

		String monitorRaw = scalarString(merged.get("monitor_id"));
		String sourceRaw = scalarString(merged.get("source_id"));
		String monitorId = monitorRaw == null ? "" : StringUtils.trimWhitespace(monitorRaw);
		String sourceId = sourceRaw == null ? "" : StringUtils.trimWhitespace(sourceRaw);

		Object openObj = merged.get("open_id");
		String openIdForService;
		if (openObj == null) {
			openIdForService = "";
		} else {
			String openScalar = scalarString(openObj);
			openIdForService = openScalar == null ? "" : StringUtils.trimWhitespace(openScalar);
		}

		trackViewNumService.addViewNum(companyId, monitorId, sourceId, openIdForService);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", Boolean.TRUE)));
	}

	private static long resolveCompanyId(HttpServletRequest request) {
		Object cidAttr = request.getAttribute(H5FrontAuthAttributes.H5_COMPANY_ID);
		if (cidAttr instanceof Number n) {
			return n.longValue();
		}
		if (cidAttr instanceof String s && StringUtils.hasText(s)) {
			try {
				return Long.parseLong(s.trim());
			} catch (NumberFormatException ignored) {
				return 0L;
			}
		}
		return 0L;
	}

	private static String scalarString(Object v) {
		if (v == null) {
			return null;
		}
		if (v instanceof List<?> list) {
			if (list.isEmpty()) {
				return null;
			}
			return String.valueOf(list.get(0));
		}
		return String.valueOf(v);
	}
}
