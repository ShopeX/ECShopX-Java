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
 * 仅 OpenAPI 文档；访问趋势 data 数组元素（微信 daily/weekly/monthlyvisittrend list 行透传）。
 * ref_date 归一化：yyyyMMdd → yyyy-MM-dd；yyyyMMdd-yyyyMMdd 区间 → 首日 yyyy-MM-dd；ISO 日期 → 原样；其他字符串原样保留。
 * 逐日形态该日无数据 → 固定 7 键占位（ref_date + session_cnt/visit_pv/visit_uv/visit_uv_new/stay_time_session/visit_depth=0）；单日/周/月形态无数据 → data=[]。
 */
@Schema(name = "WechatWxaStatsVisitTrendRow")
public class WechatWxaStatsVisitTrendRowDoc {

	@Schema(description = "统计日 yyyy-MM-dd（归一化；区间取首日；无法解析原样）", example = "2026-12-03")
	public String ref_date;

	@Schema(description = "打开次数（占位 0；微信行透传）", example = "88")
	public Integer session_cnt;

	@Schema(description = "访问次数（占位 0；微信行透传）", example = "150")
	public Integer visit_pv;

	@Schema(description = "访问人数（占位 0；微信行透传）", example = "60")
	public Integer visit_uv;

	@Schema(description = "新用户数（占位 0；微信行透传）", example = "12")
	public Integer visit_uv_new;

	@Schema(description = "次均停留时长（占位 0；微信行透传）", example = "45.2")
	public Object stay_time_session;

	@Schema(description = "平均访问深度（占位 0；微信行透传）", example = "2.5")
	public Object visit_depth;
}
