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
 * 仅 OpenAPI 文档；预存款充值 JSON 请求体（@FlexibleBody required=false Map，读取的固定 5 键）。证据：DepositWxappMemberRechargeService.recharge:60-82 + parseTotalFeeFen:329。client_ip 由 controller 从 X-Forwarded-For 首段/RemoteAddr 强制覆写，客户端传入无效。非法 JSON（required=false）被 resolver 吞掉回落 query/form。
 */
@Schema(name = "DepositRechargeBody")
public class DepositRechargeBodyDoc {

	@Schema(description = "充值金额（分；BigDecimal.longValue 截断小数；缺失/非法/≤0 → 嵌入 422 请填写正确的充值金额）", example = "2000")
	public String total_fee;

	@Schema(description = "支付方式（缺省 wxpay；wxpay 前缀（不区分大小写）走微信统一下单：wxpayh5→MWEB / wxpaypc→NATIVE / wxpayapp→APP(JSAPI 客户端参数) / 其他 wxpay*→JSAPI；alipaymini 需 claims.alipay_user_id；其余值仅落库返回 trade_info）", example = "wxpay")
	public String pay_type;

	@Schema(description = "门店 id（缺省/空白 → 0）", example = "10")
	public String shop_id;

	@Schema(description = "门店名称（拼进微信下单 body「{shop_name}充值」）", example = "示例门店")
	public String shop_name;

	@Schema(description = "交易详情（透传微信 detail 字段）", example = "预存款充值")
	public String detail;
}
