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


package cn.shopex.ecshopx.wechat.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；某天概况趋势成功 data（当日行 + 18 个环比键）。
 * 当日行 = visitTrend list[0]（微信键透传）被 summaryTrend list[0] 覆盖合并；两接口无数据时分别用固定占位（visit 7 键 / summary 4 键，值 0）。
 * 环比基期：前 1 天 / 前 7 天 / 前 1 自然月，各基期同样双接口合并；6 基础指标 × dayRate/weekRate/monthRate = 18 键。
 * 指标宽松数字化：字符串 trim 空/0 → 0；无法解析 → 422「指标字段无法解析为数字: {key}」；Boolean true→1。
 */
@Schema(name = "WechatWxaStatsSummaryByDateData")
public class WechatWxaStatsSummaryByDateDataDoc {

	@Schema(description = "统计日 yyyyMMdd（占位或微信透传键）", example = "20261203")
	public String ref_date;

	@Schema(description = "累计用户数（summary 占位 0；微信透传）", example = "1200")
	public Integer visit_total;

	@Schema(description = "打开次数（visit 占位 0；微信透传）", example = "88")
	public Integer session_cnt;

	@Schema(description = "访问次数（visit 占位 0；微信透传）", example = "150")
	public Integer visit_pv;

	@Schema(description = "访问人数（visit 占位 0；微信透传）", example = "60")
	public Integer visit_uv;

	@Schema(description = "新用户数（visit 占位 0；微信透传）", example = "12")
	public Integer visit_uv_new;

	@Schema(description = "次均停留时长（visit 占位 0；微信透传）", example = "45.2")
	public Object stay_time_session;

	@Schema(description = "平均访问深度（visit 占位 0；微信透传）", example = "2.5")
	public Object visit_depth;

	@Schema(description = "转发次数（summary 占位 0；微信透传）", example = "9")
	public Integer share_pv;

	@Schema(description = "转发人数（summary 占位 0；微信透传）", example = "5")
	public Integer share_uv;

	@Schema(description = "打开次数日环比（%）：(当日-前1天)*100/前1天，2 位小数；基期 0 → 空串", example = "10.0")
	public Object session_cnt_dayRate;

	@Schema(description = "打开次数周环比（%）：基期前 7 天；基期 0 → 空串", example = "-5.26")
	public Object session_cnt_weekRate;

	@Schema(description = "打开次数月环比（%）：基期前 1 自然月；基期 0 → 空串", example = "")
	public Object session_cnt_monthRate;

	@Schema(description = "访问次数日环比（%）；基期 0 → 空串", example = "20.0")
	public Object visit_pv_dayRate;

	@Schema(description = "访问次数周环比（%）；基期 0 → 空串", example = "0.0")
	public Object visit_pv_weekRate;

	@Schema(description = "访问次数月环比（%）；基期 0 → 空串", example = "8.7")
	public Object visit_pv_monthRate;

	@Schema(description = "访问人数日环比（%）；基期 0 → 空串", example = "9.09")
	public Object visit_uv_dayRate;

	@Schema(description = "访问人数周环比（%）；基期 0 → 空串", example = "-1.64")
	public Object visit_uv_weekRate;

	@Schema(description = "访问人数月环比（%）；基期 0 → 空串", example = "15.38")
	public Object visit_uv_monthRate;

	@Schema(description = "新用户数日环比（%）；基期 0 → 空串", example = "50.0")
	public Object visit_uv_new_dayRate;

	@Schema(description = "新用户数周环比（%）；基期 0 → 空串", example = "-25.0")
	public Object visit_uv_new_weekRate;

	@Schema(description = "新用户数月环比（%）；基期 0 → 空串", example = "")
	public Object visit_uv_new_monthRate;

	@Schema(description = "转发次数日环比（%）；基期 0 → 空串", example = "12.5")
	public Object share_pv_dayRate;

	@Schema(description = "转发次数周环比（%）；基期 0 → 空串", example = "")
	public Object share_pv_weekRate;

	@Schema(description = "转发次数月环比（%）；基期 0 → 空串", example = "28.57")
	public Object share_pv_monthRate;

	@Schema(description = "转发人数日环比（%）；基期 0 → 空串", example = "25.0")
	public Object share_uv_dayRate;

	@Schema(description = "转发人数周环比（%）；基期 0 → 空串", example = "")
	public Object share_uv_weekRate;

	@Schema(description = "转发人数月环比（%）；基期 0 → 空串", example = "66.67")
	public Object share_uv_monthRate;
}
