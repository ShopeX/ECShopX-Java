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

package cn.shopex.ecshopx.espier.api.admin.v1;

import cn.shopex.ecshopx.common.annotation.Activated;
import cn.shopex.ecshopx.common.annotation.AdminAuth;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.ShopLog;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysBizFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.espier.api.admin.v1.doc.EspierExportCsvActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.espier.api.admin.v1.doc.EspierExportCsvKeyErrorEnvelopeDoc;
import cn.shopex.ecshopx.espier.api.admin.v1.doc.EspierExportCsvSuccessEnvelopeDoc;
import cn.shopex.ecshopx.espier.service.ExportCsvDataResult;
import cn.shopex.ecshopx.espier.service.ExportCsvDataService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_422,
		unauthorized = true,
		notFound = true)
@AdminAuth
@ShopLog
@Tag(name = "管理端-数据导出", description = "商品 CSV 轮询导出（espier export csv data）")
@RestController("espierAdminV1ExportData")
@RequestMapping("/api/v1/espier")
public class ExportDataController {

	private final ExportCsvDataService exportCsvDataService;

	public ExportDataController(ExportCsvDataService exportCsvDataService) {
		this.exportCsvDataService = exportCsvDataService;
	}

	@Operation(
			summary = "导出csv文件",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封 {data:{message,status_code:401}}）；"
							+ "本方法不抛 UnauthorizedException，故无包装 401001 形态。"
							+ "query 参数：key 导出会话（Redis export_key:{key}，由商品列表导出接口预先写入；缺失/空 → \"0\"；不存在 → HTTP 200"
							+ " {data:{message:\"key error\",status_code:500}}，无外层 code/msg）；page 导出页码（前导数字解析饱和 int；=1 时首行返回中文表头；"
							+ "服务端每页 200 条）；total_count 总数锚（null/空/\"0\" → 服务端实时 count 返回整数；否则原样回显字符串并用于进度计算）。"
							+ "会话过滤 JSON 非法/非对象/company_id 缺失或 ≤0 → 422「无效导出参数」；export_type 非 items → 422「无此导出类型」。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 4 键 data（CSV 行二维字符串数组）/percent（0-100）/"
							+ "total_count（int 或 string）/file_name（items_yyyyMMdd_随机4位）。"
							+ "副作用：读 Redis 导出会话 + 只读 DB 查询；本页无数据 → data=[]、percent=100 并删除会话 key。"
							+ "@Activated(espier.export.file.down) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "espier.export.file.down")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 4 键 data/percent/total_count/file_name。"
								+ "失败也走 HTTP 200：key error 信封 {data:{message:\"key error\",status_code:500}}（无外层 code/msg）；"
								+ "Dingo 422（无效导出参数 / 无此导出类型）；@Activated 失败 data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													EspierExportCsvSuccessEnvelopeDoc.class,
													EspierExportCsvKeyErrorEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													EspierExportCsvActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "导出成功（page=1 首行表头）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"data\":[[\"管理分类\",\"商品名称\",\"SPU编码\",\"SKU编码\",\"简介\",\"销售价\"],"
															+ "[\"默认分类\",\"测试商品\",\"SPU001\",\"SKU001\",\"简介\",\"99.00\"]],"
															+ "\"percent\":100,\"total_count\":200,\"file_name\":\"items_20261201_1234\"}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "本页无数据（data=[]，percent=100，会话已删除）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"data\":[],\"percent\":100,"
															+ "\"total_count\":200,\"file_name\":\"items_20261201_1234\"}}"),
									@ExampleObject(
											name = "fail-key-error",
											summary = "导出会话 key 不存在（status_code=500，无外层 code/msg）",
											value = "{\"data\":{\"message\":\"key error\",\"status_code\":500}}"),
									@ExampleObject(
											name = "fail-filter",
											summary = "会话过滤无效（嵌入 422）",
											value = "{\"data\":{\"message\":\"无效导出参数\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【espier.export.file.down】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401（AdminAuth 拦截器 / Operator JWT 过滤器 writeUnauthorized）：缺失/非法 Authorization → Dingo 信封 {data:{message,status_code:401}}（无 code 键）。"
								+ "本方法不抛 UnauthorizedException，无包装 401001 形态。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB/Redis 异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "espier.export.file.down")
	@GetMapping(value = "/exportCsvData", name = "导出csv文件")
	public ResponseEntity<?> exportCsvData(
			@Parameter(description = "导出页码（前导数字解析饱和 int；=1 时首行返回中文表头；服务端每页 200 条；缺省 0）",
					example = "1", schema = @Schema(type = "string", defaultValue = "0"))
					@RequestParam(value = "page", required = false, defaultValue = "0") String page,
			@Parameter(description = "导出会话 key（Redis export_key:{key}，由商品列表导出接口预先写入；缺失/空 → \"0\"；不存在 → 200 key error 信封）",
					example = "abc123", schema = @Schema(type = "string", defaultValue = "0"))
					@RequestParam(value = "key", required = false, defaultValue = "0") String key,
			@Parameter(description = "总数锚（null/空/\"0\" → 服务端实时 count 返回整数；否则原样回显字符串并用于进度计算；缺省 0）",
					example = "200", schema = @Schema(type = "string", defaultValue = "0"))
					@RequestParam(value = "total_count", required = false, defaultValue = "0") String totalCount) {
		ExportCsvDataResult r = exportCsvDataService.exportCsvData(page, key, totalCount);
		if (r.isKeyError()) {
			// 导出会话 key 不存在：HTTP 200，错误语义放在 data 内（含 status_code 500）
			return ResponseEntity.ok(
					Map.of("data", Map.of("message", "key error", "status_code", 500)));
		}
		return ResponseEntity.ok(ApiResult.ok(r.getPayload()));
	}
}
