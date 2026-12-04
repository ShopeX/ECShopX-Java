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
 * 仅 OpenAPI 文档；概况趋势 data 数组元素（微信 dailysummarytrend list 行透传；仓库仅处理后列固定键）。
 * ref_date：**恒被覆盖为 yyyy-MM-dd**（ISO 带连字符，与微信原始 yyyyMMdd 不同）。
 * 逐日形态该日无数据 → 固定 4 键占位（ref_date + visit_total/share_pv/share_uv=0）；单日形态无数据 → 整个 data=[]。
 */
@Schema(name = "WechatWxaStatsSummaryTrendRow")
public class WechatWxaStatsSummaryTrendRowDoc {

	@Schema(description = "统计日 yyyy-MM-dd（恒覆盖为 ISO 格式）", example = "2026-12-03")
	public String ref_date;

	@Schema(description = "累计用户数（占位 0；微信行透传）", example = "1200")
	public Integer visit_total;

	@Schema(description = "转发次数（占位 0；微信行透传）", example = "9")
	public Integer share_pv;

	@Schema(description = "转发人数（占位 0；微信行透传）", example = "5")
	public Integer share_uv;
}
