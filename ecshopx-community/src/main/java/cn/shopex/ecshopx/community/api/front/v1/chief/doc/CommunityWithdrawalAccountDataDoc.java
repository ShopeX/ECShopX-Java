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


package cn.shopex.ecshopx.community.api.front.v1.chief.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；提现账户 data（恒 4 键 DB 原值明文，可 null）。只读。
 */
@Schema(name = "CommunityWithdrawalAccountData")
public class CommunityWithdrawalAccountDataDoc {

	@Schema(description = "支付宝姓名（明文；可 null）", nullable = true, example = "张三")
	public String alipay_name;

	@Schema(description = "支付宝账号（明文；可 null）", nullable = true, example = "zhangsan@example.com")
	public String alipay_account;

	@Schema(description = "银行名（可 null）", nullable = true, example = "工商银行")
	public String bank_name;

	@Schema(description = "银行卡号（明文；可 null）", nullable = true, example = "6222020200112233445")
	public String bankcard_no;
}
