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


package cn.shopex.ecshopx.deposit.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；预存款充值（新）JSON 请求体（@FlexibleBody required=false Map，读取的固定 5 键）。证据：DepositWxappMemberRechargeService.rechargeNew:183-218 + parseTotalFeeFenForRechargeNew:346。**containsKey 语义**：pay_type 缺键 → wxpayh5；键在值 null → 落库/回显均 null；非字符串 → toString 落库、**响应回显原始 JSON 值**。detail 缺键 → 充值储值。无 client_ip 覆写（与 recharge 不同）。
 */
@Schema(name = "DepositRechargeNewBody")
public class DepositRechargeNewBodyDoc {

	@Schema(description = "充值金额（分；BigDecimal.longValue 截断；缺键/null/非法/≤0 → 嵌入 422 请填写正确的充值金额）", example = "2000")
	public String total_fee;

	@Schema(description = "支付方式（仅落库+原样回显，不下单不校验；缺键 → wxpayh5；null → null；任意 JSON 类型原样回显）", example = "wxpayh5")
	public Object pay_type;

	@Schema(description = "门店 id（缺省/空白 → 0）", example = "10")
	public String shop_id;

	@Schema(description = "门店名称（空白落库 null）", example = "示例门店")
	public String shop_name;

	@Schema(description = "交易详情（缺键 → 充值储值；null → null）", example = "充值储值")
	public String detail;
}
