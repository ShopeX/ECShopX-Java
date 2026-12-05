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

package cn.shopex.ecshopx.kaquan.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；H5 会员卡购买入参（front VipGradeController.buyDataVipGrade，@FlexibleBody + @RequestParam Map）。
 * 证据：mergeBuyDataVipGradeInput——JSON 时 query 铺底、body 同名覆盖；非 JSON 仅 body；
 * 随后 @RequestParam Map 逐键 putIfAbsent（**body/合并值优先，query 仅补缺**）。
 * vip_grade_id/card_type 必填（空白 → 422 会员卡购买失败.）；card_type 为价格档 name（匹配模板 price_list[].name，如 month）；
 * distributor_id/shop_id 宽松 Long 缺省 0；pay_type 缺省 wxpay（小写化；仅 wxpay/adapay/bspay/alipaymini 可用）；
 * adapay/bspay 必传 pay_channel（缺失 → 嵌入 400 {pay_type}请选择支付渠道）；return_url 可选透传。
 */
@Schema(name = "KaquanFrontVipBuyBody", description = "会员卡购买入参（2 必填 + 支付可选键）")
public class KaquanFrontVipBuyBodyDoc {

	@Schema(description = "付费会员等级 ID（必填；空白 → 422 会员卡购买失败.；非 Long/超 Int/查无/已禁用 → 422 没有该会员卡/会员卡已禁用）",
			requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
	public Long vip_grade_id;

	@Schema(description = "价格档名（必填；匹配模板 price_list[].name，如 month/quarter/year；不匹配 → 422 购买失败）",
			requiredMode = Schema.RequiredMode.REQUIRED, example = "month")
	public String card_type;

	@Schema(description = "店铺 ID（宽松 Long 缺省 0；>0 时校验店铺并解析 shop_id）", example = "0")
	public Long distributor_id;

	@Schema(description = "门店 ID（宽松 Long 缺省 0；distributor_id>0 时经店铺解析覆写）", example = "0")
	public Long shop_id;

	@Schema(description = "支付方式（缺省 wxpay；小写化；可用 wxpay/adapay/bspay/alipaymini；其余 → 嵌入 400 不支持该支付方式[：xxx]）",
			example = "wxpay", defaultValue = "wxpay")
	public String pay_type;

	@Schema(description = "支付渠道（**pay_type=adapay/bspay 时必填**；缺失 → 嵌入 400 {pay_type}请选择支付渠道）", example = "wx_lite")
	public String pay_channel;

	@Schema(description = "支付完成回跳地址（可选；trim 透传 trade）", example = "https://shop.example.com/vip")
	public String return_url;
}