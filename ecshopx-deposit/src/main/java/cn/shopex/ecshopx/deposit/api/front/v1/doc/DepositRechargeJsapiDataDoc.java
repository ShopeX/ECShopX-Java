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

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；微信 JSAPI/APP 通道成功 data（7 键，DepositWxpayRechargeUnifyService:226-234）。appId=服务商 sub_appid 或直连 appid；paySign=MD5 大写。
 */
@Schema(name = "DepositRechargeJsapiData")
public class DepositRechargeJsapiDataDoc {

	@Schema(description = "客户端 appId", example = "wxmini_appid")
	public String appId;

	@Schema(description = "时间戳（秒，字符串）", example = "1767157200")
	public String timeStamp;

	@Schema(description = "随机串（32 位字母数字）", example = "aB3dE5fG7hI9jK1lM3nO5pQ7rS9tU1vW")
	public String nonceStr;

	@JsonProperty("package")
	@Schema(description = "prepay_id={微信预支付 id}（JSON 键为 package）", example = "prepay_id=prepay_abc")
	public String package_;

	@Schema(description = "签名类型，固定 MD5", example = "MD5")
	public String signType;

	@Schema(description = "支付签名（MD5 大写 32 位）", example = "C380BEC2BFD727A4B6845133519F3AD6")
	public String paySign;

	@Schema(description = "流水标识")
	public DepositRechargeTradeInfoDoc trade_info;
}
