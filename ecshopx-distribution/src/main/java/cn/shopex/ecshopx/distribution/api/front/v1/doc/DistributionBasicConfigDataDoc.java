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


package cn.shopex.ecshopx.distribution.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；分销基础配置 config（BasicConfigColumnNamesDataMapper.toColumnNamesData，恒 11 键）。is_buy 归一 Boolean；**limit_rebate null/空/0 → Integer 100，否则 trim 字符串**（二态）；其余 DB 原样。无配置行时 config 为空数组 []（非本对象）。
 */
@Schema(name = "DistributionBasicConfigData")
public class DistributionBasicConfigDataDoc {

	@Schema(description = "企业 id", example = "11")
	public Long company_id;

	@Schema(description = "是否可购买（Boolean.TRUE 判定）", example = "true")
	public Boolean is_buy;

	@Schema(description = "最低提现金额分（null/空/0 → Integer 100；否则字符串原样）", example = "100")
	public Object limit_rebate;

	@Schema(description = "订单完成后可提现天数（字符串）", example = "7")
	public String limit_time;

	@Schema(description = "退换货接收人", example = "张三")
	public String return_name;

	@Schema(description = "退换货地址", example = "上海市浦东新区世纪大道100号")
	public String return_address;

	@Schema(description = "退换货联系方式", example = "13800138000")
	public String return_phone;

	@Schema(description = "是否开启劳务所得税（字符串原样）", example = "0")
	public String is_income_tax;

	@Schema(description = "劳务所得税计算参数（字符串，可 null）", nullable = true)
	public String income_tax_params;

	@Schema(description = "创建时间（秒）", example = "1767225600")
	public Long created;

	@Schema(description = "更新时间（秒）", example = "1767225600")
	public Long updated;
}
