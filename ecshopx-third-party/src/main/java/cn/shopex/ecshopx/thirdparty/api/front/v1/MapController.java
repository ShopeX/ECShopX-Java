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

package cn.shopex.ecshopx.thirdparty.api.front.v1;

import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.FrontNoAuth;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.H5FrontAuthAttributes;
import cn.shopex.ecshopx.thirdparty.api.front.v1.doc.ThirdPartyFrontMapKeyBizFailEnvelopeDoc;
import cn.shopex.ecshopx.thirdparty.api.front.v1.doc.ThirdPartyFrontMapKeySuccessEnvelopeDoc;
import cn.shopex.ecshopx.thirdparty.api.front.v1.doc.ThirdPartyFrontServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.thirdparty.api.front.v1.doc.ThirdPartyFrontUnauthorized401EnvelopeDoc;
import cn.shopex.ecshopx.thirdparty.service.map.MapFrontKeyService;
import jakarta.servlet.http.HttpServletRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;

import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "H5-第三方地图", description = "H5/wxapp 第三方地图 Key 查询")
@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_400,
		unauthorized = true,
		notFound = false)
@FrontNoAuth
@RestController("thirdPartyFrontV1Map")
@RequestMapping("/api/v1/h5app/wxapp/third_party/map")
public class MapController {

	private static final String MSG_H5_COMPANY_UNAUTHORIZED = "无权访问该API,非法访问！";

	private final MapFrontKeyService mapFrontKeyService;

	public MapController(MapFrontKeyService mapFrontKeyService) {
		this.mapFrontKeyService = mapFrontKeyService;
	}

	@Operation(
			summary = "地图Key",
			description =
					"鉴权面：**类级 @FrontNoAuth → security=[]**（匿名可访问）。"
							+ "**company 上下文必需**：H5_COMPANY_ID 缺失/空白/非数字/≤0 → **真实 401**（固定英文文案）。无 body。"
							+ "**type 缺省 amap，且只影响 Redis 缓存键名**（third_party_map_{type}，TTL 60s）；"
							+ "**实际加载恒为高德 amap**：本公司 type=amap 中 id 最大的一行 → 否则 is_default=true 的一行 → "
							+ "否则用服务端 amap 配置（app_key 与 app_secret 均非空）**新建一条默认记录**后返回。"
							+ "**成功为标准 ApiResult，data 恒 3 键 {type,key,is_default}**（key 取配置 app_key，"
							+ "is_default 为 **0/1 整数**）；**无可用配置时三键均为 null**。"
							+ "缓存层 Redis 异常 → 嵌入 422「地图配置缓存服务异常，请稍后重试」。"
							+ "**副作用**：Redis 防击穿缓存读写；**无默认配置且服务端 amap 配置齐备时会 INSERT 一条 map_config**。",
			operationId = "h5app.wxapp.third_party.map.key",
			parameters = {
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "type", required = false,
						description = "地图类型（缺省 amap；**仅用于拼缓存键，不改变实际加载的 amap 配置**）",
						example = "amap", schema = @Schema(type = "string", defaultValue = "amap"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult，data 恒 3 键（无配置时全 null）。"
								+ "失败同 200：{data:{message,status_code:422}}（缓存服务异常）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									ThirdPartyFrontMapKeySuccessEnvelopeDoc.class,
									ThirdPartyFrontMapKeyBizFailEnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "命中高德配置",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"type\":\"amap\","
															+ "\"key\":\"0123456789abcdef\",\"is_default\":1}}"),
									@ExampleObject(
											name = "success-no-config",
											summary = "无配置且服务端 amap 配置缺失（**三键 null**）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"type\":null,"
															+ "\"key\":null,\"is_default\":null}}"),
									@ExampleObject(
											name = "fail-cache",
											summary = "Redis 异常（嵌入 422）",
											value = "{\"data\":{\"message\":\"地图配置缓存服务异常，请稍后重试\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：company 上下文缺失/非数字/≤0 → "
								+ "Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = ThirdPartyFrontUnauthorized401EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "no-company",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案；缓存层 IllegalStateException 亦走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = ThirdPartyFrontServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@SecurityRequirements
	@GetMapping(value = "/key", name = "地图Key")
	public ResponseEntity<ApiResult<Map<String, Object>>> get(
			@Parameter(hidden = true) HttpServletRequest request,
			@RequestParam(value = "type", required = false) String type) {
		Object companyAttr = request.getAttribute(H5FrontAuthAttributes.H5_COMPANY_ID);
		long companyId;
		if (companyAttr instanceof Number n) {
			companyId = n.longValue();
		} else if (companyAttr instanceof String s && StringUtils.hasText(s)) {
			try {
				companyId = Long.parseLong(s.trim());
			} catch (NumberFormatException e) {
				throw new UnauthorizedException(MSG_H5_COMPANY_UNAUTHORIZED);
			}
		} else {
			throw new UnauthorizedException(MSG_H5_COMPANY_UNAUTHORIZED);
		}
		if (companyId <= 0L) {
			throw new UnauthorizedException(MSG_H5_COMPANY_UNAUTHORIZED);
		}

		String typeParam = (type == null || type.isBlank()) ? "amap" : type.trim();
		Map<String, Object> body = mapFrontKeyService.get(companyId, typeParam);
		return ResponseEntity.ok(ApiResult.ok(body));
	}
}
