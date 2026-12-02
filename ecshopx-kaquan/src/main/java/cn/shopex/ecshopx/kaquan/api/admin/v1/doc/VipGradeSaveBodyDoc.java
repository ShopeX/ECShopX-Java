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
 * 仅 OpenAPI 文档；保存付费会员等级卡请求体（{@code @FlexibleBody(required=false) Map}）。
 * 证据：{@code VipGradeController.addDataVipGrade} → merge → grade_info 缺失/null → BadRequest「grade_info 无效」；
 * {@code VipGradeGradeInfoParser.parseGradeInfoList}：JSON 数组串或对象数组，非数组/非法 →「grade_info 格式无效」→
 * {@code VipGradeCreateService.createVipGrades}：**全量替换语义**——未出现在 grade_info（按 vip_grade_id）的既有等级被删除
 * （仍有会员关联 → Resource「该等级下仍有会员，无法删除」）；vip_grade_id>0 但不在本公司快照 → 静默跳过该行。
 * 元素键见 {@link GradeItemDoc}；company_id 恒取 JWT 覆盖。另声明 query 参数 card_id（@Deprecated）但被忽略。
 */
@Schema(
		name = "VipGradeSaveBody",
		description =
				"保存付费会员等级卡入参（仅 grade_info 被读取；query/form 与 JSON body 合并，body 覆盖；"
						+ "全量替换：未包含的既有等级将被删除，仍有会员时拒绝）")
public class VipGradeSaveBodyDoc {

	@ArraySchema(
			arraySchema = @Schema(
					description =
							"等级列表（必填；对象数组或 JSON 数组串；缺失/null → 包装 422「grade_info 无效」；非数组/非法 →「grade_info 格式无效」；"
									+ "全量替换：未包含 vip_grade_id 的既有等级被删除，仍有会员关联 → 包装 422「该等级下仍有会员，无法删除」）",
					requiredMode = Schema.RequiredMode.REQUIRED),
			schema = @Schema(implementation = GradeItemDoc.class))
	public List<Object> grade_info;

	@Schema(name = "VipGradeSaveItem", description = "单个付费会员等级（键出现才写列；company_id 恒取 JWT；default_grade 不读取）")
	public static class GradeItemDoc {

		@Schema(
				description =
						"付费会员等级 ID（数值或整数串；0/null/不可解析 → 新建；>0 且在本公司快照 → 更新（行不存在 → 包装 422「要更新的等级不存在」）；"
								+ ">0 但不在快照 → **静默跳过该行**；保留集合用于全量替换删除判定）",
				example = "1")
		public Object vip_grade_id;

		@Schema(description = "等级名称（null → null，否则字符串化）", example = "月度会员")
		public String grade_name;

		@Schema(description = "等级类型（null → null，否则字符串化；实体默认 vip）", example = "vip")
		public String lv_type;

		@Schema(description = "是否禁用（布尔/数值≠0/\"1\"/\"true\" → true，否则 false）", example = "false")
		public Object is_disabled;

		@Schema(description = "等级背景图（null → null，否则字符串化）", nullable = true)
		public String background_pic_url;

		@Schema(description = "导购标题（null → null，否则字符串化）", nullable = true)
		public String guide_title;

		@Schema(description = "是否默认（布尔/数值≠0/\"1\"/\"true\" → true，否则 false）", example = "false")
		public Object is_default;

		@Schema(description = "等级描述（null → null，否则字符串化）", nullable = true)
		public String description;

		@Schema(description = "外部 ID（null → 空串；新建缺省空串）", example = "")
		public String external_id;

		@Schema(
				description = "价格列表（JSON 串原样存库；Map/List 序列化存库，序列化失败 → 包装 422；null → null；元素常见键 price/days）",
				example = "[{\"price\":100,\"days\":30}]")
		public Object price_list;

		@Schema(
				description =
						"等级权益（对象；服务端归一 discount：数值且 ≠10 → discount=100-折扣×10、discount_desc=原值；"
								+ "否则 discount=0、discount_desc=\"10\"；其余键保留；非对象 → 仅含归一 discount 的空对象；序列化存库）",
				example = "{\"discount\":10}")
		public Object privileges;

		@Schema(
				description =
						"绑定券包 ID 列表（数组/集合；非集合按空处理；非空时重建 vip_grade 触发绑定并清空对应领取记录；"
								+ "更新行先删旧绑定再重绑）",
				example = "[1]")
		public List<Object> voucher_package;
	}
}