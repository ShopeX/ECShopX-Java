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
 * 仅 OpenAPI 文档；访问页面聚合形态 data.list 元素（**按微信 list 数组下标跨日合并**，非按页面路径匹配，代码原样）。
 * 首日该下标行整体透传（含 page_path 等微信键）；后续日仅 7 指标键 BigDecimal 累加覆盖（宽松解析：null/缺席/无法解析 → 0）。
 */
@Schema(name = "WechatWxaStatsVisitPageRow")
public class WechatWxaStatsVisitPageRowDoc {

	@Schema(description = "页面访问次数（宽松 BigDecimal 求和；整数→long，否则 double）", example = "300")
	public Object page_visit_pv;

	@Schema(description = "页面访问人数（宽松 BigDecimal 求和；整数→long，否则 double）", example = "120")
	public Object page_visit_uv;

	@Schema(description = "页面停留时长（宽松 BigDecimal 求和；整数→long，否则 double）", example = "4500.5")
	public Object page_staytime_pv;

	@Schema(description = "入口页次数（宽松 BigDecimal 求和；整数→long，否则 double）", example = "80")
	public Object entrypage_pv;

	@Schema(description = "退出页次数（宽松 BigDecimal 求和；整数→long，否则 double）", example = "60")
	public Object exitpage_pv;

	@Schema(description = "页面转发次数（宽松 BigDecimal 求和；整数→long，否则 double）", example = "18")
	public Object page_share_pv;

	@Schema(description = "页面转发人数（宽松 BigDecimal 求和；整数→long，否则 double）", example = "10")
	public Object page_share_uv;
}
