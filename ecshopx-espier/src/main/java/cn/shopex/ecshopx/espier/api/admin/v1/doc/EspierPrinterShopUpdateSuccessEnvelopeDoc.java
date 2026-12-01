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
 * 仅 OpenAPI 文档；更新商家易联云打印机成功信封（**标准 ApiResult**，{@code ApiResult.ok(out)}，
 * PrinterController.updatePrinter）。data 恒 7 键（更新后行），证据：
 * {@code PrinterShopApplicationService.updatePrinter}（@Transactional）：selectById + company 校验、updateById rows=1 后
 * 返回 id/name/type/company_id/distributor_id/app_terminal/app_key（与列表行固定键同形，无 name_lang）。
 * 行不存在/跨公司/affected≠1 → ResourceException「未查询到更新数据」（HTTP 200 + 嵌入 422）。
 * @Activated(routeAlias="espier.printer.shop.updated")。
 */
@Schema(name = "EspierPrinterShopUpdateSuccessEnvelope")
public class EspierPrinterShopUpdateSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "更新后打印机行（恒 7 键）")
	public EspierPrinterShopUpdateDataDoc data;

	@Schema(name = "EspierPrinterShopUpdateData")
	public static class EspierPrinterShopUpdateDataDoc {

		@Schema(description = "打印机主键 ID", example = "1")
		public Long id;

		@Schema(description = "打印机名称（入库前 trim）", example = "前台打印机")
		public String name;

		@Schema(description = "打印机类型（当前仅 yilianyun 易联云）", example = "yilianyun")
		public String type;

		@Schema(description = "公司 ID（来自 JWT）", example = "1")
		public Long company_id;

		@Schema(description = "所属店铺 ID（字符串列）", example = "101")
		public String distributor_id;

		@Schema(description = "打印机终端号", example = "4004558888")
		public String app_terminal;

		@Schema(description = "打印机应用密钥", example = "abc123secret")
		public String app_key;
	}
}