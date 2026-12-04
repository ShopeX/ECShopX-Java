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
 * 仅 OpenAPI 文档；大转盘配置行（TurntableConfigService.getTurntableConfig:213-231，恒 15 键）。
 * 类型证据 LuckyDrawActivity 域。**prize_data/activity_template_config 为 DB 原始 JSON 字符串（不解析、不富化）**；
 * activity_name/intro 多语言非空覆盖；config_version null → 1。查无（含 id 非数字）→ data=[]（见 SuccessEnvelope）。
 */
@Schema(name = "PromotionsTurntableConfigRow")
public class PromotionsTurntableConfigRowDoc {

	@Schema(description = "活动 ID", example = "1")
	public Long id;

	@Schema(description = "公司 ID", example = "1")
	public Long company_id;

	@Schema(description = "开始时间（Unix 秒，可 null）", example = "1765332000")
	public Long begin_time;

	@Schema(description = "结束时间（Unix 秒，可 null）", example = "1765418400")
	public Long end_time;

	@Schema(description = "单次抽奖消耗积分（可 null）", example = "10")
	public Long cost_value;

	@Schema(description = "活动类型（wheel）", example = "wheel")
	public String activity_type;

	@Schema(description = "活动名称（多语言非空覆盖）", example = "双12大转盘")
	public String activity_name;

	@Schema(description = "模板配置（**DB 原始 JSON 字符串**，不解析；可 null）")
	public String activity_template_config;

	@Schema(description = "奖项数据（**DB 原始 JSON 字符串**，元素结构见 PromotionsTurntableConfigPrize；不富化；可 null/空串）")
	public String prize_data;

	@Schema(description = "活动说明（多语言非空覆盖，可 null）", example = "null")
	public String intro;

	@Schema(description = "配置版本（null → 1；乐观锁）", example = "1")
	public Long config_version;

	@Schema(description = "创建时间（Unix 秒，可 null）", example = "1764806400")
	public Integer created;

	@Schema(description = "更新时间（Unix 秒，可 null）", example = "1764892800")
	public Integer updated;

	@Schema(description = "活动总抽奖次数上限（可 null）", example = "3")
	public Long limit_total;

	@Schema(description = "每日抽奖次数上限（可 null）", example = "1")
	public Long limit_day;
}
