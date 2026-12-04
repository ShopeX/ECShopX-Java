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
import cn.shopex.ecshopx.shopexai.api.admin.v1.dto.GenerateOutfitRequest;
import cn.shopex.ecshopx.shopexai.api.admin.v1.dto.OutfitGenerateAcceptedResponse;
import cn.shopex.ecshopx.shopexai.api.admin.v1.dto.OutfitGenerateDirectResponse;
import cn.shopex.ecshopx.shopexai.service.OutfitAnyoneGenerateOrchestratorService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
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
import cn.shopex.ecshopx.shopexai.api.admin.v1.doc.ShopexAiOutfitGenerateBodyDoc;
import cn.shopex.ecshopx.shopexai.api.admin.v1.doc.ShopexAiOutfitGenerateAcceptedDoc;
import cn.shopex.ecshopx.shopexai.api.admin.v1.doc.ShopexAiOutfitGenerateDirectDoc;
import cn.shopex.ecshopx.shopexai.api.admin.v1.doc.ShopexAiBizFailPlainEnvelopeDoc;
import cn.shopex.ecshopx.shopexai.api.admin.v1.doc.ShopexAiValidationFailEnvelopeDoc;
import cn.shopex.ecshopx.shopexai.api.admin.v1.doc.ShopexAiBodyParseFailEnvelopeDoc;

@AdminAuth
@Tag(name = "管理端-AI穿搭生成", description = "OutfitAnyone 穿搭生成/任务状态（shopex-ai outfit）")
@RestController("shopexAiOutfitAnyoneAdminV1")
@RequestMapping("/api/v1/outfit")
public class OutfitAnyoneController {

	private final OutfitAnyoneGenerateOrchestratorService outfitAnyoneGenerateOrchestratorService;
	private final boolean useQueue;

	public OutfitAnyoneController(
			OutfitAnyoneGenerateOrchestratorService outfitAnyoneGenerateOrchestratorService,
			@Value("${shopexai.outfit.use-queue:true}") boolean useQueue) {
		this.outfitAnyoneGenerateOrchestratorService = outfitAnyoneGenerateOrchestratorService;
		this.useQueue = useQueue;
	}

	@Operation(
			summary = "穿搭生成",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）；**无 @DingoResponse**——业务失败走真实 H"
					+ "TTP 400/422 ApiResult。**控制器硬编码 companyId=1/operatorId=1/distributorId=0（不取 JWT，实现如此）**。真"
					+ "实 @RequestBody @Valid DTO（camelCase 5 键）：memberId/itemId/modelId @NotNull、topGarmentUrl "
					+ "@NotBlank（违反 → 真实 422「{field}: {message}」分号拼接；body 缺失/非法 JSON → 真实 400「请求体格式错误」）。模特 sele"
					+ "ctById **不带公司过滤**：不存在 → 400「穿搭模型不存在」；模特图空白 → 400「模特图地址无效」；日志回读失败 → 400「穿搭日志写入失败」。**响应双分支"
					+ "（shopexai.outfit.use-queue，默认 true）**：true → {request_id}（受理；副作用：INSERT member_outfit_lo"
					+ "g + Redis pending 缓存（TTL 3600s）+ ASYNC Redis slow 队列 job:89:ShopexAIBundle\\\\Jobs\\\\Ge"
					+ "nerateOutfitJob（重试 2 次间隔 3s））；false → {request_id,completed}（同步调远端 shopexai.outfit.remot"
					+ "e-url，结果/错误写缓存；**远端异常被捕获 → completed=false 仍 200**）。request_id=UUID 即结果缓存键。无 @Activated/"
					+ "@ShopLog。",
			operationId = "shopexai.outfit.generate",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = ShopexAiOutfitGenerateBodyDoc.class),
											examples =
													@ExampleObject(
															name = "generate-body",
															summary = "上装+下装生成",
													value =
													"{\"memberId\":2001,\"itemId\":3001,\"modelId\":1,\"topGarmentUrl\":\"https://cdn.example"
													+ ".com/top.jpg\",\"bottomGarmentUrl\":\"https://cdn.example.com/bottom.jpg\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。**use-queue=true（默认）：{request_id}（任务受理）**；"
								+ "use-queue=false：{request_id,completed}（同步生成；远端异常 completed=false 仍 200）。无 ApiResult 包装。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													ShopexAiOutfitGenerateAcceptedDoc.class,
													ShopexAiOutfitGenerateDirectDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "accepted",
											summary = "队列受理（默认分支）",
													value =
													"{\"request_id\":\"3f2b8c1e-9d4a-4b7e-8c2f-1a5d6e7f8a9b\"}"),
									@ExampleObject(
											name = "direct",
											summary = "直连成功（use-queue=false）",
											value = "{\"request_id\":\"3f2b8c1e-9d4a-4b7e-8c2f-1a5d6e7f8a9b\",\"completed\":true}")
								})),
		@ApiResponse(
				responseCode = "400",
				description =
						"真实 HTTP 400：业务失败（穿搭模型不存在 / 模特图地址无效 / 穿搭日志写入失败）→ {code:400,msg}；"
								+ "body 缺失/非法 JSON → {code:400,msg:\"请求体格式错误\"}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													ShopexAiBizFailPlainEnvelopeDoc.class,
													ShopexAiBodyParseFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "fail-model",
											value = "{\"code\":400,\"msg\":\"穿搭模型不存在\"}"),
									@ExampleObject(
											name = "fail-parse",
											value = "{\"code\":400,\"msg\":\"请求体格式错误\"}")
								})),
		@ApiResponse(
				responseCode = "422",
				description =
						"真实 HTTP 422（@Valid 校验失败）：{code:422,msg:\"{field}: {message}\"}（多字段分号拼接，camelCase 字段名）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = ShopexAiValidationFailEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "fail-validation",
												value = "{\"code\":422,\"msg\":\"memberId: 不能为null\"}"))),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401（AdminAuth 拦截器 writeUnauthorized）：缺失/非法 Bearer → 固定英文句；"
								+ "token 过期/校验失败 → 「登录验证错误」；Dingo {data:{message,status_code:401}}（无 code 键）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = ShopexAiAuthFailDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized-dingo",
												value =
														"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid"
													+ " authorization header.\",\"status_code\":401}}"))),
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
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB/Redis 异常未捕获走此形态"
								+ "（直连分支的远端调用异常已被捕获，不走 500）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = ShopexAiServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@PostMapping(value = "/generate", name = "穿搭生成")
	public ResponseEntity<?> generate(
			@io.swagger.v3.oas.annotations.parameters.RequestBody(
					required = true,
					content = @Content(schema = @Schema(implementation = ShopexAiOutfitGenerateBodyDoc.class)))
			@RequestBody @Valid GenerateOutfitRequest body) {
		long companyId = 1L;
		long operatorId = 1L;
		long distributorId = 0L;
		if (useQueue) {
			OutfitGenerateAcceptedResponse accepted =
					outfitAnyoneGenerateOrchestratorService.generateOutfitQueued(
							body, companyId, operatorId, distributorId);
			return ResponseEntity.ok(accepted);
		}
		OutfitGenerateDirectResponse direct =
				outfitAnyoneGenerateOrchestratorService.generateOutfitDirect(
						body, companyId, operatorId, distributorId);
		return ResponseEntity.ok(direct);
	}

	@Operation(
			summary = "穿搭任务状态",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）。"
							+ "**占位实现：路径参数 task_id 仅绑定不读取（不查结果缓存），方法直接返回 HTTP 200 空响应体（ResponseEntity<Void>），无 data/信封、无副作用**；"
							+ "无 @DingoResponse/@Activated/@ShopLog。生成结果实际经 Redis 缓存键（request_id）由任务侧写入，本端点当前不返回该数据。",
			operationId = "shopexai.outfit.status",
			parameters = {
				@Parameter(name = "task_id", in = ParameterIn.PATH, required = true,
						description = "任务ID（生成接口返回的 request_id；**占位实现不读取、不校验**，任意值均返回 200 空体）",
						example = "3f2b8c1e-9d4a-4b7e-8c2f-1a5d6e7f8a9b", schema = @Schema(type = "string"))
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
	@GetMapping(value = "/status/{task_id}", name = "穿搭任务状态")
	public ResponseEntity<Void> checkStatus(@Parameter(hidden = true) @PathVariable("task_id") String taskId) {
		return ResponseEntity.ok().build();
	}
}
