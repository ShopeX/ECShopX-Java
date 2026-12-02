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

package cn.shopex.ecshopx.kaquan.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；更新会员卡等级请求体（{@code @FlexibleBody(required=false) Map}）。
 * 证据：{@code MemberCardController.updateMembercardGrade} → merge → grade_info 缺失/null → BadRequest「grade_info 无效」；
 * {@code parseGradeInfoList}：JSON 数组串或对象数组，非数组/非法 → BadRequest「grade_info 格式无效」→
 * {@code MemberCardGradeUpdateService.updateGrades}：**全量替换语义**——未出现在 grade_info（按 grade_id）的既有等级被删除；
 * 元素键见 {@link GradeItemDoc}；company_id 恒取 JWT 覆盖。
 * 另声明 query 参数 card_id 但被忽略（不影响逻辑）。
 */
@Schema(
		name = "MemberCardGradeUpdateBody",
		description =
				"更新会员卡等级入参（仅 grade_info 被读取；query/form 与 JSON body 合并，body 覆盖；"
						+ "全量替换：未包含的既有等级将被删除）")
public class MemberCardGradeUpdateBodyDoc {

	@ArraySchema(
			arraySchema = @Schema(
					description =
							"等级列表（必填；对象数组或 JSON 数组串；缺失/null → 包装 422「grade_info 无效」；非数组/非法 →「grade_info 格式无效」；"
									+ "全量替换：未包含 grade_id 的既有等级被删除，删除目标不存在 → 包装 422「要删除的等级不存在或已变更」）",
					requiredMode = Schema.RequiredMode.REQUIRED),
			schema = @Schema(implementation = GradeItemDoc.class))
	public List<Object> grade_info;

	@Schema(name = "MemberCardGradeUpdateItem", description = "单个等级（键出现才写列；company_id 恒取 JWT）")
	public static class GradeItemDoc {

		@Schema(
				description =
						"等级 ID（数值或整数串；出现且可解析 → 更新既有等级（不存在/非本公司 → 包装 422「要更新的等级不存在」）；"
								+ "缺省/null/不可解析 → 新建；保留集合用于全量替换删除判定）",
				example = "1")
		public Object grade_id;

		@Schema(description = "等级名称（null → null，否则字符串化；同步多语言默认语言切片）", example = "普通会员")
		public String grade_name;

		@Schema(description = "是否默认等级（布尔/数值≠0/\"1\"/\"true\" → true，否则 false）", example = "true")
		public Object default_grade;

		@Schema(description = "等级背景图（null → null，否则字符串化）", nullable = true)
		public String background_pic_url;

		@Schema(description = "等级背景（null → null，否则字符串化）", nullable = true)
		public String grade_background;

		@Schema(
				description = "升级条件（JSON 串原样存库；Map/List 序列化存库，序列化失败 → 包装 422；null → null；常见键 total_consumption）",
				example = "{\"total_consumption\":0}")
		public Object promotion_condition;

		@Schema(
				description =
						"等级权益（对象；服务端归一 discount：数值且 ≠10 → discount=100-折扣×10、discount_desc=原值；"
								+ "否则 discount=0、discount_desc=\"10\"；其余键保留；非对象 → 仅含归一 discount 的空对象；序列化存库）",
				example = "{\"discount\":10}")
		public Object privileges;

		@Schema(description = "第三方数据（JSON 串原样/Map/List 序列化；null → null）")
		public Object third_data;

		@Schema(description = "外部 ID（null → 空串；新建缺省空串）", example = "")
		public String external_id;

		@Schema(description = "等级描述（null → null，否则字符串化；同步多语言切片）", nullable = true)
		public String description;

		@Schema(description = "达摩 CRM 等级编码（null → 空串）", example = "")
		public String dm_grade_code;

		@Schema(
				description =
						"绑定券包 ID 列表（数组；非数组按空处理；非空时重建 grade 触发绑定并清空对应领取记录；"
								+ "事务外执行：先删全部旧绑定再按本列表重绑）",
				example = "[1]")
		public List<Object> voucher_package;
	}
}