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
 * 仅 OpenAPI 文档；汇付提现设置读取行（{@code HfpayWithdrawSetSaveService.toSnakeColumnMapForRead} 6 键）。
 * 证据：getWithdrawSet 按 company_id LIMIT 1 查 hfpay_withdraw_set；
 * distributor_money **分转元**（÷100 两位小数 HALF_UP 字符串；null/空白/非法 → "0.00"）；
 * created_at/updated_at 为嵌套对象 {date:"yyyy-MM-dd HH:mm:ss.000000",timezone_type:3,timezone:"PRC"}（null 保留 null）。
 */
@Schema(name = "HfpayWithdrawSetGetRow", description = "提现设置行（6 键；distributor_money 元字符串；时间嵌套对象）")
public class HfpayWithdrawSetGetRowDoc {

	@Schema(description = "提现设置 ID", example = "1")
	public Long hfpay_withdraw_set_id;

	@Schema(description = "公司 ID", example = "1")
	public Long company_id;

	@Schema(description = "提现方式（整数）", example = "1")
	public Integer withdraw_method;

	@Schema(description = "店铺账号提现金额（元字符串，两位小数；存储分 ÷100 HALF_UP；null/空白/非法 → \"0.00\"）", example = "100.00")
	public String distributor_money;

	@Schema(description = "创建时间（嵌套对象；null 保留）", nullable = true)
	public HfpayWithdrawSetDateTimeDoc created_at;

	@Schema(description = "更新时间（嵌套对象；null 保留）", nullable = true)
	public HfpayWithdrawSetDateTimeDoc updated_at;

	@Schema(name = "HfpayWithdrawSetDateTime", description = "管理端时间嵌套对象（PHP Carbon 兼容形态）")
	public static class HfpayWithdrawSetDateTimeDoc {

		@Schema(description = "时间串（yyyy-MM-dd HH:mm:ss.000000）", example = "2026-01-01 00:00:00.000000")
		public String date;

		@Schema(description = "时区类型（固定 3）", example = "3")
		public Integer timezone_type;

		@Schema(description = "时区（固定 PRC）", example = "PRC")
		public String timezone;
	}
}