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
 * 仅 OpenAPI 文档；创建积分升值返回行（PointupvaluationActivityCreateService.toApiRow，恒 13 键）。
 * 类型证据 PointUpvaluation 域。begin/end_time Unix 秒 Long（is_forever → end=5000000000）；
 * trigger_condition/valid_grade/used_scene DB JSON 解析（非法 → 422「数据异常」硬编码）；is_forever=end==5000000000 计算。
 * **返回行为 DB 原值，不做多语言覆盖**（title 已写请求语种表）。
 */
@Schema(name = "PromotionsPointupvaluationCreateRow")
public class PromotionsPointupvaluationCreateRowDoc {

	@Schema(description = "活动 ID", example = "1")
	public Long activity_id;

	@Schema(description = "公司 ID", example = "1")
	public Long company_id;

	@Schema(description = "活动名称（DB 原值）", example = "双12积分翻倍")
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
}