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

package cn.shopex.ecshopx.espier.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；添加商家易联云打印机请求体（{@code @FlexibleBody(required=false) Map}）。
 * 证据：{@code PrinterController.createPrinter} merged(query/form + body，body 覆盖同名键) →
 * {@code PrinterShopApplicationService.createPrinter}（@Transactional）：
 * name 必填非空白（否则 ResourceException「打印机名称」）；distributor_id 键必须存在且非空白（「请选择所属店铺」）；
 * app_terminal 必填（「请填写终端号」）；app_key 必填（「请填写应用密钥」）；type 必填且在 {yilianyun}（「打印机配置类型错误」）；
 * 以上均 HTTP 200 + 嵌入 422（本路径无 BadRequestException）。
 * 唯一性：同公司 app_terminal 已存在 → 「设备已存在，请查看」；同公司 distributor_id 已存在 → 「店铺已设置，请查看」（一店一打印机）。
 * 全部字段入库前 trim；company_id 由 Operator JWT 注入（非请求字段）。
 * 双通道：同名 query/form 与 body 等价，body 覆盖。
 */
@Schema(
		name = "EspierPrinterShopCreateBody",
		description = "添加商家易联云打印机请求体（name/distributor_id/app_terminal/app_key/type 均必填）")
public class EspierPrinterShopCreateBodyDoc {

	@Schema(
			description = "打印机名称（必填；trim 后非空白，否则嵌入 422「打印机名称」）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "前台打印机")
	public String name;

	@Schema(
			description = "所属店铺 ID（必填；键必须存在且 trim 后非空白，否则嵌入 422「请选择所属店铺」；"
					+ "同公司已绑定打印机的店铺不可重复 → 「店铺已设置，请查看」）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "101")
	public String distributor_id;

	@Schema(
			description = "打印机终端号（必填；trim 后非空白，否则嵌入 422「请填写终端号」；同公司终端号唯一 → 「设备已存在，请查看」）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "4004558888")
	public String app_terminal;

	@Schema(
			description = "打印机应用密钥（必填；trim 后非空白，否则嵌入 422「请填写应用密钥」）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "abc123secret")
	public String app_key;

	@Schema(
			description = "打印机类型（必填；当前仅支持 yilianyun 易联云，否则嵌入 422「打印机配置类型错误」）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			allowableValues = {"yilianyun"},
			example = "yilianyun")
	public String type;
}