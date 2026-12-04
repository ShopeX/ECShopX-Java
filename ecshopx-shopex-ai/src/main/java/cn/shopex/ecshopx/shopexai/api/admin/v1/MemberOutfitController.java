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

package cn.shopex.ecshopx.shopexai.api.admin.v1;

import cn.shopex.ecshopx.common.annotation.AdminAuth;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import cn.shopex.ecshopx.shopexai.api.admin.v1.doc.ShopexAiAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.shopexai.api.admin.v1.doc.ShopexAiForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.shopexai.api.admin.v1.doc.ShopexAiServerErrorEnvelopeDoc;

@AdminAuth
@Tag(name = "管理端-会员穿搭", description = "AI 模特/穿搭日志（shopex-ai member outfit；当前为占位实现）")
@RestController("shopexAiMemberOutfitAdminV1")
@RequestMapping("/api/v1/member/outfit")
public class MemberOutfitController {

	@Operation(
			summary = "创建模特",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）。"
							+ "**占位实现：方法直接返回 HTTP 200 空响应体（ResponseEntity<Void>），无任何入参（不读取 body/query）、无 data/信封、无副作用**；"
							+ "无 @DingoResponse/@Activated/@ShopLog。",
			operationId = "shopexai.member.outfit.model.create")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description = "HTTP 200，**空响应体**（占位实现，无 JSON 内容）。"),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401（AdminAuth 拦截器 writeUnauthorized）：缺失/非法 Bearer → 固定英文句；"
								+ "token 过期/校验失败 → 「登录验证错误」；Dingo {data:{message,status_code:401}}（无 code 键）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = ShopexAiAuthFailDingoEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "unauthorized-dingo",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-expired",
											value = "{\"data\":{\"message\":\"登录验证错误\",\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 抛 ResourceException →"
								+ " 标准 ApiResult {code:403,msg:异常文案}（NON_NULL，data 省略；空文案时「未登录」）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = ShopexAiForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"用户信息错误，checkUserAuth\"}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案（占位方法本身无异常路径）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = ShopexAiServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@PostMapping(value = "/model", name = "创建模特")
	public ResponseEntity<Void> createModel() {
		return ResponseEntity.ok().build();
	}

	@Operation(
			summary = "更新模特",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）。"
							+ "**占位实现：路径参数 id 仅绑定不读取，不读取 body，方法直接返回 HTTP 200 空响应体（ResponseEntity<Void>），无 data/信封、无副作用**；"
							+ "无 @DingoResponse/@Activated/@ShopLog。",
			operationId = "shopexai.member.outfit.model.update",
			parameters = {
				@Parameter(name = "id", in = ParameterIn.PATH, required = true,
						description = "模特ID（路径参数；**占位实现不读取、不校验**，任意值均返回 200 空体）",
						example = "1", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description = "HTTP 200，**空响应体**（占位实现，无 JSON 内容）。"),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401（AdminAuth 拦截器 writeUnauthorized）：缺失/非法 Bearer → 固定英文句；"
								+ "token 过期/校验失败 → 「登录验证错误」；Dingo {data:{message,status_code:401}}（无 code 键）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = ShopexAiAuthFailDingoEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "unauthorized-dingo",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-expired",
											value = "{\"data\":{\"message\":\"登录验证错误\",\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 抛 ResourceException →"
								+ " 标准 ApiResult {code:403,msg:异常文案}（NON_NULL，data 省略；空文案时「未登录」）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = ShopexAiForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"用户信息错误，checkUserAuth\"}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案（占位方法本身无异常路径）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = ShopexAiServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@PutMapping(value = "/model/{id}", name = "更新模特")
	public ResponseEntity<Void> updateModel(@Parameter(hidden = true) @PathVariable("id") String id) {
		return ResponseEntity.ok().build();
	}

	@Operation(
			summary = "删除模特",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）。"
							+ "**占位实现：路径参数 id 仅绑定不读取，方法直接返回 HTTP 200 空响应体（ResponseEntity<Void>），无 data/信封、无副作用**；"
							+ "无 @DingoResponse/@Activated/@ShopLog。",
			operationId = "shopexai.member.outfit.model.delete",
			parameters = {
				@Parameter(name = "id", in = ParameterIn.PATH, required = true,
						description = "模特ID（路径参数；**占位实现不读取、不校验**，任意值均返回 200 空体）",
						example = "1", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description = "HTTP 200，**空响应体**（占位实现，无 JSON 内容）。"),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401（AdminAuth 拦截器 writeUnauthorized）：缺失/非法 Bearer → 固定英文句；"
								+ "token 过期/校验失败 → 「登录验证错误」；Dingo {data:{message,status_code:401}}（无 code 键）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = ShopexAiAuthFailDingoEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "unauthorized-dingo",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-expired",
											value = "{\"data\":{\"message\":\"登录验证错误\",\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 抛 ResourceException →"
								+ " 标准 ApiResult {code:403,msg:异常文案}（NON_NULL，data 省略；空文案时「未登录」）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = ShopexAiForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"用户信息错误，checkUserAuth\"}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案（占位方法本身无异常路径）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = ShopexAiServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@DeleteMapping(value = "/model/{id}", name = "删除模特")
	public ResponseEntity<Void> deleteModel(@Parameter(hidden = true) @PathVariable("id") String id) {
		return ResponseEntity.ok().build();
	}

	@Operation(
			summary = "模特列表",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）。"
							+ "**占位实现：方法直接返回 HTTP 200 空响应体（ResponseEntity<Void>），无任何入参、无 data/信封、无副作用**；"
							+ "无 @DingoResponse/@Activated/@ShopLog。",
			operationId = "shopexai.member.outfit.models")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description = "HTTP 200，**空响应体**（占位实现，无 JSON 内容）。"),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401（AdminAuth 拦截器 writeUnauthorized）：缺失/非法 Bearer → 固定英文句；"
								+ "token 过期/校验失败 → 「登录验证错误」；Dingo {data:{message,status_code:401}}（无 code 键）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = ShopexAiAuthFailDingoEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "unauthorized-dingo",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-expired",
											value = "{\"data\":{\"message\":\"登录验证错误\",\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 抛 ResourceException →"
								+ " 标准 ApiResult {code:403,msg:异常文案}（NON_NULL，data 省略；空文案时「未登录」）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = ShopexAiForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"用户信息错误，checkUserAuth\"}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案（占位方法本身无异常路径）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = ShopexAiServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@GetMapping(value = "/models", name = "模特列表")
	public ResponseEntity<Void> getModels() {
		return ResponseEntity.ok().build();
	}

	@Operation(
			summary = "穿搭日志",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）。"
							+ "**占位实现：方法直接返回 HTTP 200 空响应体（ResponseEntity<Void>），无任何入参、无 data/信封、无副作用**；"
							+ "无 @DingoResponse/@Activated/@ShopLog。成功响应无 Content-Type 负载（空 body）。",
			operationId = "shopexai.member.outfit.logs")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description = "HTTP 200，**空响应体**（占位实现，无 JSON 内容）。"),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401（AdminAuth 拦截器 writeUnauthorized）：缺失/非法 Bearer → 固定英文句；"
								+ "token 过期/校验失败 → 「登录验证错误」；Dingo {data:{message,status_code:401}}（无 code 键）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = ShopexAiAuthFailDingoEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "unauthorized-dingo",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-expired",
											value = "{\"data\":{\"message\":\"登录验证错误\",\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 抛 ResourceException →"
								+ " 标准 ApiResult {code:403,msg:异常文案}（NON_NULL，data 省略；空文案时「未登录」）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = ShopexAiForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"用户信息错误，checkUserAuth\"}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案（占位方法本身无异常路径）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = ShopexAiServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@GetMapping(value = "/logs", name = "穿搭日志")
	public ResponseEntity<Void> getLogs() {
		return ResponseEntity.ok().build();
	}
}
