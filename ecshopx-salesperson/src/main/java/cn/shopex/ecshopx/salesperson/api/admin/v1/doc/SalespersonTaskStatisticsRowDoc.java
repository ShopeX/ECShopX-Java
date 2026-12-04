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
 * 仅 OpenAPI 文档；任务统计行（恒 9 键）。times DESC 分页。
 * salesperson_name 为 **shop_salesperson.name 加密存储原样（未解密）**；percentage=ceil(times/quota*100)%（任务查无/quota 0 → 0%）。
 */
@Schema(name = "SalespersonTaskStatisticsRow")
public class SalespersonTaskStatisticsRowDoc {

	@Schema(description = "记录 ID", example = "1")
	public Long id;

	@Schema(description = "公司 ID", example = "1")
	public Long company_id;

	@Schema(description = "任务 ID", example = "6")
	public Long task_id;

	@Schema(description = "店铺 ID（可 null）", example = "5")
	public Long distributor_id;

	@Schema(description = "导购员 ID（可 null）", example = "12")
	public Long salesperson_id;

	@Schema(description = "完成次数（可 null）", example = "5")
	public Integer times;

	@Schema(description = "任务指标（任务查无 → null）", example = "10")
	public Integer task_quota;

	@Schema(description = "导购员名（**加密存储原样，未解密**；查无 → 空串）", example = "")
	public String salesperson_name;

	@Schema(description = "完成百分比（ceil(times/quota*100)%；任务查无/quota 0/null → 0%）", example = "50%")
	public String percentage;
}
