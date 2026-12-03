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


package cn.shopex.ecshopx.promotions.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；积分升值详情行（toApiRow 13 键 + enrichPointupvaluationGetInfoMap 追加 begin_date/end_date，恒 15 键）。
 * title 多语言非空覆盖。**trigger_condition.trigger_time 内追加 begin_date/end_date**（date 型双端 truthy → yyyy-MM-dd 系统时区；否则 ""）。
 * begin/end_time 非数字或 trigger_condition 非对象 → 422「数据异常」（硬编码）。
 */
@Schema(name = "PromotionsPointupvaluationInfoRow")
public class PromotionsPointupvaluationInfoRowDoc {

	@Schema(description = "活动 ID", example = "1")
	public Long activity_id;

	@Schema(description = "公司 ID", example = "1")
	public Long company_id;

	@Schema(description = "活动名称（多语言非空覆盖）", example = "双12积分翻倍")
	public String title;

	@Schema(description = "升值倍数（整数 >1）", example = "2")
	public Integer upvaluation;

	@Schema(description = "升值上限（积分）", example = "100")
	public Integer max_up_point;

	@Schema(description = "开始时间（Unix 秒）", example = "1765296000")
	public Long begin_time;

	@Schema(description = "结束时间（Unix 秒；永久 5000000000）", example = "1765555200")
	public Long end_time;

	@Schema(description = "创建时间（Unix 秒；null → null）", example = "1764892800")
	public Long created;

	@Schema(description = "更新时间（Unix 秒；null → null）", example = "1764892800")
	public Long updated;

	@Schema(description = "长期活动（end_time==5000000000）", example = "false")
	public Boolean is_forever;

	@Schema(description = "触发条件（DB JSON 解析对象；**trigger_time 内追加 begin_date/end_date**：date 型双端非 0/非空 → yyyy-MM-dd，否则 \"\"）",
			example = "{\"trigger_time\":{\"type\":\"date\",\"month\":\"\",\"day\":\"\",\"week\":\"\",\"begin_time\":1765296000,\"end_time\":1765382399,\"begin_date\":\"2026-12-10\",\"end_date\":\"2026-12-10\"}}")
	public Object trigger_condition;

	@Schema(description = "适用会员等级（已解析数组；null → []）")
	public List<Object> valid_grade;

	@Schema(description = "应用场景（已解析数组；空 []）")
	public List<Object> used_scene;

	@Schema(description = "开始日期文本（yyyy-MM-dd HH:mm:ss **系统时区**，由 begin_time 格式化）", example = "2026-12-10 00:00:00")
	public String begin_date;

	@Schema(description = "结束日期文本（同上，由 end_time 格式化）", example = "2026-12-13 00:00:00")
	public String end_date;
}