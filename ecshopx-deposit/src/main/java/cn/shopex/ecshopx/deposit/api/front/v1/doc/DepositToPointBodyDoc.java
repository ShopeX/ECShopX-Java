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
 * 仅 OpenAPI 文档；预存款兑换积分 JSON 请求体（@FlexibleBody required=false Map，唯一读取键 money）。证据：DepositController.depositToPoint + parseMoneyFen:158（null → 0；**Long.parseLong 严格整数**，小数/非法 → NumberFormatException → 真实 500）。money=0 可通过（>余额才拒绝）；负数可通过并反向加余额/减积分（无下限校验）。
 */
@Schema(name = "DepositToPointBody")
public class DepositToPointBodyDoc {

	@Schema(description = "兑换金额（分，严格整数字符串；缺省 0；小数/非法 → 真实 500；>余额 → 嵌入 422 储值金额不足请充值）", example = "100")
	public String money;
}
