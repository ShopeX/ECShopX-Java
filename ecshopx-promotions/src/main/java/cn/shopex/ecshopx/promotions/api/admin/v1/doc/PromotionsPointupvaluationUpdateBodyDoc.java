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
 * 仅 OpenAPI 文档；修改积分升值请求体（PUT /pointupvaluation/update，@FlexibleBody Map；query 同名键等价合并，body 覆盖 query）。
 * 证据 PointupvaluationActivityCreateService.updateActivity（@Transactional）：activity_id 前置校验 → 同创建全量校验 →
 * 查无/UPDATE 0 行 → 422「未查询到更新数据」。**无乐观锁、无状态限制（已结束/永久活动均可改）**。
 */
@Schema(name = "PromotionsPointupvaluationUpdateBody")
public class PromotionsPointupvaluationUpdateBodyDoc {

	@Schema(description = "活动 ID（**必填正整数**；缺失/空白 → 422「活动ID必填」；非数字/≤0 → 422「活动ID无效」；id+company 查无 → 422「未查询到更新数据」）",
			example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
	public Object activity_id;

	@Schema(description = "活动名称（**必填非空**；否则 422「活动名称必填」；写多语言表 title）",
			example = "双12积分翻倍", requiredMode = Schema.RequiredMode.REQUIRED)
	public String title;

	@Schema(description = "长期活动（可选；**字符串 \"true\"（忽略大小写/首尾空白）→ begin=now、end=5000000000 且跳过时间必填/先后校验**；其他值视为限期）",
			example = "false")
	public Object is_forever;

	@Schema(description = "活动开始时间（is_forever≠true 时**必填非空**否则 422「活动开始时间必填」；epoch 秒/毫秒（≥1e12 ÷1000）、yyyy-MM-dd、"
			+ "yyyy-MM-dd HH:mm:ss（**均系统时区**）；bool/对象/数组/非法 → 422「时间格式不正确」；**原始字符串字典序 begin≥end → 422「活动开始时间不能大于结束时间」**（先于解析））",
			example = "2026-12-10 00:00:00")
	public Object begin_time;

	@Schema(description = "活动结束时间（is_forever≠true 时必填非空否则 422「活动结束时间必填」；格式同 begin_time）",
			example = "2026-12-13 00:00:00")
	public Object end_time;

	@Schema(description = "升值倍数（**必填**；缺失 → 422「升值倍数必填」；非数字 → 422「升值倍数格式不正确」；"
			+ "**floor 取整后须 >1**（小数向下取整；≤1 → 422「升值倍数必须是大于1的整数」））",
			example = "2", requiredMode = Schema.RequiredMode.REQUIRED)
	public Object upvaluation;

	@Schema(description = "升值上限（积分，**必填**；缺失 → 422「升值上限必填」；非整数 → 422「升值上限须为有效整数」；**无正数校验**）",
			example = "100", requiredMode = Schema.RequiredMode.REQUIRED)
	public Object max_up_point;

	@Schema(description = "触发条件（**必填对象**否则 422「日期必填」；trigger_time 须对象否则 422「触发条件须为 JSON 对象」；"
			+ "type 4 枚举：every_year 需 month+day / every_month 需 day / every_week 需 week / date 需 begin_time+end_time"
			+ "（begin 弹性时间；**end 仅 yyyy-MM-dd**，取当日 23:59:59.999999999 系统时区）；缺失/其他 type → 422「请选择日期」；"
			+ "**互斥字段落库前置空串**（如 every_year 清 week/begin_time/end_time））",
			example = "{\"trigger_time\":{\"type\":\"every_month\",\"day\":8}}", requiredMode = Schema.RequiredMode.REQUIRED)
	public Object trigger_condition;

	@Schema(description = "应用场景（**必填非空**：键缺失/null/空白/空数组 → 422「应用场景必填」；数组或 JSON 数组字符串（非法 → 422「数组参数格式不正确」）；标量包装单元素数组）",
			example = "[\"order\"]", requiredMode = Schema.RequiredMode.REQUIRED)
	public Object used_scene;

	@Schema(description = "适用会员等级（**必填非空数组**（数组/JSON 数组字符串/标量包装）；空 → 422「请至少选择一个适用会员」）",
			example = "[\"1\",\"2\"]", requiredMode = Schema.RequiredMode.REQUIRED)
	public Object valid_grade;

	@Schema(description = "多语言语言标签（可选；非空优先于请求 locale；决定 title 多语言写读表后缀）", example = "zh-CN")
	public String country_code;
}
