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

package cn.shopex.ecshopx.bspay.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；保存子商户提现限额请求字段（{@code @FlexibleBody(required=false) Map}）。
 * 证据：{@code BsPaySubMerchantDrawCashConfigService.setDrawCashConfig}（bspay 本地实现，规则与 adapay 对齐） 读取的 8 键。
 * 全部可选（body 可整体缺省）；写 Redis 三键（全公司额度/按会员覆盖/自动提现配置）。
 */
@Schema(
		name = "BsPayDrawCashConfigSetBody",
		description = "保存提现限额字段（JSON 或 form 双通道；body 可缺省=全部默认/清空）")
public class BsPayDrawCashConfigSetBodyDoc {

	@Schema(
			description =
					"全公司暂冻额度（元）；可选；数字或数字字符串（null/空白按 0）；非数字报「暂冻金额参数错误」；"
							+ "×100 存 Redis 分",
			example = "100.00")
	public Object draw_limit;

	@Schema(
			description =
					"按会员覆盖暂冻额度；可选；须为 JSON 数组字符串 [{id,draw_limit}]（元，非 0）；"
							+ "非字符串/非数组报「指定商户暂冻金额参数错误」；id/draw_limit 缺失或 0 报"
							+ "「暂冻金额设置错误!」；空白/false/0 视为清空",
			example = "[{\"id\":1,\"draw_limit\":\"100.00\"}]")
	public String draw_limit_list;

	@Schema(
			description = "自动提现开关：Y 开启 / 其余（缺省 N）关闭；Y 时校验 auto_type/auto_time",
			allowableValues = {"Y", "N"},
			example = "N")
	public String auto_draw_cash;

	@Schema(
			description = "自动提现周期：day 每日 / month 每月；auto_draw_cash=Y 时必填（否则「自动提现类型错误」）",
			allowableValues = {"day", "month"},
			example = "day")
	public String auto_type;

	@Schema(description = "自动提现日（month 周期必填，1~31 且须为合法日期，否则「自动提现日期错误」；day 周期忽略）", example = "1")
	public String auto_day;

	@Schema(
			description =
					"自动提现时间 H:mm；auto_draw_cash=Y 时必填且可解析（否则「自动提现时间错误」）",
			example = "9:00")
	public String auto_time;

	@Schema(description = "最低提现金额（元字符串，透传存配置）；可选", example = "1")
	public String min_cash;

	@Schema(description = "自动提现取现类型：T1 / D1 / D0；可选（透传存配置）", example = "T1")
	public String cash_type;
}