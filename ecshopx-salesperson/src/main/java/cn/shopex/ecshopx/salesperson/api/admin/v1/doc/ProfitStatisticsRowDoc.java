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


package cn.shopex.ecshopx.salesperson.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；分润统计行（toRowMap，恒 8 键）。类型证据 ProfitStatistics 域。
 * **查询无 company_id 条件（跨公司数据可见，实现怪癖如实记录）**；params 解析对象（空白/非法 → {}）。
 */
@Schema(name = "ProfitStatisticsRow")
public class ProfitStatisticsRowDoc {

	@Schema(description = "统计 ID", example = "1")
	public Long id;

	@Schema(description = "月份（yyyyMM 字符串）", example = "202611")
	public String date;

	@Schema(description = "公司 ID（DB 值；查询未限定）", example = "1")
	public Long company_id;

	@Schema(description = "分润成员 ID", example = "12")
	public Long profit_user_id;

	@Schema(description = "分润成员类型（1 导购员/2 店铺/3 经销商；**缺省筛选 IS NULL**）", example = "1")
	public Long profit_user_type;

	@Schema(description = "提现金额（分，缺省 0）", example = "1000")
	public Long withdrawals_fee;

	@Schema(description = "成员名（缺省空串）", example = "李四")
	public String name;

	@Schema(description = "扩展统计（DB JSON 解析；空白/非法 → {}；键见 ProfitStatisticsParams）")
	public ProfitStatisticsParamsDoc params;
}
