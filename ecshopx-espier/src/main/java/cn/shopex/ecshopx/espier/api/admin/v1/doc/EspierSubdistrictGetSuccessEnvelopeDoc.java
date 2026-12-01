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

package cn.shopex.ecshopx.espier.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；获取街道社区成功信封（**标准 ApiResult**，SubdistrictController.getInfo）。
 * **data 双形态**：命中行 → 9 键对象（entityRowToApiMap）；无行（含 id 非法 → rowId=-1）→ **空数组 []**
 * （controller 对 null 返回 ApiResult.ok(Collections.emptyList())）。
 * 证据：{@code SubdistrictApplicationService.getInfo}：按 company_id + id selectOne；
 * distributor_id 列为逗号包裹串（缺省 ","）→ splitCommaWrappedToList 字符串数组（"," → [""]）；
 * regions_id 列 JSON 解码（空/解码失败 → null；save 端写入 "[]" 或集合 JSON）；province/city/area 可空。
 * JWT operator_type=distributor：query distributor_id 须宽松命中行店铺列表，否则 ForbiddenException「没有权限查看」
 * （类级 @DingoResponse → HTTP 200 + data.status_code=403）；命中后 distributor_id 被替换为单元素 [query 值或 ""]。
 * @Activated(routeAlias="espier.subdistrict.get")。
 */
@Schema(name = "EspierSubdistrictGetSuccessEnvelope")
public class EspierSubdistrictGetSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(
			description = "街道社区详情（命中行 → 9 键对象；无行/id 非法 → 空数组 []）",
			oneOf = {
				EspierSubdistrictGetRowDoc.class,
				EspierSubdistrictGetEmptyDoc.class
			})
	public Object data;

	/** 无匹配行时 controller 返回 ApiResult.ok(Collections.emptyList())，data 为 []。 */
	@Schema(name = "EspierSubdistrictGetEmpty", type = "array", description = "空数组 []（无匹配行或 id 非法）")
	public static class EspierSubdistrictGetEmptyDoc {
	}

	@Schema(name = "EspierSubdistrictGetRow")
	public static class EspierSubdistrictGetRowDoc {

		@Schema(description = "街道社区主键 ID", example = "1")
		public Long id;

		@Schema(description = "公司 ID（来自 JWT，与查询条件一致）", example = "1")
		public Long company_id;

		@Schema(description = "父级 ID（顶级为 0 形态由写入端决定）", example = "0")
		public Long parent_id;

		@Schema(description = "地区名称", example = "某某街道")
		public String label;

		@ArraySchema(
				schema = @Schema(type = "string", example = "101"),
				arraySchema =
						@Schema(description = "所属店铺 ID 列表（逗号包裹列拆分；列缺省 \",\" → [\"\"]；"
								+ "distributor 操作员命中权限后被替换为单元素 [query distributor_id 或 \"\"]）"))
		public List<String> distributor_id;

		@Schema(
				description = "行政区划编码组合（regions_id 列 JSON 解码值，通常为编码数组；列空/解码失败 → null；save 端缺省写入 \"[]\"）",
				nullable = true,
				example = "[]")
		public Object regions_id;

		@Schema(description = "省（可空）", nullable = true, example = "上海市")
		public String province;

		@Schema(description = "市（可空）", nullable = true, example = "上海市")
		public String city;

		@Schema(description = "区（可空）", nullable = true, example = "黄浦区")
		public String area;
	}
}