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
 * 仅 OpenAPI 文档；访问页面成功 data（多态）。
 * yesterday → 微信 getweanalysisappidvisitpage 响应整体透传（键微信定义）。
 * weekly/monthly → 固定 3 键聚合对象：ref_date=beginYmd-endYmd、list=按下标跨日合并行（见 WechatWxaStatsVisitPageRow）、total=7 指标合计（无行 → 各 0L）。
 */
@Schema(name = "WechatWxaStatsVisitPageData")
public class WechatWxaStatsVisitPageDataDoc {

	@Schema(description = "聚合窗口（yyyyMMdd-yyyyMMdd；仅 weekly/monthly 聚合形态）", example = "20261127-20261203")
	public String ref_date;

	@Schema(description = "按微信 list 下标跨日合并的页面行（仅聚合形态；首日行键透传 + 7 指标累加）")
	public java.util.List<WechatWxaStatsVisitPageRowDoc> list;

	@Schema(description = "7 指标合计（仅聚合形态；无行 → 各 0；键同 WechatWxaStatsVisitPageRow 指标）", example = "{\"page_visit_pv\":300,\"page_visit_uv\":120,\"page_staytime_pv\":4500.5,\"entrypage_pv\":80,\"exitpage_pv\":60,\"page_share_pv\":18,\"page_share_uv\":10}")
	public java.util.Map<String, Object> total;
}
