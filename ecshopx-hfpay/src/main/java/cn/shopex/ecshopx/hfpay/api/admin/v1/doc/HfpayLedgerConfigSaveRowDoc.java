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
 * 仅 OpenAPI 文档；保存分账配置成功行（{@code HfpayLedgerConfigSaveService.toColumnMap} 10 键）。
 * 证据：save 更新/插入后重查返回 toColumnMap——**rate 为存储整数**（百分比×100，与读取端点的展示字符串不同）；
 * created_at/updated_at 嵌套 {date:"yyyy-MM-dd HH:mm:ss.000000",timezone_type:3,timezone:"PRC"}（null 保留；结构复用 HfpayLedgerConfigDateTime）。
 */
@Schema(name = "HfpayLedgerConfigSaveRow", description = "保存后分账配置行（10 键；rate 存储整数；时间嵌套对象）")
public class HfpayLedgerConfigSaveRowDoc {

	@Schema(description = "分账配置 ID", example = "1")
	public Long hfpay_ledger_config_id;

	@Schema(description = "公司 ID", example = "1")
	public Long company_id;

	@Schema(description = "分账开关（字符串 \"true\"/\"false\"；可 null）", example = "true", nullable = true)
	public String is_open;

	@Schema(description = "业务模式（字符串 1/2；可 null）", example = "1", nullable = true)
	public String business_type;

	@Schema(description = "代理商商户号（可 null）", nullable = true)
	public String agent_number;

	@Schema(description = "服务商渠道号（可 null）", nullable = true)
	public String provider_number;

	@Schema(description = "平台服务费率（**存储整数**：百分比×100；可 null）", example = "1000", nullable = true)
	public Integer rate;

	@Schema(description = "小程序 appID（可 null）", nullable = true)
	public String app_id;

	@Schema(description = "创建时间（嵌套对象；null 保留）", nullable = true)
	public HfpayLedgerConfigIndexRowDoc.HfpayLedgerConfigDateTimeDoc created_at;

	@Schema(description = "更新时间（嵌套对象；null 保留）", nullable = true)
	public HfpayLedgerConfigIndexRowDoc.HfpayLedgerConfigDateTimeDoc updated_at;
}