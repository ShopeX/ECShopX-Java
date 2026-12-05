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
 * 仅 OpenAPI 文档；兑换后余额 data（恒 4 键全字符串，WxappDepositToPointService.execute:102-107）。deposit/point 为兑换后重新读取的余额。
 */
@Schema(name = "DepositToPointData")
public class DepositToPointDataDoc {

	@Schema(description = "企业 id（字符串）", example = "11")
	public String company_id;

	@Schema(description = "用户 id（字符串）", example = "101")
	public String user_id;

	@Schema(description = "兑换后预存款余额（分，字符串）", example = "4900")
	public String deposit;

	@Schema(description = "兑换后积分余额（字符串）", example = "100")
	public String point;
}
