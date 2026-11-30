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
 * 仅 OpenAPI 文档；更新自提点请求体（{@code @FlexibleBody CreatePickupLocationRequest}，PickupLocationController:332-362）。
 * 13 键，10 必填（Bean Validation：name/province/city/area/address/contract_phone @NotBlank，hours/workdays @NotEmpty，
 * wait_pickup_days/latest_pickup_time @NotBlank）；area_code/distributor_id/country_code 可选。
 * 校验失败 → BadRequestException(message,422) → 200 嵌入 422；hours 时段重叠/重复 → 422；自提点不存在 → 422。
 * country_code 仅避免反序列化失败，不落库。
 */
@Schema(name = "DistributionPickupLocationUpdateBody")
public class DistributionPickupLocationUpdateBodyDoc {

	@Schema(description = "自提点名称（必填，≤255）", requiredMode = Schema.RequiredMode.REQUIRED, example = "示例自提点")
	public String name;

	@Schema(description = "省（必填）", requiredMode = Schema.RequiredMode.REQUIRED, example = "广东")
	public String province;

	@Schema(description = "市（必填）", requiredMode = Schema.RequiredMode.REQUIRED, example = "深圳")
	public String city;

	@Schema(description = "区（必填）", requiredMode = Schema.RequiredMode.REQUIRED, example = "南山区")
	public String area;

	@Schema(description = "地址（必填，≤255）", requiredMode = Schema.RequiredMode.REQUIRED, example = "示例路 1 号")
	public String address;

	@Schema(description = "电话区号（可选；非空时拼接为 area_code-contract_phone）", nullable = true, example = "0755")
	public String area_code;

	@Schema(description = "联系电话（必填）", requiredMode = Schema.RequiredMode.REQUIRED, example = "13800000000")
	public String contract_phone;

	@Schema(
			requiredMode = Schema.RequiredMode.REQUIRED,
			description = "营业时段数组（必填，非空；每项 [开始 HH:mm, 结束 HH:mm] 恰 2 元素，时段不可重叠/重复）")
	public List<List<String>> hours;

	@Schema(requiredMode = Schema.RequiredMode.REQUIRED)
	@ArraySchema(
			schema = @Schema(type = "integer", description = "工作日 1-7（周一至周日）"),
			arraySchema = @Schema(description = "工作日数组（必填，非空；1-7，接受数字/数字字符串）"))
	public List<Integer> workdays;

	@Schema(description = "最长预约时间（天，必填，字符串）", requiredMode = Schema.RequiredMode.REQUIRED, example = "0")
	public String wait_pickup_days;

	@Schema(description = "当前最晚提货时间（必填，字符串）", requiredMode = Schema.RequiredMode.REQUIRED, example = "18:00")
	public String latest_pickup_time;

	@Schema(description = "店铺 ID（可选；distributor 操作员缺省时取 @Activated 注入）", nullable = true, example = "1")
	public Long distributor_id;

	@Schema(description = "国家编码（可选；统一请求体携带，暂不落库）", nullable = true, example = "CN")
	public String country_code;
}