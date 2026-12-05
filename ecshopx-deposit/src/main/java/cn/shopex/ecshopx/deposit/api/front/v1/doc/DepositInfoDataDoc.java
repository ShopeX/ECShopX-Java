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
 * 仅 OpenAPI 文档；预存款余额 data（恒 3 键全字符串，DepositController.info String.valueOf）。deposit 单位分：Redis hash userDepositTotal_{companyId} field={userId} 命中 → BigDecimal.longValue()（≤0 归 0，非法数字 → 0）；miss → user_deposit 行 money（无行/无 money → 0）。只读无回填。
 */
@Schema(name = "DepositInfoData")
public class DepositInfoDataDoc {

	@Schema(description = "企业 id（JWT claims.company_id，字符串）", example = "11")
	public String company_id;

	@Schema(description = "用户 id（JWT claims.user_id，字符串）", example = "101")
	public String user_id;

	@Schema(description = "预存款余额（分，字符串；Redis 命中负值归 0，DB 路径原样）", example = "5000")
	public String deposit;
}
