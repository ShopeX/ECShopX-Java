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
 * 仅 OpenAPI 文档；积分升值列表行（toApiRow 13 键 + enrichListRowAfterQuery 3 键，恒 16 键）。
 * title 多语言覆盖；**trigger_condition 为存储原样解析（无详情端点的 trigger_time.begin_date/end_date 追加）**；
 * begin_date/end_date 为 **yyyy-MM-dd**（详情为 datetime）；activity_status 计算（含等号边界）。
 */
@Schema(name = "PromotionsPointupvaluationListRow")
public class PromotionsPointupvaluationListRowDoc {

	@Schema(description = "活动 ID", example = "1")
	public Long activity_id;

	@Schema(description = "公司 ID", example = "1")
	public Long company_id;

	@Schema(description = "活动名称（多语言非空覆盖）", example = "双12积分翻倍")
	public String title;

	@Schema(description = "升值倍数（floor 后整数 >1）", example = "2")
	public Integer upvaluation;

	@Schema(description = "升值上限（积分）", example = "100")
	public Integer max_up_point;

	@Schema(description = "开始时间（Unix 秒；is_forever → 创建时刻）", example = "1765296000")
	public Long begin_time;

	@Schema(description = "结束时间（Unix 秒；is_forever → 5000000000）", example = "1765555200")
	public Long end_time;

	@Schema(description = "创建时间（Unix 秒；null → null）", example = "1764892800")
	public Long created;

	@Schema(description = "更新时间（Unix 秒；null → null）", example = "1764892800")
	public Long updated;

	@Schema(description = "长期活动（计算：end_time==5000000000）", example = "false")
	public Boolean is_forever;

	@Schema(description = "触发条件（**DB JSON 解析对象**；trigger_time.type 4 枚举 + 对应字段，互斥字段空串；空/缺失 {}）",
			example = "{\"trigger_time\":{\"type\":\"every_month\",\"day\":8,\"month\":\"\",\"week\":\"\",\"begin_time\":\"\",\"end_time\":\"\"}}")
	public Object trigger_condition;

	@Schema(description = "适用会员等级（**已解析数组**；空 []）")
	public List<Object> valid_grade;

	@Schema(description = "应用场景（**已解析数组**；空 []）")
	public List<Object> used_scene;

	@Schema(description = "开始日期（**yyyy-MM-dd 系统时区**，列表形态；与详情 datetime 不同）", example = "2026-12-10")
	public String begin_date;

	@Schema(description = "结束日期（yyyy-MM-dd 系统时区）", example = "2026-12-13")
	public String end_date;

	@Schema(description = "活动状态（计算）：begin≥now 且 end≥now → waiting；begin≤now<end → ongoing；否则 it_has_ended", example = "ongoing")
	public String activity_status;
}
