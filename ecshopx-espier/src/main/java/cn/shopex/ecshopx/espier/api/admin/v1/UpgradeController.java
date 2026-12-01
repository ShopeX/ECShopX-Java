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

import java.util.Map;

import cn.shopex.ecshopx.common.annotation.Activated;
import cn.shopex.ecshopx.common.annotation.AdminAuth;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.ShopLog;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysBizFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.espier.api.admin.v1.doc.EspierSystemAgreementRateLimitDoc;
import cn.shopex.ecshopx.espier.api.admin.v1.doc.EspierSystemAgreementSuccessEnvelopeDoc;
import cn.shopex.ecshopx.espier.api.admin.v1.doc.EspierSystemChangelogActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.espier.api.admin.v1.doc.EspierSystemChangelogSuccessEnvelopeDoc;
import cn.shopex.ecshopx.espier.api.admin.v1.doc.EspierSystemDetectVersionActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.espier.api.admin.v1.doc.EspierSystemDetectVersionSuccessEnvelopeDoc;
import cn.shopex.ecshopx.espier.api.admin.v1.doc.EspierSystemRollbackActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.espier.api.admin.v1.doc.EspierSystemRollbackSuccessEnvelopeDoc;
import cn.shopex.ecshopx.espier.api.admin.v1.doc.EspierSystemUpgradeActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.espier.api.admin.v1.doc.EspierSystemUpgradeSuccessEnvelopeDoc;
import cn.shopex.ecshopx.espier.security.OperatorJwtAuthenticationFilter;
import cn.shopex.ecshopx.espier.service.upgrade.UpgradeAgreementQueryService;
import cn.shopex.ecshopx.espier.service.upgrade.UpgradeExecuteService;
import cn.shopex.ecshopx.espier.service.upgrade.UpgradeRollbackService;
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
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_422,
		unauthorized = true,
		notFound = true)
@Tag(name = "管理端-系统升级", description = "安装协议/版本检测/升级/回滚/更新日志（espier system upgrade）")
@RestController("espierAdminV1Upgrade")
@RequestMapping("/api/v1/espier/system")
public class UpgradeController {

	private final UpgradeAgreementQueryService upgradeAgreementQueryService;
	private final UpgradeRollbackService upgradeRollbackService;
	private final UpgradeExecuteService upgradeExecuteService;

	public UpgradeController(
			UpgradeAgreementQueryService upgradeAgreementQueryService,
			UpgradeRollbackService upgradeRollbackService,
			UpgradeExecuteService upgradeExecuteService) {
		this.upgradeAgreementQueryService = upgradeAgreementQueryService;
		this.upgradeRollbackService = upgradeRollbackService;
		this.upgradeExecuteService = upgradeExecuteService;
	}

	@Operation(
			summary = "检测版本",
			description =
					"鉴权面 admin：方法级 AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封 {data:{message,status_code:401}}）；"
							+ "本方法不抛 UnauthorizedException，故无包装 401001 形态。无请求字段，company_id 不参与本方法。"
							+ "副作用：第三方调用 shopex-usercenter patch 接口（POST form timestamp+sign，MD5 签名）+ 读本地 composer.json；无写库。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data = 远端 data.package 节点转 Map 透传 + 本地追加 2 键："
							+ "已证实键 version（须非空白且 ≠\"0\"）、dep_product_name（前端展示）、upgrade_status（boolean，远端 > 本地，ComparableVersion 比较）、"
							+ "local_version（composer.json version → espier.platform-version 配置 → \"-\"）；package 可能含其它远端键（本地无消费证据，未列入 schema）。"
							+ "失败均 ResourceException → **HTTP 仍 200** + data.status_code=422：远端网络异常/body 空/非 JSON/root 非对象/status≠success →"
							+ "「获取升级版本失败，请联系管理人员」；data/package 缺失或非对象、version 空白/\"0\" →「版本获取失败」。"
							+ "@Activated(espier.system.detect_version) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "espier.system.detect_version")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 为 package 透传 + upgrade_status/local_version。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：422（获取升级版本失败，请联系管理人员 / 版本获取失败）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													EspierSystemDetectVersionSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													EspierSystemDetectVersionActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "检测成功（版本号为示意值；upgrade_status=true 表示有新版）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"version\":\"5.8.2\","
															+ "\"dep_product_name\":\"ECShopX\",\"upgrade_status\":true,\"local_version\":\"5.8.1\"}}"),
									@ExampleObject(
											name = "fail-remote",
											summary = "远端网络/响应异常（嵌入 422，HTTP 仍 200）",
											value = "{\"data\":{\"message\":\"获取升级版本失败，请联系管理人员\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-version",
											summary = "package/version 缺失或非法（嵌入 422）",
											value = "{\"data\":{\"message\":\"版本获取失败\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【espier.system.detect_version】\","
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；其它未捕获异常也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@AdminAuth
	@Activated(routeAlias = "espier.system.detect_version")
	@ShopLog
	@PostMapping(value = "/detect_version", name = "检测版本")
	public ResponseEntity<ApiResult<Object>> detectVersion() {
		return ResponseEntity.ok(ApiResult.ok(upgradeAgreementQueryService.detectVersion()));
	}

	@Operation(
			summary = "升级",
			description =
					"鉴权面 admin：方法级 AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封 {data:{message,status_code:401}}）；"
							+ "本方法不抛 UnauthorizedException，故无包装 401001 形态。company_id 由 JWT 注入（缺失 → 422「未登录」/「无法获取公司ID」），用于查管理员 passport。"
							+ "无请求字段。流程：storage-root 写权限校验 → 建 upgrade/{files,baks} 与 bak{yyyyMMddHHmm} 备份目录 → 查管理员 passport → "
							+ "签名拉取 usercenter patch 列表选最新可升级版本（ComparableVersion）→ 签名取 download_url 下载 zip → 解压扫描新文件 → "
							+ "写权限探测 → 合并（旧文件备份至 bak 目录并追加 oldfiles.txt；新文件覆盖工作区，新增追加 newfiles.txt）→ 清理 zip 与 files 目录。"
							+ "副作用：第三方 HTTP（patch/download）+ 读 operators 表 + 大量文件系统写入；**无 @Transactional**。"
							+ "各步失败均 ResourceException → **HTTP 仍 200** + data.status_code=422：创建目录失败，目录没有写权限！ / 备份目录已存在，请稍后再更新 /"
							+ " 未找到管理员 passport，无法升级 / 获取升级版本列表失败，请联系管理人员 / 已是最新版本，无需升级 / 获取升级版本失败，请联系管理人员 /"
							+ " 解压失败 / 文件无权限写入（checkAccess 动态多行文案「error message: \\n文件无权限写入，请检查权限: {file}」）/ 合并升级文件失败 / 清理临时升级目录失败。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 1 键 status=true（boolean）。"
							+ "@Activated(espier.system.upgrade) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "espier.system.upgrade")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 status=true。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：422（未登录 / 无法获取公司ID / 创建目录失败，目录没有写权限！ /"
								+ " 备份目录已存在，请稍后再更新 / 未找到管理员 passport，无法升级 / 获取升级版本列表失败，请联系管理人员 / 已是最新版本，无需升级 /"
								+ " 获取升级版本失败，请联系管理人员 / 解压失败 / 文件无权限写入动态文案 / 合并升级文件失败 / 清理临时升级目录失败）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													EspierSystemUpgradeSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													EspierSystemUpgradeActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "升级成功（data.status=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-latest",
											summary = "无更新版本（嵌入 422，HTTP 仍 200）",
											value = "{\"data\":{\"message\":\"已是最新版本，无需升级\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-permission",
											summary = "写权限探测失败（动态多行文案，嵌入 422）",
											value =
													"{\"data\":{\"message\":\"error message: \\n文件无权限写入，请检查权限: app/SomeFile.php\\n\","
															+ "\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-bak-exists",
											summary = "同分钟备份目录已存在（嵌入 422）",
											value = "{\"data\":{\"message\":\"备份目录已存在，请稍后再更新\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【espier.system.upgrade】\","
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；其它未捕获运行时异常也走此形态（文件系统操作无事务，已执行的合并不回滚）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@AdminAuth
	@Activated(routeAlias = "espier.system.upgrade")
	@ShopLog
	@PostMapping(value = "/upgrade", name = "升级")
	public ResponseEntity<ApiResult<Map<String, Boolean>>> upgrade(
			@Parameter(hidden = true) HttpServletRequest request) {
		long companyId = extractCompanyId(request);
		upgradeExecuteService.upgrade(companyId);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", true)));
	}

	@SuppressWarnings("unchecked")
	private long extractCompanyId(HttpServletRequest request) {
		Map<String, Object> user = (Map<String, Object>) request.getAttribute(
				OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (user == null) {
			throw new ResourceException("未登录");
		}
		Object v = user.get("company_id");
		if (v == null) {
			throw new ResourceException("无法获取公司ID");
		}
		if (v instanceof Number n) {
			return n.longValue();
		}
		return Long.parseLong(v.toString());
	}

	@Operation(
			summary = "回滚",
			description =
					"鉴权面 admin：方法级 AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封 {data:{message,status_code:401}}）；"
							+ "本方法不抛 UnauthorizedException，故无包装 401001 形态。无请求字段，company_id 不参与本方法。"
							+ "副作用（文件系统，best-effort）：espier.upgrade.storage-root 未配置 → 跳过文件操作仍成功；"
							+ "按 {storageRoot}/upgrade/oldfiles.txt 逐行恢复 .bak 备份（去 .bak 后缀写回原路径、创建缺失父目录、删备份）；"
							+ "按 newfiles.txt 删除升级新增文件并向上递归清理空目录（非空即停）。"
							+ "**所有 IO 失败仅 log.warn 吞掉，本路径不抛业务异常**；无写库、无第三方调用。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 1 键 status=true（boolean）。"
							+ "@Activated(espier.system.rollback) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "espier.system.rollback")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 status=true"
								+ "（storage-root 未配置/清单缺失/单行 IO 失败均不影响）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													EspierSystemRollbackSuccessEnvelopeDoc.class,
													EspierSystemRollbackActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "回滚成功（data.status=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【espier.system.rollback】\","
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；其它未捕获运行时异常也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@AdminAuth
	@Activated(routeAlias = "espier.system.rollback")
	@ShopLog
	@PostMapping(value = "/rollback", name = "回滚")
	public ResponseEntity<ApiResult<Map<String, Boolean>>> rollback() {
		upgradeRollbackService.rollback();
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", true)));
	}

	@Operation(
			summary = "更新日志",
			description =
					"鉴权面 admin：方法级 AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封 {data:{message,status_code:401}}）；"
							+ "本方法不抛 UnauthorizedException，故无包装 401001 形态。无请求字段，company_id 不参与本方法。"
							+ "副作用：第三方调用 shopex-usercenter docs 接口（POST form timestamp+sign，MD5 签名）；无写库、无 Redis。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，**data 为远端整个 root 原样透传**（与 agreement 只取 data.agreement 不同）："
							+ "已证实键 status（闸门：存在且 ≠\"success\" → data 兜底 []）、version_url/question_url（前端 openUrl 链接）、"
							+ "versions[]（每条 title 展示文本 + url 链接）；root 可能含其它远端键（本地无消费证据，未列入 schema）。"
							+ "兜底：远端 body 空/非 JSON/root null → []；root 非对象（数组/标量）→ 原样透传；status≠success → []（均仍 code=200）。"
							+ "本路径不抛业务异常；RestTemplate 网络/HTTP 异常未捕获 → 真实 500 标准 ApiResult。"
							+ "@Activated(espier.system.changelog) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "espier.system.changelog")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 为远端 root 透传（status/version_url/question_url/versions[].title/url）；"
								+ "远端缺失/解析失败/status≠success → data=[]；root 非对象 → 原样透传（均仍 code=200）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													EspierSystemChangelogSuccessEnvelopeDoc.class,
													EspierSystemChangelogActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "更新日志 root 透传（URL/标题为示意值）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":\"success\","
															+ "\"version_url\":\"https://example.com/versions\","
															+ "\"question_url\":\"https://example.com/manual\","
															+ "\"versions\":[{\"title\":\"V5.8.1 更新说明\",\"url\":\"https://example.com/versions/5.8.1\"}]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "远端 body 空/非 JSON/status≠success（data 为空数组）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【espier.system.changelog】\","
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；usercenter 网络/HTTP 异常（RestClientException）未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@AdminAuth
	@Activated(routeAlias = "espier.system.changelog")
	@ShopLog
	@PostMapping(value = "/changelog", name = "更新日志")
	public ResponseEntity<ApiResult<Object>> changelog() {
		return ResponseEntity.ok(ApiResult.ok(upgradeAgreementQueryService.changelog()));
	}

	@Operation(
			summary = "获取安装协议",
			description =
					"**鉴权面：公开/匿名**（安装向导读取）：方法/类均无 @AdminAuth（AdminAuthInterceptor 无注解即放行），"
							+ "OperatorJwtAuthenticationFilter.shouldNotFilter 显式豁免本路径，无需 Authorization；无 @Activated 菜单校验。"
							+ "security 置空覆盖 admin 分组默认 AdminBearer（仅文档，不改运行期鉴权）。"
							+ "**专属 IP 限流**：EspierAgreementRateLimitInterceptor 按 IP（X-Forwarded-For 首段，缺失用 remoteAddr）"
							+ "Redis 计数 1 分钟窗口，>30 次 → 真实 HTTP 429 扁平 body {message:\"Too Many Attempts.\",status_code:429}。"
							+ "无请求字段。副作用：第三方调用 shopex-usercenter 协议接口（POST form timestamp+sign，MD5 签名）+ Redis 限流计数；无写库。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 双形态：usercenter data.agreement 节点原样透传（8 键："
							+ "agreement_id/agreement_type/content/intro/name/version/created_at/updated_at；content 为 HTML 实体编码文本，"
							+ "日期时间为字符串非 epoch）；远端 body 空/非 JSON/data 非对象/agreement 缺失或 null → **空数组 []**（仍 code=200）。"
							+ "本路径不抛业务异常；RestTemplate 网络/HTTP 异常未捕获 → 真实 500 标准 ApiResult。",
			operationId = "espier.system.agreement")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 为 agreement 透传对象（8 键）；"
								+ "远端缺失/解析失败 → data=[]（仍 code=200，不报错）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EspierSystemAgreementSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "协议对象（content 为 HTML 实体编码长文本，此处截断示意）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"agreement_id\":105,\"agreement_type\":1,"
															+ "\"content\":\"&lt;p class=&quot;MsoNormal&quot;&gt;……&lt;/p&gt;\","
															+ "\"intro\":\"软件产品协议\",\"name\":\"软件产品协议\",\"version\":\"20220410220432\","
															+ "\"created_at\":\"2022-03-23 14:48:48\",\"updated_at\":\"2022-04-10 22:04:32\"}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "远端 body 空/非 JSON/agreement 缺失（data 为空数组）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}")
								})),
		@ApiResponse(
				responseCode = "429",
				description =
						"真实 HTTP 429（专属 EspierAgreementRateLimitInterceptor）：同一 IP（X-Forwarded-For 首段或 remoteAddr）"
								+ "1 分钟内超过 30 次 → 扁平 body（无 data 嵌套），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EspierSystemAgreementRateLimitDoc.class),
								examples =
										@ExampleObject(
												name = "rate-limit",
												value = "{\"message\":\"Too Many Attempts.\",\"status_code\":429}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；usercenter 网络/HTTP 异常（RestClientException）未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Parameter(name = "X-Forwarded-For", in = ParameterIn.HEADER,
			description = "代理链 IP（可选；限流取首段作为计数 IP，缺失时用 remoteAddr）",
			required = false, example = "203.0.113.10", schema = @Schema(type = "string"))
	@SecurityRequirements
	@PostMapping(value = "/agreement", name = "获取安装协议")
	public ResponseEntity<ApiResult<Object>> getAgreement() {
		return ResponseEntity.ok(ApiResult.ok(upgradeAgreementQueryService.getAgreement()));
	}
}
