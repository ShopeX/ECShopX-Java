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

package cn.shopex.ecshopx.hfpay.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；汇付分账配置读取行（{@code HfpayLedgerConfigSaveService.toIndexColumnMap} 10 键）。
 * 证据：getLedgerConfigForIndex 按 company_id LIMIT 1 查 hfpay_ledger_config；
 * **rate 为展示字符串**（存储整数（百分比×100）÷100 两位小数 HALF_UP；null → 0 → "0.00"）；
 * created_at/updated_at 嵌套 {date:"yyyy-MM-dd HH:mm:ss.000000",timezone_type:3,timezone:"PRC"}（null 保留）。
 */
@Schema(name = "HfpayLedgerConfigIndexRow", description = "分账配置行（10 键；rate 展示字符串；时间嵌套对象）")
public class HfpayLedgerConfigIndexRowDoc {

	@Schema(description = "分账配置 ID", example = "1")
	public Long hfpay_ledger_config_id;

	@Schema(description = "公司 ID", example = "1")
	public Long company_id;

	@Schema(description = "分账开关（字符串 \"true\"/\"false\"）", example = "true")
	public String is_open;

	@Schema(description = "业务模式（字符串 1/2）", example = "1")
	public String business_type;

	@Schema(description = "代理商商户号（可 null）", nullable = true)
	public String agent_number;

	@Schema(description = "服务商渠道号（可 null）", nullable = true)
	public String provider_number;

	@Schema(description = "平台服务费率（展示字符串：存储整数 ÷100 两位小数 HALF_UP；null → \"0.00\"）", example = "10.00")
	public String rate;

	@Schema(description = "小程序 appID（可 null）", nullable = true)
	public String app_id;

	@Schema(description = "创建时间（嵌套对象；null 保留）", nullable = true)
	public HfpayLedgerConfigDateTimeDoc created_at;

	@Schema(description = "更新时间（嵌套对象；null 保留）", nullable = true)
	public HfpayLedgerConfigDateTimeDoc updated_at;

	@Schema(name = "HfpayLedgerConfigDateTime", description = "管理端时间嵌套对象（PHP Carbon 兼容形态）")
	public static class HfpayLedgerConfigDateTimeDoc {

		@Schema(description = "时间串（yyyy-MM-dd HH:mm:ss.000000）", example = "2026-01-01 00:00:00.000000")
		public String date;

		@Schema(description = "时区类型（固定 3）", example = "3")
		public Integer timezone_type;

		@Schema(description = "时区（固定 PRC）", example = "PRC")
		public String timezone;
	}
}