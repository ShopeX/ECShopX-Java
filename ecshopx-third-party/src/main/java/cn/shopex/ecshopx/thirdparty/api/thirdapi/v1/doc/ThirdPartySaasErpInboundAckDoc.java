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

package cn.shopex.ecshopx.thirdparty.api.thirdapi.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；SaaS ERP 入站网关应答（**HTTP 200**，恒 5 键 result/code/shopex_time/msg/info）。
 *
 * <p>**Content-Type 为 {@code text/html;charset=utf-8}（body 实为 JSON 文本）**，
 * 并带 {@code Cache-Control: no-cache,no-store , must-revalidate} 与 20 秒后过期的 Expires。
 * **唯一例外**：验签失败分支由控制器直写，Content-Type 为 application/json。
 *
 * <p>result：处理器返回 "true" 会被**映射为 success**；失败为 fail。code 恒整数 0；
 * shopex_time 为服务端 Unix 秒。
 *
 * <p>info：**成功时为处理器返回的业务对象/数组**（各 act 不同）；
 * 失败时为 null；**验签失败时是「原始入参 Map 的 JSON 字符串」**（ac 空白会被置为空串）。
 */
@Schema(
		name = "ThirdPartySaasErpInboundAck",
		description = "SaaS ERP 入站应答（HTTP 200；result/code/shopex_time/msg/info 五键）")
public class ThirdPartySaasErpInboundAckDoc {

	@Schema(
			description = "结果（success 由处理器 \"true\" 映射而来；fail 失败）",
			example = "success",
			allowableValues = {"success", "fail"})
	public String result;

	@Schema(description = "固定整数 0（**不承载错误码**）", example = "0")
	public Integer code;

	@Schema(description = "服务端 Unix 秒", example = "1765123200")
	public Long shopex_time;

	@Schema(
			description = "文案（成功「操作成功」；网关级失败 sign error / 接口不存在 / 方法不存在；"
					+ "其余为各 act 处理器的业务文案）",
			example = "操作成功")
	public String msg;

	@Schema(
			description = "业务数据（成功为对象或数组，各 act 不同；失败为 null；"
					+ "**验签失败时为原始入参的 JSON 字符串**）",
			example = "{\"status\":true}",
			nullable = true)
	public Object info;
}