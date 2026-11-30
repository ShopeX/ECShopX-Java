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

package cn.shopex.ecshopx.distribution.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；自提点详情行（PickupLocationListService.toListRow:257-291）。恒 18 键。
 * hours 为营业时间 JSON 解析结果（解析失败/空 → null）；workdays 逗号串解码为字符串数组（1-7 周一至周日）；
 * contract_phone 空值兜底 ""。类型证据：PickupLocation 域。
 */
@Schema(name = "DistributionPickupLocationInfoRow", description = "自提点详情行（恒 18 键）")
public class DistributionPickupLocationInfoRowDoc {

	@Schema(description = "自提点 ID", example = "1")
	public Long id;

	@Schema(description = "公司 ID", example = "1")
	public Long company_id;

	@Schema(description = "所属店铺 ID（总部自建为 0）", example = "0")
	public Long distributor_id;

	@Schema(description = "绑定店铺 ID", example = "0")
	public Long rel_distributor_id;

	@Schema(description = "自提点名称", example = "示例自提点")
	public String name;

	@Schema(description = "纬度（字符串，可空）", nullable = true, example = "22.5")
	public String lng;

	@Schema(description = "经度（字符串，可空）", nullable = true, example = "113.9")
	public String lat;

	@Schema(description = "省（可空）", nullable = true, example = "广东")
	public String province;

	@Schema(description = "市（可空）", nullable = true, example = "深圳")
	public String city;

	@Schema(description = "区（可空）", nullable = true, example = "南山区")
	public String area;

	@Schema(description = "地址（可空）", nullable = true, example = "示例路 1 号")
	public String address;

	@Schema(description = "联系电话（空值兜底 \"\"）", example = "13800000000")
	public String contract_phone;

	@Schema(description = "营业时间（JSON 解析结果；空/解析失败 → null）", nullable = true)
	public Object hours;

	@ArraySchema(
			schema = @Schema(type = "string", example = "1"),
			arraySchema = @Schema(description = "工作日数组（1-7 周一至周日，逗号串解码）"))
	public List<String> workdays;

	@Schema(description = "最长预约时间（天，字符串，可空）", nullable = true, example = "0")
	public String wait_pickup_days;

	@Schema(description = "当前最晚提货时间（字符串，可空）", nullable = true, example = "18:00")
	public String latest_pickup_time;

	@Schema(description = "创建时间（Unix 秒）", example = "1700000000")
	public Long created;

	@Schema(description = "更新时间（Unix 秒）", example = "1700000000")
	public Long updated;
}