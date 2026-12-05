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
 * 仅 OpenAPI 文档；充值协议 data 命中形态（恒 2 键全字符串，RechargeAgreementReadService.getAgreementPayload:40-43）。**无配置行时 data 为空数组 []（非本对象）**，见信封 oneOf。create_time 不透出。
 */
@Schema(name = "DepositRechargeAgreementData")
public class DepositRechargeAgreementDataDoc {

	@Schema(description = "企业 id（表主键，字符串）", example = "11")
	public String company_id;

	@Schema(description = "协议内容（text 列原样）", example = "<p>充值协议内容</p>")
	public String content;
}
