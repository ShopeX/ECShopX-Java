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

/**
 * 仅 OpenAPI 文档；大转盘列表行（TurntableActivityListService.toRowMap:114-131 恒 15 键 + 计算 status，共 16 键）。
 * 类型证据 LuckyDrawActivity 域。**与详情端点不同：activity_template_config/prize_data 为原始 DB JSON 字符串（未解析成对象/数组）**。
 * activity_name/intro 经 LuckyDrawActivityOutsideMultiLangReadService.applyActivityNameIntro 按 langTag 非空覆盖。
 * status 由 begin_time/end_time 与 now 计算：begin_time>now → notstart；end_time≤now → expire；否则 online。
 */
@Schema(name = "PromotionsTurntableListRow")
public class PromotionsTurntableListRowDoc {

	@Schema(description = "活动 ID", example = "1")
	public Long id;

	@Schema(description = "公司 ID", example = "1")
	public Long company_id;

	@Schema(description = "开始时间（Unix 秒）", example = "1765296000")
	public Long begin_time;

	@Schema(description = "结束时间（Unix 秒）", example = "1765555200")
	public Long end_time;

	@Schema(description = "抽奖消耗积分", example = "10")
	public Long cost_value;

	@Schema(description = "活动类型（wheel）", example = "wheel")
	public String activity_type;

	@Schema(description = "活动名称（多语言非空覆盖）", example = "双12大转盘")
	public String activity_name;

	@Schema(description = "模板配置（**原始 DB JSON 字符串**，未解析；可 null）", example = "{\"gameConfig\":{\"prizes\":[]}}")
	public String activity_template_config;

	@Schema(description = "奖项配置（**原始 DB JSON 字符串**，未解析；可 null）", example = "[]")
	public String prize_data;

	@Schema(description = "活动说明（多语言非空覆盖，可 null）", example = "抽奖赢好礼")
	public String intro;

	@Schema(description = "配置版本（null → 1；乐观锁）", example = "1")
	public Long config_version;

	@Schema(description = "创建时间（Unix 秒，可 null）", example = "1764806400")
	public Integer created;

	@Schema(description = "更新时间（Unix 秒，可 null）", example = "1764806400")
	public Integer updated;

	@Schema(description = "总参与次数限制（0 不限）", example = "0")
	public Long limit_total;

	@Schema(description = "每日参与次数限制（0 不限）", example = "0")
	public Long limit_day;

	@Schema(description = "生命周期状态（计算）：notstart 未开始 / online 进行中 / expire 已结束", example = "online")
	public String status;

}