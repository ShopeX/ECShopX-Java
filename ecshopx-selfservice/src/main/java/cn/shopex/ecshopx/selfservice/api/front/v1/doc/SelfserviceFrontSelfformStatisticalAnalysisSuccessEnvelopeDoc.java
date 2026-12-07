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

package cn.shopex.ecshopx.selfservice.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；自助表单分析成功信封（**标准 ApiResult**，selfservice front
 * FormTemplateController.statisticalAnalysis → UserDailyRecordPersonalRecordService.getUserPersonalRecord）。
 *
 * <p>data 恒 2 键 {list, keyindex}，两者元素同构（**3 固定键 + 2 条件键**）：
 * keyindex 是 list 的子集，只收 form_data 行内 key_index 为松散真值的字段。
 *
 * <p>聚合口径：取该会员最近 N 条记录（record_date 倒序、id 倒序，N=days，上限 10），
 * 逐条解析 form_data JSON 数组，按 field_name 归并；
 * **fieldvalue 是「记录序号 → 数值」的稠密数组**（长度 = 该字段出现过的最大记录下标 +1，
 * **该字段未出现的下标为 null**）；thisweek = 第 0 条（最新）记录的值、lastweek = 第 1 条的值，
 * **仅当该字段在对应记录出现时才输出这两个键**。
 *
 * <p>数值解析宽松：数字直取，字符串 trim 后 parseDouble，失败/缺失 → 0.0。
 * form_data 为空/非法 JSON/非数组的记录被跳过（**但仍占用记录下标**）。
 *
 * <p>**四条空结果分支**（list=[]、keyindex=[]）：claims 无有效 user_id；
 * temp_id 解析为 0（form_type≠"physical" 或 Redis 设置缺失）；查询无记录；记录 form_data 全部不可解析。
 *
 * <p>副作用：无（只读 SELECT + Redis 读）。
 */
@Schema(
		name = "SelfserviceFrontSelfformStatisticalAnalysisSuccessEnvelope",
		description = "自助表单分析成功信封（标准 ApiResult；data={list,keyindex}）")
public class SelfserviceFrontSelfformStatisticalAnalysisSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "字段聚合结果（恒 2 键）")
	public SelfserviceFrontSelfformStatisticalAnalysisDataDoc data;

	@Schema(name = "SelfserviceFrontSelfformStatisticalAnalysisData", description = "字段聚合结果（2 键）")
	public static class SelfserviceFrontSelfformStatisticalAnalysisDataDoc {

		@Schema(description = "全部字段聚合（按 field_name 首次出现顺序；无数据 → []）")
		@ArraySchema(
				arraySchema = @Schema(description = "字段聚合行"),
				schema = @Schema(
						implementation =
								SelfserviceFrontSelfformStatisticalAnalysisSuccessEnvelopeDoc
										.SelfserviceFrontSelfformStatisticalAnalysisRowDoc.class))
		public List<SelfserviceFrontSelfformStatisticalAnalysisRowDoc> list;

		@Schema(description = "关键指标字段聚合（**list 的子集**：仅 key_index 松散真值的字段；无则为 []）")
		@ArraySchema(
				arraySchema = @Schema(description = "关键指标字段聚合行"),
				schema = @Schema(
						implementation =
								SelfserviceFrontSelfformStatisticalAnalysisSuccessEnvelopeDoc
										.SelfserviceFrontSelfformStatisticalAnalysisRowDoc.class))
		public List<SelfserviceFrontSelfformStatisticalAnalysisRowDoc> keyindex;
	}

	@Schema(
			name = "SelfserviceFrontSelfformStatisticalAnalysisRow",
			description = "字段聚合行（fieldname/fieldkey/fieldvalue 恒有；thisweek/lastweek 为条件键）")
	public static class SelfserviceFrontSelfformStatisticalAnalysisRowDoc {

		@Schema(description = "字段标题（form_data 行 field_title 原值；缺失/非文本非数字 → 空串）", example = "体重")
		public String fieldname;

		@Schema(description = "字段标识（form_data 行 field_name，聚合分组键；缺失 → 空串）", example = "weight")
		public String fieldkey;

		@Schema(
				description = "按记录下标的数值数组（下标 0 为最新记录；长度 = 该字段最大出现下标 +1，"
						+ "**未出现的下标为 null**；无任何值 → []）")
		@ArraySchema(
				arraySchema = @Schema(description = "各记录的字段值（浮点，缺失为 null）"),
				schema = @Schema(implementation = Double.class))
		public List<Double> fieldvalue;

		@Schema(
				description = "**条件键**：最新一条记录（下标 0）中该字段的值；该记录未含此字段则不输出",
				example = "62.5")
		public Double thisweek;

		@Schema(
				description = "**条件键**：次新一条记录（下标 1）中该字段的值；该记录未含此字段则不输出",
				example = "63.0")
		public Double lastweek;
	}
}